package dev.xcolorful.cgcmixin.addon.forgeclient;

import dev.xcolorful.cgcmixin.addon.client.CgcmAddon;
import dev.xcolorful.cgcmixin.addon.forgeclient.init.ForgeClientCompatBootstrap;

public class CgcmAddonForgeClient {

    protected static boolean initialized;

    public static void init() {
        if (initialized) return;

        ForgeClientCompatBootstrap.init();
        CgcmAddon.init();
        initialized = true;
    }
}
