package dev.xcolorful.cgcmixin.addon.client.mixin.gui;

import dev.xcolorful.cgcmixin.addon.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.network.AmmoBoxCollectPacket;
import dev.xcolorful.cgcmixin.addon.network.CgcmNetwork;
import dev.xcolorful.customgun.core.api.item.ammobox.IAmmoBoxGetter;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@PureAiGenerated
@NeedHumanReview
@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin {

    @PureAiGenerated
    @NeedHumanReview
    @Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true)
    private void cgcmaddon$collectAmmoBox(Slot slot, int slotId, int mouseButton, ClickType clickType, CallbackInfo ci) {
        if (!Screen.hasShiftDown() || mouseButton != 1 || slot == null) return;
        if (IAmmoBoxGetter.fromItemStack(slot.getItem()) == null) return;
        CgcmNetwork.sendToServer(new AmmoBoxCollectPacket(slotId));
        ci.cancel();
    }
}
