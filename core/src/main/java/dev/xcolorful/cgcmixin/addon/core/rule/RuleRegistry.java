package dev.xcolorful.cgcmixin.addon.core.rule;

import dev.xcolorful.cgcmixin.addon.CgcmAddon;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.event.ServerEvent;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.GameRules;

/**
 * Addon 自有游戏规则。必须在世界创建前完成注册。
 */
@NeedHumanReview(todo = "能在commonsetup或者专门的事件就不要再模组初始化（forge并行加载）的时候注册")
@PureAiGenerated
public final class RuleRegistry {

    public static final GameRules.Key<GameRules.BooleanValue> LIBERATE_ATTACHMENT = GameRules.register(
            "liberateAttachment",
            GameRules.Category.PLAYER,
            GameRules.BooleanValue.create(false, RuleRegistry::onLiberateAttachmentChanged)
    );

    private RuleRegistry() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void bootstrap() {
        // 触发类初始化并完成游戏规则注册
    }

    private static void onLiberateAttachmentChanged(MinecraftServer server, GameRules.BooleanValue value) {
        server.getPlayerList().getPlayers().forEach(ServerEvent::sendServerConfig);
    }
}
