package dev.xcolorful.cgcmixin.addon.core.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;

@NeedHumanReview
@PureAiGenerated
public class ServerCommand {

    @NeedHumanReview
    @PureAiGenerated
    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(get(CommandArg.MOD_ID));
        dispatcher.register(get(CommandArg.MOD_ID_OLD1));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static LiteralArgumentBuilder<CommandSourceStack> get(String rootName) {
        LiteralArgumentBuilder<CommandSourceStack> root = Commands.literal(rootName);
        root.then(AddonDebugCommand.get());
        return root;
    }
}
