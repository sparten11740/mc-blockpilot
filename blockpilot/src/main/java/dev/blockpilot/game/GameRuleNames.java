package dev.blockpilot.game;

import dev.blockpilot.api.CommandException;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;
import java.util.function.UnaryOperator;

/**
 * Game rule names on both sides of 1.21.11, which renamed the camelCase rules to snake_case ids: a name from either
 * side becomes the one this version knows, its value converted where the rename changed its meaning. The table follows
 * the game's {@code GameRuleRegistryFix}.
 */
final class GameRuleNames {
    private GameRuleNames() {
    }

    /** What a rule's value may be: how an error names it, and whether a value parses. */
    record Kind(String takes, Predicate<String> accepts) {
    }

    /** A rule as this version sets it. */
    record Rule(String name, String value) {
    }

    /** How a value converts across the rename, and what each side takes where that isn't the target's own kind. */
    private enum Conversion {
        SAME(value -> value, null, value -> value, null),
        INVERTED(GameRuleNames::inverted, "true or false", GameRuleNames::inverted, "true or false"),
        FIRE_SPREAD(GameRuleNames::fireSpread, "true or false", GameRuleNames::fireTick, "a whole number");

        private final UnaryOperator<String> forward;
        private final String forwardTakes;
        private final UnaryOperator<String> back;
        private final String backTakes;

        Conversion(UnaryOperator<String> forward, String forwardTakes, UnaryOperator<String> back, String backTakes) {
            this.forward = forward;
            this.forwardTakes = forwardTakes;
            this.back = back;
            this.backTakes = backTakes;
        }
    }

    private record Rename(String old, String renamed, Conversion conversion) {
        Rename(String old, String renamed) {
            this(old, renamed, Conversion.SAME);
        }
    }

    private static final List<Rename> RENAMES = List.of(
        new Rename("allowEnteringNetherUsingPortals", "allow_entering_nether_using_portals"),
        new Rename("announceAdvancements", "show_advancement_messages"),
        new Rename("blockExplosionDropDecay", "block_explosion_drop_decay"),
        new Rename("commandBlockOutput", "command_block_output"),
        new Rename("enableCommandBlocks", "command_blocks_work"),
        new Rename("commandBlocksEnabled", "command_blocks_work"),
        new Rename("commandModificationBlockLimit", "max_block_modifications"),
        new Rename("disableElytraMovementCheck", "elytra_movement_check", Conversion.INVERTED),
        new Rename("disablePlayerMovementCheck", "player_movement_check", Conversion.INVERTED),
        new Rename("disableRaids", "raids", Conversion.INVERTED),
        new Rename("doDaylightCycle", "advance_time"),
        new Rename("doEntityDrops", "entity_drops"),
        new Rename("doFireTick", "fire_spread_radius_around_player", Conversion.FIRE_SPREAD),
        new Rename("doImmediateRespawn", "immediate_respawn"),
        new Rename("doInsomnia", "spawn_phantoms"),
        new Rename("doLimitedCrafting", "limited_crafting"),
        new Rename("doMobLoot", "mob_drops"),
        new Rename("doMobSpawning", "spawn_mobs"),
        new Rename("doPatrolSpawning", "spawn_patrols"),
        new Rename("doTileDrops", "block_drops"),
        new Rename("doTraderSpawning", "spawn_wandering_traders"),
        new Rename("doVinesSpread", "spread_vines"),
        new Rename("doWardenSpawning", "spawn_wardens"),
        new Rename("doWeatherCycle", "advance_weather"),
        new Rename("drowningDamage", "drowning_damage"),
        new Rename("enderPearlsVanishOnDeath", "ender_pearls_vanish_on_death"),
        new Rename("fallDamage", "fall_damage"),
        new Rename("fireDamage", "fire_damage"),
        new Rename("forgiveDeadPlayers", "forgive_dead_players"),
        new Rename("freezeDamage", "freeze_damage"),
        new Rename("globalSoundEvents", "global_sound_events"),
        new Rename("keepInventory", "keep_inventory"),
        new Rename("lavaSourceConversion", "lava_source_conversion"),
        new Rename("locatorBar", "locator_bar"),
        new Rename("logAdminCommands", "log_admin_commands"),
        new Rename("maxCommandChainLength", "max_command_sequence_length"),
        new Rename("maxCommandForkCount", "max_command_forks"),
        new Rename("maxEntityCramming", "max_entity_cramming"),
        new Rename("minecartMaxSpeed", "max_minecart_speed"),
        new Rename("mobExplosionDropDecay", "mob_explosion_drop_decay"),
        new Rename("mobGriefing", "mob_griefing"),
        new Rename("naturalRegeneration", "natural_health_regeneration"),
        new Rename("playersNetherPortalCreativeDelay", "players_nether_portal_creative_delay"),
        new Rename("playersNetherPortalDefaultDelay", "players_nether_portal_default_delay"),
        new Rename("playersSleepingPercentage", "players_sleeping_percentage"),
        new Rename("projectilesCanBreakBlocks", "projectiles_can_break_blocks"),
        new Rename("randomTickSpeed", "random_tick_speed"),
        new Rename("reducedDebugInfo", "reduced_debug_info"),
        new Rename("sendCommandFeedback", "send_command_feedback"),
        new Rename("showDeathMessages", "show_death_messages"),
        new Rename("snowAccumulationHeight", "max_snow_accumulation_height"),
        new Rename("spawnMonsters", "spawn_monsters"),
        new Rename("spawnRadius", "respawn_radius"),
        new Rename("spawnerBlocksEnabled", "spawner_blocks_work"),
        new Rename("spectatorsGenerateChunks", "spectators_generate_chunks"),
        new Rename("tntExplodes", "tnt_explodes"),
        new Rename("tntExplosionDropDecay", "tnt_explosion_drop_decay"),
        new Rename("universalAnger", "universal_anger"),
        new Rename("waterSourceConversion", "water_source_conversion"));

    /** Resolves {@code rule:<name>=<value>} against the rules this version knows, or fails with {@code syntax}. */
    static Rule resolve(String name, String value, Map<String, Kind> known) throws CommandException {
        String bare = name.startsWith("minecraft:") ? name.substring("minecraft:".length()) : name;
        if (known.containsKey(bare)) {
            return checked(name, value, new Rule(bare, value), known.get(bare).takes(), known);
        }
        for (Rename rename : RENAMES) {
            Conversion conversion = rename.conversion();
            if (rename.old().equals(bare) && known.containsKey(rename.renamed())) {
                return converted(name, value, rename.renamed(), conversion.forward, conversion.forwardTakes, known);
            }
            if (rename.renamed().equals(bare) && known.containsKey(rename.old())) {
                return converted(name, value, rename.old(), conversion.back, conversion.backTakes, known);
            }
        }
        throw new CommandException("syntax", "unknown game rule " + name);
    }

    private static Rule converted(String name, String value, String target, UnaryOperator<String> conversion,
        String takes, Map<String, Kind> known) throws CommandException {
        String converted = conversion.apply(value);
        String described = takes == null ? known.get(target).takes() : takes;
        if (converted == null) {
            throw refused(name, value, described);
        }
        return checked(name, value, new Rule(target, converted), described, known);
    }

    private static Rule checked(String name, String value, Rule rule, String takes, Map<String, Kind> known)
        throws CommandException {
        if (!known.get(rule.name()).accepts().test(rule.value())) {
            throw refused(name, value, takes);
        }
        return rule;
    }

    private static CommandException refused(String name, String value, String takes) {
        return new CommandException("syntax", "rule:" + name + " takes " + takes + ", not " + value);
    }

    private static String inverted(String value) {
        return switch (value) {
            case "true" -> "false";
            case "false" -> "true";
            default -> null;
        };
    }

    /** doFireTick as a fire spread radius: off is none, on the game's default of 128. */
    private static String fireSpread(String fireTick) {
        return switch (fireTick) {
            case "false" -> "0";
            case "true" -> "128";
            default -> null;
        };
    }

    /** A fire spread radius as doFireTick: none is false, any other true. */
    private static String fireTick(String radius) {
        try {
            return Integer.parseInt(radius) == 0 ? "false" : "true";
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
