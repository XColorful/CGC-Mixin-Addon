package dev.xcolorful.cgcmixin.addon.forge.mixin.shooter;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.feature.shootwhilereload.ShootWhileReloadService;
import dev.xcolorful.customgun.core.api.entity.ReloadState;
import dev.xcolorful.customgun.core.api.entity.ShootResult;
import dev.xcolorful.customgun.core.entity.shooter.LivingShooterAspect;
import dev.xcolorful.customgun.core.entity.shooter.LivingShooterShoot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Supplier;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = LivingShooterShoot.class, remap = false)
public abstract class LivingShooterShootReloadMixin extends LivingShooterAspect {

    private static final String TARGET_SHOOT =
            "shoot(Ljava/util/function/Supplier;Ljava/util/function/Supplier;JF)Ldev/xcolorful/customgun/core/api/entity/ShootResult;";

    @Unique
    private boolean cgcmaddon$interruptReloadForCurrentShot;

    protected LivingShooterShootReloadMixin() {
        super(null, null);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = TARGET_SHOOT, at = @At("HEAD"))
    private void cgcmaddon$beginReloadInterruptShot(Supplier<Float> pitch, Supplier<Float> yaw,
                                                    long clientFromBaseToCurrentTimeMs, float chargeProgress,
                                                    CallbackInfoReturnable<ShootResult> cir) {
        this.cgcmaddon$interruptReloadForCurrentShot =
                ShootWhileReloadService.canInterruptForImmediateServerShot(this.livingShooter);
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
    private boolean cgcmaddon$allowImmediateServerShot(ReloadState.StateType stateType) {
        if (this.cgcmaddon$interruptReloadForCurrentShot) return false;
        return stateType.isReloading();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(
            method = TARGET_SHOOT,
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/core/util/SendUtils;sendMessageToNearbyPlayers(Lnet/minecraft/world/entity/Entity;Ldev/xcolorful/customgun/core/api/network/message/IMessage;)V",
                    shift = At.Shift.BEFORE
            )
    )
    private void cgcmaddon$commitReloadInterrupt(Supplier<Float> pitch, Supplier<Float> yaw,
                                                  long clientFromBaseToCurrentTimeMs, float chargeProgress,
                                                  CallbackInfoReturnable<ShootResult> cir) {
        if (!this.cgcmaddon$interruptReloadForCurrentShot) return;
        ShootWhileReloadService.commitReloadCancellation(this.livingShooter);
        this.cgcmaddon$interruptReloadForCurrentShot = false;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = TARGET_SHOOT, at = @At("RETURN"))
    private void cgcmaddon$finishReloadInterruptShot(Supplier<Float> pitch, Supplier<Float> yaw,
                                                     long clientFromBaseToCurrentTimeMs, float chargeProgress,
                                                     CallbackInfoReturnable<ShootResult> cir) {
        this.cgcmaddon$interruptReloadForCurrentShot = false;
    }
}
