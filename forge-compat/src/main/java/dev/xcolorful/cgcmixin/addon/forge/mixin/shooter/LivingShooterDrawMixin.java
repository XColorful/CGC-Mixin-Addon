package dev.xcolorful.cgcmixin.addon.forge.mixin.shooter;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.feature.fastswap.FastSwapService;
import dev.xcolorful.customgun.core.entity.shooter.LivingShooterAspect;
import dev.xcolorful.customgun.core.entity.shooter.LivingShooterDraw;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Supplier;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = LivingShooterDraw.class, remap = false)
public abstract class LivingShooterDrawMixin extends LivingShooterAspect {

    protected LivingShooterDrawMixin() {
        super(null, null);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "draw(Ljava/util/function/Supplier;)V", at = @At("HEAD"))
    private void cgcmaddon$fastSwapDrawStart(Supplier<net.minecraft.world.item.ItemStack> gunItemSupplier, CallbackInfo ci) {
        if (FastSwapService.serverPolicyEnabled() && this.shooterProperty != null) {
            this.shooterProperty.drawFinishTimestamp = System.currentTimeMillis();
        }
    }
}
