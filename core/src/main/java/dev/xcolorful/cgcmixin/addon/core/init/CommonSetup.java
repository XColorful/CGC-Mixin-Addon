package dev.xcolorful.cgcmixin.addon.core.init;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.network.NetworkHandler;
import dev.xcolorful.cgcmixin.addon.core.rule.RuleRegistry;

@NeedHumanReview
@PureAiGenerated
public class CommonSetup {

    private static final CommonSetup INSTANCE = new CommonSetup();

    @NeedHumanReview
    @PureAiGenerated
    public static CommonSetup get() {
        return INSTANCE;
    }

    private CommonSetup() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public void onCommonSetup() {
        NetworkHandler.get().registerMessages();
        RuleRegistry.bootstrap();
    }
}
