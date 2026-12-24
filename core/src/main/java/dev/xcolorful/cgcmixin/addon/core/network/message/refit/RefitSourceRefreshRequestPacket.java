package dev.xcolorful.cgcmixin.addon.core.network.message.refit;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.feature.refit.RefitExternalSourceService;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Consumer;

/**
 * 客户端请求刷新改装界面外部配件候选快照。
 */
@NeedHumanReview
@PureAiGenerated
public record RefitSourceRefreshRequestPacket(int requestId) implements IMessage<RefitSourceRefreshRequestPacket> {

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void encode(FriendlyByteBuf buffer) {
        var message = this;
        buffer.writeVarInt(message.requestId);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static RefitSourceRefreshRequestPacket decode(FriendlyByteBuf buffer) {
        return new RefitSourceRefreshRequestPacket(buffer.readVarInt());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        var message = this;
        if (context.direction() == MessageDirection.CLIENT_TO_SERVER) {
            handler.accept(() -> {
                if (!(context.sender() instanceof ServerPlayer player)) return;
                RefitExternalSourceService.handleRefreshRequest(player, message.requestId);
            });
        }
    }
}
