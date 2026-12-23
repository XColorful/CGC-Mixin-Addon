package dev.xcolorful.cgcmixin.addon.core.compat.curios;

import com.mojang.logging.LogUtils;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.items.IItemHandlerModifiable;
import org.slf4j.Logger;

import java.lang.reflect.Method;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Predicate;

/**
 * Curios 5.x 可选依赖边界，通过反射访问 API，不引入编译期依赖。
 * 只使用 CuriosApi.getCuriosInventory(LivingEntity)、ICuriosItemHandler.getCurios()、
 * ICurioStacksHandler.getStacks()；结构不符时仅禁用 Curios 弹药来源。
 */
@NeedHumanReview
@PureAiGenerated
public final class CuriosCompat {

    private static final Logger LOGGER = LogUtils.getLogger();

    private static final String MOD_ID = "curios";
    private static final String CURIO_API = "top.theillusivec4.curios.api.CuriosApi";
    private static final String ITEM_HANDLER =
            "top.theillusivec4.curios.api.type.capability.ICuriosItemHandler";
    private static final String STACKS_HANDLER =
            "top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler";

    private static volatile boolean probed;
    private static volatile boolean supported;
    private static volatile boolean linkageBroken;
    private static Method getCuriosInventoryMethod;
    private static Method getCuriosMethod;
    private static Method getStacksMethod;

    private CuriosCompat() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isInstalled() {
        ModList modList = ModList.get();
        return modList != null && modList.isLoaded(MOD_ID);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isSupported() {
        if (!probed) probe();
        return supported;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isUsable() {
        return isInstalled() && isSupported() && !linkageBroken;
    }

    private static synchronized void probe() {
        if (probed) return;
        probed = true;
        try {
            Class<?> api = Class.forName(CURIO_API);
            Class<?> itemHandler = Class.forName(ITEM_HANDLER);
            Class<?> stacksHandler = Class.forName(STACKS_HANDLER);

            Method getInventory = api.getMethod("getCuriosInventory", LivingEntity.class);
            String lazyOptional = "net.minecraftforge.common.util.LazyOptional";
            if (!lazyOptional.equals(getInventory.getReturnType().getName())) return;

            Method getCurios = itemHandler.getMethod("getCurios");
            if (!Map.class.isAssignableFrom(getCurios.getReturnType())) return;

            Method getStacks = stacksHandler.getMethod("getStacks");
            if (!IItemHandlerModifiable.class.isAssignableFrom(getStacks.getReturnType())) return;

            getCuriosInventoryMethod = getInventory;
            getCuriosMethod = getCurios;
            getStacksMethod = getStacks;
            supported = true;
        } catch (ReflectiveOperationException | LinkageError | RuntimeException error) {
            LOGGER.warn("[cgcmaddon] Curios API structure not supported; Curios ammo source disabled", error);
            supported = false;
        }
    }

    /**
     * 只读遍历；链接失败时安全降级为不可用。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean visitHandlers(LivingEntity entity, Predicate<IItemHandlerModifiable> visitor) {
        if (entity == null || visitor == null || !isUsable()) return false;
        try {
            return invokeVisit(entity, visitor);
        } catch (LinkageError error) {
            breakLinkage(error);
            return false;
        } catch (ReflectiveOperationException | RuntimeException error) {
            LOGGER.warn("[cgcmaddon] Curios read failed; skipping Curios ammo source", error);
            return false;
        }
    }

    /**
     * 变更遍历；链接或反射失败原样抛给调用方，由调用方保留已确认数量后停止本次请求。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean mutateHandlers(LivingEntity entity, Predicate<IItemHandlerModifiable> visitor) {
        if (entity == null || visitor == null || !isUsable()) return false;
        try {
            return invokeVisit(entity, visitor);
        } catch (LinkageError error) {
            breakLinkage(error);
            throw error;
        } catch (ReflectiveOperationException error) {
            breakLinkage(error);
            throw new IllegalStateException("Curios API mutation failed", error);
        }
    }

    private static boolean invokeVisit(LivingEntity entity, Predicate<IItemHandlerModifiable> visitor)
            throws ReflectiveOperationException {
        Object lazy = getCuriosInventoryMethod.invoke(null, entity);
        if (lazy == null) return false;

        Method orElse = lazy.getClass().getMethod("orElse", Object.class);
        Object inventory = orElse.invoke(lazy, (Object) null);
        if (inventory == null) return false;

        Object curiosObject = getCuriosMethod.invoke(inventory);
        if (!(curiosObject instanceof Map<?, ?> curios)) return false;

        Map<String, Object> sorted = new TreeMap<>();
        for (Map.Entry<?, ?> entry : curios.entrySet()) {
            if (entry.getKey() instanceof String key && entry.getValue() != null) {
                sorted.put(key, entry.getValue());
            }
        }
        for (Object stacksHandler : sorted.values()) {
            Object stacks = getStacksMethod.invoke(stacksHandler);
            if (!(stacks instanceof IItemHandlerModifiable handler)) continue;
            if (visitor.test(handler)) return true;
        }
        return false;
    }

    private static void breakLinkage(Throwable error) {
        if (!linkageBroken) {
            LOGGER.warn("[cgcmaddon] Curios API unavailable; Curios ammo source disabled for this session", error);
        }
        linkageBroken = true;
    }
}
