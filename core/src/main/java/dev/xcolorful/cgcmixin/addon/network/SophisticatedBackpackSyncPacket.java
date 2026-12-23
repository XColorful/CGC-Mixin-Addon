package dev.xcolorful.cgcmixin.addon.network;

import dev.xcolorful.cgcmixin.addon.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.client.compat.sophisticated.ClientSophisticatedBackpackCache;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * 服务端向客户端同步玩家携带的精妙背包内容快照。
 */
@PureAiGenerated
@NeedHumanReview
public final class SophisticatedBackpackSyncPacket {

    private static final int MAX_STACKS = 1024;

    private final List<ItemStack> stacks;

    public SophisticatedBackpackSyncPacket(List<ItemStack> stacks) {
        this.stacks = stacks;
    }

    @PureAiGenerated
    @NeedHumanReview
    public static void encode(SophisticatedBackpackSyncPacket message, FriendlyByteBuf buffer) {
        int size = Math.min(MAX_STACKS, message.stacks.size());
        buffer.writeVarInt(size);
        for (int index = 0; index < size; index++) {
            ItemStack stack = message.stacks.get(index);
            buffer.writeNbt(stack.save(new CompoundTag()));
        }
    }

    @PureAiGenerated
    @NeedHumanReview
    public static SophisticatedBackpackSyncPacket decode(FriendlyByteBuf buffer) {
        int size = Math.min(MAX_STACKS, buffer.readVarInt());
        List<ItemStack> stacks = new ArrayList<>(size);
        for (int index = 0; index < size; index++) {
            CompoundTag tag = buffer.readNbt();
            if (tag != null) stacks.add(ItemStack.of(tag));
        }
        return new SophisticatedBackpackSyncPacket(stacks);
    }

    @PureAiGenerated
    @NeedHumanReview
    public static void handle(SophisticatedBackpackSyncPacket message, Supplier<NetworkEvent.Context> contextSupplier) {
        CgcmNetwork.handleClientbound(message, contextSupplier,
                () -> ClientSophisticatedBackpackCache.apply(message.stacks));
    }
}
