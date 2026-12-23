package dev.xcolorful.cgcmixin.addon.core.compat.createstorage;

import com.mojang.logging.LogUtils;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.compat.curios.CuriosCompat;
import net.fxnt.fxntstorage.backpack.BackpackItem;
import net.fxnt.fxntstorage.backpack.inventory.BackpackContainer;
import net.fxnt.fxntstorage.backpack.inventory.BackpackSlotLayout;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.wrapper.RangedWrapper;
import org.slf4j.Logger;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.function.Predicate;

/**
 * 唯一直接链接 Create Storage（fxntstorage）背包 API 的类。
 */
@NeedHumanReview
@PureAiGenerated
final class CreateStorageCompatInner {

    private static final Logger LOGGER = LogUtils.getLogger();

    private CreateStorageCompatInner() {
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
    static boolean visit(Player player, Predicate<IItemHandler> visitor, boolean mutate) {
        Set<ItemStack> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (!seen.add(stack)) continue;
            if (visitStack(player, stack, index -> player.getInventory().setItem(index, stack),
                    slot, visitor, mutate)) {
                return true;
            }
        }

        boolean[] stopped = {false};
        Predicate<IItemHandlerModifiable> curiosVisitor = handler -> {
            for (int slot = 0; slot < handler.getSlots(); slot++) {
                ItemStack stack = handler.getStackInSlot(slot);
                if (!seen.add(stack)) continue;
                if (visitStack(player, stack, index -> handler.setStackInSlot(index, stack),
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

    @FunctionalInterface
    private interface StackWriter {
        void write(int slot);
    }

    private static boolean visitStack(Player player, ItemStack stack, StackWriter writer, int slot,
                                      Predicate<IItemHandler> visitor, boolean mutate) {
        if (stack.isEmpty() || !(stack.getItem() instanceof BackpackItem)) return false;

        BackpackContainer container = new BackpackContainer(player, stack.copy());
        BackpackSlotLayout.SlotSection items = BackpackSlotLayout.createLayout().items();
        IItemHandlerModifiable handler = container.getItemHandler();
        RangedWrapper ranged = new RangedWrapper(handler,
                items.getStartIndex(), items.getStartIndex() + items.getCount());

        boolean stop = false;
        Throwable failure = null;
        try {
            stop = visitor.test(ranged);
        } catch (RuntimeException | Error exception) {
            failure = exception;
        } finally {
            if (mutate) {
                try {
                    CompoundTag saved = container.saveItemsToStack();
                    if (saved != null) {
                        stack.getOrCreateTagElement("BlockEntityTag").merge(saved);
                        writer.write(slot);
                    }
                    player.getInventory().setChanged();
                    if (player.containerMenu != null) player.containerMenu.broadcastChanges();
                } catch (RuntimeException exception) {
                    if (failure == null) failure = exception;
                    else LOGGER.warn("[cgcmaddon] Create Storage write-back failed after visitor failure", exception);
                }
            }
        }
        if (failure instanceof Error error) throw error;
        if (failure instanceof RuntimeException runtime) throw runtime;
        return stop;
    }
}
