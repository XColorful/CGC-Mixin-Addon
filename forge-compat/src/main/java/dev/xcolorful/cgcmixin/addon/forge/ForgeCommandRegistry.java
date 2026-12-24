package dev.xcolorful.cgcmixin.addon.forge;

import dev.xcolorful.cgcmixin.addon.CgcmAddon;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.command.AddonDebugCommand;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@NeedHumanReview(todo = "移到init包下，跟CGC CommandRegistry 同构，在ServerCommand方便做两个modid指令")
@PureAiGenerated
@Mod.EventBusSubscriber(modid = CgcmAddon.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ForgeCommandRegistry {

    private ForgeCommandRegistry() {
    }

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void onServerCommandsRegister(RegisterCommandsEvent event) {
        AddonDebugCommand.register(event.getDispatcher());
    }
}
