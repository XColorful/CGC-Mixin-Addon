package dev.xcolorful.cgcmixin.addon.client.compat.sophisticated;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

@NeedHumanReview
@PureAiGenerated
public interface SophisticatedStorageClientBackend {

    boolean isAvailable();

    boolean isStorageScreen(AbstractContainerScreen<?> screen);

    void renderItemRelations(AbstractContainerScreen<?> screen, GuiGraphics graphics);
}
