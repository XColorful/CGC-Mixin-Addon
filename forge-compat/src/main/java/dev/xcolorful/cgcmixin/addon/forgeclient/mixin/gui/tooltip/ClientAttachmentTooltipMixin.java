package dev.xcolorful.cgcmixin.addon.forgeclient.mixin.gui.tooltip;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.client.feature.attachmenttooltip.AttachmentTooltipDiffService;
import dev.xcolorful.cgcmixin.addon.client.config.CgcmClientConfig;
import dev.xcolorful.customgun.client.api.item.attachment.AttachmentTooltipMask;
import dev.xcolorful.customgun.client.gui.tooltip.AbstractTooltipPart;
import dev.xcolorful.customgun.client.gui.tooltip.attachment.ClientAttachmentTooltip;
import dev.xcolorful.customgun.core.gui.tooltip.attachment.AttachmentTooltip;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = ClientAttachmentTooltip.class, remap = false)
public abstract class ClientAttachmentTooltipMixin {

    @Shadow
    @Final
    private ClientAttachmentTooltip.Context context;

    @Unique
    private List<AttachmentTooltipDiffService.DiffLine> cgcmaddon$diffLines = List.of();

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "<init>", at = @At("TAIL"))
    private void cgcmaddon$computeAttributeDifferences(AttachmentTooltip tooltip, CallbackInfo ci) {
        this.cgcmaddon$diffLines = List.of();
        if (!CgcmClientConfig.enableAttachmentDetail()) return;

        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null) return;

        ItemStack heldGun = player.getMainHandItem();
        ItemStack candidateAttachment = tooltip.attachmentItem();
        if (heldGun.isEmpty() || candidateAttachment == null || candidateAttachment.isEmpty()) return;

        try {
            List<AttachmentTooltipDiffService.DiffLine> lines =
                    AttachmentTooltipDiffService.calculate(heldGun, candidateAttachment);
            if (lines.isEmpty()) return;
            this.cgcmaddon$diffLines = lines;
            Font font = Minecraft.getInstance().font;
            for (AttachmentTooltipDiffService.DiffLine line : lines) {
                this.context.widenMaxWidth(font.width(line.text()));
            }
        } catch (RuntimeException | LinkageError ignored) {
            this.cgcmaddon$diffLines = List.of();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "getHeight(Lnet/minecraft/client/gui/Font;)I", at = @At("RETURN"), cancellable = true)
    private void cgcmaddon$addAttributeDiffHeight(Font font, CallbackInfoReturnable<Integer> cir) {
        if (this.cgcmaddon$diffLines.isEmpty()) return;
        cir.setReturnValue(cir.getReturnValue() + this.cgcmaddon$diffLines.size() * AbstractTooltipPart.textLineHeight);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "renderText", at = @At("RETURN"))
    private void cgcmaddon$renderAttributeDiffLines(int startX, int startY, CallbackInfo ci) {
        if (this.cgcmaddon$diffLines.isEmpty()) return;

        int currentY = startY;
        for (AttachmentTooltipMask mask : this.context.visibleParts) {
            currentY += mask.getTooltipPart().measureHeight(this.context);
        }
        for (AttachmentTooltipDiffService.DiffLine line : this.cgcmaddon$diffLines) {
            this.context.drawText(line.text(), startX, currentY, line.color());
            currentY += AbstractTooltipPart.textLineHeight;
        }
    }
}
