package dev.xcolorful.cgcmixin.addon.core.feature.ammoboxcollect;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.core.api.item.IAmmoBox;
import dev.xcolorful.customgun.core.api.item.IAmmo;
import dev.xcolorful.customgun.core.api.item.ammo.IAmmoGetter;
import dev.xcolorful.customgun.core.api.item.ammobox.IAmmoBoxGetter;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import dev.xcolorful.customgun.core.api.resource.ResourceTag;
import dev.xcolorful.customgun.core.config.SyncConfig;
import dev.xcolorful.customgun.core.resource.instance.data.AmmoIndexInstance;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/**
 * 弹药盒批量收集：把玩家物品栏中所有可用于该弹药盒的弹药移入弹药盒。
 */
@NeedHumanReview
@PureAiGenerated
public final class AmmoBoxCollectService {

    private AmmoBoxCollectService() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void collect(ServerPlayer player, int inventorySlot) {
        Inventory inventory = player.getInventory();
        if (inventorySlot < 0 || inventorySlot >= inventory.getContainerSize()) return;

        ItemStack ammoBoxItem = inventory.getItem(inventorySlot);
        @Nullable IAmmoBox box = IAmmoBoxGetter.fromItemStack(ammoBoxItem);
        if (box == null) return;

        boolean collected = false;
        for (int index = 0; index < inventory.getContainerSize(); index++) {
            if (index == inventorySlot) continue;
            ItemStack slotItem = inventory.getItem(index);
            if (slotItem.isEmpty()) continue;
            if (collectFromStack(box, ammoBoxItem, slotItem, index, inventory)) {
                collected = true;
            }
        }

        if (collected) {
            inventory.setChanged();
            player.inventoryMenu.broadcastChanges();
            if (player.containerMenu != player.inventoryMenu) {
                player.containerMenu.broadcastChanges();
            }
            player.playNotifySound(SoundEvents.BUNDLE_INSERT, SoundSource.PLAYERS, 0.8F,
                    0.8F + player.level().getRandom().nextFloat() * 0.4F);
        }
    }

    private static boolean collectFromStack(IAmmoBox box, ItemStack ammoBoxItem, ItemStack slotItem,
                                            int slotIndex, Inventory inventory) {
        if (slotItem.getItem() instanceof IAmmoBox) return false;
        @Nullable IAmmo ammo = IAmmoGetter.fromItemStack(slotItem);
        if (ammo == null) return false;

        // 全类型创造弹药盒不能存入
        if (box.isAlmightyAmmo(ammoBoxItem) && box.hasInfiniteFeed(ammoBoxItem)) return false;

        @Nullable var slotAmmoLocation = ammo.getAmmoLocation(slotItem);
        if (slotAmmoLocation == null || ResourceTag.NULL_LOCATION.equals(slotAmmoLocation)) return false;

        @Nullable var boxAmmoLocation = box.getAmmoLocation(ammoBoxItem);
        if (boxAmmoLocation == null || ResourceTag.NULL_LOCATION.equals(boxAmmoLocation)) {
            box.setAmmoLocation(ammoBoxItem, slotAmmoLocation);
            boxAmmoLocation = slotAmmoLocation;
        } else if (!boxAmmoLocation.equals(slotAmmoLocation)) {
            return false;
        }

        if (box.hasInfiniteFeed(ammoBoxItem)) {
            if (box.getAmmoCount(ammoBoxItem) == Integer.MAX_VALUE) return false;
            box.setAmmoCount(ammoBoxItem, Integer.MAX_VALUE);
            return true;
        }

        @Nullable AmmoIndexInstance ammoIndexInstance = ResourceApi.getAmmoIndexInstance(boxAmmoLocation);
        if (ammoIndexInstance == null) return false;

        int boxAmmoCount = box.getAmmoCount(ammoBoxItem);
        long maxSize = (long) ammoIndexInstance.getPojo().getMaxStackSize()
                * SyncConfig.AMMO_BOX_STACK_SIZE.get()
                * (box.getBoxLevel(ammoBoxItem) + 1L);
        int needCount = (int) Math.min(Integer.MAX_VALUE, maxSize - boxAmmoCount);
        if (needCount <= 0) return false;

        int takeCount = Math.min(slotItem.getCount(), needCount);
        ItemStack taken = slotItem.split(takeCount);
        if (taken.isEmpty()) return false;

        inventory.setItem(slotIndex, slotItem.isEmpty() ? ItemStack.EMPTY : slotItem);
        box.setAmmoCount(ammoBoxItem, boxAmmoCount + taken.getCount());
        return true;
    }
}
