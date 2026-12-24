package dev.xcolorful.cgcmixin.addon.forge.compat.refit;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.feature.refit.RefitContainerResolver;
import dev.xcolorful.cgcmixin.addon.forge.compat.ForgeItemHandlerCapability;
import dev.xcolorful.customgun.core.api.minecraft.capability.IInventoryCapability;
import net.minecraft.world.Container;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.items.wrapper.InvWrapper;
import org.jetbrains.annotations.Nullable;

@NeedHumanReview
@PureAiGenerated
public final class ForgeRefitContainerResolver implements RefitContainerResolver {

    @NeedHumanReview
    @PureAiGenerated
    @Override
    @Nullable
    public IInventoryCapability resolve(BlockEntity blockEntity) {
        var handler = blockEntity.getCapability(ForgeCapabilities.ITEM_HANDLER, null).orElse(null);
        if (handler != null) {
            return new ForgeItemHandlerCapability(handler);
        }
        if (blockEntity instanceof Container container) {
            return new ForgeItemHandlerCapability(new InvWrapper(container));
        }
        return null;
    }
}
