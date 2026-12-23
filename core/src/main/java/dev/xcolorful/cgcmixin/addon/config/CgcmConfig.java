package dev.xcolorful.cgcmixin.addon.config;

import dev.xcolorful.cgcmixin.addon.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.api.annotation.PureAiGenerated;
import net.minecraftforge.common.ForgeConfigSpec;

/**
 * 服务端权威的游戏规则配置。
 */
@PureAiGenerated
@NeedHumanReview
public final class CgcmConfig {

    public static final ForgeConfigSpec COMMON_SPEC;
    public static final ForgeConfigSpec.BooleanValue ENABLE_FAST_SWAP_GUN;
    public static final ForgeConfigSpec.BooleanValue ENABLE_SHOOT_WHILE_RELOADING;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("Gameplay");

        ENABLE_FAST_SWAP_GUN = builder
                .comment(
                        "Skip the put-away animation and delay before the next draw.",
                        "Server-owned: synchronized to clients, client prediction uses only the synchronized value."
                )
                .define("enableFastSwapGun", true);

        ENABLE_SHOOT_WHILE_RELOADING = builder
                .comment(
                        "Allow shooting to immediately interrupt a tactical reload",
                        "when the gun still has fireable ammunition."
                )
                .define("enableShootWhileReloading", true);

        builder.pop();
        COMMON_SPEC = builder.build();
    }

    private CgcmConfig() {
    }

    @PureAiGenerated
    @NeedHumanReview
    public static boolean enableFastSwapGun() {
        return ENABLE_FAST_SWAP_GUN.get();
    }

    @PureAiGenerated
    @NeedHumanReview
    public static boolean enableShootWhileReloading() {
        return ENABLE_SHOOT_WHILE_RELOADING.get();
    }
}
