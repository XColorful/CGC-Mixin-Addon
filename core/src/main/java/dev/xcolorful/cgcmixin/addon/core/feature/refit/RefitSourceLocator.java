package dev.xcolorful.cgcmixin.addon.core.feature.refit;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;

/**
 * 外部配件来源定位器。仅作为客户端提示，服务端安装时会重新解析并校验。
 */
@NeedHumanReview
@PureAiGenerated
public record RefitSourceLocator(int kind, int ordinal, String key, int slot) {

    public static final int KIND_SOPHISTICATED_BACKPACK = 0;
    public static final int KIND_CREATE_STORAGE_BACKPACK = 1;
    public static final int KIND_NEARBY_BLOCK = 2;
}
