package dev.xcolorful.cgcmixin.addon.client.config;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.api.config.ClientModConfigTag;
import dev.xcolorful.customgun.core.api.config.IModConfigSpec;
import dev.xcolorful.customgun.core.api.config.IModConfigSpecBuilder;
import dev.xcolorful.customgun.core.api.config.ModConfigType;
import dev.xcolorful.customgun.CustomGun;

import java.util.List;

/**
 * 客户端本地的功能偏好配置。
 */
@NeedHumanReview
@PureAiGenerated
public final class CgcmClientConfig {

    public static IModConfigSpec<Boolean> ENABLE_SHOOT_WHILE_RELOADING;
    public static IModConfigSpec<List<String>> MELEE_WEAPON_LIST;
    public static IModConfigSpec<Boolean> SHOW_ITEM_RELATION;
    public static IModConfigSpec<Boolean> SHOW_ITEM_RELATION_IN_SOPHISTICATED_STORAGE;
    public static IModConfigSpec<Boolean> ENABLE_ATTACHMENT_DETAIL;

    private CgcmClientConfig() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void init() {
        IModConfigSpecBuilder builder = CustomGun.getModConfigSpecBuilder();
        builder.startBuild(ClientModConfigTag.meleeSetting_path);

        builder.addComments(ClientModConfigTag.meleeWeaponList_comment);
        MELEE_WEAPON_LIST = builder.addConfig(
                ClientModConfigTag.meleeWeaponList_path,
                List.of("tacz:type_82", "tacz:type_83")
        );

        builder.finishBuild();
        builder.startBuild(ClientModConfigTag.gunSetting_path);

        builder.addComments(ClientModConfigTag.enableShootWhileReloading_comment);
        ENABLE_SHOOT_WHILE_RELOADING = builder.addConfig(ClientModConfigTag.enableShootWhileReloading_path, true);

        builder.finishBuild();
        builder.startBuild(ClientModConfigTag.attachmentSetting_path);

        builder.addComment(ClientModConfigTag.enableAttachmentDetail_comment);
        ENABLE_ATTACHMENT_DETAIL = builder.addConfig(ClientModConfigTag.enableAttachmentDetail_path, true);

        builder.finishBuild();
        builder.startBuild(ClientModConfigTag.otherSetting_path);

        builder.addComment(ClientModConfigTag.showItemRelation_comment);
        SHOW_ITEM_RELATION = builder.addConfig(ClientModConfigTag.showItemRelation_path, true);

        builder.addComments(ClientModConfigTag.showItemRelationInSophisticatedStorage_comment);
        SHOW_ITEM_RELATION_IN_SOPHISTICATED_STORAGE = builder.addConfig(
                ClientModConfigTag.showItemRelationInSophisticatedStorage_path,
                true
        );

        builder.finishBuild();
        builder.buildAndRegister(ModConfigType.CLIENT);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean enableShootWhileReloading() {
        return ENABLE_SHOOT_WHILE_RELOADING.get();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean enableAttachmentDetail() {
        return ENABLE_ATTACHMENT_DETAIL.get();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean showItemRelation() {
        return SHOW_ITEM_RELATION.get();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean showItemRelationInSophisticatedStorage() {
        return SHOW_ITEM_RELATION.get() && SHOW_ITEM_RELATION_IN_SOPHISTICATED_STORAGE.get();
    }
}
