package dev.xcolorful.cgcmixin.addon.network;

import dev.xcolorful.cgcmixin.addon.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.client.config.ClientSyncedConfig;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 服务端向客户端同步特性开关。
 */
@PureAiGenerated
@NeedHumanReview
public final class ServerFeatureConfigSyncPacket {

    private final boolean enableFastSwapGun;

    public ServerFeatureConfigSyncPacket(boolean enableFastSwapGun) {
        this.enableFastSwapGun = enableFastSwapGun;
    }

    @PureAiGenerated
    @NeedHumanReview
    public static void encode(ServerFeatureConfigSyncPacket message, FriendlyByteBuf buffer) {
        buffer.writeBoolean(message.enableFastSwapGun);
    }

    @PureAiGenerated
    @NeedHumanReview
    public static ServerFeatureConfigSyncPacket decode(FriendlyByteBuf buffer) {
        return new ServerFeatureConfigSyncPacket(buffer.readBoolean());
    }

    @PureAiGenerated
    @NeedHumanReview
    public static void handle(ServerFeatureConfigSyncPacket message, Supplier<NetworkEvent.Context> contextSupplier) {
        CgcmNetwork.handleClientbound(message, contextSupplier,
                () -> ClientSyncedConfig.apply(message.enableFastSwapGun));
    }
}
