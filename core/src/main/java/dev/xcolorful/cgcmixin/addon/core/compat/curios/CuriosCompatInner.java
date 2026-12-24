package dev.xcolorful.cgcmixin.addon.core.compat.curios;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.items.IItemHandlerModifiable;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

import java.util.TreeMap;
import java.util.function.Predicate;

/**
 * 唯一直接链接 Curios 5.x API 的类，仅遍历装备槽位（不含外观槽位）。
 */
@NeedHumanReview(todo = "所有CGC没封装的forge类要么在forge侧挂监听/调用，core不留forge import，要么整个实现都放forge")
@PureAiGenerated
final class CuriosCompatInner {

    private CuriosCompatInner() {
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
    static boolean visitHandlers(LivingEntity entity, Predicate<IItemHandlerModifiable> visitor) {
        var inventory = CuriosApi.getCuriosInventory(entity).resolve();
        if (inventory.isEmpty()) return false;
        for (var handler : new TreeMap<>(inventory.get().getCurios()).values()) {
            if (visitor.test(handler.getStacks())) return true;
        }
        return false;
    }
}
