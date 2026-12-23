package dev.xcolorful.cgcmixin.addon;

import com.mojang.logging.LogUtils;
import org.slf4j.Logger;

public class CgcmAddon {
    public static final String MOD_ID = "cgcmaddon";
    public static final Logger LOGGER = LogUtils.getLogger();

    protected static boolean initialized;

    public static void init() {
        if (initialized) return;

        initialized = true;
        dev.xcolorful.cgcmixin.addon.core.rule.RuleRegistry.bootstrap();
    }
}
