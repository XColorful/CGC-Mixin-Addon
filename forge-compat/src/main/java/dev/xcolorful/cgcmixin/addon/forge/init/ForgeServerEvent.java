package dev.xcolorful.cgcmixin.addon.forge.init;

import dev.xcolorful.cgcmixin.addon.CgcmAddon;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.event.ServerEvent;
import dev.xcolorful.cgcmixin.addon.core.event.SophisticatedBackpackSyncEvents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@NeedHumanReview
@PureAiGenerated
@Mod.EventBusSubscriber(modid = CgcmAddon.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ForgeServerEvent {

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ServerEvent.sendServerConfig(player);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ServerEvent.sendServerConfig(player);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            ServerEvent.sendServerConfig(player);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        SophisticatedBackpackSyncEvents.onPlayerLoggedOut(event.getEntity().getUUID());
    }
}
