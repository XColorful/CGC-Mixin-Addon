package dev.xcolorful.cgcmixin.addon.feature.fastswap;

import dev.xcolorful.cgcmixin.addon.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.config.CgcmConfig;
import dev.xcolorful.cgcmixin.addon.client.config.ClientSyncedConfig;
import dev.xcolorful.customgun.client.animation.statemachine.ItemAnimStateContext;
import dev.xcolorful.customgun.client.animation.statemachine.LuaAnimStateMachine;

/**
 * 取消收枪后摇：服务端策略为权威值，客户端只消费服务端同步值。
 */
@PureAiGenerated
@NeedHumanReview
public final class FastSwapService {

    private FastSwapService() {
    }

    @PureAiGenerated
    @NeedHumanReview
    public static boolean serverPolicyEnabled() {
        return CgcmConfig.enableFastSwapGun();
    }

    @PureAiGenerated
    @NeedHumanReview
    public static boolean clientPolicyEnabled() {
        return ClientSyncedConfig.enableFastSwapGun();
    }

    /**
     * 直接结束收枪动画状态机，不做收枪等待。
     */
    @PureAiGenerated
    @NeedHumanReview
    @SuppressWarnings({"rawtypes", "unchecked"})
    public static void skipPutAwayAnimation(LuaAnimStateMachine stateMachine) {
        if (stateMachine == null) return;
        stateMachine.processContextIfExist(context -> {
            if (context instanceof ItemAnimStateContext itemContext) {
                itemContext.setPutAwayTime(0.0F);
            }
        });
        if (stateMachine.isInitialized()) {
            stateMachine.exit();
            stateMachine.setExitingTime(0L);
        }
    }
}
