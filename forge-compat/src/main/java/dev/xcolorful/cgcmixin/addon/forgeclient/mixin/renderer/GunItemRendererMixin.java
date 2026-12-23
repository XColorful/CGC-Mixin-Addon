package dev.xcolorful.cgcmixin.addon.forgeclient.mixin.renderer;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.feature.fastswap.FastSwapService;
import dev.xcolorful.customgun.client.animation.statemachine.LuaAnimStateMachine;
import dev.xcolorful.customgun.client.renderer.item.GunItemRenderer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = GunItemRenderer.class, remap = false)
public abstract class GunItemRendererMixin {

    @Shadow
    public abstract LuaAnimStateMachine<?> getStateMachine(ItemStack gunItem);

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "getPutAwayTime", at = @At("HEAD"), cancellable = true)
    private void cgcmaddon$fastSwapPutAwayTime(ItemStack gunItem, CallbackInfoReturnable<Long> cir) {
        if (FastSwapService.clientPolicyEnabled()) {
            cir.setReturnValue(0L);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "tryExit", at = @At("HEAD"), cancellable = true)
    private void cgcmaddon$fastSwapSkipPutAway(ItemStack gunItem, long putAwayTime, CallbackInfo ci) {
        if (!FastSwapService.clientPolicyEnabled()) return;
        FastSwapService.skipPutAwayAnimation(this.getStateMachine(gunItem));
        ci.cancel();
    }
}
