package dev.xcolorful.cgcmixin.addon.client.mixin.gui;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.client.feature.liberatedrefit.LiberatedRefitClientService;
import dev.xcolorful.cgcmixin.addon.client.feature.refit.ClientRefitExternalState;
import dev.xcolorful.cgcmixin.addon.client.feature.refit.RefitDisplayEntry;
import dev.xcolorful.cgcmixin.addon.client.gui.LiberatedAttachmentSlot;
import dev.xcolorful.cgcmixin.addon.core.feature.refit.RefitExternalCandidate;
import dev.xcolorful.cgcmixin.addon.core.network.message.refit.RefitExternalInstallPacket;
import dev.xcolorful.cgcmixin.addon.core.util.SendUtils;
import dev.xcolorful.customgun.client.animation.screen.RefitScreenTransformState;
import dev.xcolorful.customgun.client.api.minecraft.texture.CustomTexture;
import dev.xcolorful.customgun.client.api.sound.attachment.AttachmentSoundType;
import dev.xcolorful.customgun.client.gui.screen.GunRefitScreen;
import dev.xcolorful.customgun.client.gui.screen.NoBackgroundScreen;
import dev.xcolorful.customgun.client.gui.screen.refit.AttachmentCategorySlot;
import dev.xcolorful.customgun.client.gui.screen.refit.InventoryAttachmentSlot;
import dev.xcolorful.customgun.client.gui.screen.refit.RefitTurnPageButton;
import dev.xcolorful.customgun.client.gui.screen.refit.RefitUnloadButton;
import dev.xcolorful.customgun.client.sound.SoundPlayManager;
import dev.xcolorful.customgun.core.api.item.IAttachment;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.item.attachment.IAttachmentGetter;
import dev.xcolorful.customgun.core.network.message.shooter.C2SMessageShooterRefit_install;
import dev.xcolorful.customgun.core.network.message.shooter.C2SMessageShooterRefit_unload;
import dev.xcolorful.customgun.core.util.InventoryUtils;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

@NeedHumanReview
@PureAiGenerated
@Mixin(value = GunRefitScreen.class, remap = false)
public abstract class GunRefitScreenLiberateMixin extends NoBackgroundScreen {

    @Shadow private int currentPageIndex;
    @Shadow public abstract void resetScreen();

    protected GunRefitScreenLiberateMixin() {
        super(Component.empty());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "_onUnloadButtonPress", at = @At("HEAD"), cancellable = true)
    private void cgcmaddon$allowUnloadWhenInventoryFull(LocalPlayer localPlayer, Inventory inventory,
                                                        AttachmentCategorySlot button, CallbackInfo ci) {
        if (!LiberatedRefitClientService.isLiberated()) return;
        ItemStack attachmentItem = button.getAttachmentItem();
        if (attachmentItem.isEmpty()) return;

        SoundPlayManager.get().playerRefitSound(attachmentItem, localPlayer, AttachmentSoundType.UNINSTALL_SOUND);
        int selectSlot = InventoryUtils.getSelectedSlot(inventory);
        dev.xcolorful.customgun.core.util.SendUtils.sendMessageToServer(new C2SMessageShooterRefit_unload(selectSlot,
                RefitScreenTransformState.get().getCurrentTransformType()));
        ci.cancel();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Inject(method = "_addInventoryAttachmentButtons", at = @At("HEAD"), cancellable = true)
    private void cgcmaddon$addAttachmentButtons(LocalPlayer localPlayer, IGun iGun, ItemStack gunItem,
                                                CallbackInfo ci) {
        if (LiberatedRefitClientService.isLiberated()) {
            ci.cancel();
            this.cgcmaddon$addLiberatedButtons(localPlayer, iGun, gunItem);
            return;
        }

        List<RefitExternalCandidate> externalCandidates = ClientRefitExternalState.getCandidates();
        if (externalCandidates.isEmpty()) return;

        AttachmentCategory currentCategory = RefitScreenTransformState.get().getCurrentTransformType();
        if (currentCategory == AttachmentCategory.NONE) return;
        if (!iGun.isAttachmentEnabled(gunItem, currentCategory)) return;

        ci.cancel();
        this.cgcmaddon$addCombinedButtons(localPlayer, iGun, gunItem, currentCategory, externalCandidates);
    }

    private void cgcmaddon$addLiberatedButtons(LocalPlayer localPlayer, IGun iGun, ItemStack gunItem) {
        AttachmentCategory currentCategory = RefitScreenTransformState.get().getCurrentTransformType();
        if (currentCategory == AttachmentCategory.NONE) return;
        if (!iGun.isAttachmentEnabled(gunItem, currentCategory)) return;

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
            this.addRenderableWidget(new LiberatedAttachmentSlot(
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

    private void cgcmaddon$addCombinedButtons(LocalPlayer localPlayer, IGun iGun, ItemStack gunItem,
                                              AttachmentCategory currentCategory,
                                              List<RefitExternalCandidate> externalCandidates) {
        int startX = this.width - GunRefitScreen.screenXMargin
                - CustomTexture.SLOT.getWidth() * (AttachmentCategory.values().length - 2);
        int startY = GunRefitScreen.screenYMargin
                + CustomTexture.SLOT.getHeight()
                + (RefitUnloadButton.unloadButtonYMargin + CustomTexture.UNLOAD.getHeight() / 2 + RefitUnloadButton.unloadButtonYMargin)
                + CustomTexture.TURN_PAGE.getHeight() / 2;
        int currentX = startX + CustomTexture.SLOT.getWidth() * currentCategory.ordinal();
        int currentY = startY;

        Inventory inventory = localPlayer.getInventory();
        List<RefitDisplayEntry> entries = new ArrayList<>();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            @Nullable IAttachment iAttachment = IAttachmentGetter.fromItemStack(stack);
            if (iAttachment == null) continue;
            if (iAttachment.getAttachmentCategory(stack) != currentCategory) continue;
            if (!iGun.canInstallAttachment(gunItem, stack)) continue;
            entries.add(new RefitDisplayEntry(slot, null));
        }
        for (RefitExternalCandidate candidate : externalCandidates) {
            if (candidate.category() != currentCategory) continue;
            if (!iGun.canInstallAttachment(gunItem, candidate.displayAttachmentItem())) continue;
            entries.add(new RefitDisplayEntry(-1, candidate));
        }

        int pageSize = GunRefitScreen.INVENTORY_SLOT_COUNT;
        int lastPageEnd = this.currentPageIndex * pageSize;
        int currentPageEnd = lastPageEnd + pageSize;

        if (this.currentPageIndex > 0 && entries.size() <= lastPageEnd) {
            this.currentPageIndex = 0;
            this.resetScreen();
            return;
        }

        for (int index = Math.min(lastPageEnd, entries.size());
             index < Math.min(currentPageEnd, entries.size()); index++) {
            RefitDisplayEntry entry = entries.get(index);
            if (entry.isExternal()) {
                RefitExternalCandidate candidate = entry.external();
                this.addRenderableWidget(new LiberatedAttachmentSlot(
                        currentX, currentY, candidate.displayAttachmentItem(),
                        button -> this.cgcmaddon$sendExternalInstall(candidate, localPlayer, inventory, currentCategory)
                ));
            } else {
                int slotIndex = entry.playerSlot();
                this.addRenderableWidget(new InventoryAttachmentSlot(
                        currentX, currentY, slotIndex, inventory,
                        button -> this.cgcmaddon$sendPlayerInstall(slotIndex, localPlayer, inventory, currentCategory)
                ));
            }
            currentY += CustomTexture.SLOT.getHeight();
        }

        if (this.currentPageIndex > 0) {
            this.addRenderableWidget(new RefitTurnPageButton(currentX, startY - CustomTexture.TURN_PAGE.getHeight() / 2,
                    true, button -> {
                this.currentPageIndex--;
                this.resetScreen();
            }));
        }
        if (entries.size() > currentPageEnd) {
            this.addRenderableWidget(new RefitTurnPageButton(currentX, currentY, false, button -> {
                this.currentPageIndex++;
                this.resetScreen();
            }));
        }
    }

    private void cgcmaddon$sendPlayerInstall(int slotIndex, LocalPlayer localPlayer, Inventory inventory,
                                             AttachmentCategory category) {
        ItemStack attachmentItem = inventory.getItem(slotIndex);
        SoundPlayManager.get().playerRefitSound(attachmentItem, localPlayer, AttachmentSoundType.INSTALL_SOUND);
        int selectSlot = InventoryUtils.getSelectedSlot(inventory);
        dev.xcolorful.customgun.core.util.SendUtils.sendMessageToServer(new C2SMessageShooterRefit_install(slotIndex, selectSlot, category));
    }

    private void cgcmaddon$sendExternalInstall(RefitExternalCandidate candidate, LocalPlayer localPlayer,
                                               Inventory inventory, AttachmentCategory category) {
        SoundPlayManager.get().playerRefitSound(candidate.displayAttachmentItem(), localPlayer, AttachmentSoundType.INSTALL_SOUND);
        int selectSlot = InventoryUtils.getSelectedSlot(inventory);
        SendUtils.sendMessageToServer(new RefitExternalInstallPacket(
                candidate.attachmentLocation(),
                category,
                candidate.locator().kind(),
                candidate.locator().ordinal(),
                candidate.locator().key(),
                candidate.locator().slot(),
                selectSlot
        ));
    }
}
