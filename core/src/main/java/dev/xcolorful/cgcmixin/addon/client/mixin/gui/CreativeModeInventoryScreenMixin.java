package dev.xcolorful.cgcmixin.addon.client.mixin.gui;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.network.message.player.AmmoBoxCollectPacket;
import dev.xcolorful.cgcmixin.addon.core.util.SendUtils;
import dev.xcolorful.customgun.core.api.item.IAmmoBox;
import dev.xcolorful.customgun.core.api.item.ammobox.IAmmoBoxGetter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@NeedHumanReview
@PureAiGenerated
@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeModeInventoryScreenMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "slotClicked", at = @At("HEAD"), cancellable = true)
    private void cgcmaddon$collectAmmoBox(Slot slot, int slotId, int mouseButton, ClickType clickType, CallbackInfo ci) {
        if (!Screen.hasShiftDown() || mouseButton != 1 || slot == null) return;
        LocalPlayer player = Minecraft.getInstance().player;
        if (player == null || slot.container != player.getInventory()) return;
        @Nullable IAmmoBox ammoBox = IAmmoBoxGetter.fromItemStack(slot.getItem());
        if (ammoBox == null) return;
        SendUtils.sendMessageToServer(new AmmoBoxCollectPacket(slot.getSlotIndex()));
        ci.cancel();
    }
}
