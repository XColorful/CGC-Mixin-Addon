package dev.xcolorful.cgcmixin.addon.client.mixin.gui;

import dev.xcolorful.cgcmixin.addon.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.client.feature.liberatedrefit.LiberatedRefitClientService;
import dev.xcolorful.customgun.client.animation.screen.RefitScreenTransformState;
import dev.xcolorful.customgun.client.api.minecraft.texture.CustomTexture;
import dev.xcolorful.customgun.client.gui.screen.GunRefitScreen;
import dev.xcolorful.customgun.client.gui.screen.NoBackgroundScreen;
import dev.xcolorful.customgun.client.gui.screen.refit.RefitTurnPageButton;
import dev.xcolorful.customgun.client.gui.screen.refit.RefitUnloadButton;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@PureAiGenerated
@NeedHumanReview
@Mixin(value = GunRefitScreen.class, remap = false)
public abstract class GunRefitScreenLiberateMixin extends NoBackgroundScreen {

    @Shadow private int currentPageIndex;
    @Shadow public abstract void resetScreen();

    protected GunRefitScreenLiberateMixin() {
        super(Component.empty());
    }

    @PureAiGenerated
    @NeedHumanReview
    @Inject(method = "_addInventoryAttachmentButtons", at = @At("HEAD"), cancellable = true)
    private void cgcmaddon$addLiberatedAttachmentButtons(LocalPlayer localPlayer, IGun iGun, ItemStack gunItem,
                                                         CallbackInfo ci) {
        if (!LiberatedRefitClientService.isLiberated()) return;

        AttachmentCategory currentCategory = RefitScreenTransformState.get().getCurrentTransformType();
        if (currentCategory == AttachmentCategory.NONE) return;
        if (!iGun.isAttachmentEnabled(gunItem, currentCategory)) return;

        ci.cancel();

        int startX = this.width - GunRefitScreen.screenXMargin
                - CustomTexture.SLOT.getWidth() * (AttachmentCategory.values().length - 2);
        int startY = GunRefitScreen.screenYMargin
                + CustomTexture.SLOT.getHeight()
                + (RefitUnloadButton.unloadButtonYMargin + CustomTexture.UNLOAD.getHeight() / 2 + RefitUnloadButton.unloadButtonYMargin)
                + CustomTexture.TURN_PAGE.getHeight() / 2;
        int currentX = startX + CustomTexture.SLOT.getWidth() * currentCategory.ordinal();
        int currentY = startY;

        List<ItemStack> candidates = LiberatedRefitClientService.getCandidates(iGun, gunItem, currentCategory);
        int pageSize = GunRefitScreen.INVENTORY_SLOT_COUNT;
        int lastPageEnd = this.currentPageIndex * pageSize;
        int currentPageEnd = lastPageEnd + pageSize;

        if (this.currentPageIndex > 0 && candidates.size() <= lastPageEnd) {
            this.currentPageIndex = 0;
            this.resetScreen();
            return;
        }

        Inventory inventory = localPlayer.getInventory();
        for (int index = Math.min(lastPageEnd, candidates.size());
             index < Math.min(currentPageEnd, candidates.size()); index++) {
            ItemStack candidate = candidates.get(index);
            this.addRenderableWidget(new dev.xcolorful.cgcmixin.addon.client.gui.LiberatedAttachmentSlot(
                    currentX, currentY, candidate,
                    button -> LiberatedRefitClientService.onCandidatePressed(candidate, inventory, currentCategory)
            ));
            currentY += CustomTexture.SLOT.getHeight();
        }

        if (this.currentPageIndex > 0) {
            this.addRenderableWidget(new RefitTurnPageButton(currentX, startY - CustomTexture.TURN_PAGE.getHeight() / 2,
                    true, button -> {
                this.currentPageIndex--;
                this.resetScreen();
            }));
        }
        if (candidates.size() > currentPageEnd) {
            this.addRenderableWidget(new RefitTurnPageButton(currentX, currentY, false, button -> {
                this.currentPageIndex++;
                this.resetScreen();
            }));
        }
    }
}
