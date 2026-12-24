package dev.xcolorful.cgcmixin.addon.core.event;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.config.ModConfigType;

@NeedHumanReview
@PureAiGenerated
public final class ServerConfigSyncEvents {

    private ServerConfigSyncEvents() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onLoadingConfig(ModConfigType type) {
        if (type != ModConfigType.COMMON) return;
        syncPlayers();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onReloadingConfig(ModConfigType type) {
        if (type != ModConfigType.COMMON) return;
        syncPlayers();
    }

    private static void syncPlayers() {
        var server = CustomGun.getMinecraftServer();
        if (server == null) return;
        server.getPlayerList().getPlayers().forEach(ServerEvent::sendServerConfig);
    }
}
