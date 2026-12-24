package dev.xcolorful.cgcmixin.addon.forgeclient;

import dev.xcolorful.cgcmixin.addon.CgcmAddon;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.client.command.ClientDebugCommand;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@NeedHumanReview(todo = "跟ForgeCommandRegistry一样")
@PureAiGenerated
@Mod.EventBusSubscriber(value = Dist.CLIENT, modid = CgcmAddon.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ForgeClientCommandRegistry {

    private ForgeClientCommandRegistry() {
    }

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void onClientCommandsRegister(RegisterClientCommandsEvent event) {
        ClientDebugCommand.register(event.getDispatcher());
    }
}
