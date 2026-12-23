package dev.xcolorful.cgcmixin.addon.client.feature.refit;

import dev.xcolorful.cgcmixin.addon.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.feature.refit.RefitExternalCandidate;

/**
 * 改装界面候选列表项：玩家物品栏真实槽位或外部来源候选。
 */
@PureAiGenerated
@NeedHumanReview
public record RefitDisplayEntry(int playerSlot, RefitExternalCandidate external) {

    @PureAiGenerated
    @NeedHumanReview
    public boolean isExternal() {
        return external != null;
    }
}
