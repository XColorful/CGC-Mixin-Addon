package dev.xcolorful.cgcmixin.addon.core.feature.slideshoot;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import dev.xcolorful.customgun.core.entity.LivingShooterSyncKey;
import net.minecraft.world.entity.LivingEntity;

/**
 * 滑铲开火：带有 {@code slide} 计分板标签的射手在射击前清零疾跑时间，跳过“疾跑中禁射”判定。
 */
@NeedHumanReview(todo = "所有tag都要提到api包下，并且不能直接裸core.api.xxxTag")
@PureAiGenerated
public final class SlideShootService {

    public static final String SLIDE_TAG = "slide";

    private SlideShootService() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isSliding(LivingEntity shooter) {
        return shooter != null && shooter.getTags().contains(SLIDE_TAG);
    }

    /**
     * 服务端：在射击校验前清零权威的疾跑时间。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void prepareServerShot(LivingEntity shooter) {
        if (!isSliding(shooter)) return;
        ILivingShooterGetter.cgc$fromLivingEntity(shooter).cgc$getShooterProperty().sprintTimeS = 0f;
    }

    /**
     * 客户端：清零同步的疾跑时间，保证客户端预判与服务端判定一致。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void prepareClientShot(LivingEntity shooter) {
        if (!isSliding(shooter)) return;
        LivingShooterSyncKey.SPRINT_TIME_KEY.setValue(shooter, 0f);
    }
}
