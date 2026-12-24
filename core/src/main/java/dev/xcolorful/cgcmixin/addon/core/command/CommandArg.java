package dev.xcolorful.cgcmixin.addon.core.command;

import dev.xcolorful.cgcmixin.addon.CgcmAddon;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;

@NeedHumanReview
@PureAiGenerated
public class CommandArg {

    public static final String MOD_ID = CgcmAddon.MOD_ID;
    public static final String MOD_ID_OLD1 = CgcmAddon.MOD_ID_OLD1;
    public static final String CLIENT_ROOT = CgcmAddon.MOD_ID + "client";

    public static final String DEBUG = "debug";
    public static final String STATUS = "status";
    public static final String SYNC = "sync";
    public static final String SLIDE = "slide";
    public static final String ENABLED = "enabled";
    public static final String GIVE_AMMO = "give-ammo";
    public static final String GIVE_AMMO_BOX = "give-ammo-box";
    public static final String AMMO = "ammo";
    public static final String COUNT = "count";
    public static final String LEVEL = "level";
    public static final String INFINITE = "infinite";

    private CommandArg() {
    }
}
