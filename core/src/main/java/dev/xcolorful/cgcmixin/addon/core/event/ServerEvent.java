package dev.xcolorful.cgcmixin.addon.core.event;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.config.CgcmConfig;
import dev.xcolorful.cgcmixin.addon.core.network.message.config.ServerFeatureConfigSyncPacket;
import dev.xcolorful.cgcmixin.addon.core.rule.RuleRegistry;
import dev.xcolorful.cgcmixin.addon.core.util.SendUtils;
import net.minecraft.server.level.ServerPlayer;

@NeedHumanReview
@PureAiGenerated
public final class ServerEvent {

    private ServerEvent() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void sendServerConfig(ServerPlayer player) {
        SendUtils.sendMessageToPlayer(player, new ServerFeatureConfigSyncPacket(
                CgcmConfig.enableFastSwapGun(),
                CgcmConfig.enableShootWhileReloading(),
                player.level().getGameRules().getBoolean(RuleRegistry.LIBERATE_ATTACHMENT)
        ));
    }
}
