package dev.xcolorful.cgcmixin.addon.core.feature.ammosource;

import com.mojang.logging.LogUtils;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.feature.ammosource.createstorage.CreateStorageAmmoSource;
import dev.xcolorful.cgcmixin.addon.core.feature.ammosource.curios.CuriosAmmoSource;
import dev.xcolorful.cgcmixin.addon.core.feature.ammosource.sophisticated.SophisticatedBackpacksAmmoSource;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.BoltType;
import dev.xcolorful.customgun.core.api.item.gun.GunDataAccessor;
import dev.xcolorful.customgun.core.developer.PlannedRefactor;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.util.List;

/**
 * 外部弹药来源统一查询与消耗入口。
 * 优先级：精妙系列 -> Create Storage -> Curios。
 */
@NeedHumanReview(todo = "所有LOGGER都统一从模组主类拿")
@PureAiGenerated
public final class ExternalAmmoService {

    private static final Logger LOGGER = LogUtils.getLogger();

    private ExternalAmmoService() {
    }

    private static List<ExternalAmmoSource> sources() {
        return List.of(SophisticatedBackpacksAmmoSource.INSTANCE, CreateStorageAmmoSource.INSTANCE, CuriosAmmoSource.INSTANCE);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean hasAmmo(@Nullable LivingEntity livingEntity, ItemStack gunItem) {
        if (livingEntity == null || gunItem == null || gunItem.isEmpty()) return false;
        for (ExternalAmmoSource source : sources()) {
            try {
                if (source.hasAmmo(livingEntity, gunItem)) return true;
            } catch (LinkageError | RuntimeException error) {
                LOGGER.warn("[cgcmaddon] external ammo source read failed", error);
            }
        }
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int countAmmo(@Nullable LivingEntity livingEntity, ItemStack gunItem) {
        if (livingEntity == null || gunItem == null || gunItem.isEmpty()) return 0;
        long total = 0;
        for (ExternalAmmoSource source : sources()) {
            try {
                total += Math.max(0, source.countAmmo(livingEntity, gunItem));
            } catch (LinkageError | RuntimeException error) {
                LOGGER.warn("[cgcmaddon] external ammo source count failed", error);
            }
            if (total >= Integer.MAX_VALUE) return Integer.MAX_VALUE;
        }
        return (int) total;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int consumeAmmo(@Nullable LivingEntity livingEntity, ItemStack gunItem, int requested) {
        if (livingEntity == null || gunItem == null || gunItem.isEmpty() || requested <= 0) return 0;
        int total = 0;
        for (ExternalAmmoSource source : sources()) {
            int remaining = requested - total;
            if (remaining <= 0) break;

            ExternalAmmoSource.ConsumeResult result;
            try {
                result = source.consumeAmmo(livingEntity, gunItem, remaining);
            } catch (LinkageError | RuntimeException error) {
                LOGGER.warn("[cgcmaddon] external ammo source mutation failed; stopping request", error);
                break;
            }

            total += Math.max(0, Math.min(remaining, result.consumed()));
            if (result.stop()) break;
        }
        return Math.min(requested, total);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int inventoryAmmoCount(IGun iGun, @Nullable LivingEntity livingEntity, ItemStack gunItem) {
        int vanilla = iGun.getInventoryAmmoCount(livingEntity, gunItem);
        if (livingEntity == null || gunItem == null || gunItem.isEmpty()) return vanilla;
        if (iGun.useDummyAmmo(gunItem)) return vanilla;
        int extra = countAmmo(livingEntity, gunItem);
        if (extra <= 0) return vanilla;
        return (int) Math.min(Integer.MAX_VALUE, (long) vanilla + extra);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean hasInventoryAmmo(IGun iGun, @Nullable LivingEntity livingEntity, ItemStack gunItem) {
        if (iGun.hasInventoryAmmo(livingEntity, gunItem)) return true;
        if (livingEntity == null || gunItem == null || gunItem.isEmpty()) return false;
        if (iGun.useDummyAmmo(gunItem)) return false;
        return hasAmmo(livingEntity, gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int consumableAmmoCount(IGun iGun, @Nullable LivingEntity livingEntity, ItemStack gunItem,
                                          BoltType boltType) {
        int vanilla = iGun.getConsumableAmmoCount(livingEntity, gunItem, boltType);
        if (livingEntity == null || gunItem == null || gunItem.isEmpty()) return vanilla;
        if (!iGun.useInventoryAmmo(gunItem) || iGun.useDummyAmmo(gunItem)) return vanilla;
        if (vanilla >= Integer.MAX_VALUE) return vanilla;
        int extra = countAmmo(livingEntity, gunItem);
        if (extra <= 0) return vanilla;
        return (int) Math.min(Integer.MAX_VALUE, (long) vanilla + extra);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int consumeAmmoOnce(IGun iGun, @Nullable LivingEntity livingEntity, ItemStack gunItem,
                                      BoltType boltType) {
        int vanilla = iGun.consumeAmmoOnce(livingEntity, gunItem, boltType);
        if (vanilla > 0 || livingEntity == null || gunItem == null || gunItem.isEmpty()) return vanilla;
        if (!iGun.useInventoryAmmo(gunItem) || iGun.useDummyAmmo(gunItem)) return vanilla;
        return consumeAmmo(livingEntity, gunItem, 1);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int consumeAmmoOnce(IGun iGun, @Nullable LivingEntity livingEntity, ItemStack gunItem) {
        int vanilla = iGun.consumeAmmoOnce(livingEntity, gunItem);
        if (vanilla > 0 || livingEntity == null || gunItem == null || gunItem.isEmpty()) return vanilla;
        if (!iGun.useInventoryAmmo(gunItem) || iGun.useDummyAmmo(gunItem)) return vanilla;
        return consumeAmmo(livingEntity, gunItem, 1);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int boltBarrelAmmo(IGun iGun, @Nullable LivingEntity livingEntity, ItemStack gunItem) {
        int vanilla = iGun.boltBarrelAmmo(livingEntity, gunItem);
        if (vanilla > 0 || livingEntity == null || gunItem == null || gunItem.isEmpty()) return vanilla;
        BoltType boltType = GunDataAccessor._getBoltType(iGun, gunItem);
        if (boltType == null) return vanilla;
        return boltBarrelAmmo(iGun, livingEntity, gunItem, boltType);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int boltBarrelAmmo(IGun iGun, @Nullable LivingEntity livingEntity, ItemStack gunItem,
                                     BoltType boltType) {
        int vanilla = iGun.boltBarrelAmmo(livingEntity, gunItem, boltType);
        if (vanilla > 0 || livingEntity == null || gunItem == null || gunItem.isEmpty()) return vanilla;
        if (!boltType.useBarrelAmmo() || !iGun.useInventoryAmmo(gunItem) || iGun.useDummyAmmo(gunItem)) return vanilla;
        int maxBarrelAmmo = PlannedRefactor.GET_MAX_BARREL_AMMO;
        if (maxBarrelAmmo <= 0) return 0;
        int consumed = consumeAmmo(livingEntity, gunItem, maxBarrelAmmo);
        if (consumed <= 0) return 0;
        iGun.setBarrelAmmoCount(gunItem, consumed);
        return consumed;
    }
}
