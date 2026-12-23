package dev.xcolorful.cgcmixin.addon.forge.mixin.ammo;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.feature.ammosource.ExternalAmmoService;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.entity.ShooterProperty;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.gun.action._DefaultGunAction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = _DefaultGunAction.class, remap = false)
public abstract class DefaultGunActionMixin {

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(
            method = "startBolt",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/core/api/item/IGun;hasInventoryAmmo(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;)Z"
            )
    )
    private static boolean cgcmaddon$hasInventoryAmmo(IGun iGun, LivingEntity livingEntity, ItemStack gunItem) {
        return ExternalAmmoService.hasInventoryAmmo(iGun, livingEntity, gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(
            method = "tickBolt",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/core/api/item/IGun;boltBarrelAmmo(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;)I"
            )
    )
    private static int cgcmaddon$tickBoltBarrelAmmo(IGun iGun, LivingEntity livingEntity, ItemStack gunItem) {
        return ExternalAmmoService.boltBarrelAmmo(iGun, livingEntity, gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Redirect(
            method = "_defaultReloadFeed",
            at = @At(
                    value = "INVOKE",
                    target = "Ldev/xcolorful/customgun/core/api/item/IGun;boltBarrelAmmo(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;)I"
            )
    )
    private static int cgcmaddon$reloadBoltBarrelAmmo(IGun iGun, LivingEntity livingEntity, ItemStack gunItem) {
        return ExternalAmmoService.boltBarrelAmmo(iGun, livingEntity, gunItem);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "consumeFeedFromPlayer", at = @At("RETURN"), cancellable = true)
    private static void cgcmaddon$consumeExternalFeed(IGun iGun, ItemStack gunItem, ILivingShooter iLivingShooter,
                                                      LivingEntity livingShooter, int neededAmount,
                                                      CallbackInfoReturnable<Integer> cir) {
        int remaining = neededAmount - cir.getReturnValueI();
        if (remaining <= 0 || livingShooter == null || gunItem == null || gunItem.isEmpty()) return;
        if (iGun.useDummyAmmo(gunItem)) return;
        int extra = ExternalAmmoService.consumeAmmo(livingShooter, gunItem, remaining);
        if (extra > 0) cir.setReturnValue(cir.getReturnValueI() + extra);
    }
}
