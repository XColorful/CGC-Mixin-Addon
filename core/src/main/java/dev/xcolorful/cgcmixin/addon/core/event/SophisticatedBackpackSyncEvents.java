package dev.xcolorful.cgcmixin.addon.core.event;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.compat.sophisticated.SophisticatedBackpacksCompat;
import dev.xcolorful.cgcmixin.addon.core.network.message.backpack.SophisticatedBackpackSyncPacket;
import dev.xcolorful.cgcmixin.addon.core.util.SendUtils;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import dev.xcolorful.customgun.core.api.event.IServerPlayerTickEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * 每 10 tick 检查一次携带的精妙背包内容，有变化时同步快照给客户端。
 */
@NeedHumanReview
@PureAiGenerated
public final class SophisticatedBackpackSyncEvents implements IEventHandler {

    private static final SophisticatedBackpackSyncEvents INSTANCE = new SophisticatedBackpackSyncEvents();
    private static final int SYNC_INTERVAL_TICKS = 10;
    private static final Map<UUID, Integer> TICK_COUNTERS = new HashMap<>();
    private static final Map<UUID, List<ItemStack>> LAST_SNAPSHOTS = new HashMap<>();

    private SophisticatedBackpackSyncEvents() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static SophisticatedBackpackSyncEvents get() {
        return INSTANCE;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getEventHandlerName() {
        return this.getClass().getName();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handleEvent(EventType eventType, IEvent event) {
        switch (eventType) {
            case SERVER_PLAYER_TICK_EVENT -> onPlayerTick((IServerPlayerTickEvent) event);
            default -> onReceiveWrongEvent(eventType);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onPlayerTick(IServerPlayerTickEvent event) {
        if (!(event.getPlayer() instanceof ServerPlayer player)) return;
        if (!SophisticatedBackpacksCompat.isUsable()) return;

        int counter = TICK_COUNTERS.merge(player.getUUID(), 1, Integer::sum);
        if (counter % SYNC_INTERVAL_TICKS != 0) return;

        List<ItemStack> current = SophisticatedBackpacksCompat.collectInventoryStacks(player);
        List<ItemStack> previous = LAST_SNAPSHOTS.get(player.getUUID());
        if (sameStacks(previous, current)) return;

        List<ItemStack> copies = new ArrayList<>(current.size());
        for (ItemStack item : current) copies.add(item.copy());
        LAST_SNAPSHOTS.put(player.getUUID(), copies);
        SendUtils.sendMessageToPlayer(player, new SophisticatedBackpackSyncPacket(copies));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onPlayerLoggedOut(UUID uuid) {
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
