package dev.xcolorful.cgcmixin.addon.core.event;

import dev.xcolorful.cgcmixin.addon.CgcmAddon;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.compat.sophisticated.SophisticatedBackpacksCompat;
import dev.xcolorful.cgcmixin.addon.core.network.CgcmNetwork;
import dev.xcolorful.cgcmixin.addon.core.network.SophisticatedBackpackSyncPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 每 10 tick 检查一次携带的精妙背包内容，有变化时同步快照给客户端。
 */
@NeedHumanReview(todo = "所有事件能复用CGC封装的就用CGC的注册CoreEventHandlers/ClientEventHandlers监听流程，否则在forge侧挂监听，调用core的类")
@PureAiGenerated
@Mod.EventBusSubscriber(modid = CgcmAddon.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class SophisticatedBackpackSyncEvents {

    private static final int SYNC_INTERVAL_TICKS = 10;
    private static final Map<UUID, Integer> TICK_COUNTERS = new HashMap<>();
    private static final Map<UUID, List<ItemStack>> LAST_SNAPSHOTS = new HashMap<>();

    private SophisticatedBackpackSyncEvents() {
    }

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (!(event.player instanceof ServerPlayer player)) return;
        if (!SophisticatedBackpacksCompat.isUsable()) return;

        int counter = TICK_COUNTERS.merge(player.getUUID(), 1, Integer::sum);
        if (counter % SYNC_INTERVAL_TICKS != 0) return;

        List<ItemStack> current = SophisticatedBackpacksCompat.collectInventoryStacks(player);
        List<ItemStack> previous = LAST_SNAPSHOTS.get(player.getUUID());
        if (sameStacks(previous, current)) return;

        List<ItemStack> copies = new ArrayList<>(current.size());
        for (ItemStack stack : current) copies.add(stack.copy());
        LAST_SNAPSHOTS.put(player.getUUID(), copies);
        CgcmNetwork.sendToClient(player, new SophisticatedBackpackSyncPacket(copies));
    }

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        UUID uuid = event.getEntity().getUUID();
        TICK_COUNTERS.remove(uuid);
        LAST_SNAPSHOTS.remove(uuid);
    }

    private static boolean sameStacks(List<ItemStack> first, List<ItemStack> second) {
        if (first == null) return false;
        if (first.size() != second.size()) return false;
        for (int index = 0; index < first.size(); index++) {
            if (!ItemStack.matches(first.get(index), second.get(index))) return false;
        }
        return true;
    }
}
