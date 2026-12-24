package dev.xcolorful.cgcmixin.addon.client.init.registry;

import dev.xcolorful.cgcmixin.addon.client.api.minecraft.input.CustomInputCategory;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;

@NeedHumanReview
@PureAiGenerated
public class ClientInputCategory {

    public static final String PLAYER = CustomInputCategory.PLAYER.getRegistryLocation().getPath();

    private ClientInputCategory() {
    }
}
