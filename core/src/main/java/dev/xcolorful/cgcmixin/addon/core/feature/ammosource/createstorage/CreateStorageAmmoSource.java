package dev.xcolorful.cgcmixin.addon.core.feature.ammosource.createstorage;

import com.mojang.logging.LogUtils;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.compat.createstorage.CreateStorageCompat;
import dev.xcolorful.cgcmixin.addon.core.feature.ammosource.ExternalAmmoSource;
import dev.xcolorful.customgun.core.api.item.IAmmo;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.ammo.IAmmoGetter;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import org.slf4j.Logger;

/**
 * Create Storage 随身背包中的兼容弹药来源。
 */
@NeedHumanReview
@PureAiGenerated
public final class CreateStorageAmmoSource implements ExternalAmmoSource {

    private static final Logger LOGGER = LogUtils.getLogger();
    public static final CreateStorageAmmoSource INSTANCE = new CreateStorageAmmoSource();

    private CreateStorageAmmoSource() {
    }

    @Override
    public boolean hasAmmo(LivingEntity livingEntity, ItemStack gunItem) {
        if (!(livingEntity instanceof Player player)) return false;
        IGun iGun = IGunGetter.fromItemStack(gunItem);
        if (iGun == null || !CreateStorageCompat.isUsable()) return false;

        boolean[] found = {false};
        CreateStorageCompat.visitBackpacks(player, handler -> containsAmmo(handler, iGun, gunItem, found));
        return found[0];
    }

    @Override
    public int countAmmo(LivingEntity livingEntity, ItemStack gunItem) {
        if (!(livingEntity instanceof Player player)) return 0;
        IGun iGun = IGunGetter.fromItemStack(gunItem);
        if (iGun == null || !CreateStorageCompat.isUsable()) return 0;

        long[] total = {0};
        CreateStorageCompat.visitBackpacks(player, handler -> {
            total[0] += countInHandler(handler, iGun, gunItem);
            return total[0] >= Integer.MAX_VALUE;
        });
        return (int) Math.min(Integer.MAX_VALUE, Math.max(0, total[0]));
    }

    @Override
    public ConsumeResult consumeAmmo(LivingEntity livingEntity, ItemStack gunItem, int requested) {
        if (livingEntity.level().isClientSide || !(livingEntity instanceof Player player)) {
            return new ConsumeResult(0, false);
        }
        IGun iGun = IGunGetter.fromItemStack(gunItem);
        if (iGun == null || !CreateStorageCompat.isUsable()) return new ConsumeResult(0, false);

        int[] consumed = {0};
        try {
            CreateStorageCompat.mutateBackpacks(player, handler -> {
                consumeHandler(handler, iGun, gunItem, requested, consumed);
                return consumed[0] >= requested;
            });
        } catch (LinkageError | RuntimeException error) {
            LOGGER.warn("[cgcmaddon] Create Storage backpack ammo mutation failed after {} confirmed rounds; stopping request",
                    consumed[0], error);
            return new ConsumeResult(consumed[0], true);
        }
        return new ConsumeResult(consumed[0], false);
    }

    private static boolean containsAmmo(IItemHandler handler, IGun iGun, ItemStack gunItem, boolean[] found) {
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            ItemStack stack = handler.getStackInSlot(slot);
            if (!stack.isEmpty() && iGun.hasMatchedAmmo(gunItem, stack)) {
                found[0] = true;
                return true;
            }
        }
        return false;
    }

    private static long countInHandler(IItemHandler handler, IGun iGun, ItemStack gunItem) {
        long count = 0;
        for (int slot = 0; slot < handler.getSlots(); slot++) {
            ItemStack stack = handler.getStackInSlot(slot);
            if (!stack.isEmpty()) {
                count += Math.max(0, iGun.getMatchedAmmoCount(gunItem, stack));
            }
        }
        return count;
    }

    private static void consumeHandler(IItemHandler handler, IGun iGun, ItemStack gunItem, int requested,
                                       int[] consumed) {
        for (int slot = 0; slot < handler.getSlots() && consumed[0] < requested; slot++) {
            ItemStack snapshot = handler.getStackInSlot(slot);
            if (snapshot.isEmpty() || !iGun.hasMatchedAmmo(gunItem, snapshot)) continue;

            int remaining = requested - consumed[0];
            ItemStack extracted = handler.extractItem(slot, Math.max(1, snapshot.getCount()), false);
            if (extracted.isEmpty()) continue;

            IAmmo iAmmo = IAmmoGetter.fromItemStack(extracted);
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
                LOGGER.warn("[cgcmaddon] can't fully insert ammo item after extraction in Create Storage backpack slot {}", slot);
            }
            if (taken > 0) consumed[0] += Math.min(remaining, taken);
        }
    }
}
