package dev.xcolorful.cgcmixin.addon.client.compat.sophisticated;

import dev.xcolorful.cgcmixin.addon.CgcmAddon;
import dev.xcolorful.cgcmixin.addon.client.config.CgcmClientConfig;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.CustomGun;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.jetbrains.annotations.Nullable;

/**
 * 精妙存储 / 精妙背包界面的相关物品高亮，编译期依赖 Sophisticated Core 界面 API。
 */
@NeedHumanReview
@PureAiGenerated
public final class SophisticatedStorageClientCompat {

    private static volatile @Nullable SophisticatedStorageClientBackend backend;
    private static volatile Boolean supported;
    private static volatile boolean broken;

    private SophisticatedStorageClientCompat() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerBackend(SophisticatedStorageClientBackend backend) {
        SophisticatedStorageClientCompat.backend = backend;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isLoaded() {
        return CustomGun.getMcRegistry().isModLoaded("sophisticatedbackpacks")
                || CustomGun.getMcRegistry().isModLoaded("sophisticatedstorage");
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isSupported() {
        Boolean cached = supported;
        if (cached != null) return cached;
        boolean resolved;
        if (!isLoaded()) {
            resolved = false;
        } else {
            SophisticatedStorageClientBackend current = backend;
            if (current == null) {
                resolved = false;
            } else {
                try {
                    resolved = current.isAvailable();
                } catch (LinkageError error) {
                    breakLinkage(error);
                    resolved = false;
                }
            }
        }
        supported = resolved;
        return resolved;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isUsable() {
        return isLoaded() && isSupported() && !broken;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isStorageScreen(AbstractContainerScreen<?> screen) {
        if (screen == null || !isUsable()) return false;
        SophisticatedStorageClientBackend current = backend;
        if (current == null) return false;
        try {
            return current.isStorageScreen(screen);
        } catch (LinkageError error) {
            breakLinkage(error);
            return false;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void renderItemRelations(AbstractContainerScreen<?> screen, GuiGraphics graphics) {
        if (screen == null || graphics == null || !isUsable()
                || !CgcmClientConfig.showItemRelationInSophisticatedStorage()) {
            return;
        }
        SophisticatedStorageClientBackend current = backend;
        if (current == null) return;
        try {
            current.renderItemRelations(screen, graphics);
        } catch (LinkageError error) {
            breakLinkage(error);
        }
    }

    private static void breakLinkage(LinkageError error) {
        if (!broken) {
            CgcmAddon.LOGGER.warn("[cgcmaddon] Sophisticated Core UI API unavailable; storage highlighting disabled", error);
        }
        broken = true;
    }
}
