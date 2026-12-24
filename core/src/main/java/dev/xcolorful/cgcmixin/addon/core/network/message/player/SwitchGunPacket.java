package dev.xcolorful.cgcmixin.addon.core.network.message.player;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import dev.xcolorful.customgun.core.util.InventoryUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.function.Consumer;

/**
 * 快速切枪请求：服务端将目标槽位与当前选中槽位交换，不改变选中槽位。
 */
@NeedHumanReview
@PureAiGenerated
public record SwitchGunPacket(int slot) implements IMessage<SwitchGunPacket> {

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void encode(FriendlyByteBuf buffer) {
        var message = this;
        buffer.writeVarInt(message.slot);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static SwitchGunPacket decode(FriendlyByteBuf buffer) {
        return new SwitchGunPacket(buffer.readVarInt());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        var message = this;
        if (context.direction() == MessageDirection.CLIENT_TO_SERVER) {
            handler.accept(() -> {
                if (!(context.sender() instanceof ServerPlayer player)) return;
                Inventory inventory = player.getInventory();
                int targetSlot = message.slot;
                if (targetSlot < 0 || targetSlot >= inventory.getContainerSize()) return;
                int selectedSlot = InventoryUtils.getSelectedSlot(inventory);
                if (targetSlot == selectedSlot) return;

                ItemStack targetItem = inventory.getItem(targetSlot).copy();
                inventory.setItem(targetSlot, player.getMainHandItem());
                inventory.setItem(selectedSlot, targetItem);
            });
        }
    }
}
