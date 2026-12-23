package dev.xcolorful.cgcmixin.addon.core.compat.createstorage;

import com.mojang.logging.LogUtils;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.items.IItemHandler;
import org.slf4j.Logger;

import java.util.function.Predicate;

/**
 * Create Storage（fxntstorage）兼容边界，编译期依赖 fxntstorage 背包 API。
 * 仅支持 1.2.7，未安装、版本不符或链接失败时禁用整个兼容。
 */
@NeedHumanReview
@PureAiGenerated
public final class CreateStorageCompat {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String MOD_ID = "fxntstorage";
    private static final String SUPPORTED_VERSION = "1.2.7";

    private static volatile Boolean supported;
    private static volatile boolean broken;

    private CreateStorageCompat() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isInstalled() {
        ModList modList = ModList.get();
        return modList != null && modList.isLoaded(MOD_ID);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isVersionSupported() {
        ModList modList = ModList.get();
        if (modList == null) return false;
        return modList.getModContainerById(MOD_ID)
                .map(container -> SUPPORTED_VERSION.equals(container.getModInfo().getVersion().toString()))
                .orElse(false);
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
                resolved = CreateStorageCompatInner.isAvailable();
            } catch (LinkageError error) {
                LOGGER.warn("[cgcmaddon] Create Storage API structure not supported; integration disabled", error);
                resolved = false;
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
    public static boolean visitBackpacks(Player player, Predicate<IItemHandler> visitor) {
        if (player == null || visitor == null || !isUsable()) return false;
        try {
            return CreateStorageCompatInner.visit(player, visitor, false);
        } catch (LinkageError | RuntimeException error) {
            LOGGER.warn("[cgcmaddon] Create Storage backpack read failed; skipping source", error);
            return false;
        }
    }

    /**
     * 变更遍历；失败向上抛出，由调用方保留已确认数量并停止请求。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean mutateBackpacks(Player player, Predicate<IItemHandler> visitor) {
        if (player == null || visitor == null || !isUsable()) return false;
        try {
            return CreateStorageCompatInner.visit(player, visitor, true);
        } catch (LinkageError error) {
            broken = true;
            LOGGER.warn("[cgcmaddon] Create Storage backpack mutation failed; stopping request", error);
            throw error;
        } catch (RuntimeException error) {
            LOGGER.warn("[cgcmaddon] Create Storage backpack mutation failed; stopping request", error);
            throw error;
        }
    }
}
