package dev.xcolorful.cgcmixin.addon.core.feature.ammosource;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * CGC 原生背包之外的弹药来源（精妙系列、Create Storage、Curios）。
 */
@NeedHumanReview
@PureAiGenerated
public interface ExternalAmmoSource {

    @NeedHumanReview
    @PureAiGenerated
    boolean hasAmmo(LivingEntity livingEntity, ItemStack gunItem);

    @NeedHumanReview
    @PureAiGenerated
    int countAmmo(LivingEntity livingEntity, ItemStack gunItem);

    @NeedHumanReview
    @PureAiGenerated
    ConsumeResult consumeAmmo(LivingEntity livingEntity, ItemStack gunItem, int requested);

    record ConsumeResult(int consumed, boolean stop) {
    }
}
