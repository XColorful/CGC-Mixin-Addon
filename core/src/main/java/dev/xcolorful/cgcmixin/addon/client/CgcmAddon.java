package dev.xcolorful.cgcmixin.addon.client;

import dev.xcolorful.cgcmixin.addon.client.config.CgcmClientConfig;
import dev.xcolorful.cgcmixin.addon.client.event.custom.ClientEventHandlers;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.CustomGun;

@NeedHumanReview
@PureAiGenerated
public class CgcmAddon {

    protected static boolean initialized;

    @NeedHumanReview
    @PureAiGenerated
    public static void init() {
        if (initialized) return;

        CgcmClientConfig.init();
        ClientEventHandlers.registerAll(CustomGun.getEventRegister());

        initialized = true;
    }
}
