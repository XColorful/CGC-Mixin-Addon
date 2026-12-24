package dev.xcolorful.cgcmixin.addon.core.api.config;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;

@NeedHumanReview
@PureAiGenerated
public class ClientModConfigTag {

    // CgcmClientConfig - Melee Setting
    public static final String meleeSetting_path = "Melee Setting";

    public static final String meleeWeaponList_path = "MeleeWeaponList";
    public static final String[] meleeWeaponList_comment = {
            "Guns in this list are treated as melee weapons.",
            "Firing is replaced with a melee action while not aiming."
    };

    // CgcmClientConfig - Gun Setting
    public static final String gunSetting_path = "Gun Setting";

    public static final String enableShootWhileReloading_path = "enableShootWhileReloading";
    public static final String[] enableShootWhileReloading_comment = {
            "Allow firing to interrupt a reload when the gun still contains fireable ammunition.",
            "Also requires the server-side enableShootWhileReloading policy."
    };

    // CgcmClientConfig - Attachment Setting
    public static final String attachmentSetting_path = "Attachment Setting";

    public static final String enableAttachmentDetail_path = "enableAttachmentDetail";
    public static final String enableAttachmentDetail_comment = "Show detailed attachment stat changes for the gun held in the main hand.";

    // CgcmClientConfig - Other Setting
    public static final String otherSetting_path = "Other Setting";

    public static final String showItemRelation_path = "enableShowItemRelation";
    public static final String showItemRelation_comment = "Highlight related items while hovering over an item in container screens.";

    public static final String showItemRelationInSophisticatedStorage_path = "enableShowItemRelationInSophisticatedStorage";
    public static final String[] showItemRelationInSophisticatedStorage_comment = {
            "Highlight related items in Sophisticated Backpacks and Sophisticated Storage screens.",
            "This also requires enableShowItemRelation."
    };

    private ClientModConfigTag() {
    }
}
