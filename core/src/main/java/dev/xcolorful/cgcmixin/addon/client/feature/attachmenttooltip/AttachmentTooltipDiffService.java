package dev.xcolorful.cgcmixin.addon.client.feature.attachmenttooltip;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.api.text.tooltip.AttachmentTooltipTag;
import dev.xcolorful.customgun.core.api.entity.shooter.modifier.ShooterGunModifierCache;
import dev.xcolorful.customgun.core.api.item.IAttachment;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.item.attachment.IAttachmentGetter;
import dev.xcolorful.customgun.core.api.item.attachment.modifier.AttachmentModifierType;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IAdsModifier;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IAimInaccuracyModifier;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IArmorIgnoreModifier;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IBulletSpeedModifier;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IEffectiveRangeModifier;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IHeadshotMultiplierModifier;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IKnockbackStrengthModifier;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IOtherInaccuracyModifier;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IPierceCountModifier;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IProneInaccuracyModifier;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IRpmModifier;
import dev.xcolorful.customgun.core.api.item.gun.modifier.ISneakInaccuracyModifier;
import dev.xcolorful.customgun.core.api.item.gun.modifier.IWeightModifier;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import dev.xcolorful.customgun.core.resource.instance.data.GunIndexInstance;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;

/**
 * 配件 Tooltip 属性差值：比较主手枪械在卸下同类型配件与安装悬停配件前后的结构化修饰缓存。
 */
@NeedHumanReview
@PureAiGenerated
public final class AttachmentTooltipDiffService {

    private static final double EPSILON = 1.0E-6D;

    private AttachmentTooltipDiffService() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public record DiffLine(Component text, int color) {
    }

    private record StatDescriptor(
            String key,
            String unit,
            int decimals,
            boolean ratio,
            Function<ShooterGunModifierCache, Double> extractor
    ) {
    }

    private static final List<StatDescriptor> STATS = List.of(
            floatStat(AttachmentTooltipTag.ADS, "s", AttachmentModifierType.ADS, IAdsModifier::getValue),
            intStat(AttachmentTooltipTag.RPM, "rpm", AttachmentModifierType.RPM, IRpmModifier::getValue),
            floatStat(AttachmentTooltipTag.EFFECTIVE_RANGE, "m", AttachmentModifierType.EFFECTIVE_RANGE,
                    IEffectiveRangeModifier::getValue),
            floatStat(AttachmentTooltipTag.WEIGHT, "kg", AttachmentModifierType.WEIGHT, IWeightModifier::getValue),
            ratioStat(AttachmentTooltipTag.ARMOR_IGNORE_PERCENT, AttachmentModifierType.ARMOR_IGNORE_PERCENT,
                    IArmorIgnoreModifier::getValue),
            ratioStat(AttachmentTooltipTag.AIM_INACCURACY, AttachmentModifierType.AIM_INACCURACY,
                    IAimInaccuracyModifier::getValue),
            floatStat(AttachmentTooltipTag.SNEAK_INACCURACY, "", AttachmentModifierType.SNEAK_INACCURACY,
                    ISneakInaccuracyModifier::getValue),
            floatStat(AttachmentTooltipTag.PRONE_INACCURACY, "", AttachmentModifierType.PRONE_INACCURACY,
                    IProneInaccuracyModifier::getValue),
            floatStat(AttachmentTooltipTag.OTHER_INACCURACY, "", AttachmentModifierType.OTHER_INACCURACY,
                    IOtherInaccuracyModifier::getValue),
            floatStat(AttachmentTooltipTag.BULLET_SPEED, "m/s", AttachmentModifierType.BULLET_SPEED,
                    IBulletSpeedModifier::getValue),
            floatStat(AttachmentTooltipTag.HEADSHOT_MULTIPLIER, "", AttachmentModifierType.HEADSHOT_MULTIPLIER,
                    IHeadshotMultiplierModifier::getValue),
            intStat(AttachmentTooltipTag.PIERCE_COUNT, "", AttachmentModifierType.PIERCE_COUNT,
                    IPierceCountModifier::getValue),
            floatStat(AttachmentTooltipTag.KNOCKBACK_STRENGTH, "", AttachmentModifierType.KNOCKBACK_STRENGTH,
                    IKnockbackStrengthModifier::getValue)
    );

    private static <V> StatDescriptor floatStat(String key, String unit, AttachmentModifierType type,
                                                 ExtractFn<Float> fn) {
        return new StatDescriptor(key, unit, 2, false,
                cache -> toDouble(fn.apply(cache, type)));
    }

    private static <V> StatDescriptor ratioStat(String key, AttachmentModifierType type, ExtractFn<Float> fn) {
        return new StatDescriptor(key, "%", 2, true,
                cache -> toDouble(fn.apply(cache, type)));
    }

    private static <V> StatDescriptor intStat(String key, String unit, AttachmentModifierType type,
                                              ExtractFn<Integer> fn) {
        return new StatDescriptor(key, unit, 0, false,
                cache -> toDouble(fn.apply(cache, type)));
    }

    @FunctionalInterface
    private interface ExtractFn<V> {
        V apply(ShooterGunModifierCache cache, AttachmentModifierType type);
    }

    private static Double toDouble(Number number) {
        return number == null ? null : number.doubleValue();
    }

    /**
     * @return 需要追加到配件 Tooltip 的差值行；无法计算或没有差异时返回空列表
     */
    @NeedHumanReview
    @PureAiGenerated
    public static List<DiffLine> calculate(ItemStack heldGun, ItemStack candidateAttachment) {
        List<DiffLine> lines = new ArrayList<>();
        if (heldGun == null || heldGun.isEmpty() || candidateAttachment == null || candidateAttachment.isEmpty()) {
            return lines;
        }

        @Nullable IGun gun = IGunGetter.fromItemStack(heldGun);
        @Nullable IAttachment attachment = IAttachmentGetter.fromItemStack(candidateAttachment);
        if (gun == null || attachment == null) return lines;

        AttachmentCategory category = attachment.getAttachmentCategory(candidateAttachment);
        GunIndexInstance gunIndexInstance = ResourceApi.getGunIndexInstance(gun.getGunLocation(heldGun));
        if (gunIndexInstance == null) return lines;

        ItemStack baselineGun = heldGun.copy();
        @Nullable IGun baselineGunApi = IGunGetter.fromItemStack(baselineGun);
        if (baselineGunApi == null) return lines;

        @Nullable ItemStack oldSameType = baselineGunApi.getAttachment(baselineGun, category);
        if (oldSameType != null && !oldSameType.isEmpty()) {
            baselineGunApi.removeAttachment(baselineGun, category);
        }
        if (!baselineGunApi.canInstallAttachment(baselineGun, candidateAttachment)) return lines;

        ShooterGunModifierCache baselineCache = ShooterGunModifierCache.of(gunIndexInstance, baselineGunApi, baselineGun);

        ItemStack candidateGun = baselineGun.copy();
        @Nullable IGun candidateGunApi = IGunGetter.fromItemStack(candidateGun);
        if (candidateGunApi == null) return lines;
        if (!candidateGunApi.installAttachment(candidateGun, candidateAttachment.copy())) return lines;
        ShooterGunModifierCache candidateCache = ShooterGunModifierCache.of(gunIndexInstance, candidateGunApi, candidateGun);

        for (StatDescriptor stat : STATS) {
            Double baseValue = stat.extractor().apply(baselineCache);
            Double candidateValue = stat.extractor().apply(candidateCache);
            if (baseValue == null || candidateValue == null) continue;

            double delta = candidateValue - baseValue;
            if (!Double.isFinite(delta) || Math.abs(delta) < EPSILON) continue;

            @Nullable Double relativePercent = null;
            if (Math.abs(baseValue) > EPSILON) {
                relativePercent = delta / Math.abs(baseValue) * 100.0D;
            }
            String formatted = formatDifference(stat, delta, relativePercent);
            if (formatted == null) continue;

            int color = delta > 0 ? 0x55FF55 : 0xFF5555;
            MutableComponent line = Component.empty()
                    .append(Component.translatable(AttachmentTooltipTag.PREFIX + stat.key())
                            .withStyle(ChatFormatting.GRAY))
                    .append(Component.literal(" " + formatted)
                            .withStyle(Style.EMPTY.withColor(TextColor.fromRgb(color))));
            lines.add(new DiffLine(line, color));
        }
        return lines;
    }

    private static String formatDifference(StatDescriptor stat, double delta, @Nullable Double relativePercent) {
        double scaled = stat.ratio() ? delta * 100.0D : delta;
        if (!Double.isFinite(scaled)) return null;
        if (scaled == 0.0D) scaled = 0.0D;

        StringBuilder builder = new StringBuilder();
        if (scaled > 0.0D) builder.append('+');
        builder.append(String.format(Locale.ROOT, "%." + stat.decimals() + "f", scaled));
        builder.append(stat.unit());

        if (relativePercent != null) {
            double percent = relativePercent;
            long rounded = Math.round(percent);
            if (Double.isFinite(percent) && rounded != 0L) {
                builder.append(" (")
                        .append(percent > 0.0D ? "+" : "")
                        .append(String.format(Locale.ROOT, "%.0f", percent))
                        .append("%)");
            }
        }
        return builder.toString();
    }
}
