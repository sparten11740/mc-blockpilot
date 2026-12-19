package dev.blockpilot.wire;

/** What both ends of the line protocol agree on. */
public final class LineProtocol {
    /** The longest request the game reads, in bytes; it closes the connection on a longer one. */
    public static final int MAX_LINE = 1024 * 1024;

    private LineProtocol() {
    }
}
