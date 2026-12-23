package dev.xcolorful.cgcmixin.addon.forgeclient.mixin.shooter;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.client.feature.shootwhilereload.ClientShootWhileReloadService;
import dev.xcolorful.customgun.client.api.entity.LocalShooterProperty;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterAspect;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterShoot;
import dev.xcolorful.customgun.core.api.entity.ReloadState;
import dev.xcolorful.customgun.core.api.entity.ShootResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = LocalShooterShoot.class, remap = false)
public abstract class LocalShooterShootReloadMixin extends LocalShooterAspect {

    private static final String TARGET_SHOOT = "shoot()Ldev/xcolorful/customgun/core/api/entity/ShootResult;";

    @Unique
    private boolean cgcmaddon$interruptReloadForCurrentShot;

    protected LocalShooterShootReloadMixin() {
        super(null, null);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = TARGET_SHOOT, at = @At("HEAD"))
    private void cgcmaddon$beforeShoot(CallbackInfoReturnable<ShootResult> cir) {
        this.cgcmaddon$interruptReloadForCurrentShot =
                ClientShootWhileReloadService.canInterruptForImmediateShot(this.localShooter);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(
            method = TARGET_SHOOT,
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/client/api/entity/LocalShooterProperty;clientStateLock(Ljava/lang/String;)Z"
            )
    )
    private boolean cgcmaddon$ignoreReloadStateLock(LocalShooterProperty property, String operation) {
        if (this.cgcmaddon$interruptReloadForCurrentShot) return false;
        return property.clientStateLock(operation);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(
            method = "_shouldForceDisableShoot()Z",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/core/api/entity/ReloadState$StateType;isReloading()Z"
            )
    )
    private boolean cgcmaddon$allowImmediateShotDuringReload(ReloadState.StateType stateType) {
        if (this.cgcmaddon$interruptReloadForCurrentShot) return false;
        return stateType.isReloading();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(
            method = TARGET_SHOOT,
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/client/api/entity/LocalShooterProperty;lockState(Ljava/lang/String;Ljava/util/function/Predicate;)V",
                    shift = At.Shift.BEFORE
            )
    )
    private void cgcmaddon$playLocalCancelAnimationBeforeShotCommit(CallbackInfoReturnable<ShootResult> cir) {
        if (!this.cgcmaddon$interruptReloadForCurrentShot) return;
        ClientShootWhileReloadService.playLocalReloadInterruptAnimation(this.localShooter);
        this.cgcmaddon$interruptReloadForCurrentShot = false;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = TARGET_SHOOT, at = @At("RETURN"))
    private void cgcmaddon$afterShoot(CallbackInfoReturnable<ShootResult> cir) {
        this.cgcmaddon$interruptReloadForCurrentShot = false;
    }
}
