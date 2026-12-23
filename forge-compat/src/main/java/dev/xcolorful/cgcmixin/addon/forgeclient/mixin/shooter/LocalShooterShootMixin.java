package dev.xcolorful.cgcmixin.addon.forgeclient.mixin.shooter;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.feature.slideshoot.SlideShootService;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterAspect;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterShoot;
import dev.xcolorful.customgun.core.api.entity.ShootResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = LocalShooterShoot.class, remap = false)
public abstract class LocalShooterShootMixin extends LocalShooterAspect {

    protected LocalShooterShootMixin() {
        super(null, null);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "shoot()Ldev/xcolorful/customgun/core/api/entity/ShootResult;", at = @At("HEAD"))
    private void cgcmaddon$prepareSlideShot(CallbackInfoReturnable<ShootResult> cir) {
        SlideShootService.prepareClientShot(this.localShooter);
    }
}
