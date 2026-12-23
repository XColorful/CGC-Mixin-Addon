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
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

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
    public static void collect(ServerPlayer player, int slotIndex) {
        if (slotIndex < 0 || slotIndex >= player.inventoryMenu.slots.size()) return;

        Slot ammoBoxSlot = player.inventoryMenu.getSlot(slotIndex);
        ItemStack ammoBox = ammoBoxSlot.getItem();
        IAmmoBox box = IAmmoBoxGetter.fromItemStack(ammoBox);
        if (box == null) return;

        boolean collected = false;
        for (Slot slot : player.inventoryMenu.slots) {
            if (slot == ammoBoxSlot || !slot.hasItem()) continue;
            if (collectFromSlot(box, ammoBox, slot, player)) {
                collected = true;
            }
        }

        if (collected) {
            ammoBoxSlot.setChanged();
            player.inventoryMenu.broadcastChanges();
            if (player.containerMenu != player.inventoryMenu) {
                player.containerMenu.broadcastChanges();
            }
            player.playSound(SoundEvents.BUNDLE_INSERT, 0.8F,
                    0.8F + player.level().getRandom().nextFloat() * 0.4F);
        }
    }

    private static boolean collectFromSlot(IAmmoBox box, ItemStack ammoBox, Slot slot, ServerPlayer player) {
        ItemStack slotItem = slot.getItem();
        if (slotItem.getItem() instanceof IAmmoBox) return false;
        IAmmo ammo = IAmmoGetter.fromItemStack(slotItem);
        if (ammo == null) return false;

        // 全类型创造弹药盒不能存入
        if (box.isAlmightyAmmo(ammoBox) && box.hasInfiniteFeed(ammoBox)) return false;

        ResourceLocation slotAmmoLocation = ammo.getAmmoLocation(slotItem);
        if (slotAmmoLocation == null || ResourceTag.NULL_LOCATION.equals(slotAmmoLocation)) return false;

        ResourceLocation boxAmmoLocation = box.getAmmoLocation(ammoBox);
        if (boxAmmoLocation == null || ResourceTag.NULL_LOCATION.equals(boxAmmoLocation)) {
            box.setAmmoLocation(ammoBox, slotAmmoLocation);
            boxAmmoLocation = slotAmmoLocation;
        } else if (!boxAmmoLocation.equals(slotAmmoLocation)) {
            return false;
        }

        if (box.hasInfiniteFeed(ammoBox)) {
            if (box.getAmmoCount(ammoBox) == Integer.MAX_VALUE) return false;
            box.setAmmoCount(ammoBox, Integer.MAX_VALUE);
            return true;
        }

        AmmoIndexInstance ammoIndexInstance = ResourceApi.getAmmoIndexInstance(boxAmmoLocation);
        if (ammoIndexInstance == null) return false;

        int boxAmmoCount = box.getAmmoCount(ammoBox);
        long maxSize = (long) ammoIndexInstance.getPojo().getMaxStackSize()
                * SyncConfig.AMMO_BOX_STACK_SIZE.get()
                * (box.getBoxLevel(ammoBox) + 1L);
        int needCount = (int) Math.min(Integer.MAX_VALUE, maxSize - boxAmmoCount);
        if (needCount <= 0) return false;

        ItemStack taken = slot.safeTake(slotItem.getCount(), needCount, player);
        if (taken.isEmpty()) return false;

        box.setAmmoCount(ammoBox, boxAmmoCount + taken.getCount());
        slot.setChanged();
        return true;
    }
}
