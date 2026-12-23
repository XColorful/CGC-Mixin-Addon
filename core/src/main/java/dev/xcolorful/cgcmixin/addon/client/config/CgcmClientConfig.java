package dev.xcolorful.cgcmixin.addon.client.config;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

/**
 * 客户端本地的功能偏好配置。
 */
@NeedHumanReview
@PureAiGenerated
public final class CgcmClientConfig {

    public static final ForgeConfigSpec CLIENT_SPEC;
    public static final ForgeConfigSpec.BooleanValue ENABLE_SHOOT_WHILE_RELOADING;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> MELEE_WEAPON_LIST;
    public static final ForgeConfigSpec.BooleanValue SHOW_ITEM_RELATION;
    public static final ForgeConfigSpec.BooleanValue SHOW_ITEM_RELATION_IN_SOPHISTICATED_STORAGE;
    public static final ForgeConfigSpec.BooleanValue ENABLE_ATTACHMENT_DETAIL;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        builder.push("Melee Setting");

        MELEE_WEAPON_LIST = builder
                .comment(
                        "Guns in this list are treated as melee weapons.",
                        "Firing is replaced with a melee action while not aiming."
                )
                .defineList(
                        "MeleeWeaponList",
                        List.of("tacz:type_82", "tacz:type_83"),
                        entry -> entry instanceof String value && ResourceLocation.tryParse(value) != null
                );

        builder.pop();
        builder.push("Gun Setting");

        ENABLE_SHOOT_WHILE_RELOADING = builder
                .comment(
                        "Allow firing to interrupt a reload when the gun still contains fireable ammunition.",
                        "Also requires the server-side enableShootWhileReloading policy."
                )
                .define("enableShootWhileReloading", true);

        builder.pop();
        builder.push("Attachment Setting");

        ENABLE_ATTACHMENT_DETAIL = builder
                .comment("Show detailed attachment stat changes for the gun held in the main hand.")
                .define("enableAttachmentDetail", true);

        builder.pop();
        builder.push("Other Setting");

        SHOW_ITEM_RELATION = builder
                .comment("Highlight related items while hovering over an item in container screens.")
                .define("enableShowItemRelation", true);

        SHOW_ITEM_RELATION_IN_SOPHISTICATED_STORAGE = builder
                .comment(
                        "Highlight related items in Sophisticated Backpacks and Sophisticated Storage screens.",
                        "This also requires enableShowItemRelation."
                )
                .define("enableShowItemRelationInSophisticatedStorage", true);

        builder.pop();
        CLIENT_SPEC = builder.build();
    }

    private CgcmClientConfig() {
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
