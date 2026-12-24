package dev.xcolorful.cgcmixin.addon.forge.compat.createstorage;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.compat.createstorage.CreateStorageCompatBackend;
import dev.xcolorful.customgun.core.api.minecraft.capability.IInventoryCapability;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.fml.ModList;

import java.util.function.Predicate;

@NeedHumanReview
@PureAiGenerated
public class ForgeCreateStorageCompatBackend implements CreateStorageCompatBackend {

    private static final String MOD_ID = "fxntstorage";
    private static final String SUPPORTED_VERSION = "1.2.7";

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean isAvailable() {
        return ForgeCreateStorageCompatInner.isAvailable();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean isVersionSupported() {
        ModList modList = ModList.get();
        if (modList == null) return false;
        var container = modList.getModContainerById(MOD_ID).orElse(null);
        return container != null && SUPPORTED_VERSION.equals(container.getModInfo().getVersion().toString());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean visit(Player player, Predicate<IInventoryCapability> visitor, boolean mutate) {
        return ForgeCreateStorageCompatInner.visit(player, visitor, mutate);
    }
}
