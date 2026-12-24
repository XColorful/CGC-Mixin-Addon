package dev.xcolorful.cgcmixin.addon.core.network.message.refit;

import dev.xcolorful.cgcmixin.addon.client.feature.refit.ClientRefitExternalState;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.feature.refit.RefitExternalCandidate;
import dev.xcolorful.cgcmixin.addon.core.feature.refit.RefitExternalSourceService;
import dev.xcolorful.cgcmixin.addon.core.feature.refit.RefitSourceLocator;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.common.McSide;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import dev.xcolorful.customgun.core.util.NetworkUtils;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

/**
 * 服务端向客户端同步改装界面外部配件候选快照。
 */
@NeedHumanReview
@PureAiGenerated
public record RefitSourceSnapshotPacket(int requestId, List<RefitExternalCandidate> candidates)
        implements IMessage<RefitSourceSnapshotPacket> {

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void encode(FriendlyByteBuf buffer) {
        var message = this;
        buffer.writeVarInt(message.requestId);
        int size = Math.min(RefitExternalSourceService.MAX_CANDIDATES, message.candidates.size());
        buffer.writeVarInt(size);
        for (int index = 0; index < size; index++) {
            RefitExternalCandidate candidate = message.candidates.get(index);
            NetworkUtils.writeItem(buffer, candidate.displayAttachmentItem());
            NetworkUtils.writeResourceLocation(buffer, candidate.attachmentLocation());
            buffer.writeEnum(candidate.category());
            buffer.writeInt(candidate.locator().kind());
            buffer.writeVarInt(candidate.locator().ordinal());
            NetworkUtils.writeUtf(buffer, candidate.locator().key());
            buffer.writeVarInt(candidate.locator().slot());
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static RefitSourceSnapshotPacket decode(FriendlyByteBuf buffer) {
        int requestId = buffer.readVarInt();
        int size = Math.min(RefitExternalSourceService.MAX_CANDIDATES, buffer.readVarInt());
        List<RefitExternalCandidate> candidates = new ArrayList<>(size);
        for (int index = 0; index < size; index++) {
            ItemStack attachmentItem = NetworkUtils.readItem(buffer);
            var attachmentLocation = NetworkUtils.readResourceLocation(buffer);
            AttachmentCategory category = buffer.readEnum(AttachmentCategory.class);
            int kind = buffer.readInt();
            int ordinal = buffer.readVarInt();
            String key = NetworkUtils.readUtf(buffer);
            int slot = buffer.readVarInt();
            if (!attachmentItem.isEmpty()) {
                candidates.add(new RefitExternalCandidate(
                        attachmentItem, attachmentLocation, category,
                        new RefitSourceLocator(kind, ordinal, key, slot)));
            }
        }
        return new RefitSourceSnapshotPacket(requestId, candidates);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        var message = this;
        if (context.direction() == MessageDirection.SERVER_TO_CLIENT) {
            handler.accept(() -> CustomGun.getSideExecutor().executeOn(McSide.CLIENT, () -> () ->
                    ClientRefitExternalState.apply(message.requestId, message.candidates)));
        }
    }
}
