package dev.xcolorful.cgcmixin.addon.core.feature.itemrelation;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.item.AmmoProperty;
import dev.xcolorful.customgun.core.api.item.IAmmoBox;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.ammobox.IAmmoBoxGetter;
import dev.xcolorful.customgun.core.api.item.builder.AmmoBuilder;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.api.resource.ResourceTag;
import dev.xcolorful.customgun.core.init.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * 物品使用关系判定：枪械 ↔ 适用配件 / 匹配弹药 / 匹配弹药盒。
 */
@NeedHumanReview
@PureAiGenerated
public final class ItemRelationHelper {

    private ItemRelationHelper() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean areRelated(ItemStack first, ItemStack second) {
        try {
            return isRelatedToGun(first, second) || isRelatedToGun(second, first);
        } catch (RuntimeException ignored) {
            return false;
        }
    }

    private static boolean isRelatedToGun(ItemStack gunItem, ItemStack candidateItem) {
        if (gunItem.isEmpty() || candidateItem.isEmpty()) return false;
        @Nullable IGun gun = IGunGetter.fromItemStack(gunItem);
        if (gun == null) return false;

        boolean isAttachment = gun.canInstallAttachment(gunItem, candidateItem);
        boolean isAmmo = gun.isMatchedAmmo(gunItem, candidateItem);
        boolean isAmmoBox = isAmmoBoxOfGun(gun, gunItem, candidateItem);
        return isAttachment || isAmmo || isAmmoBox;
    }

    private static boolean isAmmoBoxOfGun(IGun gun, ItemStack gunItem, ItemStack ammoBoxItem) {
        @Nullable IAmmoBox ammoBox = IAmmoBoxGetter.fromItemStack(ammoBoxItem);
        if (ammoBox == null) return false;

        if (ammoBox.isAlmightyAmmo(ammoBoxItem) && ammoBox.hasInfiniteFeed(ammoBoxItem)) {
            return true;
        }

        @Nullable var ammoLocation = ammoBox.getAmmoLocation(ammoBoxItem);
        if (ammoLocation == null || ResourceTag.NULL_LOCATION.equals(ammoLocation)) return false;
        if (!ammoBox.hasInfiniteFeed(ammoBoxItem) && ammoBox.getAmmoCount(ammoBoxItem) <= 0) return false;

        ItemStack virtualAmmoItem = AmmoBuilder.create(ModItems.AMMO.get())
                .setProperty(AmmoProperty.AMMO_LOCATION, ResourceLocation.class, ammoLocation)
                .setProperty(AmmoProperty.AMMO_COUNT, Integer.class, 1)
                .build();
        return gun.isMatchedAmmo(gunItem, virtualAmmoItem);
    }
}
