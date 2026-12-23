package dev.xcolorful.cgcmixin.addon.client.config;

import dev.xcolorful.cgcmixin.addon.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.api.annotation.PureAiGenerated;

/**
 * 客户端镜像当前连接服务端下发的策略。未收到同步包前保持关闭（fail-closed）。
 */
@PureAiGenerated
@NeedHumanReview
public final class ClientSyncedConfig {

    private static volatile boolean enableFastSwapGun = false;
    private static volatile boolean enableShootWhileReloading = false;

    private ClientSyncedConfig() {
    }

    @PureAiGenerated
    @NeedHumanReview
    public static void apply(boolean fastSwapGun, boolean shootWhileReloading) {
        enableFastSwapGun = fastSwapGun;
        enableShootWhileReloading = shootWhileReloading;
    }

    @PureAiGenerated
    @NeedHumanReview
    public static boolean enableFastSwapGun() {
        return enableFastSwapGun;
    }

    @PureAiGenerated
    @NeedHumanReview
    public static boolean enableShootWhileReloading() {
        return enableShootWhileReloading;
    }

    @PureAiGenerated
    @NeedHumanReview
    public static void resetToSafeDefaults() {
        enableFastSwapGun = false;
        enableShootWhileReloading = false;
    }
}
