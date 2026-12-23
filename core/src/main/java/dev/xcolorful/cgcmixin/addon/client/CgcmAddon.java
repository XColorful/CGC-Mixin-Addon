package dev.xcolorful.cgcmixin.addon.client;

public class CgcmAddon {

    protected static boolean initialized;

    public static void init() {
        if (initialized) return;

        initialized = true;
    }
}
