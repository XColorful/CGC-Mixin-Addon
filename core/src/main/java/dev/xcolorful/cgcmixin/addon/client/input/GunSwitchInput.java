package dev.xcolorful.cgcmixin.addon.client.input;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.network.CgcmNetwork;
import dev.xcolorful.cgcmixin.addon.core.network.SwitchGunPacket;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.client.event.InputEvent;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * TAB + 滚轮快速切枪：按住按键时收集物品栏中的枪械列表，滚轮按列表循环请求服务端交换槽位。
 */
@NeedHumanReview(todo = "GunId全项目统一为gunLocation，并且非必要不使用optional而用@Nullable裸值")
@PureAiGenerated
public final class GunSwitchInput {

    private static List<String> storedGunIds = List.of();

    private GunSwitchInput() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reset() {
        storedGunIds = List.of();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void storeGunList(InputEvent.Key event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen != null
                || event.getKey() != KeyBindings.SWITCH_GUN_KEY.getKey().getValue()
                || event.getAction() != GLFW.GLFW_PRESS
                || minecraft.player == null) {
            return;
        }

        ItemStack heldGun = minecraft.player.getMainHandItem();
        if (IGunGetter.fromItemStack(heldGun) == null) return;

        ArrayList<String> gunIds = new ArrayList<>();
        Inventory inventory = minecraft.player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            getGunId(inventory.getItem(slot)).ifPresent(gunIds::add);
        }

        if (gunIds.size() > 1) {
            storedGunIds = List.copyOf(gunIds);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void switchGun(InputEvent.MouseScrollingEvent event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen != null || !KeyBindings.SWITCH_GUN_KEY.isDown()) return;

        LocalPlayer player = minecraft.player;
        if (player == null) return;

        ItemStack heldGun = player.getMainHandItem();
        if (IGunGetter.fromItemStack(heldGun) == null) return;

        String currentGunId = getGunId(heldGun).orElse(null);
        if (currentGunId == null) return;

        List<String> gunIds = storedGunIds;
        if (gunIds.size() <= 1) return;

        int targetIndex = gunIds.lastIndexOf(currentGunId);
        if (targetIndex < 0) return;

        boolean forward = event.getScrollDelta() < 0.0D;
        targetIndex = forward
                ? (targetIndex + 1) % gunIds.size()
                : (targetIndex - 1 + gunIds.size()) % gunIds.size();

        int targetSlot = -1;
        Inventory inventory = player.getInventory();
        for (int index = 0; index < inventory.getContainerSize(); index++) {
            int slot = forward ? index : inventory.getContainerSize() - 1 - index;
            if (getGunId(inventory.getItem(slot)).filter(gunIds.get(targetIndex)::equals).isPresent()) {
                targetSlot = slot;
                break;
            }
        }

        if (targetSlot < 0) return;

        CgcmNetwork.sendToServer(new SwitchGunPacket(targetSlot));
        event.setCanceled(true);
    }

    private static Optional<String> getGunId(ItemStack itemStack) {
        if (itemStack.isEmpty()) return Optional.empty();
        IGun gun = IGunGetter.fromItemStack(itemStack);
        if (gun == null) return Optional.empty();
        var location = gun.getGunLocation(itemStack);
        return location == null ? Optional.empty() : Optional.of(location.toString());
    }
}
