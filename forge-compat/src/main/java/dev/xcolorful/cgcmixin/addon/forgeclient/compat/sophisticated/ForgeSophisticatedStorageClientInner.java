package dev.xcolorful.cgcmixin.addon.forgeclient.compat.sophisticated;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.feature.itemrelation.ItemRelationHelper;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;

/**
 * 唯一直接链接 Sophisticated Core 存储界面 API 的类。
 */
@NeedHumanReview
@PureAiGenerated
final class ForgeSophisticatedStorageClientInner {

    private static final int RELATION_HIGHLIGHT_COLOR = 0x80FFA500;

    private ForgeSophisticatedStorageClientInner() {
    }

    @NeedHumanReview
    @PureAiGenerated
    static boolean isAvailable() {
        return StorageScreenBase.class != null && StorageContainerMenuBase.class != null;
    }

    @NeedHumanReview
    @PureAiGenerated
    static boolean isStorageScreen(AbstractContainerScreen<?> screen) {
        return screen instanceof StorageScreenBase<?>;
    }

    @NeedHumanReview
    @PureAiGenerated
    static void renderItemRelations(AbstractContainerScreen<?> screen, GuiGraphics graphics) {
        if (!(screen instanceof StorageScreenBase<?>)) return;

        Slot hoveredSlot = screen.getSlotUnderMouse();
        if (hoveredSlot == null || !hoveredSlot.isActive() || !hoveredSlot.hasItem()) return;

        ItemStack hoveredItem = hoveredSlot.getItem();
        if (hoveredItem.isEmpty()) return;

        AbstractContainerMenu menu = screen.getMenu();
        for (Slot slot : menu.slots) {
            if (!shouldCheckSlot(screen, menu, slot, hoveredSlot)) continue;
            if (ItemRelationHelper.areRelated(hoveredItem, slot.getItem())) {
                AbstractContainerScreen.renderSlotHighlight(graphics, slot.x, slot.y, 0,
                        RELATION_HIGHLIGHT_COLOR);
            }
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean shouldCheckSlot(AbstractContainerScreen<?> screen, AbstractContainerMenu menu,
                                           Slot slot, Slot hoveredSlot) {
        if (slot == hoveredSlot || !slot.isActive() || !slot.hasItem()) return false;
        if (!isSlotInsideScreen(screen, slot)) return false;
        return !isInaccessibleStorageSlot(menu, slot.index);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isSlotInsideScreen(AbstractContainerScreen<?> screen, Slot slot) {
        return slot.x >= 0 && slot.y >= 0
                && slot.x + 16 <= screen.getXSize()
                && slot.y + 16 <= screen.getYSize();
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean isInaccessibleStorageSlot(AbstractContainerMenu menu, int slotIndex) {
        return menu instanceof StorageContainerMenuBase<?> storageMenu
                && storageMenu.isStorageInventorySlot(slotIndex)
                && storageMenu.isInaccessibleSlot(slotIndex);
    }
}
