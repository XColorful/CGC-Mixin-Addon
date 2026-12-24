package dev.xcolorful.cgcmixin.addon.client.feature.liberatedrefit;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.client.config.ClientSyncedConfig;
import dev.xcolorful.cgcmixin.addon.core.feature.liberatedrefit.LiberateAttachmentService;
import dev.xcolorful.cgcmixin.addon.core.network.message.refit.LiberateAttachmentInstallPacket;
import dev.xcolorful.cgcmixin.addon.core.util.SendUtils;
import dev.xcolorful.customgun.client.api.sound.attachment.AttachmentSoundType;
import dev.xcolorful.customgun.client.sound.SoundPlayManager;
import dev.xcolorful.customgun.core.api.item.IAttachment;
import dev.xcolorful.customgun.core.api.item.IGun;
import dev.xcolorful.customgun.core.api.item.attachment.AttachmentCategory;
import dev.xcolorful.customgun.core.api.item.attachment.IAttachmentGetter;
import dev.xcolorful.customgun.core.util.InventoryUtils;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * 解放模式客户端：构建候选目录与发送配件 ID 安装请求。
 */
@NeedHumanReview
@PureAiGenerated
public final class LiberatedRefitClientService {

    private LiberatedRefitClientService() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static boolean isLiberated() {
        return ClientSyncedConfig.liberateAttachment();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static List<ItemStack> getCandidates(IGun iGun, ItemStack gunItem, AttachmentCategory category) {
        return LiberateAttachmentService.buildCandidates(iGun, gunItem, category);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void onCandidatePressed(ItemStack candidate, Inventory inventory, AttachmentCategory category) {
        if (candidate == null || candidate.isEmpty() || category == null) return;
        @Nullable IAttachment iAttachment = IAttachmentGetter.fromItemStack(candidate);
        if (iAttachment == null) return;
        if (iAttachment.getAttachmentCategory(candidate) != category) return;
        var attachmentLocation = iAttachment.getAttachmentLocation(candidate);
        if (attachmentLocation == null) return;

        SoundPlayManager.get().playerRefitSound(candidate, inventory.player, AttachmentSoundType.INSTALL_SOUND);
        SendUtils.sendMessageToServer(new LiberateAttachmentInstallPacket(
                attachmentLocation,
                InventoryUtils.getSelectedSlot(inventory),
                category
        ));
    }
}
