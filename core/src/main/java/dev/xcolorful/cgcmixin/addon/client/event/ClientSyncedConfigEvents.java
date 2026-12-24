package dev.xcolorful.cgcmixin.addon.client.event;

import dev.xcolorful.cgcmixin.addon.client.compat.sophisticated.ClientSophisticatedBackpackCache;
import dev.xcolorful.cgcmixin.addon.client.config.ClientSyncedConfig;
import dev.xcolorful.cgcmixin.addon.client.feature.refit.ClientRefitExternalState;
import dev.xcolorful.cgcmixin.addon.client.input.GunSwitchInput;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;

@NeedHumanReview
@PureAiGenerated
public final class ClientSyncedConfigEvents {

    private ClientSyncedConfigEvents() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onLoggingOut() {
        ClientSyncedConfig.resetToSafeDefaults();
        GunSwitchInput.reset();
        ClientSophisticatedBackpackCache.reset();
        ClientRefitExternalState.reset();
    }
}
