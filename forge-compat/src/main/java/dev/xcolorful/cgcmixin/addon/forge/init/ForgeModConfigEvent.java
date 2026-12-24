package dev.xcolorful.cgcmixin.addon.forge.init;

import dev.xcolorful.cgcmixin.addon.CgcmAddon;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.event.ServerConfigSyncEvents;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.forge.config.ModConfigTypeHelper;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.config.ModConfigEvent;

@NeedHumanReview
@PureAiGenerated
@Mod.EventBusSubscriber(modid = CgcmAddon.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ForgeModConfigEvent {

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void onLoadingConfig(ModConfigEvent.Loading event) {
        var config = event.getConfig();
        if (!CgcmAddon.MOD_ID.equals(config.getModId())) return;
        if (!CustomGun.getSideExecutor().getLogicalSide().isServer()) return;
        ServerConfigSyncEvents.onLoadingConfig(ModConfigTypeHelper.convert(config.getType()));
    }

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void onReloadingConfig(ModConfigEvent.Reloading event) {
        var config = event.getConfig();
        if (!CgcmAddon.MOD_ID.equals(config.getModId())) return;
        if (!CustomGun.getSideExecutor().getLogicalSide().isServer()) return;
        ServerConfigSyncEvents.onReloadingConfig(ModConfigTypeHelper.convert(config.getType()));
    }
}
