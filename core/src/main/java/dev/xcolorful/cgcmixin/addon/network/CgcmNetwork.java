package dev.xcolorful.cgcmixin.addon.network;

import dev.xcolorful.cgcmixin.addon.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.client.config.ClientSyncedConfig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.function.Supplier;

@PureAiGenerated
@NeedHumanReview
public final class CgcmNetwork {

    private static final String PROTOCOL = "1";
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
                ServerFeatureConfigSyncPacket::handle);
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
