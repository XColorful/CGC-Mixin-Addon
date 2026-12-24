package dev.xcolorful.cgcmixin.addon.forge.compat.curios;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.compat.curios.CuriosCompatBackend;
import dev.xcolorful.customgun.core.api.minecraft.capability.IInventoryCapability;
import net.minecraft.world.entity.LivingEntity;

import java.util.function.Predicate;

@NeedHumanReview
@PureAiGenerated
public class ForgeCuriosCompatBackend implements CuriosCompatBackend {

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean isAvailable() {
        return ForgeCuriosCompatInner.isAvailable();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean visitHandlers(LivingEntity entity, Predicate<IInventoryCapability> visitor) {
        return ForgeCuriosCompatInner.visitHandlers(entity, visitor);
    }
}
