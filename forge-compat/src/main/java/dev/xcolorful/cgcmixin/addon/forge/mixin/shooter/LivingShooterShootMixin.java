package dev.xcolorful.cgcmixin.addon.forge.mixin.shooter;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.feature.slideshoot.SlideShootService;
import dev.xcolorful.customgun.core.api.entity.ShootResult;
import dev.xcolorful.customgun.core.entity.shooter.LivingShooterAspect;
import dev.xcolorful.customgun.core.entity.shooter.LivingShooterShoot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.function.Supplier;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = LivingShooterShoot.class, remap = false)
public abstract class LivingShooterShootMixin extends LivingShooterAspect {

    protected LivingShooterShootMixin() {
        super(null, null);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(
            method = "shoot(Ljava/util/function/Supplier;Ljava/util/function/Supplier;JF)Ldev/xcolorful/customgun/core/api/entity/ShootResult;",
            at = @At("HEAD")
    )
    private void cgcmaddon$slideShoot(Supplier<Float> pitch, Supplier<Float> yaw,
                                      long clientFromBaseToCurrentTimeMs, float chargeProgress,
                                      CallbackInfoReturnable<ShootResult> cir) {
        SlideShootService.prepareServerShot(this.livingShooter);
    }
}
