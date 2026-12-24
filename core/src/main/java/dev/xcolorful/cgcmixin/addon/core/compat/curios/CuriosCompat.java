package dev.xcolorful.cgcmixin.addon.core.compat.curios;

import dev.xcolorful.cgcmixin.addon.CgcmAddon;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.minecraft.capability.IInventoryCapability;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.Nullable;

import java.util.function.Predicate;

/**
 * Curios 5.x 兼容边界，编译期依赖 Curios API，直接调用其公开接口。
 * 通过 LinkageError 熔断保证未安装或 API 不兼容时仅禁用 Curios 弹药来源。
 */
@NeedHumanReview
@PureAiGenerated
public final class CuriosCompat {

    private static final String MOD_ID = "curios";

    private static volatile @Nullable CuriosCompatBackend backend;
    private static volatile Boolean supported;
    private static volatile boolean linkageBroken;

    private CuriosCompat() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerBackend(CuriosCompatBackend backend) {
        CuriosCompat.backend = backend;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isInstalled() {
        return CustomGun.getMcRegistry().isModLoaded(MOD_ID);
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
            CuriosCompatBackend current = backend;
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
        return isInstalled() && isSupported() && !linkageBroken;
    }

    /**
     * 只读遍历；链接失败时安全降级为不可用。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean visitHandlers(LivingEntity entity, Predicate<IInventoryCapability> visitor) {
        if (entity == null || visitor == null || !isUsable()) return false;
        CuriosCompatBackend current = backend;
        if (current == null) return false;
        try {
            return current.visitHandlers(entity, visitor);
        } catch (LinkageError error) {
            breakLinkage(error);
            return false;
        } catch (RuntimeException error) {
            CgcmAddon.LOGGER.warn("[cgcmaddon] Curios read failed; skipping Curios ammo source", error);
            return false;
        }
    }

    /**
     * 变更遍历；链接失败向上抛出，由调用方保留已确认数量并停止请求。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean mutateHandlers(LivingEntity entity, Predicate<IInventoryCapability> visitor) {
        if (entity == null || visitor == null || !isUsable()) return false;
        CuriosCompatBackend current = backend;
        if (current == null) return false;
        try {
            return current.visitHandlers(entity, visitor);
        } catch (LinkageError error) {
            breakLinkage(error);
            throw error;
        }
    }

    private static void breakLinkage(Throwable error) {
        if (!linkageBroken) {
            CgcmAddon.LOGGER.warn("[cgcmaddon] Curios API unavailable; Curios ammo source disabled for this session", error);
        }
        linkageBroken = true;
    }
}
