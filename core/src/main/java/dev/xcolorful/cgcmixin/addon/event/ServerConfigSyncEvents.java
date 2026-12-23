package dev.xcolorful.cgcmixin.addon.event;

import dev.xcolorful.cgcmixin.addon.CgcmAddon;
import dev.xcolorful.cgcmixin.addon.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.config.CgcmConfig;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.server.ServerLifecycleHooks;

@PureAiGenerated
@NeedHumanReview
@Mod.EventBusSubscriber(modid = CgcmAddon.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ServerConfigSyncEvents {

    private ServerConfigSyncEvents() {
    }

    @PureAiGenerated
    @NeedHumanReview
    @SubscribeEvent
    public static void onCommonConfigReloaded(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() != CgcmConfig.COMMON_SPEC) return;
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        server.getPlayerList().getPlayers().forEach(ServerEvent::sendServerConfig);
    }
}
