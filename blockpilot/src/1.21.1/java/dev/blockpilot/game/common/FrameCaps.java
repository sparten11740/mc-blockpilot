package dev.blockpilot.game.common;

import java.util.Optional;

/** Reads the game's own frame-rate cap: before 1.21.2 there is no idle one, and the menu's isn't reported. */
public final class FrameCaps {
    private FrameCaps() {
    }

    public static Optional<FrameCap> current() {
        return Optional.empty();
    }
}
