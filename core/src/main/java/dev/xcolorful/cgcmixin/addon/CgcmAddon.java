package dev.xcolorful.cgcmixin.addon;

import com.mojang.logging.LogUtils;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.config.CgcmConfig;
import dev.xcolorful.cgcmixin.addon.core.event.custom.CoreEventHandlers;
import dev.xcolorful.cgcmixin.addon.core.network.NetworkHandler;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.common.McSide;
import dev.xcolorful.customgun.core.api.network.INetworkAdapter;
import org.slf4j.Logger;

@NeedHumanReview
@PureAiGenerated
public class CgcmAddon {
    public static final String MOD_ID = "cgcmaddon";
    public static final String MOD_ID_OLD1 = "taczaddon";
    public static final Logger LOGGER = LogUtils.getLogger();

    protected static boolean initialized;
    protected static McSide mcSide = McSide.CLIENT;

    @NeedHumanReview
    @PureAiGenerated
    public static void init(McSide mcSide, INetworkAdapter networkAdapter) {
        if (initialized) return;

        CgcmAddon.mcSide = mcSide;
        NetworkHandler.initialize(networkAdapter);
        CgcmConfig.init();
        CoreEventHandlers.registerAll(CustomGun.getEventRegister());

        initialized = true;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static McSide getMcSide() {
        return mcSide;
    }
}
