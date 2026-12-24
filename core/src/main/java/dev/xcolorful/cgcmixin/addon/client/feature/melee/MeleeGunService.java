package dev.xcolorful.cgcmixin.addon.client.feature.melee;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.client.config.CgcmClientConfig;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * 近战枪械：配置列表中的枪械位置视为近战武器，开火动作替换为近战动作。
 */
@NeedHumanReview
@PureAiGenerated
public final class MeleeGunService {

    private MeleeGunService() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isMeleeGun(ItemStack gunItem) {
        if (gunItem.isEmpty()) return false;
        @Nullable IGun gun = IGunGetter.fromItemStack(gunItem);
        if (gun == null) return false;

        @Nullable var gunLocation = gun.getGunLocation(gunItem);
        if (gunLocation == null) return false;

        List<? extends String> meleeList = CgcmClientConfig.MELEE_WEAPON_LIST.get();
        for (String entry : meleeList) {
            if (gunLocation.toString().equals(entry)) return true;
        }
        return false;
    }
}
