package dev.xcolorful.cgcmixin.addon.core.network;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.feature.refit.RefitExternalSourceService;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/**
 * 客户端按来源定位器请求从外部来源安装配件。
 */
@NeedHumanReview(todo = "所有NetworkUtils封装的都要用NetworkUtils，比如RL")
@PureAiGenerated
public final class RefitExternalInstallPacket {

    private final ResourceLocation attachmentId;
    private final AttachmentCategory category;
    private final int kind;
    private final int ordinal;
    private final String key;
    private final int slot;
    private final int gunSlotIndex;

    public RefitExternalInstallPacket(ResourceLocation attachmentId, AttachmentCategory category,
                                      int kind, int ordinal, String key, int slot, int gunSlotIndex) {
        this.attachmentId = attachmentId;
        this.category = category;
        this.kind = kind;
        this.ordinal = ordinal;
        this.key = key;
        this.slot = slot;
        this.gunSlotIndex = gunSlotIndex;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void encode(RefitExternalInstallPacket message, FriendlyByteBuf buffer) {
        buffer.writeResourceLocation(message.attachmentId);
        buffer.writeEnum(message.category);
        buffer.writeInt(message.kind);
        buffer.writeVarInt(message.ordinal);
        buffer.writeUtf(message.key, 2048);
        buffer.writeVarInt(message.slot);
        buffer.writeVarInt(message.gunSlotIndex);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static RefitExternalInstallPacket decode(FriendlyByteBuf buffer) {
        return new RefitExternalInstallPacket(
                buffer.readResourceLocation(),
                buffer.readEnum(AttachmentCategory.class),
                buffer.readInt(),
                buffer.readVarInt(),
                buffer.readUtf(2048),
                buffer.readVarInt(),
                buffer.readVarInt()
        );
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void handle(RefitExternalInstallPacket message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                RefitExternalSourceService.install(player, message.attachmentId, message.category,
                        new dev.xcolorful.cgcmixin.addon.core.feature.refit.RefitSourceLocator(
                                message.kind, message.ordinal, message.key, message.slot),
                        message.gunSlotIndex);
            }
        });
        context.setPacketHandled(true);
    }
}
