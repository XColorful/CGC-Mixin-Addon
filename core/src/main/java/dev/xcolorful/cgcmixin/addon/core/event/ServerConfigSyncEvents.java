package dev.xcolorful.cgcmixin.addon.core.event;

import dev.xcolorful.cgcmixin.addon.CgcmAddon;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.config.CgcmConfig;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;
import net.minecraftforge.server.ServerLifecycleHooks;

@NeedHumanReview(todo = "跟CGC的ForgeClientModConfigEvent一样实现")
@PureAiGenerated
@Mod.EventBusSubscriber(modid = CgcmAddon.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class ServerConfigSyncEvents {

    private ServerConfigSyncEvents() {
    }

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void onCommonConfigReloaded(ModConfigEvent.Reloading event) {
        if (event.getConfig().getSpec() != CgcmConfig.COMMON_SPEC) return;
        var server = ServerLifecycleHooks.getCurrentServer();
        if (server == null) return;
        server.getPlayerList().getPlayers().forEach(ServerEvent::sendServerConfig);
    }
}
