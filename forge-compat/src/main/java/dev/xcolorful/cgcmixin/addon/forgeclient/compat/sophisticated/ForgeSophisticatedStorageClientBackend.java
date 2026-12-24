package dev.xcolorful.cgcmixin.addon.forgeclient.compat.sophisticated;

import dev.xcolorful.cgcmixin.addon.client.compat.sophisticated.SophisticatedStorageClientBackend;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;

@NeedHumanReview
@PureAiGenerated
public class ForgeSophisticatedStorageClientBackend implements SophisticatedStorageClientBackend {

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean isAvailable() {
        return ForgeSophisticatedStorageClientInner.isAvailable();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean isStorageScreen(AbstractContainerScreen<?> screen) {
        return ForgeSophisticatedStorageClientInner.isStorageScreen(screen);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void renderItemRelations(AbstractContainerScreen<?> screen, GuiGraphics graphics) {
        ForgeSophisticatedStorageClientInner.renderItemRelations(screen, graphics);
    }
}
