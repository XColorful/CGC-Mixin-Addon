package dev.xcolorful.cgcmixin.addon.client.input.player;

import dev.xcolorful.cgcmixin.addon.CgcmAddon;
import dev.xcolorful.cgcmixin.addon.client.api.minecraft.input.CustomInputKey;
import dev.xcolorful.cgcmixin.addon.client.init.registry.ClientInputCategory;
import dev.xcolorful.cgcmixin.addon.client.input.GunSwitchInput;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.customgun.CustomGun;
import dev.xcolorful.customgun.client.api.event.IInputKeyEvent;
import dev.xcolorful.customgun.client.api.event.IMouseButtonEvent;
import dev.xcolorful.customgun.client.api.event.IMouseScrollingEvent;
import dev.xcolorful.customgun.client.api.input.IInputKeyManager;
import dev.xcolorful.customgun.client.api.input.IKeyConflictContext;
import dev.xcolorful.customgun.client.api.input.IKeyMapping;
import dev.xcolorful.customgun.client.api.input.IKeyModifier;
import dev.xcolorful.customgun.client.api.input.InputAction;
import dev.xcolorful.customgun.client.input.InputKey;
import dev.xcolorful.customgun.client.util.ClientInputUtils;
import dev.xcolorful.customgun.core.api.event.EventPriority;
import dev.xcolorful.customgun.core.api.event.EventType;
import dev.xcolorful.customgun.core.api.event.ICustomEventRegister;
import dev.xcolorful.customgun.core.api.event.IEvent;
import dev.xcolorful.customgun.core.api.event.IEventHandler;

@NeedHumanReview
@PureAiGenerated
public final class SwitchGunKey extends InputKey implements IEventHandler {

    @NeedHumanReview
    @PureAiGenerated
    private static final class SwitchGunKeyHolder {
        private static final SwitchGunKey INSTANCE = new SwitchGunKey();
    }

    @NeedHumanReview
    @PureAiGenerated
    public static SwitchGunKey get() {
        return SwitchGunKeyHolder.INSTANCE;
    }

    private SwitchGunKey() {
        super(CustomInputKey.SWITCH_GUN);
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    protected IKeyMapping createKeyMapping(IKeyMapping.Creator creator) {
        return creator.create(this.key.getCategoryLang().getString(),
                IKeyConflictContext.Type.IN_GAME,
                IKeyModifier.Type.NONE,
                ClientInputUtils.KeyType.keyboard(),
                ClientInputUtils.KeyCode._KEY_TAB(),
                ClientInputCategory.PLAYER);
    }

    public static final String _MANAGER_NAME = String.format("%s:%s", CgcmAddon.MOD_ID, SwitchGunKey.class.getSimpleName());

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public String getManagerName() {
        return _MANAGER_NAME;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean registerEventHandler() {
        ICustomEventRegister customEventRegister = CustomGun.getEventRegister();
        customEventRegister.register(this, EventType.MOUSE_SCROLLING_EVENT, EventPriority.NORMAL, false);
        return true;
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public boolean unregisterEventHandler() {
        ICustomEventRegister customEventRegister = CustomGun.getEventRegister();
        customEventRegister.unregister(this, EventType.MOUSE_SCROLLING_EVENT, EventPriority.NORMAL, false);
        return true;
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
            case MOUSE_SCROLLING_EVENT -> this.onMouseScrolling((IMouseScrollingEvent) event);
            default -> onReceiveWrongEvent(eventType);
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void onKeyInput(IInputKeyManager inputKeyManager, IInputKeyEvent event) {
        if (InputAction.of(event.getAction()) == InputAction.PRESS) {
            GunSwitchInput.storeGunList();
        }
    }

    @NeedHumanReview
    @PureAiGenerated
    @Override
    public void onMouseInput(IInputKeyManager inputKeyManager, IMouseButtonEvent event) {
    }

    @NeedHumanReview
    @PureAiGenerated
    private void onMouseScrolling(IMouseScrollingEvent event) {
        if (GunSwitchInput.switchGun(event.getScrollDeltaY())) {
            event.setCanceled(true);
        }
    }
}
