package dev.blockpilot.game.common;

import com.mojang.blaze3d.platform.FramerateLimitTracker;
import java.util.Optional;
import net.minecraft.client.Minecraft;

/** Reads the game's own frame-rate cap, after Blockpilot's lift of the idle one. */
public final class FrameCaps {
    private FrameCaps() {
    }

    public static Optional<FrameCap> current() {
        FramerateLimitTracker tracker = Minecraft.getInstance().getFramerateLimitTracker();
        return reason(tracker.getThrottleReason()).map(reason -> new FrameCap(tracker.getFramerateLimit(), reason));
    }

    private static Optional<FrameCap.Reason> reason(FramerateLimitTracker.FramerateThrottleReason reason) {
        return switch (reason) {
            case WINDOW_ICONIFIED -> Optional.of(FrameCap.Reason.MINIMIZED);
            case OUT_OF_LEVEL_MENU -> Optional.of(FrameCap.Reason.MENU);
            case SHORT_AFK, LONG_AFK -> Optional.of(FrameCap.Reason.AFK);
            case NONE -> Optional.empty();
        };
    }
}
