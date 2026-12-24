package dev.xcolorful.cgcmixin.addon.core.feature.shootwhilereload;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.config.CgcmConfig;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.entity.ReloadState;
import dev.xcolorful.customgun.core.api.entity.ShooterProperty;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.entity.LivingShooterSyncKey;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * 服务端权威的换弹中断：射击通过全部校验后才结束换弹状态。
 */
@NeedHumanReview
@PureAiGenerated
public final class ShootWhileReloadService {

    private ShootWhileReloadService() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean canInterruptForImmediateServerShot(LivingEntity shooter) {
        if (!CgcmConfig.enableShootWhileReloading() || shooter == null) return false;
        ILivingShooter iLivingShooter = ILivingShooterGetter.cgc$fromLivingEntity(shooter);
        ShooterProperty property = iLivingShooter.cgc$getShooterProperty();
        if (property == null || !property.reloadStateType.isReloading()) return false;
        if (property.currentGunItem == null) return false;

        @Nullable ItemStack gunItem = property.currentGunItem.get();
        if (gunItem == null || gunItem.isEmpty()) return false;
        @Nullable IGun gun = IGunGetter.fromItemStack(gunItem);
        return gun != null && !gun.useInventoryAmmo(gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void commitReloadCancellation(LivingEntity shooter) {
        if (shooter == null) return;
        ILivingShooter iLivingShooter = ILivingShooterGetter.cgc$fromLivingEntity(shooter);
        ShooterProperty property = iLivingShooter.cgc$getShooterProperty();
        iLivingShooter.cgc$cancelReload();
        if (property != null) {
            property.reloadStateType = ReloadState.StateType.NOT_RELOADING;
            property.reloadTimestamp = -1L;
        }
        LivingShooterSyncKey.RELOAD_STATE_KEY.setValue(shooter, new ReloadState());
    }
}
