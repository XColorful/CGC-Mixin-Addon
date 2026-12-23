package dev.xcolorful.cgcmixin.addon.event;

import dev.xcolorful.cgcmixin.addon.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.config.CgcmConfig;
import dev.xcolorful.cgcmixin.addon.network.CgcmNetwork;
import dev.xcolorful.cgcmixin.addon.network.ServerFeatureConfigSyncPacket;
import dev.xcolorful.cgcmixin.addon.rule.RuleRegistry;
import dev.xcolorful.cgcmixin.addon.CgcmAddon;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@PureAiGenerated
@NeedHumanReview
@Mod.EventBusSubscriber(modid = CgcmAddon.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ServerEvent {

    private ServerEvent() {
    }

    @PureAiGenerated
    @NeedHumanReview
    public static void sendServerConfig(ServerPlayer player) {
        CgcmNetwork.sendToClient(player, new ServerFeatureConfigSyncPacket(
                CgcmConfig.enableFastSwapGun(),
                CgcmConfig.enableShootWhileReloading(),
                player.level().getGameRules().getBoolean(RuleRegistry.LIBERATE_ATTACHMENT)
        ));
    }

    @PureAiGenerated
    @NeedHumanReview
    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            sendServerConfig(player);
        }
    }

    @PureAiGenerated
    @NeedHumanReview
    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            sendServerConfig(player);
        }
    }

    @PureAiGenerated
    @NeedHumanReview
    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            sendServerConfig(player);
        }
    }
}
