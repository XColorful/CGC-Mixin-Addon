package dev.xcolorful.cgcmixin.addon.core.network;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 快速切枪请求：服务端将目标槽位与当前选中槽位交换，不改变选中槽位。
 */
@NeedHumanReview(todo = {"简单的可以改record，并且网络包用CGC的IMessage",
        "模组内所有的inventory.selected都要改成CGC封装的InventoryUtils#getSelectedSlot"})
@PureAiGenerated
public final class SwitchGunPacket {

    private final int slot;

    public SwitchGunPacket(int slot) {
        this.slot = slot;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void encode(SwitchGunPacket message, FriendlyByteBuf buffer) {
        buffer.writeVarInt(message.slot);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static SwitchGunPacket decode(FriendlyByteBuf buffer) {
        return new SwitchGunPacket(buffer.readVarInt());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void handle(SwitchGunPacket message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) return;
            Inventory inventory = player.getInventory();
            int targetSlot = message.slot;
            if (targetSlot < 0 || targetSlot >= inventory.getContainerSize()) return;
            if (targetSlot == inventory.selected) return;

            ItemStack target = inventory.getItem(targetSlot).copy();
            inventory.setItem(targetSlot, player.getMainHandItem());
            inventory.setItem(inventory.selected, target);
        });
        context.setPacketHandled(true);
    }
}
