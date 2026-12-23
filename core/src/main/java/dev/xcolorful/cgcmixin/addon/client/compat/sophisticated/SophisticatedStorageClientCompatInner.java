package dev.xcolorful.cgcmixin.addon.client.compat.sophisticated;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.feature.itemrelation.ItemRelationHelper;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.ContainerScreenEvent;
import net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase;
import net.p3pp3rf1y.sophisticatedcore.common.gui.StorageContainerMenuBase;

/**
 * 唯一直接链接 Sophisticated Core 存储界面 API 的类。
 */
@NeedHumanReview
@PureAiGenerated
final class SophisticatedStorageClientCompatInner {

    private static final int RELATION_HIGHLIGHT_COLOR = 0x80FFA500;

    private SophisticatedStorageClientCompatInner() {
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
    static void renderItemRelations(ContainerScreenEvent.Render.Foreground event) {
        AbstractContainerScreen<?> screen = event.getContainerScreen();
        if (!(screen instanceof StorageScreenBase<?>)) return;

        Slot hoveredSlot = screen.getSlotUnderMouse();
        if (hoveredSlot == null || !hoveredSlot.isActive() || !hoveredSlot.hasItem()) return;

        ItemStack hoveredStack = hoveredSlot.getItem();
        if (hoveredStack.isEmpty()) return;

        AbstractContainerMenu menu = screen.getMenu();
        for (Slot slot : menu.slots) {
            if (!shouldCheckSlot(screen, menu, slot, hoveredSlot)) continue;
            if (ItemRelationHelper.areRelated(hoveredStack, slot.getItem())) {
                AbstractContainerScreen.renderSlotHighlight(event.getGuiGraphics(), slot.x, slot.y, 0,
                        RELATION_HIGHLIGHT_COLOR);
            }
        }
    }

    private static boolean shouldCheckSlot(AbstractContainerScreen<?> screen, AbstractContainerMenu menu,
                                           Slot slot, Slot hoveredSlot) {
        if (slot == hoveredSlot || !slot.isActive() || !slot.hasItem()) return false;
        if (!isSlotInsideScreen(screen, slot)) return false;
        return !isInaccessibleStorageSlot(menu, slot.index);
    }

    private static boolean isSlotInsideScreen(AbstractContainerScreen<?> screen, Slot slot) {
        return slot.x >= 0 && slot.y >= 0
                && slot.x + 16 <= screen.getXSize()
                && slot.y + 16 <= screen.getYSize();
    }

    private static boolean isInaccessibleStorageSlot(AbstractContainerMenu menu, int slotIndex) {
        return menu instanceof StorageContainerMenuBase<?> storageMenu
                && storageMenu.isStorageInventorySlot(slotIndex)
                && storageMenu.isInaccessibleSlot(slotIndex);
    }
}
