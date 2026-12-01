package dev.blockpilot.game;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import dev.blockpilot.api.CommandException;
import dev.blockpilot.game.GameRuleNames.Kind;
import dev.blockpilot.game.GameRuleNames.Rule;
import java.util.Map;
import org.junit.jupiter.api.Test;

class GameRuleNamesTest {
    private static final Kind BOOLEAN = new Kind("true or false", value -> value.equals("true")
        || value.equals("false"));
    private static final Kind COUNT = new Kind("a whole number from 0", value -> value.matches("\\d+"));
    private static final Kind RADIUS = new Kind("a whole number from -1", value -> value.matches("-1|\\d+"));

    private static final Map<String, Kind> OLD = Map.of("doDaylightCycle", BOOLEAN, "disableRaids", BOOLEAN,
        "doFireTick", BOOLEAN, "randomTickSpeed", COUNT, "commandBlocksEnabled", BOOLEAN, "mymod:rule", BOOLEAN);
    private static final Map<String, Kind> NEW = Map.of("advance_time", BOOLEAN, "raids", BOOLEAN,
        "fire_spread_radius_around_player", RADIUS, "random_tick_speed", COUNT, "command_blocks_work", BOOLEAN,
        "pvp", BOOLEAN);

    @Test
    void aNameThisVersionKnowsIsKept() throws CommandException {
        assertEquals(new Rule("advance_time", "false"), GameRuleNames.resolve("advance_time", "false", NEW));
        assertEquals(new Rule("doDaylightCycle", "false"), GameRuleNames.resolve("doDaylightCycle", "false", OLD));
        assertEquals(new Rule("mymod:rule", "true"), GameRuleNames.resolve("mymod:rule", "true", OLD));
    }

    @Test
    void anOldNameOnANewVersionAndANewNameOnAnOldOne() throws CommandException {
        assertEquals(new Rule("advance_time", "false"), GameRuleNames.resolve("doDaylightCycle", "false", NEW));
        assertEquals(new Rule("random_tick_speed", "0"), GameRuleNames.resolve("randomTickSpeed", "0", NEW));
        assertEquals(new Rule("doDaylightCycle", "false"), GameRuleNames.resolve("advance_time", "false", OLD));
    }

    @Test
    void minecraftMayStandInFront() throws CommandException {
        assertEquals(new Rule("advance_time", "false"),
            GameRuleNames.resolve("minecraft:advance_time", "false", NEW));
        assertEquals(new Rule("doDaylightCycle", "false"),
            GameRuleNames.resolve("minecraft:advance_time", "false", OLD));
    }

    @Test
    void aRuleTheRenameTurnedAroundIsInverted() throws CommandException {
        assertEquals(new Rule("raids", "false"), GameRuleNames.resolve("disableRaids", "true", NEW));
        assertEquals(new Rule("disableRaids", "false"), GameRuleNames.resolve("raids", "true", OLD));
    }

    @Test
    void fireTickIsAFireSpreadRadius() throws CommandException {
        assertEquals(new Rule("fire_spread_radius_around_player", "0"),
            GameRuleNames.resolve("doFireTick", "false", NEW));
        assertEquals(new Rule("fire_spread_radius_around_player", "128"),
            GameRuleNames.resolve("doFireTick", "true", NEW));
        assertEquals(new Rule("doFireTick", "false"),
            GameRuleNames.resolve("fire_spread_radius_around_player", "0", OLD));
        assertEquals(new Rule("doFireTick", "true"),
            GameRuleNames.resolve("fire_spread_radius_around_player", "-1", OLD));
    }

    @Test
    void twoOldNamesOfOneRuleBothResolve() throws CommandException {
        assertEquals(new Rule("command_blocks_work", "false"),
            GameRuleNames.resolve("enableCommandBlocks", "false", NEW));
        assertEquals(new Rule("command_blocks_work", "false"),
            GameRuleNames.resolve("commandBlocksEnabled", "false", NEW));
        assertEquals(new Rule("commandBlocksEnabled", "false"),
            GameRuleNames.resolve("command_blocks_work", "false", OLD));
    }

    @Test
    void aRuleKnownByNeitherNameIsUnknown() {
        assertEquals("syntax unknown game rule noSuchRule", refusal("noSuchRule", "true", NEW));
        assertEquals("syntax unknown game rule spawnChunkRadius", refusal("spawnChunkRadius", "2", NEW));
        assertEquals("syntax unknown game rule spawn_mobs", refusal("spawn_mobs", "false", OLD));
    }

    @Test
    void aValueTheRuleDoesNotTakeNamesWhatItTakes() {
        assertEquals("syntax rule:randomTickSpeed takes a whole number from 0, not fast",
            refusal("randomTickSpeed", "fast", NEW));
        assertEquals("syntax rule:disableRaids takes true or false, not yes", refusal("disableRaids", "yes", NEW));
        assertEquals("syntax rule:doFireTick takes true or false, not 3", refusal("doFireTick", "3", NEW));
        assertEquals("syntax rule:fire_spread_radius_around_player takes a whole number, not far",
            refusal("fire_spread_radius_around_player", "far", OLD));
    }

    private static String refusal(String name, String value, Map<String, Kind> known) {
        return assertThrows(CommandException.class, () -> GameRuleNames.resolve(name, value, known)).getMessage();
    }
}
