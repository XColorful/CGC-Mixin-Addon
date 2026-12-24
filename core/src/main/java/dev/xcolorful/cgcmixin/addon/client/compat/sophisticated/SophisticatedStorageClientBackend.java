package dev.xcolorful.cgcmixin.addon.client.compat.sophisticated;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

@NeedHumanReview
@PureAiGenerated
public interface SophisticatedStorageClientBackend {

    @NeedHumanReview
    @PureAiGenerated
    boolean isAvailable();

    @NeedHumanReview
    @PureAiGenerated
    boolean isStorageScreen(AbstractContainerScreen<?> screen);

    @NeedHumanReview
    @PureAiGenerated
    void renderItemRelations(AbstractContainerScreen<?> screen, GuiGraphics graphics);
}
