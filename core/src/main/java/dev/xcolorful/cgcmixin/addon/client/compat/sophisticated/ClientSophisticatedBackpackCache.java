package dev.xcolorful.cgcmixin.addon.client.compat.sophisticated;

import dev.xcolorful.cgcmixin.addon.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.api.annotation.PureAiGenerated;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

/**
 * 客户端保存服务端同步来的携带精妙背包内容快照，用于 HUD 与射击前弹药判定。
 */
@PureAiGenerated
@NeedHumanReview
public final class ClientSophisticatedBackpackCache {

    private static volatile boolean initialized;
    private static volatile List<ItemStack> stacks = List.of();

    private ClientSophisticatedBackpackCache() {
    }

    @PureAiGenerated
    @NeedHumanReview
    public static void apply(List<ItemStack> received) {
        List<ItemStack> copies = new ArrayList<>(received.size());
        for (ItemStack stack : received) {
            if (stack != null && !stack.isEmpty()) copies.add(stack.copy());
        }
        stacks = List.copyOf(copies);
        initialized = true;
    }

    @PureAiGenerated
    @NeedHumanReview
    public static void reset() {
        stacks = List.of();
        initialized = false;
    }

    @PureAiGenerated
    @NeedHumanReview
    public static boolean isInitialized() {
        return initialized;
    }

    @PureAiGenerated
    @NeedHumanReview
    public static List<ItemStack> getStacks() {
        return stacks;
    }
}
