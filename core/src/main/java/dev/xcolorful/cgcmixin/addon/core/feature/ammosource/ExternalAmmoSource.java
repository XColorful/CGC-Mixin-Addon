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

    boolean hasAmmo(LivingEntity livingEntity, ItemStack gunItem);

    int countAmmo(LivingEntity livingEntity, ItemStack gunItem);

    ConsumeResult consumeAmmo(LivingEntity livingEntity, ItemStack gunItem, int requested);

    record ConsumeResult(int consumed, boolean stop) {
    }
}
