package dev.xcolorful.cgcmixin.addon.forge;

import dev.xcolorful.cgcmixin.addon.CgcmAddon;
import dev.xcolorful.cgcmixin.addon.client.config.CgcmClientConfig;
import dev.xcolorful.cgcmixin.addon.core.config.CgcmConfig;
import dev.xcolorful.cgcmixin.addon.forgeclient.CgcmAddonForgeClient;
import dev.xcolorful.cgcmixin.addon.core.network.CgcmNetwork;
import dev.xcolorful.customgun.core.api.common.McSide;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLLoader;

@Mod(CgcmAddon.MOD_ID)
public class CgcmAddonForge {

    public CgcmAddonForge(FMLJavaModLoadingContext context) {
        Dist dist = FMLLoader.getDist();
        McSide mcSide = dist.isClient() ? McSide.CLIENT : McSide.DEDICATED_SERVER;

        CgcmNetwork.register();
        context.registerConfig(ModConfig.Type.COMMON, CgcmConfig.COMMON_SPEC, "cgcmaddon-common.toml");
        context.registerConfig(ModConfig.Type.CLIENT, CgcmClientConfig.CLIENT_SPEC, "cgcmaddon-client.toml");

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
