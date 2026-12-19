package dev.blockpilot.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import org.junit.jupiter.api.Test;

class OptionsTest {
    @Test
    void defaults() {
        assertEquals(new Options(Path.of("run"), false, 300, 0, false, false, false, "status", null),
            Options.parse("status"));
    }

    @Test
    void aLaterGameDirWinsOverTheLaunchersPreset() {
        Options options = Options.parse("--game-dir", "/games/a", "--json", "--game-dir=/games/b", "--timeout=2.5",
            "--wait-ready", "180", "--wait-world", "inv");
        assertEquals(new Options(Path.of("/games/b"), true, 2.5, 180, true, false, false, "inv", null), options);
    }

    @Test
    void aScriptMayFollowTheEndOfOptions() {
        assertEquals("--json", Options.parse("--", "--json").script());
    }

    @Test
    void aScriptMayComeFromAFileOrStandardInput() {
        assertEquals(Path.of("probe.txt"), Options.parse("--script-file", "probe.txt").scriptFile());
        assertEquals(Options.STDIN, Options.parse("--script-file=-").scriptFile());
        Options dash = Options.parse("--json", "-");
        assertEquals(Options.STDIN, dash.scriptFile());
        assertNull(dash.script());
        assertEquals("-", Options.parse("--", "-").script());
    }

    @Test
    void mcpTakesNoScript() {
        assertTrue(Options.parse("--game-dir", "x", "--mcp").mcp());
        assertThrows(IllegalArgumentException.class, () -> Options.parse("--mcp", "status"));
        assertThrows(IllegalArgumentException.class, () -> Options.parse("--mcp", "-"));
    }

    @Test
    void helpNeedsNoScript() {
        assertTrue(Options.parse("--game-dir", "x", "--help").help());
    }

    @Test
    void refusesWhatItCantRead() {
        for (String[] args : new String[][] {{}, {"a", "b"}, {"--timeout", "soon", "a"}, {"--timeout=-1", "a"},
            {"--json=yes", "a"}, {"--verbose", "a"}, {"a", "--game-dir"},
            {"a", "--script-file", "b"}, {"-", "--script-file", "b"}, {"--script-file"}, {"--script-file="}}) {
            assertThrows(IllegalArgumentException.class, () -> Options.parse(args), String.join(" ", args));
        }
    }
}
