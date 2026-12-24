package dev.xcolorful.cgcmixin.addon;

import com.mojang.logging.LogUtils;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import org.slf4j.Logger;

@NeedHumanReview(todo = "补MOD_OLD_OLD1")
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
