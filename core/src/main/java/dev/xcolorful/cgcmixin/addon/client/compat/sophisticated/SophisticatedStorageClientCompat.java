package dev.xcolorful.cgcmixin.addon.client.compat.sophisticated;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.client.config.CgcmClientConfig;
import dev.xcolorful.cgcmixin.addon.core.feature.itemrelation.ItemRelationHelper;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.ContainerScreenEvent;
import net.minecraftforge.fml.ModList;

import java.lang.reflect.Method;

/**
 * 精妙存储 / 精妙背包界面的相关物品高亮。可选依赖，通过反射调用其界面结构，不引入编译期依赖。
 */
@NeedHumanReview
@PureAiGenerated
public final class SophisticatedStorageClientCompat {

    private static final int RELATION_HIGHLIGHT_COLOR = 0x80FFA500;
    private static final String STORAGE_SCREEN_BASE = "net.p3pp3rf1y.sophisticatedcore.client.gui.StorageScreenBase";

    private SophisticatedStorageClientCompat() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isLoaded() {
        ModList modList = ModList.get();
        return modList != null
                && (modList.isLoaded("sophisticatedbackpacks") || modList.isLoaded("sophisticatedstorage"));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isStorageScreen(AbstractContainerScreen<?> screen) {
        return screen != null && isStorageClass(screen.getClass());
    }

    private static boolean isStorageClass(Class<?> clazz) {
        while (clazz != null) {
            if (STORAGE_SCREEN_BASE.equals(clazz.getName())) return true;
            clazz = clazz.getSuperclass();
        }
        return false;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void renderItemRelations(ContainerScreenEvent.Render.Foreground event) {
        if (!isLoaded() || !CgcmClientConfig.showItemRelationInSophisticatedStorage()) return;

        AbstractContainerScreen<?> screen = event.getContainerScreen();
        if (!isStorageScreen(screen)) return;

        Slot hoveredSlot = screen.getSlotUnderMouse();
        if (hoveredSlot == null || !hoveredSlot.isActive() || !hoveredSlot.hasItem()) return;

        ItemStack hoveredStack = hoveredSlot.getItem();
        if (hoveredStack.isEmpty()) return;

        AbstractContainerMenu menu = screen.getMenu();
        for (Slot slot : menu.slots) {
            if (!shouldCheckSlot(screen, menu, slot, hoveredSlot)) continue;
            if (ItemRelationHelper.areRelated(hoveredStack, slot.getItem())) {
                AbstractContainerScreen.renderSlotHighlight(event.getGuiGraphics(), slot.x, slot.y, 0, RELATION_HIGHLIGHT_COLOR);
            }
        }
    }

    private static boolean shouldCheckSlot(AbstractContainerScreen<?> screen, AbstractContainerMenu menu,
                                           Slot slot, Slot hoveredSlot) {
        if (slot == hoveredSlot || !slot.isActive() || !slot.hasItem()) return false;
        if (!isSlotInsideScreen(screen, slot)) return false;
        if (isInaccessibleStorageSlot(menu, slot.index)) return false;
        return true;
    }

    private static boolean isSlotInsideScreen(AbstractContainerScreen<?> screen, Slot slot) {
        return slot.x >= 0 && slot.y >= 0
                && slot.x + 16 <= screen.getXSize()
                && slot.y + 16 <= screen.getYSize();
    }

    private static boolean isInaccessibleStorageSlot(AbstractContainerMenu menu, int slotIndex) {
        try {
            Method isStorageInventorySlot = menu.getClass().getMethod("isStorageInventorySlot", int.class);
            Method isInaccessibleSlot = menu.getClass().getMethod("isInaccessibleSlot", int.class);
            Object storage = isStorageInventorySlot.invoke(menu, slotIndex);
            Object inaccessible = isInaccessibleSlot.invoke(menu, slotIndex);
            return Boolean.TRUE.equals(storage) && Boolean.TRUE.equals(inaccessible);
        } catch (ReflectiveOperationException ignored) {
            return false;
        }
    }
}
