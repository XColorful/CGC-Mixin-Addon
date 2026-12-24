package dev.xcolorful.cgcmixin.addon.client.api.minecraft.input;

import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.client.api.minecraft.input.ICustomInputCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import dev.xcolorful.cgcmixin.addon.CgcmAddon;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.api.minecraft.input.CustomInputCategoryTag;

import java.util.HashMap;
import java.util.Map;

@NeedHumanReview
@PureAiGenerated
public enum CustomInputCategory implements ICustomInputCategory {
    PLAYER(CustomInputCategoryTag.PLAYER);

    public final String tagName;
    public final String categoryName;
    public final String registryName;
    public final ResourceLocation registryLocation;
    public final Component categoryLang;

    CustomInputCategory(String category) {
        this(CustomInputCategoryTag.PREFIX, category);
    }

    CustomInputCategory(String prefix, String category) {
        this.tagName = category;
        this.categoryName = category;
        this.registryLocation = CustomGun.getMcRegistry().createResourceLocation(
                String.format("%s:%s", CgcmAddon.MOD_ID, prefix + category));
        this.registryName = registryLocation.toString();
        this.categoryLang = Component.translatable(this.registryLocation.getPath());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getTagName() {
        return this.tagName;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getCategoryName() {
        return this.categoryName;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getRegistryName() {
        return this.registryName;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public ResourceLocation getRegistryLocation() {
        return this.registryLocation;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public Component getCategoryLang() {
        return this.categoryLang;
    }

    private static final Map<String, ICustomInputCategory> CATEGORIES = new HashMap<>();

    @ApiStatus.Internal
    @NeedHumanReview
    @PureAiGenerated
    public static void registerInputCategory(ICustomInputCategory category) {
        CATEGORIES.put(category.getTagName(), category);
        CATEGORIES.put(category.getCategoryName(), category);
        CATEGORIES.put(category.getRegistryName(), category);
    }

    static {
        for (CustomInputCategory category : values()) {
            registerInputCategory(category);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable ICustomInputCategory fromString(String name) {
        return name != null ? CATEGORIES.get(name) : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String toString() {
        return this.categoryName;
    }
}
