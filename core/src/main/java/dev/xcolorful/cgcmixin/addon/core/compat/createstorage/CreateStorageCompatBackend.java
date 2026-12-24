package dev.xcolorful.cgcmixin.addon.core.compat.createstorage;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.minecraft.capability.IInventoryCapability;
import net.minecraft.world.entity.player.Player;

import java.util.function.Predicate;

@NeedHumanReview
@PureAiGenerated
public interface CreateStorageCompatBackend {

    @NeedHumanReview
    @PureAiGenerated
    boolean isAvailable();

    @NeedHumanReview
    @PureAiGenerated
    boolean isVersionSupported();

    @NeedHumanReview
    @PureAiGenerated
    boolean visit(Player player, Predicate<IInventoryCapability> visitor, boolean mutate);
}
