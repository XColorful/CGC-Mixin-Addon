package dev.xcolorful.cgcmixin.addon.core.compat.sophisticated;

import com.mojang.logging.LogUtils;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.items.IItemHandler;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * 精妙背包（Sophisticated Backpacks）兼容边界，编译期依赖其普通背包 API。
 * 未安装、API 不兼容或链接失败时仅禁用精妙兼容。
 */
@NeedHumanReview
@PureAiGenerated
public final class SophisticatedBackpacksCompat {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String MOD_ID = "sophisticatedbackpacks";

    private static volatile Boolean supported;
    private static volatile boolean broken;

    private SophisticatedBackpacksCompat() {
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
                resolved = SophisticatedBackpacksCompatInner.isAvailable();
            } catch (LinkageError error) {
                LOGGER.warn("[cgcmaddon] Sophisticated Backpacks API structure not supported; integration disabled",
                        error);
                resolved = false;
            }
        }
        supported = resolved;
        return resolved;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isUsable() {
        return isInstalled() && isSupported() && !broken;
    }

    /**
     * 只读遍历玩家携带的精妙背包物品栏；读取失败时安全降级。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean visitInventoryBackpacks(Player player, Predicate<IItemHandler> visitor) {
        if (player == null || visitor == null || !isUsable()) return false;
        try {
            return SophisticatedBackpacksCompatInner.visitInventoryBackpacks(player, visitor);
        } catch (LinkageError | RuntimeException error) {
            LOGGER.warn("[cgcmaddon] Sophisticated Backpacks read failed; skipping source", error);
            return false;
        }
    }

    /**
     * 变更遍历玩家携带的精妙背包物品栏；失败向上抛出，由调用方保留已确认数量并停止请求。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean mutateInventoryBackpacks(Player player, Predicate<IItemHandler> visitor) {
        if (player == null || visitor == null || !isUsable()) return false;
        try {
            return SophisticatedBackpacksCompatInner.mutateInventoryBackpacks(player, visitor);
        } catch (LinkageError error) {
            broken = true;
            LOGGER.warn("[cgcmaddon] Sophisticated Backpacks mutation failed; stopping request", error);
            throw error;
        } catch (RuntimeException error) {
            LOGGER.warn("[cgcmaddon] Sophisticated Backpacks mutation failed; stopping request", error);
            throw error;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static List<ItemStack> collectInventoryStacks(Player player) {
        List<ItemStack> stacks = new ArrayList<>();
        visitInventoryBackpacks(player, handler -> {
            for (int slot = 0; slot < handler.getSlots(); slot++) {
                ItemStack stack = handler.getStackInSlot(slot);
                if (!stack.isEmpty()) stacks.add(stack.copy());
            }
            return false;
        });
        return stacks;
    }
}
