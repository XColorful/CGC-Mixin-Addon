package dev.xcolorful.cgcmixin.addon.forge.compat;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.minecraft.capability.IInventoryCapability;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;
import org.jetbrains.annotations.NotNull;

@NeedHumanReview
@PureAiGenerated
public class ForgeItemHandlerCapability implements IInventoryCapability {

    private final IItemHandler itemHandler;

    public ForgeItemHandlerCapability(IItemHandler itemHandler) {
        this.itemHandler = itemHandler;
    }

    public boolean isModifiable() {
        return this.itemHandler instanceof IItemHandlerModifiable;
    }

    public void setStackInSlot(int slot, ItemStack item) {
        if (!(this.itemHandler instanceof IItemHandlerModifiable modifiable)) {
            throw new IllegalStateException("Item handler is not modifiable: " + this.itemHandler.getClass().getName());
        }
        modifiable.setStackInSlot(slot, item);
    }

    @Override
    public int getContainerSize() {
        return this.itemHandler.getSlots();
    }

    @Override
    public @NotNull ItemStack getItemReadOnly(int slot) {
        return this.itemHandler.getStackInSlot(slot);
    }

    @Override
    public @NotNull ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
        return this.itemHandler.insertItem(slot, stack, simulate);
    }

    @Override
    public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
        return this.itemHandler.extractItem(slot, amount, simulate);
    }

    @Override
    public int getMaxStackSize(int slot) {
        return this.itemHandler.getSlotLimit(slot);
    }

    @Override
    public boolean canReplaceItem(int slot, @NotNull ItemStack stack) {
        return this.itemHandler.isItemValid(slot, stack);
    }
}
