package dev.xcolorful.cgcmixin.addon.core.event;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.config.CgcmConfig;
import dev.xcolorful.cgcmixin.addon.core.network.CgcmNetwork;
import dev.xcolorful.cgcmixin.addon.core.network.ServerFeatureConfigSyncPacket;
import dev.xcolorful.cgcmixin.addon.core.rule.RuleRegistry;
import dev.xcolorful.cgcmixin.addon.CgcmAddon;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@NeedHumanReview
@PureAiGenerated
@Mod.EventBusSubscriber(modid = CgcmAddon.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ServerEvent {

    private ServerEvent() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void sendServerConfig(ServerPlayer player) {
        CgcmNetwork.sendToClient(player, new ServerFeatureConfigSyncPacket(
                CgcmConfig.enableFastSwapGun(),
                CgcmConfig.enableShootWhileReloading(),
                player.level().getGameRules().getBoolean(RuleRegistry.LIBERATE_ATTACHMENT)
        ));
    }

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            sendServerConfig(player);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            sendServerConfig(player);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            sendServerConfig(player);
        }
    }
}
