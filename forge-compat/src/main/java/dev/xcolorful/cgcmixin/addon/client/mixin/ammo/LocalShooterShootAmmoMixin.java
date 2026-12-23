package dev.xcolorful.cgcmixin.addon.client.mixin.ammo;

import dev.xcolorful.cgcmixin.addon.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.feature.ammosource.ExternalAmmoService;
import dev.xcolorful.customgun.client.entity.shooter.LocalShooterShoot;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.BoltType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@PureAiGenerated
@NeedHumanReview
@Mixin(value = LocalShooterShoot.class, remap = false)
public abstract class LocalShooterShootAmmoMixin {

    @PureAiGenerated
    @NeedHumanReview
    @Redirect(
            method = "_doShoot",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/core/api/item/IGun;getConsumableAmmoCount(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Ldev/xcolorful/customgun/core/api/item/gun/BoltType;)I"
            )
    )
    private static int cgcmaddon$consumableAmmoCount(IGun iGun, LivingEntity livingEntity, ItemStack gunItem,
                                                     BoltType boltType) {
        return ExternalAmmoService.consumableAmmoCount(iGun, livingEntity, gunItem, boltType);
    }
}
