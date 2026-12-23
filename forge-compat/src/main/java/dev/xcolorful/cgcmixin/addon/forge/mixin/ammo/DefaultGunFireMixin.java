package dev.xcolorful.cgcmixin.addon.forge.mixin.ammo;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.feature.ammosource.ExternalAmmoService;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.BoltType;
import dev.xcolorful.customgun.core.gun.attack._DefaultGunFire;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = _DefaultGunFire.class, remap = false)
public abstract class DefaultGunFireMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(
            method = "doGunFire",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/core/api/item/IGun;consumeAmmoOnce(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Ldev/xcolorful/customgun/core/api/item/gun/BoltType;)I"
            )
    )
    private static int cgcmaddon$consumeAmmoOnce(IGun iGun, LivingEntity livingEntity, ItemStack gunItem,
                                                 BoltType boltType) {
        return ExternalAmmoService.consumeAmmoOnce(iGun, livingEntity, gunItem, boltType);
    }
}
