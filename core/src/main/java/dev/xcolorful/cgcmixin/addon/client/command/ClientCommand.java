package dev.xcolorful.cgcmixin.addon.client.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.xcolorful.cgcmixin.addon.client.command.ClientDebugCommand;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.command.CommandArg;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

@NeedHumanReview
@PureAiGenerated
public class ClientCommand {

    @NeedHumanReview
    @PureAiGenerated
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(get(CommandArg.CLIENT_ROOT));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LiteralArgumentBuilder<CommandSourceStack> get(String rootName) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal(rootName);
        root.then(ClientDebugCommand.get());
        return root;
    }
}
