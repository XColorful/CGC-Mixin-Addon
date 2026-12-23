package dev.xcolorful.cgcmixin.addon.event;

import dev.xcolorful.cgcmixin.addon.CgcmAddon;
import dev.xcolorful.cgcmixin.addon.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.client.input.GunSwitchInput;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@PureAiGenerated
@NeedHumanReview
@Mod.EventBusSubscriber(modid = CgcmAddon.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ClientEvent {

    private ClientEvent() {
    }

    @PureAiGenerated
    @NeedHumanReview
    @SubscribeEvent
    public static void storeGunList(InputEvent.Key event) {
        GunSwitchInput.storeGunList(event);
    }

    @PureAiGenerated
    @NeedHumanReview
    @SubscribeEvent
    public static void switchGun(InputEvent.MouseScrollingEvent event) {
        GunSwitchInput.switchGun(event);
    }
}
