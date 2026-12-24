package dev.xcolorful.cgcmixin.addon.core.compat.sophisticated;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.minecraft.capability.IInventoryCapability;
import net.minecraft.world.entity.player.Player;

import java.util.function.Predicate;

@NeedHumanReview
@PureAiGenerated
public interface SophisticatedBackpacksCompatBackend {

    boolean isAvailable();

    boolean visitInventoryBackpacks(Player player, Predicate<IInventoryCapability> visitor);

    boolean mutateInventoryBackpacks(Player player, Predicate<IInventoryCapability> visitor);
}
