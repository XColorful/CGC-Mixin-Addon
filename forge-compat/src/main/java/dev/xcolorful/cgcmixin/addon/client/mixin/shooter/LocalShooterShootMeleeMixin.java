package dev.xcolorful.cgcmixin.addon.client.mixin.shooter;

import dev.xcolorful.cgcmixin.addon.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.client.feature.melee.MeleeGunService;
import dev.xcolorful.customgun.client.api.entity.shooter.ILocalShooterGetter;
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
public abstract class LocalShooterShootMeleeMixin extends LocalShooterAspect {

    protected LocalShooterShootMeleeMixin() {
        super(null, null);
    }

    @PureAiGenerated
    @NeedHumanReview
    @Inject(method = "shoot()Ldev/xcolorful/customgun/core/api/entity/ShootResult;", at = @At("HEAD"), cancellable = true)
    private void cgcmaddon$interceptMeleeGunShoot(CallbackInfoReturnable<ShootResult> cir) {
        if (!MeleeGunService.isMeleeGun(this.localShooter.getMainHandItem())) return;
        var localShooter = ILocalShooterGetter.fromLocalPlayer(this.localShooter);
        if (localShooter.cgc$isAim()) return;

        localShooter.cgc$melee();
        cir.setReturnValue(ShootResult.ID_NOT_EXIST);
    }
}
