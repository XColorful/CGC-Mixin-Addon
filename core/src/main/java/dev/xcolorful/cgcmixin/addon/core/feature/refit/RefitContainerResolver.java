package dev.xcolorful.cgcmixin.addon.core.feature.refit;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.minecraft.capability.IInventoryCapability;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

@NeedHumanReview
@PureAiGenerated
public interface RefitContainerResolver {

    @NeedHumanReview
    @PureAiGenerated
    @Nullable
    IInventoryCapability resolve(BlockEntity blockEntity);
}
