package dev.xcolorful.cgcmixin.addon.core.compat.createstorage;

import com.mojang.logging.LogUtils;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.compat.curios.CuriosCompat;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.IItemHandlerModifiable;
import net.minecraftforge.items.wrapper.RangedWrapper;
import org.slf4j.Logger;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Create Storage（fxntstorage）可选依赖边界，通过反射访问其背包 API，不引入编译期依赖。
 * 仅支持 1.2.7 并校验 API 结构，不匹配时禁用整个兼容。
 */
@NeedHumanReview
@PureAiGenerated
public final class CreateStorageCompat {

    private static final Logger LOGGER = LogUtils.getLogger();

    private static final String MOD_ID = "fxntstorage";
    private static final String SUPPORTED_VERSION = "1.2.7";
    private static final String BASE = "net.fxnt.fxntstorage.";
    private static final String BACKPACK_CONTAINER = BASE + "backpack.inventory.BackpackContainer";
    private static final String BACKPACK_ITEM = BASE + "backpack.BackpackItem";
    private static final String BACKPACK_SLOT_LAYOUT = BASE + "backpack.inventory.BackpackSlotLayout";
    private static final String BACKPACK_SLOT_SECTION = BACKPACK_SLOT_LAYOUT + "$SlotSection";
    private static final String BACKPACK_ENTITY = BASE + "backpack.BackpackEntity";

    private static volatile boolean probed;
    private static volatile boolean supported;
    private static volatile boolean broken;

    private static Class<?> backpackItemClass;
    private static Constructor<?> containerConstructor;
    private static Method getItemHandlerMethod;
    private static Method saveItemsToStackMethod;
    private static Method createLayoutMethod;
    private static Method itemsMethod;
    private static Method getStartIndexMethod;
    private static Method getCountMethod;

    private CreateStorageCompat() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isInstalled() {
        ModList modList = ModList.get();
        return modList != null && modList.isLoaded(MOD_ID);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isVersionSupported() {
        ModList modList = ModList.get();
        if (modList == null) return false;
        return modList.getModContainerById(MOD_ID)
                .map(container -> SUPPORTED_VERSION.equals(container.getModInfo().getVersion().toString()))
                .orElse(false);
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
        return isInstalled() && isVersionSupported() && isSupported() && !broken;
    }

    private static synchronized void probe() {
        if (probed) return;
        probed = true;
        try {
            Class<?> containerClass = Class.forName(BACKPACK_CONTAINER);
            Class<?> itemClass = Class.forName(BACKPACK_ITEM);
            Class<?> layoutClass = Class.forName(BACKPACK_SLOT_LAYOUT);
            Class<?> sectionClass = Class.forName(BACKPACK_SLOT_SECTION);
            Class<?> entityClass = Class.forName(BACKPACK_ENTITY);
            if (entityClass == null) return;

            Constructor<?> constructor = null;
            for (Constructor<?> candidate : containerClass.getConstructors()) {
                Class<?>[] parameters = candidate.getParameterTypes();
                if (parameters.length == 2
                        && parameters[0].isAssignableFrom(Player.class)
                        && parameters[1] == ItemStack.class) {
                    constructor = candidate;
                    break;
                }
            }
            if (constructor == null) return;

            Method getHandler = containerClass.getMethod("getItemHandler");
            if (!IItemHandlerModifiable.class.isAssignableFrom(getHandler.getReturnType())) return;

            Method saveItems = containerClass.getMethod("saveItemsToStack");
            if (saveItems.getReturnType() != CompoundTag.class) return;

            Method createLayout = layoutClass.getMethod("createLayout");
            if (!layoutClass.isAssignableFrom(createLayout.getReturnType())) return;

            Method items = layoutClass.getMethod("items");
            if (!sectionClass.isAssignableFrom(items.getReturnType())) return;

            Method getStartIndex = sectionClass.getMethod("getStartIndex");
            Method getCount = sectionClass.getMethod("getCount");
            if (getStartIndex.getReturnType() != int.class || getCount.getReturnType() != int.class) return;
            sectionClass.getMethod("contains", int.class);

            backpackItemClass = itemClass;
            containerConstructor = constructor;
            getItemHandlerMethod = getHandler;
            saveItemsToStackMethod = saveItems;
            createLayoutMethod = createLayout;
            itemsMethod = items;
            getStartIndexMethod = getStartIndex;
            getCountMethod = getCount;
            supported = true;
        } catch (ReflectiveOperationException | LinkageError | RuntimeException error) {
            LOGGER.warn("[cgcmaddon] Create Storage API structure not supported; integration disabled", error);
            supported = false;
        }
    }

    /**
     * 只读遍历玩家物品栏与 Curios 槽位中的随身背包物品栏；读取失败时安全降级。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean visitBackpacks(Player player, Predicate<IItemHandler> visitor) {
        if (player == null || visitor == null || !isUsable()) return false;
        try {
            return visit(player, visitor, false);
        } catch (LinkageError | RuntimeException | ReflectiveOperationException error) {
            LOGGER.warn("[cgcmaddon] Create Storage backpack read failed; skipping source", error);
            return false;
        }
    }

    /**
     * 变更遍历；失败向上抛出，由调用方保留已确认数量并停止请求。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static boolean mutateBackpacks(Player player, Predicate<IItemHandler> visitor) {
        if (player == null || visitor == null || !isUsable()) return false;
        try {
            return visit(player, visitor, true);
        } catch (LinkageError error) {
            broken = true;
            LOGGER.warn("[cgcmaddon] Create Storage backpack mutation failed; stopping request", error);
            throw error;
        } catch (ReflectiveOperationException error) {
            IllegalStateException wrapped = new IllegalStateException("Create Storage API call failed", error);
            LOGGER.warn("[cgcmaddon] Create Storage backpack mutation failed; stopping request", wrapped);
            throw wrapped;
        } catch (RuntimeException error) {
            LOGGER.warn("[cgcmaddon] Create Storage backpack mutation failed; stopping request", error);
            throw error;
        }
    }

    private static boolean visit(Player player, Predicate<IItemHandler> visitor, boolean mutate)
            throws ReflectiveOperationException {
        Set<ItemStack> seen = Collections.newSetFromMap(new IdentityHashMap<>());
        for (int slot = 0; slot < player.getInventory().getContainerSize(); slot++) {
            ItemStack stack = player.getInventory().getItem(slot);
            if (!seen.add(stack)) continue;
            boolean stop = visitStack(player, stack, index -> player.getInventory().setItem(index, stack),
                    slot, visitor, mutate);
            if (stop) return true;
        }

        boolean[] stopped = {false};
        Predicate<IItemHandlerModifiable> curiosVisitor = handler -> {
            for (int slot = 0; slot < handler.getSlots(); slot++) {
                ItemStack stack = handler.getStackInSlot(slot);
                if (!seen.add(stack)) continue;
                try {
                    boolean stop = visitStack(player, stack,
                            index -> handler.setStackInSlot(index, stack),
                            slot, visitor, mutate);
                    if (stop) {
                        stopped[0] = true;
                        return true;
                    }
                } catch (ReflectiveOperationException exception) {
                    throw new IllegalStateException("Create Storage API call failed", exception);
                }
            }
            return false;
        };
        if (mutate) {
            CuriosCompat.mutateHandlers(player, curiosVisitor);
        } else {
            CuriosCompat.visitHandlers(player, curiosVisitor);
        }
        return stopped[0];
    }

    @FunctionalInterface
    private interface StackWriter {
        void write(int slot);
    }

    private static boolean visitStack(Player player, ItemStack stack, StackWriter writer, int slot,
                                      Predicate<IItemHandler> visitor, boolean mutate)
            throws ReflectiveOperationException {
        if (stack.isEmpty() || !backpackItemClass.isInstance(stack.getItem())) return false;

        Object container;
        try {
            container = containerConstructor.newInstance(player, stack.copy());
        } catch (InvocationTargetException exception) {
            Throwable cause = exception.getCause();
            if (cause instanceof RuntimeException runtime) throw runtime;
            if (cause instanceof Error error) throw error;
            throw exception;
        }

        Object layout = createLayoutMethod.invoke(null);
        Object section = itemsMethod.invoke(layout);
        int start = (Integer) getStartIndexMethod.invoke(section);
        int count = (Integer) getCountMethod.invoke(section);
        IItemHandlerModifiable handler = (IItemHandlerModifiable) getItemHandlerMethod.invoke(container);
        RangedWrapper ranged = new RangedWrapper(handler, start, start + count);

        boolean stop = false;
        Throwable failure = null;
        try {
            stop = visitor.test(ranged);
        } catch (RuntimeException | Error exception) {
            failure = exception;
        } finally {
            if (mutate) {
                try {
                    CompoundTag saved = (CompoundTag) saveItemsToStackMethod.invoke(container);
                    if (saved != null) {
                        stack.getOrCreateTagElement("BlockEntityTag").merge(saved);
                        writer.write(slot);
                    }
                    player.getInventory().setChanged();
                    if (player.containerMenu != null) player.containerMenu.broadcastChanges();
                } catch (ReflectiveOperationException exception) {
                    RuntimeException wrapped = new IllegalStateException("Create Storage saveItemsToStack failed", exception);
                    if (failure == null) failure = wrapped;
                    else LOGGER.warn("[cgcmaddon] Create Storage write-back failed after visitor failure", wrapped);
                }
            }
        }
        if (failure instanceof Error error) throw error;
        if (failure instanceof RuntimeException runtime) throw runtime;
        return stop;
    }
}
