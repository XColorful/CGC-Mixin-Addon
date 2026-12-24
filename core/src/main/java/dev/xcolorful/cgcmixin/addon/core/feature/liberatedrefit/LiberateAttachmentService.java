package dev.xcolorful.cgcmixin.addon.core.feature.liberatedrefit;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.rule.RuleRegistry;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import dev.xcolorful.customgun.core.api.item.AttachmentProperty;
import dev.xcolorful.customgun.core.api.item.IAttachment;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.item.attachment.IAttachmentGetter;
import dev.xcolorful.customgun.core.api.item.builder.AttachmentBuilder;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.api.resource.ResourceApi;
import dev.xcolorful.customgun.core.entity.shooter.modifier.ShooterGunModifierManager;
import dev.xcolorful.customgun.core.init.registry.ModItems;
import dev.xcolorful.customgun.core.network.message.shooter.S2CMessageShooterRefit_refresh;
import dev.xcolorful.customgun.core.resource.instance.data.AttachmentIndexInstance;
import dev.xcolorful.customgun.core.util.SendUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * liberateAttachment 游戏规则服务端逻辑：解放目录构建、配件 ID 安装请求与原生改装/卸消息处理。
 */
@NeedHumanReview
@PureAiGenerated
public final class LiberateAttachmentService {

    private static final Comparator<ResourceLocation> LOCATION_ORDER =
            Comparator.comparing(ResourceLocation::getNamespace).thenComparing(ResourceLocation::getPath);

    private LiberateAttachmentService() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isEnabled(ServerPlayer player) {
        return player != null && player.level().getGameRules().getBoolean(RuleRegistry.LIBERATE_ATTACHMENT);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ItemStack buildAttachmentItem(ResourceLocation location, AttachmentCategory category) {
        return AttachmentBuilder.create(ModItems.ATTACHMENT.get())
                .setProperty(AttachmentProperty.ATTACHMENT_LOCATION, ResourceLocation.class, location)
                .setProperty(AttachmentProperty.ATTACHMENT_CATEGORY, AttachmentCategory.class, category)
                .build();
    }

    /**
     * 从当前公共配件索引构建某类别的兼容候选配件。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static List<ItemStack> buildCandidates(IGun iGun, ItemStack gunItem, AttachmentCategory category) {
        List<Map.Entry<ResourceLocation, AttachmentIndexInstance>> entries =
                new ArrayList<>(ResourceApi.getAllAttachmentIndexInstance());
        entries.sort(Map.Entry.comparingByKey(LOCATION_ORDER));

        List<ItemStack> candidates = new ArrayList<>();
        Set<ResourceLocation> seen = new HashSet<>();
        for (Map.Entry<ResourceLocation, AttachmentIndexInstance> entry : entries) {
            var location = entry.getKey();
            AttachmentIndexInstance instance = entry.getValue();
            if (location == null || instance == null || !seen.add(location)) continue;
            if (instance.getPojo().getHideInGame()) continue;
            if (instance.getPojo().getAttachmentCategory() != category) continue;

            ItemStack candidate = buildAttachmentItem(location, category);
            @Nullable IAttachment iAttachment = IAttachmentGetter.fromItemStack(candidate);
            if (iAttachment == null || iAttachment.getAttachmentCategory(candidate) != category) continue;
            if (!iGun.canInstallAttachment(gunItem, candidate)) continue;
            candidates.add(candidate);
        }
        return candidates;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void installFromId(ServerPlayer player,
                                     ResourceLocation attachmentLocation,
                                     int gunSlotIndex,
                                     AttachmentCategory category) {
        if (player == null || attachmentLocation == null || category == null
                || category == AttachmentCategory.NONE) return;
        if (!isEnabled(player)) return;

        Inventory inventory = player.getInventory();
        if (gunSlotIndex < 0 || gunSlotIndex >= inventory.getContainerSize()) return;
        ItemStack gunItem = inventory.getItem(gunSlotIndex);
        @Nullable IGun iGun = IGunGetter.fromItemStack(gunItem);
        if (iGun == null || iGun.hasAttachmentLock(gunItem)) return;

        ILivingShooter iLivingShooter = ILivingShooterGetter.cgc$fromLivingEntity(player);
        if (!iLivingShooter.cgc$canRefit()) return;

        @Nullable AttachmentIndexInstance instance = ResourceApi.getAttachmentIndexInstance(attachmentLocation);
        if (instance == null || instance.getPojo().getHideInGame()) return;
        if (instance.getPojo().getAttachmentCategory() != category) return;

        ItemStack candidate = buildAttachmentItem(attachmentLocation, category);
        @Nullable IAttachment iAttachment = IAttachmentGetter.fromItemStack(candidate);
        if (iAttachment == null || iAttachment.getAttachmentCategory(candidate) != category) return;
        if (!iGun.canInstallAttachment(gunItem, candidate)) return;

        ItemStack oldAttachment = iGun.getAttachment(gunItem, category);
        if (!iGun.installAttachment(gunItem, candidate)) return;

        returnAttachmentOrDrop(player, inventory, oldAttachment);
        if (category == AttachmentCategory.MAGAZINE) {
            iGun.unloadAmmo(player, gunItem);
        }
        ShooterGunModifierManager.postChangeEvent(player, gunItem);
        player.inventoryMenu.broadcastChanges();
        SendUtils.sendMessageToPlayer(player, new S2CMessageShooterRefit_refresh());
    }

    /**
     * 原生安装消息的服务端包装：解放模式下拒绝虚拟槽位安装并刷新界面；否则执行原生安装流程。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void handleNativeInstall(ServerPlayer player, int attachmentSlotIndex, int gunSlotIndex,
                                           AttachmentCategory expectedCategory) {
        if (player == null) return;
        if (isEnabled(player)) {
            SendUtils.sendMessageToPlayer(player, new S2CMessageShooterRefit_refresh());
            return;
        }

        Inventory inventory = player.getInventory();
        if (gunSlotIndex < 0 || gunSlotIndex >= inventory.getContainerSize()) return;
        if (attachmentSlotIndex < 0 || attachmentSlotIndex >= inventory.getContainerSize()) return;

        ItemStack gunItem = inventory.getItem(gunSlotIndex);
        @Nullable IGun iGun = IGunGetter.fromItemStack(gunItem);
        if (iGun == null || iGun.hasAttachmentLock(gunItem)) return;

        ILivingShooter iLivingShooter = ILivingShooterGetter.cgc$fromLivingEntity(player);
        if (!iLivingShooter.cgc$canRefit()) return;

        ItemStack attachmentItem = inventory.getItem(attachmentSlotIndex);
        @Nullable IAttachment iAttachment = IAttachmentGetter.fromItemStack(attachmentItem);
        if (iAttachment == null) return;

        AttachmentCategory attachmentCategory = iAttachment.getAttachmentCategory(attachmentItem);
        if (attachmentCategory != expectedCategory) return;

        ItemStack oldAttachment = iGun.getAttachment(gunItem, attachmentCategory);
        if (!iGun.installAttachment(gunItem, attachmentItem)) return;
        inventory.setItem(attachmentSlotIndex, ItemStack.EMPTY);

        returnAttachmentOrDrop(player, inventory, oldAttachment);
        if (attachmentCategory == AttachmentCategory.MAGAZINE) {
            iGun.unloadAmmo(player, gunItem);
        }
        ShooterGunModifierManager.postChangeEvent(player, gunItem);
        player.inventoryMenu.broadcastChanges();
        SendUtils.sendMessageToPlayer(player, new S2CMessageShooterRefit_refresh());
    }

    /**
     * 原生卸配件消息的服务端处理（解放模式下同样由 Addon 完成）。
     */
    @NeedHumanReview
    @PureAiGenerated
    public static void handleNativeUnload(ServerPlayer player, int gunSlotIndex, AttachmentCategory category) {
        if (player == null || category == null) return;

        Inventory inventory = player.getInventory();
        if (gunSlotIndex < 0 || gunSlotIndex >= inventory.getContainerSize()) return;

        ItemStack gunItem = inventory.getItem(gunSlotIndex);
        @Nullable IGun iGun = IGunGetter.fromItemStack(gunItem);
        if (iGun == null || iGun.hasAttachmentLock(gunItem)) return;

        ILivingShooter iLivingShooter = ILivingShooterGetter.cgc$fromLivingEntity(player);
        if (!iLivingShooter.cgc$canRefit()) return;

        ItemStack attachmentItem = iGun.getAttachment(gunItem, category);
        if (attachmentItem.isEmpty()) return;

        returnAttachmentOrDrop(player, inventory, attachmentItem);
        iGun.removeAttachment(gunItem, category);

        if (category == AttachmentCategory.MAGAZINE) {
            iGun.unloadAmmo(player, gunItem);
        }
        ShooterGunModifierManager.postChangeEvent(player, gunItem);
        player.inventoryMenu.broadcastChanges();
        SendUtils.sendMessageToPlayer(player, new S2CMessageShooterRefit_refresh());
    }

    private static void returnAttachmentOrDrop(ServerPlayer player, Inventory inventory, ItemStack attachment) {
        if (attachment.isEmpty()) return;
        // 创造模式下 Inventory#add 会在满背包时静默丢弃溢出物品并返回 true，先判空位再添加
        if (inventory.getFreeSlot() == -1 || !inventory.add(attachment)) {
            player.drop(attachment, false);
        }
    }
}
