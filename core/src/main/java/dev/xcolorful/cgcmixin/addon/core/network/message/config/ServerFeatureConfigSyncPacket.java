package dev.xcolorful.cgcmixin.addon.core.network.message.config;

import dev.xcolorful.cgcmixin.addon.client.config.ClientSyncedConfig;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.core.api.common.McSide;
import dev.xcolorful.customgun.core.api.network.MessageDirection;
import dev.xcolorful.customgun.core.api.network.message.IMessage;
import net.minecraft.network.FriendlyByteBuf;

import java.util.function.Consumer;

/**
 * 服务端向客户端同步特性开关。
 */
@NeedHumanReview
@PureAiGenerated
public record ServerFeatureConfigSyncPacket(boolean enableFastSwapGun, boolean enableShootWhileReloading,
                                            boolean liberateAttachment)
        implements IMessage<ServerFeatureConfigSyncPacket> {

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void encode(FriendlyByteBuf buffer) {
        var message = this;
        buffer.writeBoolean(message.enableFastSwapGun);
        buffer.writeBoolean(message.enableShootWhileReloading);
        buffer.writeBoolean(message.liberateAttachment);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ServerFeatureConfigSyncPacket decode(FriendlyByteBuf buffer) {
        return new ServerFeatureConfigSyncPacket(buffer.readBoolean(), buffer.readBoolean(), buffer.readBoolean());
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handle(Consumer<Runnable> handler, NetworkContext context) {
        var message = this;
        if (context.direction() == MessageDirection.SERVER_TO_CLIENT) {
            handler.accept(() -> CustomGun.getSideExecutor().executeOn(McSide.CLIENT, () -> () ->
                    ClientSyncedConfig.apply(message.enableFastSwapGun, message.enableShootWhileReloading,
                            message.liberateAttachment)));
        }
    }
}
