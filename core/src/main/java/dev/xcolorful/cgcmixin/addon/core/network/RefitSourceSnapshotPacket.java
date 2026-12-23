package dev.xcolorful.cgcmixin.addon.core.network;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.client.feature.refit.ClientRefitExternalState;
import dev.xcolorful.cgcmixin.addon.core.feature.refit.RefitExternalCandidate;
import dev.xcolorful.cgcmixin.addon.core.feature.refit.RefitSourceLocator;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * 服务端向客户端同步改装界面外部配件候选快照。
 */
@NeedHumanReview
@PureAiGenerated
public final class RefitSourceSnapshotPacket {

    private final int requestId;
    private final List<RefitExternalCandidate> candidates;

    public RefitSourceSnapshotPacket(int requestId, List<RefitExternalCandidate> candidates) {
        this.requestId = requestId;
        this.candidates = candidates;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void encode(RefitSourceSnapshotPacket message, FriendlyByteBuf buffer) {
        buffer.writeVarInt(message.requestId);
        int size = Math.min(RefitExternalSourceServiceLimit.MAX_CANDIDATES, message.candidates.size());
        buffer.writeVarInt(size);
        for (int index = 0; index < size; index++) {
            RefitExternalCandidate candidate = message.candidates.get(index);
            buffer.writeNbt(candidate.displayStack().save(new CompoundTag()));
            buffer.writeResourceLocation(candidate.attachmentId());
            buffer.writeEnum(candidate.category());
            buffer.writeInt(candidate.locator().kind());
            buffer.writeVarInt(candidate.locator().ordinal());
            buffer.writeUtf(candidate.locator().key(), 2048);
            buffer.writeVarInt(candidate.locator().slot());
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static RefitSourceSnapshotPacket decode(FriendlyByteBuf buffer) {
        int requestId = buffer.readVarInt();
        int size = Math.min(RefitExternalSourceServiceLimit.MAX_CANDIDATES, buffer.readVarInt());
        List<RefitExternalCandidate> candidates = new ArrayList<>(size);
        for (int index = 0; index < size; index++) {
            CompoundTag tag = buffer.readNbt();
            ItemStack stack = tag == null ? ItemStack.EMPTY : ItemStack.of(tag);
            ResourceLocation attachmentId = buffer.readResourceLocation();
            AttachmentCategory category = buffer.readEnum(AttachmentCategory.class);
            int kind = buffer.readInt();
            int ordinal = buffer.readVarInt();
            String key = buffer.readUtf(2048);
            int slot = buffer.readVarInt();
            if (!stack.isEmpty()) {
                candidates.add(new RefitExternalCandidate(
                        stack, attachmentId, category, new RefitSourceLocator(kind, ordinal, key, slot)));
            }
        }
        return new RefitSourceSnapshotPacket(requestId, candidates);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void handle(RefitSourceSnapshotPacket message, Supplier<NetworkEvent.Context> contextSupplier) {
        CgcmNetwork.handleClientbound(message, contextSupplier,
                () -> ClientRefitExternalState.apply(message.requestId, message.candidates));
    }

    private static final class RefitExternalSourceServiceLimit {
        private static final int MAX_CANDIDATES = 256;
    }
}
