package dev.xcolorful.cgcmixin.addon.client.feature.shootwhilereload;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.client.config.ClientSyncedConfig;
import dev.xcolorful.cgcmixin.addon.client.config.CgcmClientConfig;
import dev.xcolorful.customgun.client.animation.ObjectAnimationRunner;
import dev.xcolorful.customgun.client.animation.controller.AnimController;
import dev.xcolorful.customgun.client.animation.statemachine.GunAnimStateContext;
import dev.xcolorful.customgun.client.animation.statemachine.LuaAnimStateMachine;
import dev.xcolorful.customgun.client.api.animation.statemachine.GunAnimationState;
import dev.xcolorful.customgun.client.api.resource.ClientResourceApi;
import dev.xcolorful.customgun.client.resource.instance.assets.GunDisplayInstance;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.entity.ReloadState;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.Locale;

/**
 * 客户端换弹中开火：只绕过换弹状态锁并播放本地取消换弹动画，不发送取消换弹包、不自行扣弹。
 */
@NeedHumanReview
@PureAiGenerated
public final class ClientShootWhileReloadService {

    private ClientShootWhileReloadService() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean canInterruptForImmediateShot(LocalPlayer player) {
        if (!CgcmClientConfig.enableShootWhileReloading()
                || !ClientSyncedConfig.enableShootWhileReloading()) {
            return false;
        }
        if (player == null || !player.isAlive() || player.isSpectator()) return false;

        ILivingShooter iLivingShooter = ILivingShooterGetter.cgc$fromLivingEntity(player);
        ReloadState reloadState = iLivingShooter.cgc$getSynReloadState();
        if (reloadState == null || !reloadState.getStateType().isReloading()) return false;

        ItemStack gunItem = player.getMainHandItem();
        @Nullable IGun gun = IGunGetter.fromItemStack(gunItem);
        if (gun == null || gun.useInventoryAmmo(gunItem)) return false;

        @Nullable var gunLocation = gun.getGunLocation(gunItem);
        if (gunLocation == null) return false;
        var gunIndexInstance = dev.xcolorful.customgun.core.api.resource.ResourceApi.getGunIndexInstance(gunLocation);
        if (gunIndexInstance == null) return false;

        return gun.getMagAmmoCountWithBarrel(gunItem, gunIndexInstance.getGunData().getBoltType()) > 0;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean playLocalReloadInterruptAnimation(LocalPlayer player) {
        if (player == null) return false;
        ILivingShooter iLivingShooter = ILivingShooterGetter.cgc$fromLivingEntity(player);
        ReloadState reloadState = iLivingShooter.cgc$getSynReloadState();
        if (reloadState == null || !reloadState.getStateType().isReloading()) return false;

        ItemStack gunItem = player.getMainHandItem();
        @Nullable GunDisplayInstance display = ClientResourceApi.getGunDisplayInstance(gunItem);
        if (display == null) return false;
        LuaAnimStateMachine<GunAnimStateContext> stateMachine = display.getAnimStateMachine();
        if (stateMachine == null || !stateMachine.isInitialized()) return false;

        stateMachine.trigger(GunAnimationState.INPUT_CANCEL_RELOAD.getConstantName());
        stopActiveReloadAnimations(stateMachine);
        return true;
    }

    private static void stopActiveReloadAnimations(LuaAnimStateMachine<GunAnimStateContext> stateMachine) {
        GunAnimStateContext context = stateMachine.getContext();
        if (context == null) return;
        AnimController controller = stateMachine.getAnimationController();
        for (int track : context.getTrackArray()) {
            ObjectAnimationRunner runner = controller.getAnimation(track);
            if (isReloadAnimationRunner(runner)) {
                controller.removeAnimation(track);
            }
        }
    }

    private static boolean isReloadAnimationRunner(ObjectAnimationRunner runner) {
        if (runner == null) return false;
        if (isReloadAnimationName(runner.getAnimation().name)) return true;
        ObjectAnimationRunner transitionTarget = runner.getTransitionTo();
        return transitionTarget != null && isReloadAnimationName(transitionTarget.getAnimation().name);
    }

    private static boolean isReloadAnimationName(String animationName) {
        if (animationName == null || animationName.isBlank()) return false;
        String normalized = animationName.toLowerCase(Locale.ROOT);
        return normalized.startsWith("reload") || normalized.contains("_reload");
    }
}
