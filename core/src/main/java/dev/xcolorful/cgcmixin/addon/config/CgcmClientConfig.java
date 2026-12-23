package dev.xcolorful.cgcmixin.addon.config;

import dev.xcolorful.cgcmixin.addon.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.api.annotation.PureAiGenerated;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

/**
 * 客户端本地的功能偏好配置。
 */
@PureAiGenerated
@NeedHumanReview
public final class CgcmClientConfig {

    public static final ForgeConfigSpec CLIENT_SPEC;
    public static final ForgeConfigSpec.BooleanValue ENABLE_SHOOT_WHILE_RELOADING;
    public static final ForgeConfigSpec.ConfigValue<List<? extends String>> MELEE_WEAPON_LIST;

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
