package dev.xcolorful.cgcmixin.addon.client.event;

import dev.xcolorful.cgcmixin.addon.CgcmAddon;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.client.compat.sophisticated.ClientSophisticatedBackpackCache;
import dev.xcolorful.cgcmixin.addon.client.config.ClientSyncedConfig;
import dev.xcolorful.cgcmixin.addon.client.feature.refit.ClientRefitExternalState;
import dev.xcolorful.cgcmixin.addon.client.input.GunSwitchInput;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@NeedHumanReview(todo = "用跟ForgeClientModEvent一样的方式挂在，不要直接在core")
@PureAiGenerated
@Mod.EventBusSubscriber(modid = CgcmAddon.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ClientSyncedConfigEvents {

    private ClientSyncedConfigEvents() {
    }

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientSyncedConfig.resetToSafeDefaults();
        GunSwitchInput.reset();
        ClientSophisticatedBackpackCache.reset();
        ClientRefitExternalState.reset();
    }
}
