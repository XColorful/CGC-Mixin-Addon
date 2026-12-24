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

/**
 * 物品使用关系判定：枪械 ↔ 适用配件 / 匹配弹药 / 匹配弹药盒。
 */
@NeedHumanReview(todo = {"所有的IAmmoBoxGetter.fromItemStack或者IGunGetter，前面都得加@Nullable，这是标准起手", "gunStack这种命名方式全部改为gunItem, ammoItem等"})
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

    private static boolean isRelatedToGun(ItemStack gunStack, ItemStack candidateStack) {
        if (gunStack.isEmpty() || candidateStack.isEmpty()) return false;
        IGun gun = IGunGetter.fromItemStack(gunStack);
        if (gun == null) return false;

        boolean isAttachment = gun.canInstallAttachment(gunStack, candidateStack);
        boolean isAmmo = gun.isMatchedAmmo(gunStack, candidateStack);
        boolean isAmmoBox = isAmmoBoxOfGun(gun, gunStack, candidateStack);
        return isAttachment || isAmmo || isAmmoBox;
    }

    private static boolean isAmmoBoxOfGun(IGun gun, ItemStack gunStack, ItemStack ammoBoxStack) {
        IAmmoBox ammoBox = IAmmoBoxGetter.fromItemStack(ammoBoxStack);
        if (ammoBox == null) return false;

        if (ammoBox.isAlmightyAmmo(ammoBoxStack) && ammoBox.hasInfiniteFeed(ammoBoxStack)) {
            return true;
        }

        ResourceLocation ammoLocation = ammoBox.getAmmoLocation(ammoBoxStack);
        if (ammoLocation == null || ResourceTag.NULL_LOCATION.equals(ammoLocation)) return false;
        if (!ammoBox.hasInfiniteFeed(ammoBoxStack) && ammoBox.getAmmoCount(ammoBoxStack) <= 0) return false;

        ItemStack virtualAmmo = AmmoBuilder.create(ModItems.AMMO.get())
                .setProperty(AmmoProperty.AMMO_LOCATION, ResourceLocation.class, ammoLocation)
                .setProperty(AmmoProperty.AMMO_COUNT, Integer.class, 1)
                .build();
        return gun.isMatchedAmmo(gunStack, virtualAmmo);
    }
}
