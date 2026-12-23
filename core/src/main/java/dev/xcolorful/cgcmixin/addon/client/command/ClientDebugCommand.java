package dev.xcolorful.cgcmixin.addon.client.command;

import com.mojang.brigadier.CommandDispatcher;
import dev.xcolorful.cgcmixin.addon.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.client.config.ClientSyncedConfig;
import dev.xcolorful.cgcmixin.addon.config.CgcmClientConfig;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

    @PureAiGenerated
    @NeedHumanReview
public final class ClientDebugCommand {

    private ClientDebugCommand() {
    }

    @PureAiGenerated
    @NeedHumanReview
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("cgcmaddonclient")
                .then(Commands.literal("debug")
                        .then(Commands.literal("status")
                                .executes(context -> status(context.getSource())))));
    }

    @PureAiGenerated
    @NeedHumanReview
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
        dev.xcolorful.cgcmixin.addon.CgcmAddon.LOGGER.info("[cgcmaddon-debug] {}", message);
        source.sendSuccess(() -> Component.literal(message), false);
        return 1;
    }
}
