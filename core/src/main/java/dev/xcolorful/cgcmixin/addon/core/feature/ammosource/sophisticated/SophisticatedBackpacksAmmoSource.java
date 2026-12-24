package dev.xcolorful.cgcmixin.addon.core.feature.ammosource.sophisticated;

import dev.xcolorful.cgcmixin.addon.CgcmAddon;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.client.compat.sophisticated.ClientSophisticatedBackpackCache;
import dev.xcolorful.cgcmixin.addon.core.compat.sophisticated.SophisticatedBackpacksCompat;
import dev.xcolorful.cgcmixin.addon.core.feature.ammosource.ExternalAmmoSource;
import dev.xcolorful.customgun.core.api.item.IAmmo;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.ammo.IAmmoGetter;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.api.minecraft.capability.IInventoryCapability;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * 玩家携带的精妙背包中的兼容弹药来源。
 */
@NeedHumanReview
@PureAiGenerated
public final class SophisticatedBackpacksAmmoSource implements ExternalAmmoSource {

    public static final SophisticatedBackpacksAmmoSource INSTANCE = new SophisticatedBackpacksAmmoSource();

    private SophisticatedBackpacksAmmoSource() {
    }

    @Override
    public boolean hasAmmo(LivingEntity livingEntity, ItemStack gunItem) {
        @Nullable IGun iGun = IGunGetter.fromItemStack(gunItem);
        if (iGun == null || !SophisticatedBackpacksCompat.isUsable()) return false;

        if (livingEntity.level().isClientSide) {
            for (ItemStack stack : ClientSophisticatedBackpackCache.getStacks()) {
                if (iGun.hasMatchedAmmo(gunItem, stack)) return true;
            }
            return false;
        }

        if (!(livingEntity instanceof Player player)) return false;
        boolean[] found = {false};
        SophisticatedBackpacksCompat.visitInventoryBackpacks(player, handler ->
                containsAmmo(handler, iGun, gunItem, found));
        return found[0];
    }

    @Override
    public int countAmmo(LivingEntity livingEntity, ItemStack gunItem) {
        @Nullable IGun iGun = IGunGetter.fromItemStack(gunItem);
        if (iGun == null || !SophisticatedBackpacksCompat.isUsable()) return 0;

        if (livingEntity.level().isClientSide) {
            long total = 0;
            for (ItemStack stack : ClientSophisticatedBackpackCache.getStacks()) {
                total += Math.max(0, iGun.getMatchedAmmoCount(gunItem, stack));
            }
            return (int) Math.min(Integer.MAX_VALUE, total);
        }

        if (!(livingEntity instanceof Player player)) return 0;
        long[] total = {0};
        SophisticatedBackpacksCompat.visitInventoryBackpacks(player, handler -> {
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
        @Nullable IGun iGun = IGunGetter.fromItemStack(gunItem);
        if (iGun == null || !SophisticatedBackpacksCompat.isUsable()) return new ConsumeResult(0, false);

        int[] consumed = {0};
        try {
            SophisticatedBackpacksCompat.mutateInventoryBackpacks(player, handler -> {
                consumeHandler(handler, iGun, gunItem, requested, consumed);
                return consumed[0] >= requested;
            });
        } catch (LinkageError | RuntimeException error) {
            CgcmAddon.LOGGER.warn(
                    "[cgcmaddon] Sophisticated backpack ammo mutation failed after {} confirmed rounds; stopping request",
                    consumed[0], error);
            return new ConsumeResult(consumed[0], true);
        }
        return new ConsumeResult(consumed[0], false);
    }

    private static boolean containsAmmo(IInventoryCapability handler, IGun iGun, ItemStack gunItem, boolean[] found) {
        for (int slot = 0; slot < handler.getContainerSize(); slot++) {
            ItemStack stack = handler.getItemReadOnly(slot);
            if (!stack.isEmpty() && iGun.hasMatchedAmmo(gunItem, stack)) {
                found[0] = true;
                return true;
            }
        }
        return false;
    }

    private static long countInHandler(IInventoryCapability handler, IGun iGun, ItemStack gunItem) {
        long count = 0;
        for (int slot = 0; slot < handler.getContainerSize(); slot++) {
            ItemStack stack = handler.getItemReadOnly(slot);
            if (!stack.isEmpty()) {
                count += Math.max(0, iGun.getMatchedAmmoCount(gunItem, stack));
            }
        }
        return count;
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
                        "[cgcmaddon] can't fully insert ammo item after extraction in Sophisticated backpack slot {}",
                        slot);
            }
            if (taken > 0) consumed[0] += Math.min(remaining, taken);
        }
    }
}
