package dev.xcolorful.cgcmixin.addon.core.util;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.network.NetworkHandler;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import org.jetbrains.annotations.ApiStatus;
import org.jetbrains.annotations.NotNull;

@NeedHumanReview
@PureAiGenerated
@ApiStatus.Internal
public class SendUtils {

    @NeedHumanReview
    @PureAiGenerated
    public static <T extends IMessage<?>> void sendMessageToPlayer(@NotNull ServerPlayer player, T message) {
        NetworkHandler.get().sendToPlayer(player, message);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static <T extends IMessage<?>> void sendMessageToAllPlayers(T message) {
        NetworkHandler.get().sendToAllPlayers(message);
    }

    /**
     * 将 Message 发给该实体周围的 {@link ServerPlayer}，不包括实体自己
     */
    @NeedHumanReview
    @PureAiGenerated
    public static <T extends IMessage<?>> void sendMessageToNearbyPlayers(@NotNull Entity centerEntity, T message) {
        NetworkHandler.get().sendToTrackingEntity(centerEntity, message);
    }

    /**
     * 将 Message 发给该实体周围的 {@link ServerPlayer}，如果实体本身是{@link ServerPlayer}，则也会发送给自己
     */
    @NeedHumanReview
    @PureAiGenerated
    public static <T extends IMessage<?>> void sendMessageToNearbyPlayersAndSelf(@NotNull Entity centerEntity, T message) {
        NetworkHandler.get().sendToTrackingEntityAndSelf(centerEntity, message);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static <T extends IMessage<?>> void sendMessageToServer(T message) {
        NetworkHandler.get().sendToServer(message);
    }
}
