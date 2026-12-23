package dev.xcolorful.cgcmixin.addon.core.compat.sophisticated;

import com.mojang.logging.LogUtils;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;

/**
 * 精妙背包（Sophisticated Backpacks）可选依赖边界。
 * 通过反射调用其普通背包 API，不引入编译期依赖；结构不符时仅禁用精妙兼容。
 */
@NeedHumanReview
@PureAiGenerated
public final class SophisticatedBackpacksCompat {

    private static final Logger LOGGER = LogUtils.getLogger();

    private static final String MOD_ID = "sophisticatedbackpacks";
    private static final String PROVIDER = "net.p3pp3rf1y.sophisticatedbackpacks.util.PlayerInventoryProvider";
    private static final String CONTEXT_ITEM = "net.p3pp3rf1y.sophisticatedbackpacks.common.gui.BackpackContext$Item";
    private static final String WRAPPER = "net.p3pp3rf1y.sophisticatedbackpacks.backpack.wrapper.IBackpackWrapper";

    private static volatile boolean probed;
    private static volatile boolean supported;
    private static volatile boolean broken;

    private static Object providerInstance;
    private static Method runOnBackpacksMethod;
    private static Constructor<?> contextItemConstructor;
    private static Method canInteractWithMethod;
    private static Method getBackpackWrapperMethod;
    private static Method getInventoryHandlerMethod;

    private SophisticatedBackpacksCompat() {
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
        return isInstalled() && isSupported() && !broken;
    }

    private static synchronized void probe() {
        if (probed) return;
        probed = true;
        try {
            Class<?> providerClass = Class.forName(PROVIDER);
            Class<?> contextItemClass = Class.forName(CONTEXT_ITEM);
            Class<?> wrapperClass = Class.forName(WRAPPER);

            Object instance;
            try {
                instance = providerClass.getMethod("get").invoke(null);
            } catch (NoSuchMethodException noGet) {
                instance = providerClass.getConstructor().newInstance();
            }
            if (instance == null) return;

            Method run = null;
            for (Method method : providerClass.getMethods()) {
                Class<?>[] parameters = method.getParameterTypes();
                if ("runOnBackpacks".equals(method.getName())
                        && parameters.length == 2
                        && parameters[0].isAssignableFrom(Player.class)
                        && parameters[1].isInterface()
                        && method.getReturnType() == boolean.class) {
                    run = method;
                    break;
                }
            }
            if (run == null) return;

            Constructor<?> constructor = null;
            for (Constructor<?> candidate : contextItemClass.getConstructors()) {
                Class<?>[] parameters = candidate.getParameterTypes();
                if (parameters.length == 3
                        && parameters[0] == String.class
                        && parameters[1].isAssignableFrom(ResourceLocation.class)
                        && parameters[2] == int.class) {
                    constructor = candidate;
                    break;
                }
            }
            if (constructor == null) return;

            Method canInteract = null;
            Method getWrapper = null;
            for (Method method : contextItemClass.getMethods()) {
                Class<?>[] parameters = method.getParameterTypes();
                if (parameters.length != 1 || !parameters[0].isAssignableFrom(Player.class)) continue;
                if ("canInteractWith".equals(method.getName()) && method.getReturnType() == boolean.class) {
                    canInteract = method;
                } else if ("getBackpackWrapper".equals(method.getName())) {
                    getWrapper = method;
                }
            }
            if (canInteract == null || getWrapper == null) return;

            Method getHandler = wrapperClass.getMethod("getInventoryHandler");
            if (!IItemHandler.class.isAssignableFrom(getHandler.getReturnType())) return;

            providerInstance = instance;
            runOnBackpacksMethod = run;
            contextItemConstructor = constructor;
            canInteractWithMethod = canInteract;
            getBackpackWrapperMethod = getWrapper;
            getInventoryHandlerMethod = getHandler;
            supported = true;
        } catch (ReflectiveOperationException | LinkageError | RuntimeException error) {
            LOGGER.warn("[cgcmaddon] Sophisticated Backpacks API structure not supported; integration disabled", error);
            supported = false;
        }
    }

    /**
     * 只读遍历玩家携带的精妙背包物品栏；读取失败时安全降级。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean visitInventoryBackpacks(Player player, Predicate<IItemHandler> visitor) {
        if (player == null || visitor == null || !isUsable()) return false;
        try {
            return invokeTraversal(player, visitor, false);
        } catch (LinkageError | RuntimeException | ReflectiveOperationException error) {
            LOGGER.warn("[cgcmaddon] Sophisticated Backpacks read failed; skipping source", error);
            return false;
        }
    }

    /**
     * 变更遍历玩家携带的精妙背包物品栏；失败向上抛出，由调用方保留已确认数量并停止请求。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean mutateInventoryBackpacks(Player player, Predicate<IItemHandler> visitor) {
        if (player == null || visitor == null || !isUsable()) return false;
        try {
            return invokeTraversal(player, visitor, true);
        } catch (LinkageError error) {
            broken = true;
            LOGGER.warn("[cgcmaddon] Sophisticated Backpacks mutation failed; stopping request", error);
            throw error;
        } catch (ReflectiveOperationException error) {
            IllegalStateException wrapped = new IllegalStateException("Sophisticated Backpacks API call failed", error);
            LOGGER.warn("[cgcmaddon] Sophisticated Backpacks mutation failed; stopping request", wrapped);
            throw wrapped;
        } catch (RuntimeException error) {
            LOGGER.warn("[cgcmaddon] Sophisticated Backpacks mutation failed; stopping request", error);
            throw error;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static List<ItemStack> collectInventoryStacks(Player player) {
        List<ItemStack> stacks = new ArrayList<>();
        visitInventoryBackpacks(player, handler -> {
            for (int slot = 0; slot < handler.getSlots(); slot++) {
                ItemStack stack = handler.getStackInSlot(slot);
                if (!stack.isEmpty()) stacks.add(stack.copy());
            }
            return false;
        });
        return stacks;
    }

    private static boolean invokeTraversal(Player player, Predicate<IItemHandler> visitor, boolean mutate)
            throws ReflectiveOperationException {
        Class<?> callbackType = runOnBackpacksMethod.getParameterTypes()[1];
        InvocationHandler handler = (proxy, method, args) -> {
            if (method.getDeclaringClass() == Object.class) {
                return switch (method.getName()) {
                    case "toString" -> "cgcmaddon$backpackVisitor";
                    case "hashCode" -> System.identityHashCode(proxy);
                    case "equals" -> proxy == args[0];
                    default -> null;
                };
            }
            if (args == null || args.length < 4) return defaultValue(method.getReturnType());
            Object result = invokeBackpack(player, args[0], args[1], args[2], args[3], visitor, mutate);
            return method.getReturnType() == boolean.class ? result : defaultValue(method.getReturnType());
        };
        Object callback = Proxy.newProxyInstance(callbackType.getClassLoader(), new Class<?>[]{callbackType}, handler);
        try {
            Object result = runOnBackpacksMethod.invoke(providerInstance, player, callback);
            return Boolean.TRUE.equals(result);
        } catch (InvocationTargetException exception) {
            rethrowCause(exception.getCause());
            return false;
        }
    }

    private static Object defaultValue(Class<?> type) {
        if (type == boolean.class) return Boolean.FALSE;
        if (type == int.class) return 0;
        if (type == long.class) return 0L;
        if (type == float.class) return 0f;
        if (type == double.class) return 0d;
        return null;
    }

    private static boolean invokeBackpack(Player player, Object backpack, Object handlerName, Object identifier,
                                          Object slot, Predicate<IItemHandler> visitor, boolean mutate)
            throws Throwable {
        try {
            Object context = contextItemConstructor.newInstance(handlerName, identifier, (Integer) slot);
            if (!Boolean.TRUE.equals(canInteractWithMethod.invoke(context, player))) return false;

            Object wrapper = getBackpackWrapperMethod.invoke(context, player);
            if (wrapper == null || wrapper.getClass().getName().contains("Noop")) return false;

            Object handlerObject = getInventoryHandlerMethod.invoke(wrapper);
            if (!(handlerObject instanceof IItemHandler handler)) return false;

            boolean result = false;
            Throwable failure = null;
            try {
                result = visitor.test(handler);
            } catch (LinkageError | RuntimeException exception) {
                failure = exception;
            } finally {
                if (mutate) {
                    try {
                        persistMutation(player, handler);
                    } catch (RuntimeException finalizationError) {
                        if (failure == null) failure = finalizationError;
                        else LOGGER.warn("[cgcmaddon] Sophisticated backpack write-back failed after visitor failure",
                                finalizationError);
                    }
                }
            }
            if (failure != null) throw failure;
            return result;
        } catch (InvocationTargetException exception) {
            throw exception.getCause() != null ? exception.getCause() : exception;
        }
    }

    private static void persistMutation(Player player, IItemHandler handler) {
        try {
            Method saveInventory = handler.getClass().getMethod("saveInventory");
            saveInventory.invoke(handler);
        } catch (NoSuchMethodException ignored) {
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Sophisticated backpack saveInventory failed", exception);
        }
        player.getInventory().setChanged();
        if (player.containerMenu != null) player.containerMenu.broadcastChanges();
    }

    private static void rethrowCause(@Nullable Throwable cause) {
        if (cause instanceof LinkageError error) throw error;
        if (cause instanceof RuntimeException runtime) throw runtime;
        if (cause != null) throw new IllegalStateException("Sophisticated Backpacks API call failed", cause);
    }
}
