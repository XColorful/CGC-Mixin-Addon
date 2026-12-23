package dev.xcolorful.cgcmixin.addon.forgeclient.mixin.gui;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.client.compat.sophisticated.SophisticatedStorageClientCompat;
import dev.xcolorful.cgcmixin.addon.client.config.CgcmClientConfig;
import dev.xcolorful.cgcmixin.addon.core.feature.itemrelation.ItemRelationHelper;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@NeedHumanReview
@PureAiGenerated
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {

    private static final int RELATION_HIGHLIGHT_COLOR = 0x80FFA500;

    @Shadow
    @Final
    protected AbstractContainerMenu menu;
    @Shadow
    protected int leftPos;
    @Shadow
    protected int topPos;

    @Unique
    private Slot cgcmaddon$relationHoveredSlot;
    @Unique
    private ItemStack cgcmaddon$relationHoveredStack = ItemStack.EMPTY;
    @Unique
    private boolean cgcmaddon$isSophisticatedStorageScreen;

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "render", at = @At("HEAD"))
    private void cgcmaddon$captureRelationHoveredSlot(GuiGraphics guiGraphics, int mouseX, int mouseY,
                                                      float partialTick, CallbackInfo ci) {
        AbstractContainerScreen<?> screen = (AbstractContainerScreen<?>) (Object) this;
        this.cgcmaddon$isSophisticatedStorageScreen = SophisticatedStorageClientCompat.isStorageScreen(screen);
        this.cgcmaddon$relationHoveredSlot = null;
        this.cgcmaddon$relationHoveredStack = ItemStack.EMPTY;
        if (this.cgcmaddon$isSophisticatedStorageScreen) return;
        if (!CgcmClientConfig.showItemRelation()) return;

        for (Slot slot : this.menu.slots) {
            if (!slot.isActive() || !slot.hasItem()) continue;
            if (cgcmaddon$isMouseOverSlot(slot, mouseX, mouseY)) {
                this.cgcmaddon$relationHoveredSlot = slot;
                this.cgcmaddon$relationHoveredStack = slot.getItem();
                return;
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "renderSlot", at = @At("RETURN"))
    private void cgcmaddon$renderRelationHighlight(GuiGraphics guiGraphics, Slot slot, CallbackInfo ci) {
        if (this.cgcmaddon$isSophisticatedStorageScreen) return;
        if (!CgcmClientConfig.showItemRelation()) return;
        if (slot == this.cgcmaddon$relationHoveredSlot) return;

        ItemStack hoverItem = this.cgcmaddon$relationHoveredStack;
        ItemStack currentItem = slot.getItem();
        if (hoverItem.isEmpty() || currentItem.isEmpty()) return;
        if (!ItemRelationHelper.areRelated(hoverItem, currentItem)) return;

        AbstractContainerScreen.renderSlotHighlight(guiGraphics, slot.x, slot.y, 0, RELATION_HIGHLIGHT_COLOR);
    }

    @Unique
    private boolean cgcmaddon$isMouseOverSlot(Slot slot, double mouseX, double mouseY) {
        return mouseX >= this.leftPos + slot.x
                && mouseX < this.leftPos + slot.x + 16
                && mouseY >= this.topPos + slot.y
                && mouseY < this.topPos + slot.y + 16;
    }
}
