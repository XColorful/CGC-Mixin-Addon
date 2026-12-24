package dev.xcolorful.cgcmixin.addon.core.compat.createstorage;

import dev.xcolorful.cgcmixin.addon.CgcmAddon;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.minecraft.capability.IInventoryCapability;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

/**
 * Create Storage（fxntstorage）兼容边界，编译期依赖 fxntstorage 背包 API。
 * 仅支持 1.2.7，未安装、版本不符或链接失败时禁用整个兼容。
 */
@NeedHumanReview
@PureAiGenerated
public final class CreateStorageCompat {

    private static final String MOD_ID = "fxntstorage";

    private static volatile @Nullable CreateStorageCompatBackend backend;
    private static volatile Boolean supported;
    private static volatile boolean broken;

    private CreateStorageCompat() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerBackend(CreateStorageCompatBackend backend) {
        CreateStorageCompat.backend = backend;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isInstalled() {
        return CustomGun.getMcRegistry().isModLoaded(MOD_ID);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isVersionSupported() {
        CreateStorageCompatBackend current = backend;
        return current != null && current.isVersionSupported();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isSupported() {
        Boolean cached = supported;
        if (cached != null) return cached;
        boolean resolved;
        if (!isInstalled()) {
            resolved = false;
        } else {
            CreateStorageCompatBackend current = backend;
            if (current == null) {
                resolved = false;
            } else {
                try {
                    resolved = current.isAvailable();
                } catch (LinkageError error) {
                    CgcmAddon.LOGGER.warn("[cgcmaddon] Create Storage API structure not supported; integration disabled", error);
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
        return isInstalled() && isVersionSupported() && isSupported() && !broken;
    }

    /**
     * 只读遍历玩家物品栏与 Curios 槽位中的随身背包物品栏；读取失败时安全降级。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean visitBackpacks(Player player, Predicate<IInventoryCapability> visitor) {
        if (player == null || visitor == null || !isUsable()) return false;
        CreateStorageCompatBackend current = backend;
        if (current == null) return false;
        try {
            return current.visit(player, visitor, false);
        } catch (LinkageError | RuntimeException error) {
            CgcmAddon.LOGGER.warn("[cgcmaddon] Create Storage backpack read failed; skipping source", error);
            return false;
        }
    }

    /**
     * 变更遍历；失败向上抛出，由调用方保留已确认数量并停止请求。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean mutateBackpacks(Player player, Predicate<IInventoryCapability> visitor) {
        if (player == null || visitor == null || !isUsable()) return false;
        CreateStorageCompatBackend current = backend;
        if (current == null) return false;
        try {
            return current.visit(player, visitor, true);
        } catch (LinkageError error) {
            broken = true;
            CgcmAddon.LOGGER.warn("[cgcmaddon] Create Storage backpack mutation failed; stopping request", error);
            throw error;
        } catch (RuntimeException error) {
            CgcmAddon.LOGGER.warn("[cgcmaddon] Create Storage backpack mutation failed; stopping request", error);
            throw error;
        }
    }
}
