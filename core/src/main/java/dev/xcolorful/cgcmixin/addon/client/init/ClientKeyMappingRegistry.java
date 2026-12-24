package dev.xcolorful.cgcmixin.addon.client.init;

import dev.xcolorful.cgcmixin.addon.client.init.registry.ClientInputCategory;
import dev.xcolorful.cgcmixin.addon.client.input.player.SwitchGunKey;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import net.minecraft.client.KeyMapping;
import org.jetbrains.annotations.ApiStatus;

import java.util.function.Consumer;

@NeedHumanReview
@PureAiGenerated
public class ClientKeyMappingRegistry {

    private static final ClientKeyMappingRegistry INSTANCE = new ClientKeyMappingRegistry();

    @NeedHumanReview
    @PureAiGenerated
    public static ClientKeyMappingRegistry get() {
        return INSTANCE;
    }

    private ClientKeyMappingRegistry() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public void registerKeyMappings(Consumer<KeyMapping> register) {
        // player
        register.accept(SwitchGunKey.get().getKeyMapping().get());
    }

    @NeedHumanReview
    @PureAiGenerated
    @ApiStatus.AvailableSince("1.21.10")
    public void registerInputCategories(Consumer<String> register) { // Consumer<KeyMapping.Category> register
        register.accept(ClientInputCategory.PLAYER);
    }
}
