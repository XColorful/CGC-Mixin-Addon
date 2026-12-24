package dev.xcolorful.cgcmixin.addon.core.feature.refit;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * 改装界面外部候选配件（展示副本 + 来源定位 + 预期配件身份）。
 */
@NeedHumanReview(todo = {"按RL使用规范，所有RL的变量都统一使用locaiton后缀", "displayStack是哪个东西？displayAttachmentItem？"})
@PureAiGenerated
public record RefitExternalCandidate(ItemStack displayStack, ResourceLocation attachmentId,
                                     AttachmentCategory category, RefitSourceLocator locator) {

    public RefitExternalCandidate {
        displayStack = displayStack.copy();
    }
}
