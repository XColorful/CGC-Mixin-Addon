package dev.xcolorful.cgcmixin.addon.core.network;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.feature.ammoboxcollect.AmmoBoxCollectService;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 弹药盒批量收集请求：携带弹药盒所在槽位索引。
 */
@NeedHumanReview(todo = "所有的网络包都不要直接在这个目录下，跟CGC一样在包名归类")
@PureAiGenerated
public final class AmmoBoxCollectPacket {

    private final int index;

    public AmmoBoxCollectPacket(int index) {
        this.index = index;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void encode(AmmoBoxCollectPacket message, FriendlyByteBuf buffer) {
        buffer.writeVarInt(message.index);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static AmmoBoxCollectPacket decode(FriendlyByteBuf buffer) {
        return new AmmoBoxCollectPacket(buffer.readVarInt());
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void handle(AmmoBoxCollectPacket message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null) return;
            AmmoBoxCollectService.collect(player, message.index);
        });
        context.setPacketHandled(true);
    }
}
