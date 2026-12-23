package dev.xcolorful.cgcmixin.addon.core.compat.curios;

import com.mojang.logging.LogUtils;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.items.IItemHandlerModifiable;
import org.slf4j.Logger;

import java.util.function.Predicate;

/**
 * Curios 5.x 兼容边界，编译期依赖 Curios API，直接调用其公开接口。
 * 通过 LinkageError 熔断保证未安装或 API 不兼容时仅禁用 Curios 弹药来源。
 */
@NeedHumanReview
@PureAiGenerated
public final class CuriosCompat {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String MOD_ID = "curios";

    private static volatile Boolean supported;
    private static volatile boolean linkageBroken;

    private CuriosCompat() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isInstalled() {
        ModList modList = ModList.get();
        return modList != null && modList.isLoaded(MOD_ID);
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
            try {
                resolved = CuriosCompatInner.isAvailable();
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
        return isInstalled() && isSupported() && !linkageBroken;
    }

    /**
     * 只读遍历；链接失败时安全降级为不可用。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean visitHandlers(LivingEntity entity, Predicate<IItemHandlerModifiable> visitor) {
        if (entity == null || visitor == null || !isUsable()) return false;
        try {
            return CuriosCompatInner.visitHandlers(entity, visitor);
        } catch (LinkageError error) {
            breakLinkage(error);
            return false;
        } catch (RuntimeException error) {
            LOGGER.warn("[cgcmaddon] Curios read failed; skipping Curios ammo source", error);
            return false;
        }
    }

    /**
     * 变更遍历；链接失败向上抛出，由调用方保留已确认数量并停止请求。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean mutateHandlers(LivingEntity entity, Predicate<IItemHandlerModifiable> visitor) {
        if (entity == null || visitor == null || !isUsable()) return false;
        try {
            return CuriosCompatInner.visitHandlers(entity, visitor);
        } catch (LinkageError error) {
            breakLinkage(error);
            throw error;
        }
    }

    private static void breakLinkage(Throwable error) {
        if (!linkageBroken) {
            LOGGER.warn("[cgcmaddon] Curios API unavailable; Curios ammo source disabled for this session", error);
        }
        linkageBroken = true;
    }
}
