package dev.xcolorful.cgcmixin.addon.client.init;

import com.mojang.brigadier.CommandDispatcher;
import dev.xcolorful.cgcmixin.addon.client.command.ClientCommand;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import net.minecraft.commands.CommandSourceStack;

@NeedHumanReview
@PureAiGenerated
public class ClientCommandRegistry {

    private static final ClientCommandRegistry INSTANCE = new ClientCommandRegistry();

    @NeedHumanReview
    @PureAiGenerated
    public static ClientCommandRegistry get() {
        return INSTANCE;
    }

    private ClientCommandRegistry() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public void registerClientCommands(CommandDispatcher<CommandSourceStack> dispatcher) {
        ClientCommand.register(dispatcher);
    }
}
