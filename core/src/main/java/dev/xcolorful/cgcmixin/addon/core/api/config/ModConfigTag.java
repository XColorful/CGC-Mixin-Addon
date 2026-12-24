package dev.xcolorful.cgcmixin.addon.core.api.config;

import dev.xcolorful.cgcmixin.addon.core.api.annotation.NeedHumanReview;
import dev.xcolorful.cgcmixin.addon.core.api.annotation.PureAiGenerated;

@NeedHumanReview
@PureAiGenerated
public class ModConfigTag {

    // CgcmConfig
    public static final String gameplay_path = "Gameplay";

    public static final String enableFastSwapGun_path = "enableFastSwapGun";
    public static final String[] enableFastSwapGun_comment = {
            "Skip the put-away animation and delay before the next draw.",
            "Server-owned: synchronized to clients, client prediction uses only the synchronized value."
    };

    public static final String enableShootWhileReloading_path = "enableShootWhileReloading";
    public static final String[] enableShootWhileReloading_comment = {
            "Allow shooting to immediately interrupt a tactical reload",
            "when the gun still has fireable ammunition."
    };

    public static final String enableContainerReader_path = "enableContainerReader";
    public static final String[] enableContainerReader_comment = {
            "Allow the refit screen to read attachments from nearby containers.",
            "Turning this off does not disable carried backpacks."
    };

    public static final String containerScanRadius_path = "containerScanRadius";
    public static final String[] containerScanRadius_comment = {
            "Horizontal radius around the player for nearby container scanning.",
            "Only loaded positions from Y-1 through Y+1 are inspected."
    };

    private ModConfigTag() {
    }
}
