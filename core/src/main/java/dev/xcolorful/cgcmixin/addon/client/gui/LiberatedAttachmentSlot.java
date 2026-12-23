package dev.xcolorful.cgcmixin.addon.client.gui;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.client.api.minecraft.texture.CustomTexture;
import dev.xcolorful.customgun.client.gui.screen.refit.IStackTooltip;
import dev.xcolorful.customgun.client.util.ClientGuiUtils;
import dev.xcolorful.customgun.client.util.ClientRenderHelper;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import java.util.function.Consumer;

/**
 * 解放目录中的候选配件槽位（不依赖玩家物品栏真实槽位）。
 */
@NeedHumanReview
@PureAiGenerated
public class LiberatedAttachmentSlot extends Button implements IStackTooltip {

    private final ItemStack stack;

    public LiberatedAttachmentSlot(int x, int y, ItemStack stack, OnPress onPress) {
        super(x, y, CustomTexture.SLOT.getWidth(), CustomTexture.SLOT.getHeight(), Component.empty(), onPress, DEFAULT_NARRATION);
        this.stack = stack.copy();
    }

    @NeedHumanReview
    @PureAiGenerated
    public ItemStack getStack() {
        return stack;
    }

    @Override
    public void renderTooltip(Consumer<ItemStack> consumer) {
        if (!ClientGuiUtils.Widget.isHoveredOrFocused(this)) return;
        consumer.accept(stack);
    }

    @Override
    public void renderWidget(@NotNull GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        ClientRenderHelper.GL._disableDepthTest();
        ClientRenderHelper.GL._enableBlend();
        CustomTexture texture = ClientGuiUtils.Widget.isHoveredOrFocused(this) ? CustomTexture.SLOT_SELECTED : CustomTexture.SLOT;
        ClientGuiUtils.blitGuiTexture(graphics, texture,
                getX(), getY(), width, height,
                0, 0, texture.getWidth(), texture.getHeight());
        ClientGuiUtils.Graphics.drawItem(graphics, stack, getX() + 1, getY() + 1);
        ClientRenderHelper.GL._enableDepthTest();
        ClientRenderHelper.GL._disableBlend();
    }
}
