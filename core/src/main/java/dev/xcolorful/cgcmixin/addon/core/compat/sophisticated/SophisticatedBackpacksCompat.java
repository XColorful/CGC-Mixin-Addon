package dev.xcolorful.cgcmixin.addon.core.compat.sophisticated;

import dev.xcolorful.cgcmixin.addon.CgcmAddon;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.minecraft.capability.IInventoryCapability;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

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

    private static final String MOD_ID = "sophisticatedbackpacks";

    private static volatile @Nullable SophisticatedBackpacksCompatBackend backend;
    private static volatile Boolean supported;
    private static volatile boolean broken;

    private SophisticatedBackpacksCompat() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerBackend(SophisticatedBackpacksCompatBackend backend) {
        SophisticatedBackpacksCompat.backend = backend;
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
            SophisticatedBackpacksCompatBackend current = backend;
            if (current == null) {
                resolved = false;
            } else {
                try {
                    resolved = current.isAvailable();
                } catch (LinkageError error) {
                    CgcmAddon.LOGGER.warn("[cgcmaddon] Sophisticated Backpacks API structure not supported; integration disabled",
                            error);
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
        return isInstalled() && isSupported() && !broken;
    }

    /**
     * 只读遍历玩家携带的精妙背包物品栏；读取失败时安全降级。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean visitInventoryBackpacks(Player player, Predicate<IInventoryCapability> visitor) {
        if (player == null || visitor == null || !isUsable()) return false;
        SophisticatedBackpacksCompatBackend current = backend;
        if (current == null) return false;
        try {
            return current.visitInventoryBackpacks(player, visitor);
        } catch (LinkageError | RuntimeException error) {
            CgcmAddon.LOGGER.warn("[cgcmaddon] Sophisticated Backpacks read failed; skipping source", error);
            return false;
        }
    }

    /**
     * 变更遍历玩家携带的精妙背包物品栏；失败向上抛出，由调用方保留已确认数量并停止请求。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean mutateInventoryBackpacks(Player player, Predicate<IInventoryCapability> visitor) {
        if (player == null || visitor == null || !isUsable()) return false;
        SophisticatedBackpacksCompatBackend current = backend;
        if (current == null) return false;
        try {
            return current.mutateInventoryBackpacks(player, visitor);
        } catch (LinkageError error) {
            broken = true;
            CgcmAddon.LOGGER.warn("[cgcmaddon] Sophisticated Backpacks mutation failed; stopping request", error);
            throw error;
        } catch (RuntimeException error) {
            CgcmAddon.LOGGER.warn("[cgcmaddon] Sophisticated Backpacks mutation failed; stopping request", error);
            throw error;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static List<ItemStack> collectInventoryStacks(Player player) {
        List<ItemStack> stacks = new ArrayList<>();
        visitInventoryBackpacks(player, handler -> {
            for (int slot = 0; slot < handler.getContainerSize(); slot++) {
                ItemStack item = handler.getItemReadOnly(slot);
                if (!item.isEmpty()) stacks.add(item.copy());
            }
            return false;
        });
        return stacks;
    }
}
