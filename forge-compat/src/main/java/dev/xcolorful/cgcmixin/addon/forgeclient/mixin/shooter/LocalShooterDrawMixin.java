package dev.xcolorful.cgcmixin.addon.forgeclient.mixin.shooter;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.feature.fastswap.FastSwapService;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterAspect;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterDraw;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = LocalShooterDraw.class, remap = false)
public abstract class LocalShooterDrawMixin extends LocalShooterAspect {

    protected LocalShooterDrawMixin() {
        super(null, null);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "draw(Lnet/minecraft/world/item/ItemStack;)V", at = @At("HEAD"))
    private void cgcmaddon$fastSwapDrawStart(ItemStack lastItem, CallbackInfo ci) {
        if (FastSwapService.clientPolicyEnabled() && this.localShooterProperty != null) {
            this.localShooterProperty.clientDrawFinishTimestamp = System.currentTimeMillis();
        }
    }
}
