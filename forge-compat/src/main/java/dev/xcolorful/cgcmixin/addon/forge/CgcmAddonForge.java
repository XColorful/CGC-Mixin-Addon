package dev.xcolorful.cgcmixin.addon.forge;

import dev.xcolorful.cgcmixin.addon.CgcmAddon;
import dev.xcolorful.cgcmixin.addon.core.network.NetworkHandler;
import dev.xcolorful.cgcmixin.addon.forge.compat.ForgeCompatBootstrap;
import dev.xcolorful.cgcmixin.addon.forgeclient.CgcmAddonForgeClient;
import dev.xcolorful.customgun.core.api.common.McSide;
import dev.xcolorful.customgun.core.api.network.INetworkAdapter;
import dev.xcolorful.customgun.forge.CustomGunForge;
import dev.xcolorful.customgun.forge.network.ForgeNetworkAdapter;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.common.Mod;

@Mod(CgcmAddon.MOD_ID)
public class CgcmAddonForge {

    public static INetworkAdapter networkAdapter;

    public CgcmAddonForge() {
        CgcmAddonForge.networkAdapter = new ForgeNetworkAdapter(
                CustomGunForge.mcRegistry, CgcmAddon.MOD_ID, NetworkHandler.protocol_version);
        Dist dist = CustomGunForge.getDist();
        McSide mcSide = dist.isClient() ? McSide.CLIENT : McSide.DEDICATED_SERVER;

        ForgeCompatBootstrap.init();
        CgcmAddon.init(mcSide, CgcmAddonForge.networkAdapter);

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
