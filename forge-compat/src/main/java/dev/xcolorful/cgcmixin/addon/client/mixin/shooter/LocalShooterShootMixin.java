package dev.xcolorful.cgcmixin.addon.client.mixin.shooter;

import dev.xcolorful.cgcmixin.addon.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.feature.slideshoot.SlideShootService;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterAspect;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterShoot;
import dev.xcolorful.customgun.core.api.entity.ShootResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@PureAiGenerated
@NeedHumanReview
@Mixin(value = LocalShooterShoot.class, remap = false)
public abstract class LocalShooterShootMixin extends LocalShooterAspect {

    protected LocalShooterShootMixin() {
        super(null, null);
    }

    @PureAiGenerated
    @NeedHumanReview
    @Inject(method = "shoot()Ldev/xcolorful/customgun/core/api/entity/ShootResult;", at = @At("HEAD"))
    private void cgcmaddon$prepareSlideShot(CallbackInfoReturnable<ShootResult> cir) {
        SlideShootService.prepareClientShot(this.localShooter);
    }
}
