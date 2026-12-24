package dev.xcolorful.cgcmixin.addon.forge.compat.sophisticated;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.compat.sophisticated.SophisticatedBackpacksCompatBackend;
import dev.xcolorful.customgun.core.api.minecraft.capability.IInventoryCapability;
import net.minecraft.world.entity.player.Player;

import java.util.function.Predicate;

@NeedHumanReview
@PureAiGenerated
public class ForgeSophisticatedBackpacksCompatBackend implements SophisticatedBackpacksCompatBackend {

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean isAvailable() {
        return ForgeSophisticatedBackpacksCompatInner.isAvailable();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean visitInventoryBackpacks(Player player, Predicate<IInventoryCapability> visitor) {
        return ForgeSophisticatedBackpacksCompatInner.visitInventoryBackpacks(player, visitor);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean mutateInventoryBackpacks(Player player, Predicate<IInventoryCapability> visitor) {
        return ForgeSophisticatedBackpacksCompatInner.mutateInventoryBackpacks(player, visitor);
    }
}
