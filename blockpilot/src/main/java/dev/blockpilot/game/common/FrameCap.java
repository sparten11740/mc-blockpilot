package dev.blockpilot.game.common;

import java.util.Locale;

/** A frame-rate cap the game puts on by itself, in frames a second; not {@code maxFps}. */
public record FrameCap(int limit, Reason reason) {
    public enum Reason {
        MINIMIZED, MENU, AFK;

        /** As replies name it, e.g. {@code minimized}. */
        public String text() {
            return name().toLowerCase(Locale.ROOT);
        }
    }
}
