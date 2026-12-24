package dev.xcolorful.cgcmixin.addon.core.config;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import net.minecraftforge.common.ForgeConfigSpec;

/**
 * 服务端权威的游戏规则配置。
 */
@NeedHumanReview(todo = "改成跟CGC相同的config添加方式，可参考CGC Tactical Addon")
@PureAiGenerated
public final class CgcmConfig {

    public static final ForgeConfigSpec COMMON_SPEC;
    public static final ForgeConfigSpec.BooleanValue ENABLE_FAST_SWAP_GUN;
    public static final ForgeConfigSpec.BooleanValue ENABLE_SHOOT_WHILE_RELOADING;
    public static final ForgeConfigSpec.BooleanValue ENABLE_CONTAINER_READER;
    public static final ForgeConfigSpec.IntValue CONTAINER_SCAN_RADIUS;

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

        ENABLE_CONTAINER_READER = builder
                .comment(
                        "Allow the refit screen to read attachments from nearby containers.",
                        "Turning this off does not disable carried backpacks."
                )
                .define("enableContainerReader", true);

        CONTAINER_SCAN_RADIUS = builder
                .comment(
                        "Horizontal radius around the player for nearby container scanning.",
                        "Only loaded positions from Y-1 through Y+1 are inspected."
                )
                .defineInRange("containerScanRadius", 3, 0, 16);

        builder.pop();
        COMMON_SPEC = builder.build();
    }

    private CgcmConfig() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean enableFastSwapGun() {
        return ENABLE_FAST_SWAP_GUN.get();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean enableContainerReader() {
        return ENABLE_CONTAINER_READER.get();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static int containerScanRadius() {
        return CONTAINER_SCAN_RADIUS.get();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean enableShootWhileReloading() {
        return ENABLE_SHOOT_WHILE_RELOADING.get();
    }
}
