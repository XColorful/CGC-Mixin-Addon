package dev.xcolorful.cgcmixin.addon.client.feature.melee;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.client.config.CgcmClientConfig;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * 近战枪械：配置列表中的 GunId 视为近战武器，开火动作替换为近战动作。
 */
@NeedHumanReview
@PureAiGenerated
public final class MeleeGunService {

    private MeleeGunService() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isMeleeGun(ItemStack itemStack) {
        if (itemStack.isEmpty()) return false;
        IGun gun = IGunGetter.fromItemStack(itemStack);
        if (gun == null) return false;

        ResourceLocation gunLocation = gun.getGunLocation(itemStack);
        if (gunLocation == null) return false;

        String gunId = gunLocation.toString();
        List<? extends String> meleeList = CgcmClientConfig.MELEE_WEAPON_LIST.get();
        for (String entry : meleeList) {
            if (gunId.equals(entry)) return true;
        }
        return false;
    }
}
