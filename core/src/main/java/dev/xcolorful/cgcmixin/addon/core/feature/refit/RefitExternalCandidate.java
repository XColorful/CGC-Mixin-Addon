package dev.xcolorful.cgcmixin.addon.core.feature.refit;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * 改装界面外部候选配件（展示副本 + 来源定位 + 预期配件身份）。
 */
@NeedHumanReview
@PureAiGenerated
public record RefitExternalCandidate(ItemStack displayAttachmentItem,
                                     ResourceLocation attachmentLocation,
                                     AttachmentCategory category,
                                     RefitSourceLocator locator) {

    public RefitExternalCandidate {
        displayAttachmentItem = displayAttachmentItem.copy();
    }
}
