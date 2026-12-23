package dev.xcolorful.cgcmixin.addon.client.compat.sophisticated;

import com.mojang.logging.LogUtils;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.client.config.CgcmClientConfig;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraftforge.client.event.ContainerScreenEvent;
import net.minecraftforge.fml.ModList;
import org.slf4j.Logger;

/**
 * 精妙存储 / 精妙背包界面的相关物品高亮，编译期依赖 Sophisticated Core 界面 API。
 */
@NeedHumanReview
@PureAiGenerated
public final class SophisticatedStorageClientCompat {

    private static final Logger LOGGER = LogUtils.getLogger();

    private static volatile Boolean supported;
    private static volatile boolean broken;

    private SophisticatedStorageClientCompat() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isLoaded() {
        ModList modList = ModList.get();
        return modList != null
                && (modList.isLoaded("sophisticatedbackpacks") || modList.isLoaded("sophisticatedstorage"));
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
            try {
                resolved = SophisticatedStorageClientCompatInner.isAvailable();
            } catch (LinkageError error) {
                breakLinkage(error);
                resolved = false;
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
        try {
            return SophisticatedStorageClientCompatInner.isStorageScreen(screen);
        } catch (LinkageError error) {
            breakLinkage(error);
            return false;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void renderItemRelations(ContainerScreenEvent.Render.Foreground event) {
        if (!isUsable() || !CgcmClientConfig.showItemRelationInSophisticatedStorage()) return;
        try {
            SophisticatedStorageClientCompatInner.renderItemRelations(event);
        } catch (LinkageError error) {
            breakLinkage(error);
        }
    }

    private static void breakLinkage(LinkageError error) {
        if (!broken) {
            LOGGER.warn("[cgcmaddon] Sophisticated Core UI API unavailable; storage highlighting disabled", error);
        }
        broken = true;
    }
}
