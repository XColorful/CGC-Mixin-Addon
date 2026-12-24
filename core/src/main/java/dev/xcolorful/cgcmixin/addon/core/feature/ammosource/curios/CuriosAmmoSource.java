package dev.xcolorful.cgcmixin.addon.core.feature.ammosource.curios;

import dev.xcolorful.cgcmixin.addon.CgcmAddon;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.compat.curios.CuriosCompat;
import dev.xcolorful.cgcmixin.addon.core.feature.ammosource.ExternalAmmoSource;
import dev.xcolorful.customgun.core.api.item.IAmmo;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.ammo.IAmmoGetter;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.api.minecraft.capability.IInventoryCapability;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * Curios 槽位中的兼容弹药来源。
 * 消耗遇到异常时保留已确认数量并停止本次请求，不转向下一个来源。
 */
@NeedHumanReview
@PureAiGenerated
public final class CuriosAmmoSource implements ExternalAmmoSource {

    public static final CuriosAmmoSource INSTANCE = new CuriosAmmoSource();

    private CuriosAmmoSource() {
    }

    @Override
    public boolean hasAmmo(LivingEntity livingEntity, ItemStack gunItem) {
        @Nullable IGun iGun = IGunGetter.fromItemStack(gunItem);
        if (iGun == null || !CuriosCompat.isUsable()) return false;

        boolean[] found = {false};
        CuriosCompat.visitHandlers(livingEntity, handler -> {
            for (int slot = 0; slot < handler.getContainerSize(); slot++) {
                ItemStack stack = handler.getItemReadOnly(slot);
                if (!stack.isEmpty() && iGun.hasMatchedAmmo(gunItem, stack)) {
                    found[0] = true;
                    return true;
                }
            }
            return false;
        });
        return found[0];
    }

    @Override
    public int countAmmo(LivingEntity livingEntity, ItemStack gunItem) {
        @Nullable IGun iGun = IGunGetter.fromItemStack(gunItem);
        if (iGun == null || !CuriosCompat.isUsable()) return 0;

        long[] count = {0};
        CuriosCompat.visitHandlers(livingEntity, handler -> {
            for (int slot = 0; slot < handler.getContainerSize(); slot++) {
                ItemStack stack = handler.getItemReadOnly(slot);
                if (!stack.isEmpty()) {
                    count[0] += Math.max(0, iGun.getMatchedAmmoCount(gunItem, stack));
                }
            }
            return count[0] >= Integer.MAX_VALUE;
        });
        return (int) Math.min(Integer.MAX_VALUE, Math.max(0, count[0]));
    }

    @Override
    public ConsumeResult consumeAmmo(LivingEntity livingEntity, ItemStack gunItem, int requested) {
        @Nullable IGun iGun = IGunGetter.fromItemStack(gunItem);
        if (iGun == null || !CuriosCompat.isUsable()) return new ConsumeResult(0, false);

        int[] consumed = {0};
        try {
            CuriosCompat.mutateHandlers(livingEntity, handler -> {
                consumeHandler(handler, iGun, gunItem, requested, consumed);
                return consumed[0] >= requested;
            });
        } catch (LinkageError | RuntimeException error) {
            CgcmAddon.LOGGER.warn(
                    "[cgcmaddon] Curios ammo mutation failed after {} confirmed rounds; stopping request",
                    consumed[0], error);
            return new ConsumeResult(consumed[0], true);
        }
        return new ConsumeResult(consumed[0], false);
    }

    private static void consumeHandler(IInventoryCapability handler, IGun iGun, ItemStack gunItem,
                                       int requested, int[] consumed) {
        for (int slot = 0; slot < handler.getContainerSize() && consumed[0] < requested; slot++) {
            ItemStack snapshot = handler.getItemReadOnly(slot);
            if (snapshot.isEmpty() || !iGun.hasMatchedAmmo(gunItem, snapshot)) continue;

            int remaining = requested - consumed[0];
            ItemStack extracted = handler.extractItem(slot, Math.max(1, snapshot.getCount()), false);
            if (extracted.isEmpty()) continue;

            @Nullable IAmmo iAmmo = IAmmoGetter.fromItemStack(extracted);
            if (iAmmo == null) {
                handler.insertItem(slot, extracted, false);
                continue;
            }
            int count = iAmmo.getAmmoCount(extracted);
            if (count <= 0) {
                handler.insertItem(slot, extracted, false);
                continue;
            }

            int taken = iAmmo.consumeAmmo(extracted, Math.min(count, remaining));
            ItemStack remain = handler.insertItem(slot, extracted, false);
            if (!remain.isEmpty()) {
                CgcmAddon.LOGGER.warn(
                        "[cgcmaddon] can't fully insert ammo item after extraction in Curios slot {}", slot);
            }
            if (taken > 0) consumed[0] += Math.min(remaining, taken);
        }
    }
}
