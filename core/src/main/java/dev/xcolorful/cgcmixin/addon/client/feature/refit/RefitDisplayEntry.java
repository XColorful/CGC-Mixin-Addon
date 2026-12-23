package dev.xcolorful.cgcmixin.addon.client.feature.refit;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.feature.refit.RefitExternalCandidate;

/**
 * 改装界面候选列表项：玩家物品栏真实槽位或外部来源候选。
 */
@NeedHumanReview
@PureAiGenerated
public record RefitDisplayEntry(int playerSlot, RefitExternalCandidate external) {

    @NeedHumanReview
    @PureAiGenerated
    public boolean isExternal() {
        return external != null;
    }
}
