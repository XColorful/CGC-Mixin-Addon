package dev.xcolorful.cgcmixin.addon.client.event;

import dev.xcolorful.cgcmixin.addon.CgcmAddon;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.client.compat.sophisticated.SophisticatedStorageClientCompat;
import dev.xcolorful.cgcmixin.addon.client.feature.refit.ClientRefitExternalState;
import dev.xcolorful.cgcmixin.addon.client.input.GunSwitchInput;
import dev.xcolorful.customgun.core.api.item.ammobox.IAmmoBoxGetter;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraftforge.client.event.ContainerScreenEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@NeedHumanReview
@PureAiGenerated
@Mod.EventBusSubscriber(modid = CgcmAddon.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ClientEvent {

    private ClientEvent() {
    }

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void storeGunList(InputEvent.Key event) {
        GunSwitchInput.storeGunList(event);
    }

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void switchGun(InputEvent.MouseScrollingEvent event) {
        GunSwitchInput.switchGun(event);
    }

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase == TickEvent.Phase.END) {
            ClientRefitExternalState.tick();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void renderSophisticatedItemRelations(ContainerScreenEvent.Render.Foreground event) {
        SophisticatedStorageClientCompat.renderItemRelations(event);
    }

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        if (IAmmoBoxGetter.fromItemStack(event.getItemStack()) != null) {
            event.getToolTip().add(Component.translatable("tooltip.cgcmaddon.ammo_box").withStyle(ChatFormatting.GRAY));
        }
    }
}
