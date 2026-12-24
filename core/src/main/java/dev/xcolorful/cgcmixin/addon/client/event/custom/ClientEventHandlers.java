package dev.xcolorful.cgcmixin.addon.client.event.custom;

import dev.xcolorful.cgcmixin.addon.client.event.ClientEvent;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.event.custom.CoreEventHandlers;
import dev.xcolorful.customgun.core.api.event.EventPriority;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;

@NeedHumanReview
@PureAiGenerated
public class ClientEventHandlers {

    @NeedHumanReview
    @PureAiGenerated
    public static void registerAll(ICustomEventRegister customEventRegister) {
        CoreEventHandlers.register(customEventRegister, ClientEvent.get(),
                EventType.CLIENT_TICK_EVENT, EventPriority.NORMAL, false);
        CoreEventHandlers.register(customEventRegister, ClientEvent.get(),
                EventType.ITEM_TOOLTIP_EVENT, EventPriority.NORMAL, false);
    }
}
