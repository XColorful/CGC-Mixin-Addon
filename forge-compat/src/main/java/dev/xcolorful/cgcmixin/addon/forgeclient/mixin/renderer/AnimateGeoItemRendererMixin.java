package dev.xcolorful.cgcmixin.addon.forgeclient.mixin.renderer;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.feature.fastswap.FastSwapService;
import dev.xcolorful.customgun.client.animation.statemachine.LuaAnimStateMachine;
import dev.xcolorful.customgun.client.renderer.item.AnimateGeoItemRenderer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = AnimateGeoItemRenderer.class, remap = false)
public abstract class AnimateGeoItemRendererMixin {

    @Shadow
    public abstract LuaAnimStateMachine<?> getStateMachine(ItemStack itemStack);

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "getPutAwayTime", at = @At("HEAD"), cancellable = true)
    private void cgcmaddon$fastSwapPutAwayTime(ItemStack stack, CallbackInfoReturnable<Long> cir) {
        if (FastSwapService.clientPolicyEnabled()) {
            cir.setReturnValue(0L);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "tryExit", at = @At("HEAD"), cancellable = true)
    private void cgcmaddon$fastSwapSkipPutAway(ItemStack itemStack, long putAwayTime, CallbackInfo ci) {
        if (!FastSwapService.clientPolicyEnabled()) return;
        FastSwapService.skipPutAwayAnimation(this.getStateMachine(itemStack));
        ci.cancel();
    }
}
