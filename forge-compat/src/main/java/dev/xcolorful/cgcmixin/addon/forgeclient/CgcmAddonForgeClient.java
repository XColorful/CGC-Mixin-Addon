package dev.xcolorful.cgcmixin.addon.forgeclient;

import dev.xcolorful.cgcmixin.addon.client.CgcmAddon;

public class CgcmAddonForgeClient {

    protected static boolean initialized;

    public static void init() {
        if (initialized) return;

        CgcmAddon.init();
        initialized = true;
    }
}
