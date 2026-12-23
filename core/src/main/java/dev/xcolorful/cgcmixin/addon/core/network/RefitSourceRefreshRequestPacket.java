package dev.xcolorful.cgcmixin.addon.core.network;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.feature.refit.RefitExternalSourceService;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 客户端请求刷新改装界面外部配件候选快照。
 */
@NeedHumanReview
@PureAiGenerated
public final class RefitSourceRefreshRequestPacket {

    private final int requestId;

    public RefitSourceRefreshRequestPacket(int requestId) {
        this.requestId = requestId;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void encode(RefitSourceRefreshRequestPacket message, FriendlyByteBuf buffer) {
        buffer.writeVarInt(message.requestId);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static RefitSourceRefreshRequestPacket decode(FriendlyByteBuf buffer) {
        return new RefitSourceRefreshRequestPacket(buffer.readVarInt());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void handle(RefitSourceRefreshRequestPacket message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                RefitExternalSourceService.handleRefreshRequest(player, message.requestId);
            }
        });
        context.setPacketHandled(true);
    }
}
