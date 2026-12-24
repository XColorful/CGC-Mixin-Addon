package dev.xcolorful.cgcmixin.addon.client.input;

import dev.xcolorful.cgcmixin.addon.client.input.player.SwitchGunKey;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.network.message.player.SwitchGunPacket;
import dev.xcolorful.cgcmixin.addon.core.util.SendUtils;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * TAB + 滚轮快速切枪：按住按键时收集物品栏中的枪械列表，滚轮按列表循环请求服务端交换槽位。
 */
@NeedHumanReview
@PureAiGenerated
public final class GunSwitchInput {

    private static List<ResourceLocation> storedGunLocations = List.of();

    private GunSwitchInput() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reset() {
        storedGunLocations = List.of();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void storeGunList() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen != null || minecraft.player == null) return;

        ItemStack heldGunItem = minecraft.player.getMainHandItem();
        @Nullable IGun heldGun = IGunGetter.fromItemStack(heldGunItem);
        if (heldGun == null) return;

        ArrayList<ResourceLocation> gunLocations = new ArrayList<>();
        Inventory inventory = minecraft.player.getInventory();
        for (int slot = 0; slot < inventory.getContainerSize(); slot++) {
            @Nullable var gunLocation = getGunLocation(inventory.getItem(slot));
            if (gunLocation != null) gunLocations.add(gunLocation);
        }

        if (gunLocations.size() > 1) {
            storedGunLocations = List.copyOf(gunLocations);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean switchGun(double scrollDeltaY) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen != null || !SwitchGunKey.get().getKeyMapping().get().isDown()) return false;

        LocalPlayer player = minecraft.player;
        if (player == null) return false;

        ItemStack heldGunItem = player.getMainHandItem();
        @Nullable IGun heldGun = IGunGetter.fromItemStack(heldGunItem);
        if (heldGun == null) return false;

        @Nullable var currentGunLocation = getGunLocation(heldGunItem);
        if (currentGunLocation == null) return false;

        List<ResourceLocation> gunLocations = storedGunLocations;
        if (gunLocations.size() <= 1) return false;

        int targetIndex = gunLocations.lastIndexOf(currentGunLocation);
        if (targetIndex < 0) return false;

        boolean forward = scrollDeltaY < 0.0D;
        targetIndex = forward
                ? (targetIndex + 1) % gunLocations.size()
                : (targetIndex - 1 + gunLocations.size()) % gunLocations.size();

        int targetSlot = -1;
        Inventory inventory = player.getInventory();
        for (int index = 0; index < inventory.getContainerSize(); index++) {
            int slot = forward ? index : inventory.getContainerSize() - 1 - index;
            @Nullable var gunLocation = getGunLocation(inventory.getItem(slot));
            if (gunLocations.get(targetIndex).equals(gunLocation)) {
                targetSlot = slot;
                break;
            }
        }

        if (targetSlot < 0) return false;

        SendUtils.sendMessageToServer(new SwitchGunPacket(targetSlot));
        return true;
    }

    @NeedHumanReview
    @PureAiGenerated
    private static @Nullable ResourceLocation getGunLocation(ItemStack gunItem) {
        if (gunItem.isEmpty()) return null;
        @Nullable IGun gun = IGunGetter.fromItemStack(gunItem);
        if (gun == null) return null;
        return gun.getGunLocation(gunItem);
    }
}
