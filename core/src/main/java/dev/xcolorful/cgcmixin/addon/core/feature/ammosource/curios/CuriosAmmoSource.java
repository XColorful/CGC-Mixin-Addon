package dev.xcolorful.cgcmixin.addon.core.feature.ammosource.curios;

import com.mojang.logging.LogUtils;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.compat.curios.CuriosCompat;
import dev.xcolorful.cgcmixin.addon.core.feature.ammosource.ExternalAmmoSource;
import dev.xcolorful.customgun.core.api.item.IAmmo;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.ammo.IAmmoGetter;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;

/**
 * Curios 槽位中的兼容弹药来源。
 * 消耗遇到异常时保留已确认数量并停止本次请求，不转向下一个来源。
 */
@NeedHumanReview
@PureAiGenerated
public final class CuriosAmmoSource implements ExternalAmmoSource {

    private static final Logger LOGGER = LogUtils.getLogger();
    public static final CuriosAmmoSource INSTANCE = new CuriosAmmoSource();

    private CuriosAmmoSource() {
    }

    @Override
    public boolean hasAmmo(LivingEntity livingEntity, ItemStack gunItem) {
        IGun iGun = IGunGetter.fromItemStack(gunItem);
        if (iGun == null || !CuriosCompat.isUsable()) return false;

        boolean[] found = {false};
        CuriosCompat.visitHandlers(livingEntity, handler -> {
            for (int slot = 0; slot < handler.getSlots(); slot++) {
                ItemStack stack = handler.getStackInSlot(slot);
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
        IGun iGun = IGunGetter.fromItemStack(gunItem);
        if (iGun == null || !CuriosCompat.isUsable()) return 0;

        long[] count = {0};
        CuriosCompat.visitHandlers(livingEntity, handler -> {
            for (int slot = 0; slot < handler.getSlots(); slot++) {
                ItemStack stack = handler.getStackInSlot(slot);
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
        IGun iGun = IGunGetter.fromItemStack(gunItem);
        if (iGun == null || !CuriosCompat.isUsable()) return new ConsumeResult(0, false);

        int[] consumed = {0};
        try {
            CuriosCompat.mutateHandlers(livingEntity, handler -> {
                for (int slot = 0; slot < handler.getSlots() && consumed[0] < requested; slot++) {
                    ItemStack stack = handler.getStackInSlot(slot);
                    if (stack.isEmpty() || !iGun.hasMatchedAmmo(gunItem, stack)) continue;

                    IAmmo iAmmo = IAmmoGetter.fromItemStack(stack);
                    if (iAmmo == null) continue;

                    int remaining = requested - consumed[0];
                    int count = iAmmo.getAmmoCount(stack);
                    if (count <= 0) continue;

                    int taken = iAmmo.consumeAmmo(stack, Math.min(count, remaining));
                    if (taken <= 0) continue;

                    handler.setStackInSlot(slot, stack);
                    consumed[0] += Math.min(remaining, taken);
                }
                return consumed[0] >= requested;
            });
        } catch (LinkageError | RuntimeException error) {
            LOGGER.warn("[cgcmaddon] Curios ammo mutation failed after {} confirmed rounds; stopping request",
                    consumed[0], error);
            return new ConsumeResult(consumed[0], true);
        }
        return new ConsumeResult(consumed[0], false);
    }
}
