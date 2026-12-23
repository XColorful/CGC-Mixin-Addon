package dev.xcolorful.cgcmixin.addon.core.network;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.feature.liberatedrefit.LiberateAttachmentService;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 解放模式下客户端按配件 ID 请求安装。
 */
@NeedHumanReview
@PureAiGenerated
public final class LiberateAttachmentInstallPacket {

    private final ResourceLocation attachmentId;
    private final int gunSlotIndex;
    private final AttachmentCategory category;

    public LiberateAttachmentInstallPacket(ResourceLocation attachmentId, int gunSlotIndex,
                                           AttachmentCategory category) {
        this.attachmentId = attachmentId;
        this.gunSlotIndex = gunSlotIndex;
        this.category = category;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void encode(LiberateAttachmentInstallPacket message, FriendlyByteBuf buffer) {
        buffer.writeResourceLocation(message.attachmentId);
        buffer.writeInt(message.gunSlotIndex);
        buffer.writeEnum(message.category);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LiberateAttachmentInstallPacket decode(FriendlyByteBuf buffer) {
        return new LiberateAttachmentInstallPacket(
                buffer.readResourceLocation(),
                buffer.readInt(),
                buffer.readEnum(AttachmentCategory.class)
        );
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void handle(LiberateAttachmentInstallPacket message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                LiberateAttachmentService.installFromId(player, message.attachmentId, message.gunSlotIndex, message.category);
            }
        });
        context.setPacketHandled(true);
    }
}
