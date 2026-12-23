package dev.xcolorful.cgcmixin.addon.config;

import dev.xcolorful.cgcmixin.addon.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.api.annotation.PureAiGenerated;
import net.minecraftforge.common.ForgeConfigSpec;

/**
 * 客户端本地的功能偏好配置。
 */
@PureAiGenerated
@NeedHumanReview
public final class CgcmClientConfig {

    public static final ForgeConfigSpec CLIENT_SPEC;
    public static final ForgeConfigSpec.BooleanValue ENABLE_SHOOT_WHILE_RELOADING;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("Gun Setting");

        ENABLE_SHOOT_WHILE_RELOADING = builder
                .comment(
                        "Allow firing to interrupt a reload when the gun still contains fireable ammunition.",
                        "Also requires the server-side enableShootWhileReloading policy."
                )
                .define("enableShootWhileReloading", true);

        builder.pop();
        CLIENT_SPEC = builder.build();
    }

    private CgcmClientConfig() {
    }

    @PureAiGenerated
    @NeedHumanReview
    public static boolean enableShootWhileReloading() {
        return ENABLE_SHOOT_WHILE_RELOADING.get();
    }
}
