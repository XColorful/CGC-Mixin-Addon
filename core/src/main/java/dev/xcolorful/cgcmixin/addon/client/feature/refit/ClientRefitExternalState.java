package dev.xcolorful.cgcmixin.addon.client.feature.refit;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;
import dev.xcolorful.cgcmixin.addon.core.feature.refit.RefitExternalCandidate;
import dev.xcolorful.cgcmixin.addon.core.network.message.refit.RefitSourceRefreshRequestPacket;
import dev.xcolorful.cgcmixin.addon.core.util.SendUtils;
import dev.xcolorful.customgun.client.api.gui.screen.refit.IGunRefitScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * 客户端改装界面外部候选快照与刷新节流。
 */
@NeedHumanReview
@PureAiGenerated
public final class ClientRefitExternalState {

    private static final int REFRESH_INTERVAL_TICKS = 10;

    private static volatile List<RefitExternalCandidate> candidates = List.of();
    private static int requestSequence;
    private static int lastAcceptedRequestId;
    private static int ticksUntilRefresh;
    private static Screen lastScreen;

    private ClientRefitExternalState() {
    }

    @NeedHumanReview
    @PureAiGenerated
    public static List<RefitExternalCandidate> getCandidates() {
        return candidates;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void apply(int requestId, List<RefitExternalCandidate> received) {
        if (requestId != 0 && requestId < lastAcceptedRequestId) return;
        if (requestId > lastAcceptedRequestId) lastAcceptedRequestId = requestId;
        if (sameCandidates(candidates, received)) return;
        candidates = List.copyOf(received);
        Minecraft mc = Minecraft.getInstance();
        if (mc.screen instanceof IGunRefitScreen<?> screen) {
            screen.resetScreen();
        }
    }

    private static boolean sameCandidates(List<RefitExternalCandidate> first,
                                          List<RefitExternalCandidate> second) {
        if (first.size() != second.size()) return false;
        for (int index = 0; index < first.size(); index++) {
            RefitExternalCandidate a = first.get(index);
            RefitExternalCandidate b = second.get(index);
            if (!ItemStack.matches(a.displayAttachmentItem(), b.displayAttachmentItem())) return false;
            if (!a.attachmentLocation().equals(b.attachmentLocation())) return false;
            if (a.category() != b.category()) return false;
            if (!a.locator().equals(b.locator())) return false;
        }
        return true;
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        Screen screen = mc.screen;
        if (!(screen instanceof IGunRefitScreen<?> refitScreen)) {
            if (lastScreen != null) {
                lastScreen = null;
                candidates = List.of();
                ticksUntilRefresh = 0;
            }
            return;
        }
        if (screen != lastScreen) {
            lastScreen = screen;
            ticksUntilRefresh = 0;
        }
        if (ticksUntilRefresh-- > 0) return;
        ticksUntilRefresh = REFRESH_INTERVAL_TICKS;
        SendUtils.sendMessageToServer(new RefitSourceRefreshRequestPacket(++requestSequence));
    }

    @NeedHumanReview
    @PureAiGenerated
    public static void reset() {
        candidates = List.of();
        requestSequence = 0;
        lastAcceptedRequestId = 0;
        ticksUntilRefresh = 0;
        lastScreen = null;
    }
}
