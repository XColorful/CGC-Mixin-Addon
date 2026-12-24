package dev.xcolorful.cgcmixin.addon.client.command;

import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.xcolorful.cgcmixin.addon.CgcmAddon;
import dev.xcolorful.cgcmixin.addon.client.config.CgcmClientConfig;
import dev.xcolorful.cgcmixin.addon.client.config.ClientSyncedConfig;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.command.CommandArg;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

@NeedHumanReview
@PureAiGenerated
public final class ClientDebugCommand {

    private ClientDebugCommand() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LiteralArgumentBuilder<CommandSourceStack> get() {
        return Commands.literal(CommandArg.DEBUG)
                .then(Commands.literal(CommandArg.STATUS)
                        .executes(context -> status(context.getSource())));
    }

    @NeedHumanReview
    @PureAiGenerated
    private static int status(CommandSourceStack source) {
        String message = "cgcmaddon client status"
                + " synced{fastSwap=" + ClientSyncedConfig.enableFastSwapGun()
                + ", shootWhileReloading=" + ClientSyncedConfig.enableShootWhileReloading()
                + ", liberateAttachment=" + ClientSyncedConfig.liberateAttachment() + "}"
                + " client{shootWhileReloading=" + CgcmClientConfig.enableShootWhileReloading()
                + ", attachmentDetail=" + CgcmClientConfig.enableAttachmentDetail()
                + ", showItemRelation=" + CgcmClientConfig.showItemRelation()
                + ", showItemRelationInSophisticatedStorage="
                + CgcmClientConfig.showItemRelationInSophisticatedStorage()
                + ", meleeWeaponList=" + CgcmClientConfig.MELEE_WEAPON_LIST.get() + "}";
        CgcmAddon.LOGGER.info("[cgcmaddon-debug] {}", message);
        source.sendSuccess(() -> Component.literal(message), false);
        return 1;
    }
}
