package dev.xcolorful.cgcmixin.addon.core.init;

import com.mojang.brigadier.CommandDispatcher;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.command.ServerCommand;
import net.minecraft.commands.CommandSourceStack;

@NeedHumanReview
@PureAiGenerated
public class CommandRegistry {

    private static final CommandRegistry INSTANCE = new CommandRegistry();

    @NeedHumanReview
    @PureAiGenerated
    public static CommandRegistry get() {
        return INSTANCE;
    }

    private CommandRegistry() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public void registerServerCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        ServerCommand.register(dispatcher);
    }
}
