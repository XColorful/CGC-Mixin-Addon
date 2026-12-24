package dev.xcolorful.cgcmixin.addon.forgeclient.init;

import dev.xcolorful.cgcmixin.addon.client.compat.sophisticated.SophisticatedStorageClientCompat;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.forgeclient.compat.sophisticated.ForgeSophisticatedStorageClientBackend;

@NeedHumanReview
@PureAiGenerated
public final class ForgeClientCompatBootstrap {

    private ForgeClientCompatBootstrap() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void init() {
        SophisticatedStorageClientCompat.registerBackend(new ForgeSophisticatedStorageClientBackend());
    }
}
