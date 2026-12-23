package dev.xcolorful.cgcmixin.addon.forge.mixin.refit;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.feature.liberatedrefit.LiberateAttachmentService;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import dev.xcolorful.customgun.core.network.message.shooter.C2SMessageShooterRefit_install;
import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = C2SMessageShooterRefit_install.class, remap = false)
public abstract class RefitInstallMessageMixin {

    @Shadow @Final private int attachmentSlotIndex;
    @Shadow @Final private int gunSlotIndex;
    @Shadow @Final private AttachmentCategory attachmentCategory;

    @NeedHumanReview
    @PureAiGenerated
    @Inject(
            method = "handle(Ljava/util/function/Consumer;Ldev/xcolorful/customgun/core/api/network/message/IMessage$NetworkContext;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void cgcmaddon$wrapNativeInstall(Consumer<Runnable> handler, IMessage.NetworkContext context,
                                             CallbackInfo ci) {
        if (context.direction() != MessageDirection.CLIENT_TO_SERVER) return;
        ci.cancel();
        int attachmentSlot = this.attachmentSlotIndex;
        int gunSlot = this.gunSlotIndex;
        AttachmentCategory category = this.attachmentCategory;
        handler.accept(() -> {
            if (context.sender() instanceof ServerPlayer player) {
                LiberateAttachmentService.handleNativeInstall(player, attachmentSlot, gunSlot, category);
            }
        });
    }
}
