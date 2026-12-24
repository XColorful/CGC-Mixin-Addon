package dev.xcolorful.cgcmixin.addon.core.network.message.player;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.feature.ammoboxcollect.AmmoBoxCollectService;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

import java.util.function.Consumer;

/**
 * 弹药盒批量收集请求：携带弹药盒所在槽位索引。
 */
@NeedHumanReview
@PureAiGenerated
public record AmmoBoxCollectPacket(int index) implements IMessage<AmmoBoxCollectPacket> {

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void encode(FriendlyByteBuf buffer) {
        var message = this;
        buffer.writeVarInt(message.index);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static AmmoBoxCollectPacket decode(FriendlyByteBuf buffer) {
        return new AmmoBoxCollectPacket(buffer.readVarInt());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        var message = this;
        if (context.direction() == MessageDirection.CLIENT_TO_SERVER) {
            handler.accept(() -> {
                if (!(context.sender() instanceof ServerPlayer player)) return;
                AmmoBoxCollectService.collect(player, message.index);
            });
        }
    }
}
