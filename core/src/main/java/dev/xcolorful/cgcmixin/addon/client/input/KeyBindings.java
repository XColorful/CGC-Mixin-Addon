package dev.xcolorful.cgcmixin.addon.client.input;

import com.mojang.blaze3d.platform.InputConstants;
import dev.xcolorful.cgcmixin.addon.CgcmAddon;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.settings.KeyConflictContext;
import net.minecraftforge.client.settings.KeyModifier;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.lwjgl.glfw.GLFW;

@NeedHumanReview(todo = "注册按键和按键实现都改成跟CGC一样的结构，参考CGC Tactical Addon")
@PureAiGenerated
@Mod.EventBusSubscriber(modid = CgcmAddon.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class KeyBindings {

    public static final KeyMapping SWITCH_GUN_KEY = new KeyMapping(
            "key.cgcmaddon.switch_gun.desc",
            KeyConflictContext.IN_GAME,
            KeyModifier.NONE,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_TAB,
            "key.categories.cgcmaddon"
    );

    private KeyBindings() {
    }

    @NeedHumanReview
    @PureAiGenerated
    @SubscribeEvent
    public static void registerKeyMapping(RegisterKeyMappingsEvent event) {
        event.register(SWITCH_GUN_KEY);
    }
}
