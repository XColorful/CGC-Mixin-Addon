package dev.xcolorful.cgcmixin.addon.network;

import dev.xcolorful.cgcmixin.addon.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.client.config.ClientSyncedConfig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.Optional;
import java.util.function.Supplier;

@PureAiGenerated
@NeedHumanReview
public final class CgcmNetwork {

    private static final String PROTOCOL = "5";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            java.util.Objects.requireNonNull(net.minecraft.resources.ResourceLocation.tryBuild("cgcmaddon", "sync_data")),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals
    );
    private static int nextMessageId = 0;

    private CgcmNetwork() {
    }

    @PureAiGenerated
    @NeedHumanReview
    public static void register() {
        CHANNEL.registerMessage(nextMessageId++,
                ServerFeatureConfigSyncPacket.class,
                ServerFeatureConfigSyncPacket::encode,
                ServerFeatureConfigSyncPacket::decode,
                ServerFeatureConfigSyncPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(nextMessageId++,
                SwitchGunPacket.class,
                SwitchGunPacket::encode,
                SwitchGunPacket::decode,
                SwitchGunPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(nextMessageId++,
                AmmoBoxCollectPacket.class,
                AmmoBoxCollectPacket::encode,
                AmmoBoxCollectPacket::decode,
                AmmoBoxCollectPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(nextMessageId++,
                SophisticatedBackpackSyncPacket.class,
                SophisticatedBackpackSyncPacket::encode,
                SophisticatedBackpackSyncPacket::decode,
                SophisticatedBackpackSyncPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(nextMessageId++,
                LiberateAttachmentInstallPacket.class,
                LiberateAttachmentInstallPacket::encode,
                LiberateAttachmentInstallPacket::decode,
                LiberateAttachmentInstallPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(nextMessageId++,
                RefitSourceRefreshRequestPacket.class,
                RefitSourceRefreshRequestPacket::encode,
                RefitSourceRefreshRequestPacket::decode,
                RefitSourceRefreshRequestPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(nextMessageId++,
                RefitSourceSnapshotPacket.class,
                RefitSourceSnapshotPacket::encode,
                RefitSourceSnapshotPacket::decode,
                RefitSourceSnapshotPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(nextMessageId++,
                RefitExternalInstallPacket.class,
                RefitExternalInstallPacket::encode,
                RefitExternalInstallPacket::decode,
                RefitExternalInstallPacket::handle,
                Optional.of(NetworkDirection.PLAY_TO_SERVER));
    }

    @PureAiGenerated
    @NeedHumanReview
    public static void sendToClient(ServerPlayer player, Object packet) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), packet);
    }

    @PureAiGenerated
    @NeedHumanReview
    public static void sendToServer(Object packet) {
        CHANNEL.sendToServer(packet);
    }

    @PureAiGenerated
    @NeedHumanReview
    static <T> void handleClientbound(T message, Supplier<NetworkEvent.Context> contextSupplier, Runnable handler) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(handler);
        context.setPacketHandled(true);
    }
}
