package dev.xcolorful.cgcmixin.addon.feature.ammosource;

import dev.xcolorful.cgcmixin.addon.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.api.annotation.PureAiGenerated;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

/**
 * CGC 原生背包之外的弹药来源（精妙系列、Create Storage、Curios）。
 */
@PureAiGenerated
@NeedHumanReview
public interface ExternalAmmoSource {

    @PureAiGenerated
    @NeedHumanReview
    boolean hasAmmo(LivingEntity livingEntity, ItemStack gunItem);

    @PureAiGenerated
    @NeedHumanReview
    int countAmmo(LivingEntity livingEntity, ItemStack gunItem);

    @PureAiGenerated
    @NeedHumanReview
    ConsumeResult consumeAmmo(LivingEntity livingEntity, ItemStack gunItem, int requested);

    record ConsumeResult(int consumed, boolean stop) {
    }
}
