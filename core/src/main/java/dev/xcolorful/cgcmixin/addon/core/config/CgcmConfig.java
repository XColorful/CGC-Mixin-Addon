package dev.xcolorful.cgcmixin.addon.core.config;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.config.IModConfigSpec;
import dev.xcolorful.customgun.core.api.config.IModConfigSpecBuilder;
import dev.xcolorful.cgcmixin.addon.core.api.config.ModConfigTag;
import dev.xcolorful.customgun.core.api.config.ModConfigType;
import dev.xcolorful.customgun.CustomGun;

/**
 * 服务端权威的游戏规则配置。
 */
@NeedHumanReview
@PureAiGenerated
public final class CgcmConfig {

    public static IModConfigSpec<Boolean> ENABLE_FAST_SWAP_GUN;
    public static IModConfigSpec<Boolean> ENABLE_SHOOT_WHILE_RELOADING;
    public static IModConfigSpec<Boolean> ENABLE_CONTAINER_READER;
    public static IModConfigSpec<Integer> CONTAINER_SCAN_RADIUS;

    private CgcmConfig() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void init() {
        IModConfigSpecBuilder builder = CustomGun.getModConfigSpecBuilder();
        builder.startBuild(ModConfigTag.gameplay_path);

        builder.addComments(ModConfigTag.enableFastSwapGun_comment);
        ENABLE_FAST_SWAP_GUN = builder.addConfig(ModConfigTag.enableFastSwapGun_path, true);

        builder.addComments(ModConfigTag.enableShootWhileReloading_comment);
        ENABLE_SHOOT_WHILE_RELOADING = builder.addConfig(ModConfigTag.enableShootWhileReloading_path, true);

        builder.addComments(ModConfigTag.enableContainerReader_comment);
        ENABLE_CONTAINER_READER = builder.addConfig(ModConfigTag.enableContainerReader_path, true);

        builder.addComments(ModConfigTag.containerScanRadius_comment);
        CONTAINER_SCAN_RADIUS = builder.addConfig(ModConfigTag.containerScanRadius_path, 3, 0, 16);

        builder.finishBuild();
        builder.buildAndRegister(ModConfigType.COMMON);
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
