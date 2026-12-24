package dev.xcolorful.cgcmixin.addon.core.compat.curios;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.minecraft.capability.IInventoryCapability;
import net.minecraft.world.entity.LivingEntity;

import java.util.function.Predicate;

@NeedHumanReview
@PureAiGenerated
public interface CuriosCompatBackend {

    @NeedHumanReview
    @PureAiGenerated
    boolean isAvailable();

    @NeedHumanReview
    @PureAiGenerated
    boolean visitHandlers(LivingEntity entity, Predicate<IInventoryCapability> visitor);
}
