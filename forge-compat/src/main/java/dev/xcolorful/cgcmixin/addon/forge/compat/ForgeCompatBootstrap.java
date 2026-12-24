package dev.xcolorful.cgcmixin.addon.forge.compat;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.compat.createstorage.CreateStorageCompat;
import dev.xcolorful.cgcmixin.addon.core.compat.curios.CuriosCompat;
import dev.xcolorful.cgcmixin.addon.core.compat.sophisticated.SophisticatedBackpacksCompat;
import dev.xcolorful.cgcmixin.addon.core.feature.refit.RefitExternalSourceService;
import dev.xcolorful.cgcmixin.addon.forge.compat.createstorage.ForgeCreateStorageCompatBackend;
import dev.xcolorful.cgcmixin.addon.forge.compat.curios.ForgeCuriosCompatBackend;
import dev.xcolorful.cgcmixin.addon.forge.compat.refit.ForgeRefitContainerResolver;
import dev.xcolorful.cgcmixin.addon.forge.compat.sophisticated.ForgeSophisticatedBackpacksCompatBackend;

@NeedHumanReview
@PureAiGenerated
public final class ForgeCompatBootstrap {

    private ForgeCompatBootstrap() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void init() {
        CuriosCompat.registerBackend(new ForgeCuriosCompatBackend());
        CreateStorageCompat.registerBackend(new ForgeCreateStorageCompatBackend());
        SophisticatedBackpacksCompat.registerBackend(new ForgeSophisticatedBackpacksCompatBackend());
        RefitExternalSourceService.registerContainerResolver(new ForgeRefitContainerResolver());
    }
}
