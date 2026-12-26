package dev.blockpilot.game.common;

import java.util.Optional;

/** Reads the game's own frame-rate cap: the throttle reason is available from 1.21.5. */
public final class FrameCaps {
    private FrameCaps() {
    }

    public static Optional<FrameCap> current() {
        return Optional.empty();
    }
}
