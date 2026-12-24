package dev.xcolorful.cgcmixin.addon.client.api.minecraft.input;

import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.client.api.minecraft.input.ICustomInputKey;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.Nullable;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.api.minecraft.input.CustomInputKeyTag;

import java.util.HashMap;
import java.util.Map;

@NeedHumanReview
@PureAiGenerated
public enum CustomInputKey implements ICustomInputKey {
    SWITCH_GUN(CustomInputKeyTag.SWITCH_GUN);

    public final String tagName;
    public final String categoryName;
    public final String registryName;
    public final ResourceLocation registryLocation;
    public final Component categoryLang;

    CustomInputKey(String name) {
        this(CustomInputKeyTag.PREFIX, name);
    }

    CustomInputKey(String prefix, String name) {
        this.tagName = name;
        this.categoryName = name;
        this.registryLocation = CustomGun.getMcRegistry().createResourceLocation(prefix + name);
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

    private static final Map<String, ICustomInputKey> INPUT_KEYS = new HashMap<>();

    @ApiStatus.Internal
    @NeedHumanReview
    @PureAiGenerated
    public static void registerInputKey(ICustomInputKey key) {
        INPUT_KEYS.put(key.getTagName(), key);
        INPUT_KEYS.put(key.getCategoryName(), key);
        INPUT_KEYS.put(key.getRegistryName(), key);
    }

    static {
        for (ICustomInputKey key : values()) {
            registerInputKey(key);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static @Nullable ICustomInputKey fromString(String name) {
        return name != null ? INPUT_KEYS.get(name) : null;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String toString() {
        return this.categoryName;
    }
}
