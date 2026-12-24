package dev.xcolorful.cgcmixin.addon.core.network;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.network.message.backpack.SophisticatedBackpackSyncPacket;
import dev.xcolorful.cgcmixin.addon.core.network.message.config.ServerFeatureConfigSyncPacket;
import dev.xcolorful.cgcmixin.addon.core.network.message.player.AmmoBoxCollectPacket;
import dev.xcolorful.cgcmixin.addon.core.network.message.player.SwitchGunPacket;
import dev.xcolorful.cgcmixin.addon.core.network.message.refit.LiberateAttachmentInstallPacket;
import dev.xcolorful.cgcmixin.addon.core.network.message.refit.RefitExternalInstallPacket;
import dev.xcolorful.cgcmixin.addon.core.network.message.refit.RefitSourceRefreshRequestPacket;
import dev.xcolorful.cgcmixin.addon.core.network.message.refit.RefitSourceSnapshotPacket;
import dev.xcolorful.customgun.core.api.network.INetworkAdapter;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import org.jetbrains.annotations.ApiStatus;

import java.util.concurrent.atomic.AtomicInteger;

@NeedHumanReview
@PureAiGenerated
public final class NetworkHandler extends dev.xcolorful.customgun.core.network.NetworkHandler {

    private static NetworkHandler INSTANCE;

    public static final int protocol_version = 5;
    private final AtomicInteger ID_COUNT = new AtomicInteger(0);

    private NetworkHandler(INetworkAdapter adapter) {
        super(adapter);
    }

    @NeedHumanReview
    @PureAiGenerated
    @ApiStatus.Internal
    public static void initialize(INetworkAdapter adapter) {
        INSTANCE = new NetworkHandler(adapter);
    }

    @NeedHumanReview
    @PureAiGenerated
    @ApiStatus.Internal
    public static NetworkHandler get() {
        return INSTANCE;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void registerMessages() {
        adapter.registerMessage(ID_COUNT.getAndIncrement(), ServerFeatureConfigSyncPacket.class,
                ServerFeatureConfigSyncPacket::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), SwitchGunPacket.class,
                SwitchGunPacket::decode, MessageDirection.CLIENT_TO_SERVER);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), AmmoBoxCollectPacket.class,
                AmmoBoxCollectPacket::decode, MessageDirection.CLIENT_TO_SERVER);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), SophisticatedBackpackSyncPacket.class,
                SophisticatedBackpackSyncPacket::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), LiberateAttachmentInstallPacket.class,
                LiberateAttachmentInstallPacket::decode, MessageDirection.CLIENT_TO_SERVER);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), RefitSourceRefreshRequestPacket.class,
                RefitSourceRefreshRequestPacket::decode, MessageDirection.CLIENT_TO_SERVER);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), RefitSourceSnapshotPacket.class,
                RefitSourceSnapshotPacket::decode, MessageDirection.SERVER_TO_CLIENT);
        adapter.registerMessage(ID_COUNT.getAndIncrement(), RefitExternalInstallPacket.class,
                RefitExternalInstallPacket::decode, MessageDirection.CLIENT_TO_SERVER);
    }
}
