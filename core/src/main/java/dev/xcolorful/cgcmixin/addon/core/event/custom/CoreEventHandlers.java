package dev.xcolorful.cgcmixin.addon.core.event.custom;

import dev.xcolorful.cgcmixin.addon.CgcmAddon;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.event.SophisticatedBackpackSyncEvents;
import dev.xcolorful.customgun.core.api.event.EventPriority;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;
import dev.xcolorful.customgun.core.api.event.IEventHandler;

@NeedHumanReview
@PureAiGenerated
public class CoreEventHandlers {

    @NeedHumanReview
    @PureAiGenerated
    public static void registerAll(ICustomEventRegister customEventRegister) {
        register(customEventRegister, SophisticatedBackpackSyncEvents.get(),
                EventType.SERVER_PLAYER_TICK_EVENT, EventPriority.NORMAL, false);
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void register(ICustomEventRegister customEventRegister, IEventHandler eventHandler,
                                EventType eventType, EventPriority priority, boolean receiveCanceled) {
        if (customEventRegister.register(eventHandler, eventType, priority, receiveCanceled)) {
            CgcmAddon.LOGGER.debug("{} registered to {}", eventHandler.getEventHandlerName(), eventType);
        } else {
            CgcmAddon.LOGGER.debug("Failed to register {} to {}", eventHandler.getEventHandlerName(), eventType);
        }
    }
}
