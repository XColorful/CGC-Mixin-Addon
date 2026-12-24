package dev.xcolorful.cgcmixin.addon.forge.compat.curios;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.forge.compat.ForgeItemHandlerCapability;
import dev.xcolorful.customgun.core.api.minecraft.capability.IInventoryCapability;
import net.minecraft.world.entity.LivingEntity;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

import java.util.TreeMap;
import java.util.function.Predicate;

/**
 * 唯一直接链接 Curios 5.x API 的类，仅遍历装备槽位（不含外观槽位）。
 */
@NeedHumanReview
@PureAiGenerated
final class ForgeCuriosCompatInner {

    private ForgeCuriosCompatInner() {
    }

    @NeedHumanReview
    @PureAiGenerated
    static boolean isAvailable() {
        return CuriosApi.class != null
                && ICuriosItemHandler.class != null
                && ICurioStacksHandler.class != null;
    }

    @NeedHumanReview
    @PureAiGenerated
    static boolean visitHandlers(LivingEntity entity, Predicate<IInventoryCapability> visitor) {
        var inventory = CuriosApi.getCuriosInventory(entity).resolve();
        if (inventory.isEmpty()) return false;
        for (var handler : new TreeMap<>(inventory.get().getCurios()).values()) {
            if (visitor.test(new ForgeItemHandlerCapability(handler.getStacks()))) return true;
        }
        return false;
    }
}
