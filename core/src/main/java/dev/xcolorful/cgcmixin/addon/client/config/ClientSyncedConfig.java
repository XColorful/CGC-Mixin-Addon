package dev.xcolorful.cgcmixin.addon.client.config;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;

/**
 * 客户端镜像当前连接服务端下发的策略。未收到同步包前保持关闭（fail-closed）。
 */
@NeedHumanReview
@PureAiGenerated
public final class ClientSyncedConfig {

    private static volatile boolean enableFastSwapGun = false;
    private static volatile boolean enableShootWhileReloading = false;
    private static volatile boolean liberateAttachment = false;

    private ClientSyncedConfig() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void apply(boolean fastSwapGun, boolean shootWhileReloading, boolean liberateAttachment) {
        enableFastSwapGun = fastSwapGun;
        enableShootWhileReloading = shootWhileReloading;
        ClientSyncedConfig.liberateAttachment = liberateAttachment;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean liberateAttachment() {
        return liberateAttachment;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean enableFastSwapGun() {
        return enableFastSwapGun;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean enableShootWhileReloading() {
        return enableShootWhileReloading;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void resetToSafeDefaults() {
        enableFastSwapGun = false;
        enableShootWhileReloading = false;
        liberateAttachment = false;
    }
}
