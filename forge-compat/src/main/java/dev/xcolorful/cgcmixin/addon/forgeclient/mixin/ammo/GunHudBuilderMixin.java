package dev.xcolorful.cgcmixin.addon.forgeclient.mixin.ammo;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.feature.ammosource.ExternalAmmoService;
import dev.xcolorful.customgun.client.gui.overlay.gunhud._GunHudBuilder;
import dev.xcolorful.customgun.core.api.item.IGun;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = _GunHudBuilder.class, remap = false)
public abstract class GunHudBuilderMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(
            method = "getMessage",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/core/api/item/IGun;getInventoryAmmoCount(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;)I"
            )
    )
    private static int cgcmaddon$inventoryAmmoCount(IGun iGun, LivingEntity livingEntity, ItemStack gunItem) {
        return ExternalAmmoService.inventoryAmmoCount(iGun, livingEntity, gunItem);
    }
}
