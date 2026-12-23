package dev.xcolorful.cgcmixin.addon.core.compat.sophisticated;

import com.mojang.logging.LogUtils;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.items.IItemHandler;
import net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.IBackpackWrapper;
import net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackContext;
import net.p3pp3rf1y.sophisticatedbackpacks.util.PlayerInventoryProvider;
import net.p3pp3rf1y.sophisticatedcore.inventory.InventoryHandler;
import org.slf4j.Logger;

import java.util.function.Predicate;

/**
 * 唯一直接链接 Sophisticated Backpacks 普通背包 API 的类。
 */
@NeedHumanReview
@PureAiGenerated
final class SophisticatedBackpacksCompatInner {

    private static final Logger LOGGER = LogUtils.getLogger();

    private SophisticatedBackpacksCompatInner() {
    }

    @NeedHumanReview
    @PureAiGenerated
    static boolean isAvailable() {
        return PlayerInventoryProvider.class != null
                && BackpackContext.Item.class != null
                && IBackpackWrapper.class != null
                && InventoryHandler.class != null;
    }

    @NeedHumanReview
    @PureAiGenerated
    static boolean visitInventoryBackpacks(Player player, Predicate<IItemHandler> visitor) {
        boolean[] stopped = {false};
        PlayerInventoryProvider.get().runOnBackpacks(player, (backpack, handlerName, identifier, slot) -> {
            BackpackContext.Item context = new BackpackContext.Item(handlerName, identifier, slot);
            if (!context.canInteractWith(player)) return false;
            IBackpackWrapper wrapper = context.getBackpackWrapper(player);
            if (wrapper == IBackpackWrapper.Noop.INSTANCE) return false;
            InventoryHandler handler = wrapper.getInventoryHandler();
            if (visitor.test(handler)) {
                stopped[0] = true;
                return true;
            }
            return false;
        });
        return stopped[0];
    }

    @NeedHumanReview
    @PureAiGenerated
    static boolean mutateInventoryBackpacks(Player player, Predicate<IItemHandler> visitor) {
        boolean[] stopped = {false};
        PlayerInventoryProvider.get().runOnBackpacks(player, (backpack, handlerName, identifier, slot) -> {
            BackpackContext.Item context = new BackpackContext.Item(handlerName, identifier, slot);
            if (!context.canInteractWith(player)) return false;
            IBackpackWrapper wrapper = context.getBackpackWrapper(player);
            if (wrapper == IBackpackWrapper.Noop.INSTANCE) return false;
            InventoryHandler handler = wrapper.getInventoryHandler();
            boolean stop = false;
            Throwable failure = null;
            try {
                stop = visitor.test(handler);
            } catch (LinkageError | RuntimeException visitorFailure) {
                failure = visitorFailure;
            } finally {
                try {
                    handler.saveInventory();
                    player.getInventory().setChanged();
                    if (player.containerMenu != null) player.containerMenu.broadcastChanges();
                } catch (RuntimeException finalizationFailure) {
                    if (failure == null) failure = finalizationFailure;
                    else LOGGER.warn("[cgcmaddon] Sophisticated backpack write-back failed after visitor failure",
                            finalizationFailure);
                }
            }
            if (failure instanceof LinkageError error) throw error;
            if (failure instanceof RuntimeException runtime) throw runtime;
            if (stop) stopped[0] = true;
            return stop;
        });
        return stopped[0];
    }
}
