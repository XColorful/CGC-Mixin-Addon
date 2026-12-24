package dev.xcolorful.cgcmixin.addon.core.network.message.refit;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.feature.refit.RefitExternalSourceService;
import dev.xcolorful.cgcmixin.addon.core.feature.refit.RefitSourceLocator;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import dev.xcolorful.customgun.core.util.NetworkUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Consumer;

/**
 * 客户端按来源定位器请求从外部来源安装配件。
 */
@NeedHumanReview
@PureAiGenerated
public record RefitExternalInstallPacket(ResourceLocation attachmentLocation, AttachmentCategory category,
                                         int kind, int ordinal, String key, int slot, int gunSlotIndex)
        implements IMessage<RefitExternalInstallPacket> {

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void encode(FriendlyByteBuf buffer) {
        var message = this;
        NetworkUtils.writeResourceLocation(buffer, message.attachmentLocation);
        buffer.writeEnum(message.category);
        buffer.writeInt(message.kind);
        buffer.writeVarInt(message.ordinal);
        NetworkUtils.writeUtf(buffer, message.key);
        buffer.writeVarInt(message.slot);
        buffer.writeVarInt(message.gunSlotIndex);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static RefitExternalInstallPacket decode(FriendlyByteBuf buffer) {
        var attachmentLocation = NetworkUtils.readResourceLocation(buffer);
        AttachmentCategory category = buffer.readEnum(AttachmentCategory.class);
        int kind = buffer.readInt();
        int ordinal = buffer.readVarInt();
        String key = NetworkUtils.readUtf(buffer);
        int slot = buffer.readVarInt();
        int gunSlotIndex = buffer.readVarInt();
        return new RefitExternalInstallPacket(
                attachmentLocation,
                category,
                kind,
                ordinal,
                key,
                slot,
                gunSlotIndex
        );
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        var message = this;
        if (context.direction() == MessageDirection.CLIENT_TO_SERVER) {
            handler.accept(() -> {
                if (!(context.sender() instanceof ServerPlayer player)) return;
                RefitExternalSourceService.install(player, message.attachmentLocation, message.category,
                        new RefitSourceLocator(
                                message.kind, message.ordinal, message.key, message.slot),
                        message.gunSlotIndex);
            });
        }
    }
}
