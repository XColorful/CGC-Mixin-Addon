package dev.xcolorful.cgcmixin.addon.client.event;

import dev.xcolorful.cgcmixin.addon.client.feature.refit.ClientRefitExternalState;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.api.text.tooltip.AmmoBoxTooltipTag;
import dev.xcolorful.customgun.client.api.event.IItemTooltipEvent;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;
import dev.xcolorful.customgun.core.api.item.IAmmoBox;
import dev.xcolorful.customgun.core.api.item.ammobox.IAmmoBoxGetter;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

@NeedHumanReview
@PureAiGenerated
public final class ClientEvent implements IEventHandler {

    private static final ClientEvent INSTANCE = new ClientEvent();

    private ClientEvent() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static ClientEvent get() {
        return INSTANCE;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getEventHandlerName() {
        return this.getClass().getName();
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void handleEvent(EventType eventType, IEvent event) {
        switch (eventType) {
            case CLIENT_TICK_EVENT -> ClientRefitExternalState.tick();
            case ITEM_TOOLTIP_EVENT -> onItemTooltip((IItemTooltipEvent) event);
            default -> onReceiveWrongEvent(eventType);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    private static void onItemTooltip(IItemTooltipEvent event) {
        @Nullable IAmmoBox ammoBox = IAmmoBoxGetter.fromItemStack(event.getItemStack());
        if (ammoBox != null) {
            event.getToolTip().add(Component.translatable(
                    AmmoBoxTooltipTag.PREFIX + AmmoBoxTooltipTag.AMMO_BOX).withStyle(ChatFormatting.GRAY));
        }
    }
}
