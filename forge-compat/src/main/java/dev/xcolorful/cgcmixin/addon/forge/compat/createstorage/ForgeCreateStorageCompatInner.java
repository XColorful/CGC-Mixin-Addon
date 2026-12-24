package dev.xcolorful.cgcmixin.addon.forge.compat.createstorage;

import dev.xcolorful.cgcmixin.addon.CgcmAddon;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.compat.curios.CuriosCompat;
import dev.xcolorful.cgcmixin.addon.forge.compat.ForgeItemHandlerCapability;
import dev.xcolorful.customgun.core.api.minecraft.capability.IInventoryCapability;
import net.fxnt.fxntstorage.backpack.BackpackItem;
import net.fxnt.fxntstorage.backpack.inventory.BackpackContainer;
import net.fxnt.fxntstorage.backpack.inventory.BackpackSlotLayout;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.wrapper.RangedWrapper;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.function.Predicate;

/**
 * 唯一直接链接 Create Storage（fxntstorage）背包 API 的类。
 */
@NeedHumanReview
@PureAiGenerated
final class ForgeCreateStorageCompatInner {

    private ForgeCreateStorageCompatInner() {
    }

    @NeedHumanReview
    @PureAiGenerated
    static boolean isAvailable() {
        return BackpackContainer.class != null
                && BackpackItem.class != null
                && BackpackSlotLayout.class != null
                && BackpackSlotLayout.SlotSection.class != null;
    }

    @NeedHumanReview
    @PureAiGenerated
    static boolean visit(Player player, Predicate<IInventoryCapability> visitor, boolean mutate) {
        Set<ItemStack> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack backpackItem = player.getInventory().getItem(slot);
            if (!seen.add(backpackItem)) continue;
            if (visitBackpackItem(player, backpackItem, index -> player.getInventory().setItem(index, backpackItem),
                    slot, visitor, mutate)) {
                return true;
            }
        }

        boolean[] stopped = {false};
        Predicate<IInventoryCapability> curiosVisitor = capability -> {
            if (!(capability instanceof ForgeItemHandlerCapability modifiableCapability)
                    || !modifiableCapability.isModifiable()) {
                return false;
            }
            for (int slot = 0; slot < capability.getContainerSize(); slot++) {
                ItemStack backpackItem = capability.getItemReadOnly(slot);
                if (!seen.add(backpackItem)) continue;
                if (visitBackpackItem(player, backpackItem,
                        index -> modifiableCapability.setStackInSlot(index, backpackItem),
                        slot, visitor, mutate)) {
                    stopped[0] = true;
                    return true;
                }
            }
            return false;
        };
        if (mutate) {
            CuriosCompat.mutateHandlers(player, curiosVisitor);
        } else {
            CuriosCompat.visitHandlers(player, curiosVisitor);
        }
        return stopped[0];
    }

    @NeedHumanReview
    @PureAiGenerated
    @FunctionalInterface
    private interface StackWriter {
        @NeedHumanReview
        @PureAiGenerated
        void write(int slot);
    }

    @NeedHumanReview
    @PureAiGenerated
    private static boolean visitBackpackItem(Player player, ItemStack backpackItem, StackWriter writer, int slot,
                                             Predicate<IInventoryCapability> visitor, boolean mutate) {
        if (backpackItem.isEmpty() || !(backpackItem.getItem() instanceof BackpackItem)) return false;

        BackpackContainer container = new BackpackContainer(player, backpackItem.copy());
        BackpackSlotLayout.SlotSection items = BackpackSlotLayout.createLayout().items();
        IItemHandlerModifiable handler = container.getItemHandler();
        RangedWrapper ranged = new RangedWrapper(handler,
                items.getStartIndex(), items.getStartIndex() + items.getCount());

        boolean stop = false;
        Throwable failure = null;
        try {
            stop = visitor.test(new ForgeItemHandlerCapability(ranged));
        } catch (RuntimeException | Error exception) {
            failure = exception;
        } finally {
            if (mutate) {
                try {
                    CompoundTag saved = container.saveItemsToStack();
                    if (saved != null) {
                        backpackItem.getOrCreateTagElement("BlockEntityTag").merge(saved);
                        writer.write(slot);
                    }
                    player.getInventory().setChanged();
                    if (player.containerMenu != null) player.containerMenu.broadcastChanges();
                } catch (RuntimeException exception) {
                    if (failure == null) failure = exception;
                    else CgcmAddon.LOGGER.warn("[cgcmaddon] Create Storage write-back failed after visitor failure", exception);
                }
            }
        }
        if (failure instanceof Error error) throw error;
        if (failure instanceof RuntimeException runtime) throw runtime;
        return stop;
    }
}
