package dev.xcolorful.cgcmixin.addon.forgeclient.init;

import dev.xcolorful.cgcmixin.addon.CgcmAddon;
import dev.xcolorful.cgcmixin.addon.client.compat.sophisticated.SophisticatedStorageClientCompat;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ContainerScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@NeedHumanReview
@PureAiGenerated
@Mod.EventBusSubscriber(value = Dist.CLIENT, modid = CgcmAddon.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class ForgeClientEvent {

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void renderSophisticatedItemRelations(ContainerScreenEvent.Render.Foreground event) {
        SophisticatedStorageClientCompat.renderItemRelations(event.getContainerScreen(), event.getGuiGraphics());
    }
}
