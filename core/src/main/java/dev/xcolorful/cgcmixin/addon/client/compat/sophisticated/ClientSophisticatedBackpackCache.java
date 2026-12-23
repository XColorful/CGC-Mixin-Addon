package dev.xcolorful.cgcmixin.addon.client.compat.sophisticated;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * 客户端保存服务端同步来的携带精妙背包内容快照，用于 HUD 与射击前弹药判定。
 */
@NeedHumanReview
@PureAiGenerated
public final class ClientSophisticatedBackpackCache {

    private static volatile boolean initialized;
    private static volatile List<ItemStack> stacks = List.of();

    private ClientSophisticatedBackpackCache() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void apply(List<ItemStack> received) {
        List<ItemStack> copies = new ArrayList<>(received.size());
        for (ItemStack stack : received) {
            if (stack != null && !stack.isEmpty()) copies.add(stack.copy());
        }
        stacks = List.copyOf(copies);
        initialized = true;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reset() {
        stacks = List.of();
        initialized = false;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isInitialized() {
        return initialized;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static List<ItemStack> getStacks() {
        return stacks;
    }
}
