package dev.xcolorful.cgcmixin.addon.core.network.message.refit;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.feature.liberatedrefit.LiberateAttachmentService;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import dev.xcolorful.customgun.core.util.NetworkUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Consumer;

/**
 * 解放模式下客户端按配件 ID 请求安装。
 */
@NeedHumanReview
@PureAiGenerated
public record LiberateAttachmentInstallPacket(ResourceLocation attachmentLocation, int gunSlotIndex,
                                              AttachmentCategory category)
        implements IMessage<LiberateAttachmentInstallPacket> {

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void encode(FriendlyByteBuf buffer) {
        var message = this;
        NetworkUtils.writeResourceLocation(buffer, message.attachmentLocation);
        buffer.writeInt(message.gunSlotIndex);
        buffer.writeEnum(message.category);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LiberateAttachmentInstallPacket decode(FriendlyByteBuf buffer) {
        var attachmentLocation = NetworkUtils.readResourceLocation(buffer);
        int gunSlotIndex = buffer.readInt();
        AttachmentCategory category = buffer.readEnum(AttachmentCategory.class);
        return new LiberateAttachmentInstallPacket(attachmentLocation, gunSlotIndex, category);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        var message = this;
        if (context.direction() == MessageDirection.CLIENT_TO_SERVER) {
            handler.accept(() -> {
                if (!(context.sender() instanceof ServerPlayer player)) return;
                LiberateAttachmentService.installFromId(player, message.attachmentLocation, message.gunSlotIndex,
                        message.category);
            });
        }
    }
}
