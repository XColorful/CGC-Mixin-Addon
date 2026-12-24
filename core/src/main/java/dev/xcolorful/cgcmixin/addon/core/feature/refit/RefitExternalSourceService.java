package dev.xcolorful.cgcmixin.addon.core.feature.refit;

import dev.xcolorful.cgcmixin.addon.CgcmAddon;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.compat.createstorage.CreateStorageCompat;
import dev.xcolorful.cgcmixin.addon.core.compat.sophisticated.SophisticatedBackpacksCompat;
import dev.xcolorful.cgcmixin.addon.core.config.CgcmConfig;
import dev.xcolorful.cgcmixin.addon.core.feature.liberatedrefit.LiberateAttachmentService;
import dev.xcolorful.cgcmixin.addon.core.network.message.refit.RefitSourceSnapshotPacket;
import dev.xcolorful.cgcmixin.addon.core.util.SendUtils;
import dev.xcolorful.customgun.core.api.entity.ILivingShooter;
import dev.xcolorful.customgun.core.api.entity.shooter.ILivingShooterGetter;
import dev.xcolorful.customgun.core.api.item.IAttachment;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.item.attachment.IAttachmentGetter;
import dev.xcolorful.customgun.core.api.item.gun.IGunGetter;
import dev.xcolorful.customgun.core.api.minecraft.capability.IInventoryCapability;
import dev.xcolorful.customgun.core.entity.shooter.modifier.ShooterGunModifierManager;
import dev.xcolorful.customgun.core.network.message.shooter.S2CMessageShooterRefit_refresh;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 改装界面外部配件来源（随身精妙背包 / Create Storage 背包 / 附近通用容器）的服务端解析与安装。
 */
@NeedHumanReview
@PureAiGenerated
public final class RefitExternalSourceService {

    public static final int MAX_CANDIDATES = 256;

    private static final Map<UUID, Integer> LAST_REQUEST_IDS = new ConcurrentHashMap<>();
    private static volatile RefitContainerResolver containerResolver;

    private RefitExternalSourceService() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void registerContainerResolver(RefitContainerResolver resolver) {
        containerResolver = resolver;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void handleRefreshRequest(ServerPlayer player, int requestId) {
        if (player == null) return;
        LAST_REQUEST_IDS.put(player.getUUID(), requestId);
        sendSnapshot(player, requestId);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void sendSnapshot(ServerPlayer player, int requestId) {
        List<RefitExternalCandidate> candidates;
        try {
            candidates = collectCandidates(player);
        } catch (RuntimeException | LinkageError error) {
            CgcmAddon.LOGGER.warn("[cgcmaddon] failed to collect refit external candidates", error);
            candidates = List.of();
        }
        SendUtils.sendMessageToPlayer(player, new RefitSourceSnapshotPacket(requestId, candidates));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static List<RefitExternalCandidate> collectCandidates(ServerPlayer player) {
        ItemStack gunItem = player.getMainHandItem();
        @Nullable IGun iGun = IGunGetter.fromItemStack(gunItem);
        if (iGun == null || iGun.hasAttachmentLock(gunItem)) return List.of();

        List<RefitExternalCandidate> candidates = new ArrayList<>();

        int[] ordinal = {0};
        SophisticatedBackpacksCompat.visitInventoryBackpacks(player, handler -> {
            int currentOrdinal = ordinal[0]++;
            collectFromHandler(handler, gunItem, iGun,
                    RefitSourceLocator.KIND_SOPHISTICATED_BACKPACK, currentOrdinal, "", candidates);
            return candidates.size() >= MAX_CANDIDATES;
        });
        if (candidates.size() >= MAX_CANDIDATES) return List.copyOf(candidates);

        ordinal[0] = 0;
        CreateStorageCompat.visitBackpacks(player, handler -> {
            int currentOrdinal = ordinal[0]++;
            collectFromHandler(handler, gunItem, iGun,
                    RefitSourceLocator.KIND_CREATE_STORAGE_BACKPACK, currentOrdinal, "", candidates);
            return candidates.size() >= MAX_CANDIDATES;
        });
        if (candidates.size() >= MAX_CANDIDATES) return List.copyOf(candidates);

        if (CgcmConfig.enableContainerReader()) {
            collectNearby(player, gunItem, iGun, candidates);
        }
        return List.copyOf(candidates.size() > MAX_CANDIDATES
                ? candidates.subList(0, MAX_CANDIDATES) : candidates);
    }

    private static void collectFromHandler(IInventoryCapability handler, ItemStack gunItem, IGun iGun,
                                           int kind, int ordinal, String key,
                                           List<RefitExternalCandidate> candidates) {
        for (int slot = 0; slot < handler.getContainerSize() && candidates.size() < MAX_CANDIDATES; slot++) {
            ItemStack stack = handler.getItemReadOnly(slot);
            if (stack.isEmpty()) continue;

            @Nullable IAttachment iAttachment = IAttachmentGetter.fromItemStack(stack);
            if (iAttachment == null) continue;
            var attachmentLocation = iAttachment.getAttachmentLocation(stack);
            AttachmentCategory category = iAttachment.getAttachmentCategory(stack);
            if (attachmentLocation == null || category == null || category == AttachmentCategory.NONE) continue;
            if (!iGun.canInstallAttachment(gunItem, stack)) continue;

            ItemStack simulated = handler.extractItem(slot, 1, true);
            if (simulated.getCount() != 1 || !ItemStack.isSameItemSameTags(stack, simulated)) continue;

            candidates.add(new RefitExternalCandidate(
                    stack.copy(),
                    attachmentLocation,
                    category,
                    new RefitSourceLocator(kind, ordinal, key, slot)
            ));
        }
    }

    private static void collectNearby(ServerPlayer player, ItemStack gunItem, IGun iGun,
                                      List<RefitExternalCandidate> candidates) {
        Level level = player.level();
        BlockPos origin = player.blockPosition();
        int radius = Math.max(0, CgcmConfig.containerScanRadius());
        BlockPos min = origin.offset(-radius, -1, -radius);
        BlockPos max = origin.offset(radius, 1, radius);

        List<BlockPos> positions = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(min, max)) {
            positions.add(pos.immutable());
        }
        positions.sort(Comparator.comparingLong(BlockPos::asLong));

        for (BlockPos pos : positions) {
            if (candidates.size() >= MAX_CANDIDATES) return;
            if (!level.isLoaded(pos)) continue;
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity == null) continue;

            IInventoryCapability handler;
            try {
                handler = resolveBlockHandler(blockEntity);
            } catch (RuntimeException | LinkageError error) {
                CgcmAddon.LOGGER.warn("[cgcmaddon] unreadable nearby container at {}", pos, error);
                continue;
            }
            if (handler == null) continue;

            collectFromHandler(handler, gunItem, iGun,
                    RefitSourceLocator.KIND_NEARBY_BLOCK, 0, encodeKey(level, pos), candidates);
        }
    }

    @Nullable
    private static IInventoryCapability resolveBlockHandler(BlockEntity blockEntity) {
        var resolver = containerResolver;
        return resolver == null ? null : resolver.resolve(blockEntity);
    }

    private static String encodeKey(Level level, BlockPos pos) {
        return level.dimension().location() + "|" + pos.getX() + "|" + pos.getY() + "|" + pos.getZ();
    }

    @Nullable
    private static BlockPos parseKey(Level level, String key) {
        if (key == null) return null;
        String[] parts = key.split("\\|");
        if (parts.length != 4) return null;
        if (!level.dimension().location().toString().equals(parts[0])) return null;
        try {
            return new BlockPos(Integer.parseInt(parts[1]), Integer.parseInt(parts[2]), Integer.parseInt(parts[3]));
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void install(ServerPlayer player,
                               ResourceLocation expectedAttachmentLocation,
                               AttachmentCategory expectedCategory,
                               RefitSourceLocator locator,
                               int gunSlotIndex) {
        if (player == null || expectedAttachmentLocation == null || expectedCategory == null || locator == null) return;

        if (LiberateAttachmentService.isEnabled(player)) {
            refreshScreen(player);
            return;
        }

        Inventory inventory = player.getInventory();
        if (gunSlotIndex < 0 || gunSlotIndex >= inventory.getContainerSize()) {
            refreshScreen(player);
            return;
        }
        ItemStack gunItem = inventory.getItem(gunSlotIndex);
        @Nullable IGun iGun = IGunGetter.fromItemStack(gunItem);
        if (iGun == null || iGun.hasAttachmentLock(gunItem)) {
            refreshScreen(player);
            return;
        }

        ILivingShooter iLivingShooter = ILivingShooterGetter.cgc$fromLivingEntity(player);
        if (!iLivingShooter.cgc$canRefit()) return;

        boolean installed = false;
        try {
            installed = switch (locator.kind()) {
                case RefitSourceLocator.KIND_SOPHISTICATED_BACKPACK ->
                        installFromCarriedSophisticated(player, locator, gunItem, iGun, gunSlotIndex,
                                expectedAttachmentLocation, expectedCategory);
                case RefitSourceLocator.KIND_CREATE_STORAGE_BACKPACK ->
                        installFromCarriedCreateStorage(player, locator, gunItem, iGun, gunSlotIndex,
                                expectedAttachmentLocation, expectedCategory);
                case RefitSourceLocator.KIND_NEARBY_BLOCK ->
                        installFromNearbyBlock(player, locator, gunItem, iGun, gunSlotIndex,
                                expectedAttachmentLocation, expectedCategory);
                default -> false;
            };
        } catch (RuntimeException | LinkageError error) {
            CgcmAddon.LOGGER.error("[cgcmaddon] refit external install failed; stopping without retry", error);
        }

        refreshScreen(player);
        if (!installed) return;
    }

    private static boolean installFromCarriedSophisticated(ServerPlayer player, RefitSourceLocator locator,
                                                           ItemStack gunItem, IGun iGun, int gunSlotIndex,
                                                           ResourceLocation expectedAttachmentLocation,
                                                           AttachmentCategory expectedCategory) {
        int[] ordinal = {0};
        boolean[] installed = {false};
        SophisticatedBackpacksCompat.mutateInventoryBackpacks(player, handler -> {
            int current = ordinal[0]++;
            if (current != locator.ordinal()) return false;
            installed[0] = installFromHandler(handler, locator.slot(), player, gunItem, iGun, gunSlotIndex,
                    expectedAttachmentLocation, expectedCategory);
            return true;
        });
        return installed[0];
    }

    private static boolean installFromCarriedCreateStorage(ServerPlayer player, RefitSourceLocator locator,
                                                           ItemStack gunItem, IGun iGun, int gunSlotIndex,
                                                           ResourceLocation expectedAttachmentLocation,
                                                           AttachmentCategory expectedCategory) {
        int[] ordinal = {0};
        boolean[] installed = {false};
        CreateStorageCompat.mutateBackpacks(player, handler -> {
            int current = ordinal[0]++;
            if (current != locator.ordinal()) return false;
            installed[0] = installFromHandler(handler, locator.slot(), player, gunItem, iGun, gunSlotIndex,
                    expectedAttachmentLocation, expectedCategory);
            return true;
        });
        return installed[0];
    }

    private static boolean installFromNearbyBlock(ServerPlayer player, RefitSourceLocator locator,
                                                  ItemStack gunItem, IGun iGun, int gunSlotIndex,
                                                  ResourceLocation expectedAttachmentLocation,
                                                  AttachmentCategory expectedCategory) {
        if (!CgcmConfig.enableContainerReader()) return false;
        Level level = player.level();
        BlockPos pos = parseKey(level, locator.key());
        if (pos == null) return false;

        int radius = Math.max(0, CgcmConfig.containerScanRadius());
        BlockPos origin = player.blockPosition();
        if (Math.abs(pos.getX() - origin.getX()) > radius
                || Math.abs(pos.getZ() - origin.getZ()) > radius
                || Math.abs(pos.getY() - origin.getY()) > 1) {
            return false;
        }
        if (!level.isLoaded(pos)) return false;
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (blockEntity == null) return false;

        IInventoryCapability handler = resolveBlockHandler(blockEntity);
        if (handler == null) return false;

        boolean installed = installFromHandler(handler, locator.slot(), player, gunItem, iGun, gunSlotIndex,
                expectedAttachmentLocation, expectedCategory);
        if (installed) blockEntity.setChanged();
        return installed;
    }

    private static boolean installFromHandler(IInventoryCapability handler, int slot, ServerPlayer player,
                                              ItemStack gunItem, IGun iGun, int gunSlotIndex,
                                              ResourceLocation expectedAttachmentLocation,
                                              AttachmentCategory expectedCategory) {
        if (slot < 0 || slot >= handler.getContainerSize()) return false;

        ItemStack expectedStack = handler.getItemReadOnly(slot).copy();
        if (expectedStack.isEmpty()) return false;
        @Nullable IAttachment iAttachment = IAttachmentGetter.fromItemStack(expectedStack);
        if (iAttachment == null) return false;
        if (!expectedAttachmentLocation.equals(iAttachment.getAttachmentLocation(expectedStack))) return false;

        AttachmentCategory category = iAttachment.getAttachmentCategory(expectedStack);
        if (category != expectedCategory) return false;
        if (!iGun.canInstallAttachment(gunItem, expectedStack)) return false;

        ItemStack simulated = handler.extractItem(slot, 1, true);
        if (simulated.getCount() != 1 || !ItemStack.isSameItemSameTags(expectedStack, simulated)) return false;

        ItemStack gunSnapshot = gunItem.copy();
        ItemStack extracted = handler.extractItem(slot, 1, false);
        if (extracted.isEmpty()) return false;
        if (!ItemStack.isSameItemSameTags(expectedStack, extracted)) {
            returnExtracted(handler, slot, extracted, player);
            return false;
        }

        ItemStack oldAttachment = iGun.getAttachment(gunItem, category);
        boolean ok;
        try {
            ok = iGun.installAttachment(gunItem, extracted);
        } catch (RuntimeException | LinkageError error) {
            restoreGun(player, gunSlotIndex, gunItem, gunSnapshot);
            returnExtracted(handler, slot, extracted, player);
            throw error;
        }

        if (!ok) {
            restoreGun(player, gunSlotIndex, gunItem, gunSnapshot);
            returnExtracted(handler, slot, extracted, player);
            return false;
        }

        if (!oldAttachment.isEmpty()) {
            Inventory inventory = player.getInventory();
            // 创造模式下 Inventory#add 会在满背包时静默丢弃溢出物品并返回 true，先判空位再添加
            if (inventory.getFreeSlot() == -1 || !inventory.add(oldAttachment)) {
                player.drop(oldAttachment, false);
            }
        }
        if (category == AttachmentCategory.MAGAZINE) {
            iGun.unloadAmmo(player, gunItem);
        }
        ShooterGunModifierManager.postChangeEvent(player, gunItem);
        return true;
    }

    private static void restoreGun(ServerPlayer player, int gunSlotIndex, ItemStack gunItem, ItemStack snapshot) {
        if (ItemStack.matches(gunItem, snapshot)) return;
        player.getInventory().setItem(gunSlotIndex, snapshot.copy());
        player.inventoryMenu.broadcastChanges();
    }

    private static void returnExtracted(IInventoryCapability handler, int slot, ItemStack extracted,
                                        ServerPlayer player) {
        ItemStack remain = handler.insertItem(slot, extracted, false);
        if (!remain.isEmpty()) {
            CgcmAddon.LOGGER.warn("[cgcmaddon] can't fully return extracted attachment to refit source slot {}", slot);
            player.drop(remain, false);
        }
    }

    private static void refreshScreen(ServerPlayer player) {
        player.inventoryMenu.broadcastChanges();
        dev.xcolorful.customgun.core.util.SendUtils.sendMessageToPlayer(player, new S2CMessageShooterRefit_refresh());
        int requestId = LAST_REQUEST_IDS.getOrDefault(player.getUUID(), 0);
        sendSnapshot(player, requestId);
    }
}
