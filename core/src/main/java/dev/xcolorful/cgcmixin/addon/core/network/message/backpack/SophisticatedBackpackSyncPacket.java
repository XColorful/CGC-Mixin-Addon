package dev.xcolorful.cgcmixin.addon.core.network.message.backpack;

import dev.xcolorful.cgcmixin.addon.client.compat.sophisticated.ClientSophisticatedBackpackCache;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.common.McSide;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import dev.xcolorful.customgun.core.util.NetworkUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * 服务端向客户端同步玩家携带的精妙背包内容快照。
 */
@NeedHumanReview
@PureAiGenerated
public record SophisticatedBackpackSyncPacket(List<ItemStack> stacks) implements IMessage<SophisticatedBackpackSyncPacket> {

    private static final int MAX_STACKS = 1024;

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void encode(FriendlyByteBuf buffer) {
        var message = this;
        int size = Math.min(MAX_STACKS, message.stacks.size());
        buffer.writeVarInt(size);
        for (int index = 0; index < size; index++) {
            ItemStack item = message.stacks.get(index);
            NetworkUtils.writeItem(buffer, item);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static SophisticatedBackpackSyncPacket decode(FriendlyByteBuf buffer) {
        int size = Math.min(MAX_STACKS, buffer.readVarInt());
        List<ItemStack> items = new ArrayList<>(size);
        for (int index = 0; index < size; index++) {
            ItemStack item = NetworkUtils.readItem(buffer);
            if (!item.isEmpty()) items.add(item);
        }
        return new SophisticatedBackpackSyncPacket(items);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        var message = this;
        if (context.direction() == MessageDirection.SERVER_TO_CLIENT) {
            handler.accept(() -> CustomGun.getSideExecutor().executeOn(McSide.CLIENT, () -> () ->
                    ClientSophisticatedBackpackCache.apply(message.stacks)));
        }
    }
}
