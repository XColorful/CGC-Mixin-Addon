package dev.xcolorful.cgcmixin.addon.forge;

import dev.xcolorful.cgcmixin.addon.CgcmAddon;
import dev.xcolorful.cgcmixin.addon.forgeclient.CgcmAddonForgeClient;
import dev.xcolorful.customgun.core.api.common.McSide;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLLoader;

@Mod(CgcmAddon.MOD_ID)
public class CgcmAddonForge {

    public CgcmAddonForge() {
        Dist dist = FMLLoader.getDist();
        McSide mcSide = dist.isClient() ? McSide.CLIENT : McSide.DEDICATED_SERVER;

        CgcmAddon.init();

        if (mcSide == McSide.CLIENT) {
            _CgcmAddonForgeClient.init();
        }
    }

    private static class _CgcmAddonForgeClient {
        public static void init() {
            CgcmAddonForgeClient.init();
        }
    }
}