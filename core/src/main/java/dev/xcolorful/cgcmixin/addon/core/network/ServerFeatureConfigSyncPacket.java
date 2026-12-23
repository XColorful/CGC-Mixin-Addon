package dev.xcolorful.cgcmixin.addon.core.network;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.client.config.ClientSyncedConfig;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 服务端向客户端同步特性开关。
 */
@NeedHumanReview
@PureAiGenerated
public final class ServerFeatureConfigSyncPacket {

    private final boolean enableFastSwapGun;
    private final boolean enableShootWhileReloading;
    private final boolean liberateAttachment;

    public ServerFeatureConfigSyncPacket(boolean enableFastSwapGun, boolean enableShootWhileReloading,
                                         boolean liberateAttachment) {
        this.enableFastSwapGun = enableFastSwapGun;
        this.enableShootWhileReloading = enableShootWhileReloading;
        this.liberateAttachment = liberateAttachment;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void encode(ServerFeatureConfigSyncPacket message, FriendlyByteBuf buffer) {
        buffer.writeBoolean(message.enableFastSwapGun);
        buffer.writeBoolean(message.enableShootWhileReloading);
        buffer.writeBoolean(message.liberateAttachment);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ServerFeatureConfigSyncPacket decode(FriendlyByteBuf buffer) {
        return new ServerFeatureConfigSyncPacket(buffer.readBoolean(), buffer.readBoolean(), buffer.readBoolean());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void handle(ServerFeatureConfigSyncPacket message, Supplier<NetworkEvent.Context> contextSupplier) {
        CgcmNetwork.handleClientbound(message, contextSupplier,
                () -> ClientSyncedConfig.apply(message.enableFastSwapGun, message.enableShootWhileReloading,
                        message.liberateAttachment));
    }
}
