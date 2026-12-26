package dev.blockpilot.game;

import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.arguments.ArgumentType;
import com.mojang.brigadier.arguments.BoolArgumentType;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import dev.blockpilot.api.Action;
import dev.blockpilot.api.ArgType;
import dev.blockpilot.api.Args;
import dev.blockpilot.api.CommandContext;
import dev.blockpilot.api.CommandException;
import dev.blockpilot.api.CommandSpec;
import dev.blockpilot.api.Fields;
import dev.blockpilot.api.Result;
import dev.blockpilot.game.common.ClientScreens;
import dev.blockpilot.platform.ClientPlatform;
import dev.blockpilot.protocol.CommandRegistry;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.TitleScreen;
//? if >=26.4 {
/*import net.minecraft.commands.Commands;
import net.minecraft.commands.ParseBox;
import net.minecraft.commands.ParseContext;
*///?}
import net.minecraft.core.registries.Registries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Difficulty;
//? if <1.21.11 {
import net.minecraft.world.level.GameRules;
//?} else {
/*import net.minecraft.world.level.gamerules.GameRule;
import net.minecraft.world.level.gamerules.GameRuleTypeVisitor;
import net.minecraft.world.level.gamerules.GameRules;
*///?}
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.FlatLevelSource;
import net.minecraft.world.level.levelgen.WorldDimensions;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorPresets;
import net.minecraft.world.level.levelgen.presets.WorldPresets;

/** Disposable singleplayer worlds for tests: created with cheats on, marked so they can be told apart and deleted. */
final class TestWorlds {
    static final String MARKER = "blockpilot-test.json";
    private static final Pattern NAME = Pattern.compile("[A-Za-z0-9 _.-]{1,64}");
    static final List<String> PRESETS = List.of("flat", "void", "normal");

    void register(CommandRegistry registry) {
        registry.register(CommandSpec.action("create", this::create).group("session")
            .form(form -> form.keyword("what", "world").arg("name", ArgType.WORD)
                .optionalKeyword("preset", PRESETS.toArray(String[]::new))
                .optionalKeyword("difficulty", "peaceful", "easy", "hard"))
            .option("difficulty", "the difficulty; written alone, normal is the world type",
                List.of("peaceful", "easy", "normal", "hard"))
            .option("mode", "the game mode (default creative)",
                List.of("creative", "survival", "adventure", "spectator")).option("seed", "the world seed")
            .option("rule:*", "a game rule by its name here or across the 1.21.11 rename, e.g. "
                + "rule:advance_time=false or rule:doDaylightCycle=false")
            .help("a new world with cheats on, joined when ready and its rules set (defaults flat, peaceful, "
                + "creative). A name taken fails with err exists, unless a creation cut short left its folder, which "
                + "is replaced; a rule this version knows by neither name, or a value it doesn't take, fails with err "
                + "syntax first")
            .example("create world mymod-test flat peaceful rule:advance_time=false"));
    }

    static Path savesDir() {
        return ClientPlatform.gameDir().resolve("saves");
    }

    static boolean exists(String folder) {
        return Files.isDirectory(savesDir().resolve(folder).resolve("region"))
            || Files.exists(savesDir().resolve(folder).resolve("level.dat"));
    }

    static boolean isTestWorld(String folder) {
        return Files.exists(savesDir().resolve(folder).resolve(MARKER));
    }

    /** A test world whose creation was cut short: the game writes {@code level.dat} once its data packs have loaded. */
    private static boolean unfinished(Path folder) {
        return Files.exists(folder.resolve(MARKER)) && !Files.exists(folder.resolve("level.dat"));
    }

    /** Checks an agent-supplied world name: allowed characters, no {@code ..}, stays inside the saves folder. */
    static Path checkedFolder(String name) throws CommandException {
        if (!NAME.matcher(name).matches() || name.equals(".") || name.equals("..") || name.startsWith(".")) {
            throw new CommandException("syntax", "world names use letters, digits, space, _ . - (max 64)");
        }
        Path saves = savesDir().toAbsolutePath().normalize();
        Path folder = saves.resolve(name).normalize();
        if (!folder.getParent().equals(saves)) {
            throw new CommandException("syntax", "invalid world name " + name);
        }
        return folder;
    }

    private Action create(CommandContext context, Args args) throws CommandException {
        String named = args.option("difficulty") != null ? args.option("difficulty") : args.word("difficulty");
        Difficulty difficulty = named == null ? Difficulty.PEACEFUL : Difficulty.byName(named);
        if (difficulty == null) {
            throw new CommandException("syntax", "difficulty= takes peaceful, easy, normal or hard, not " + named);
        }
        GameType mode = GameType.byName(args.option("mode") == null ? "creative" : args.option("mode"), null);
        if (mode == null) {
            throw new CommandException("syntax", "mode= takes creative, survival, adventure or spectator, not "
                + args.option("mode"));
        }
        return create(args.word("name"), args.has("preset") ? args.word("preset") : "flat", difficulty, mode,
            seed(args.option("seed")), args.family("rule"));
    }

    /** A seed that isn't a number becomes one, as in the vanilla create world screen; null means random. */
    private static Long seed(String text) {
        if (text == null) {
            return null;
        }
        try {
            return Long.parseLong(text);
        } catch (NumberFormatException e) {
            return (long) text.hashCode();
        }
    }

    /** A flat, peaceful creative test world; used by auto-join on launch. */
    static Action create(String name, String preset) throws CommandException {
        if (!PRESETS.contains(preset)) {
            throw new CommandException("syntax", "world presets are " + String.join(", ", PRESETS) + ", not "
                + preset);
        }
        return create(name, preset, Difficulty.PEACEFUL, GameType.CREATIVE, null, Map.of());
    }

    /** Creates and joins a world; {@code seed} null is random, {@code rules} are game rules to set once in. */
    private static Action create(String name, String preset, Difficulty difficulty, GameType mode, Long seed,
        Map<String, String> rules) throws CommandException {
        Path folder = checkedFolder(name);
        List<GameRuleNames.Rule> resolved = new ArrayList<>();
        Map<String, GameRuleNames.Kind> known = rules.isEmpty() ? Map.of() : knownRules();
        for (Map.Entry<String, String> rule : rules.entrySet()) {
            resolved.add(GameRuleNames.resolve(rule.getKey(), rule.getValue(), known));
        }
        if (unfinished(folder)) {
            Snapshots.deleteTree(folder);
        } else if (Files.exists(folder)) {
            throw new CommandException("exists", name);
        }
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level != null) {
            SessionCommands.disconnect();
        }
        // Marked before the game makes the world, which holds the client thread for as long as that takes, so a game
        // killed meanwhile leaves a folder delete world and create world know as a test world's.
        try {
            Files.createDirectories(folder);
            Files.writeString(folder.resolve(MARKER), "{\"created\":\"" + Instant.now() + "\",\"by\":\""
                + ClientPlatform.modVersion() + "\"}");
        } catch (IOException e) {
            throw new CommandException("internal", "could not mark the test world: " + e.getMessage());
        }
        //? if >=26.1 {
        /*LevelSettings settings = new LevelSettings(name, mode,
            new LevelSettings.DifficultySettings(difficulty, false, false), true, WorldDataConfiguration.DEFAULT);
        *///?} else if >=1.21.2 {
        /*LevelSettings settings = new LevelSettings(name, mode, false, difficulty, true,
            new GameRules(WorldDataConfiguration.DEFAULT.enabledFeatures()), WorldDataConfiguration.DEFAULT);
        *///?} else {
        LevelSettings settings = new LevelSettings(name, mode, false, difficulty, true, new GameRules(),
            WorldDataConfiguration.DEFAULT);
        //?}
        WorldOptions options = new WorldOptions(seed == null ? WorldOptions.randomSeed() : seed, false, false);
        String chosen = preset;
        minecraft.createWorldOpenFlows().createFreshLevel(name, settings, options, registries -> {
            if (chosen.equals("normal")) {
                return registries.registryOrThrow(Registries.WORLD_PRESET).getHolderOrThrow(WorldPresets.NORMAL)
                    .value().createWorldDimensions();
            }
            WorldDimensions flat = registries.registryOrThrow(Registries.WORLD_PRESET)
                .getHolderOrThrow(WorldPresets.FLAT).value().createWorldDimensions();
            if (chosen.equals("void")) {
                var voidSettings = registries.registryOrThrow(Registries.FLAT_LEVEL_GENERATOR_PRESET)
                    .getHolderOrThrow(FlatLevelGeneratorPresets.THE_VOID).value().settings();
                return flat.replaceOverworldGenerator(registries, new FlatLevelSource(voidSettings));
            }
            return flat;
        //? if >=1.21 {
        }, new TitleScreen());
        //?} else {
        /*});
        *///?}
        return new Action() {
            private CompletableFuture<List<String>> applied;

            @Override
            public Result tick() throws CommandException {
                var player = minecraft.player;
                var server = minecraft.getSingleplayerServer();
                if (player == null || server == null || ClientScreens.current() != null
                    && Screens.type(ClientScreens.current()).equals("loading")) {
                    return null;
                }
                if (applied == null) {
                    applied = resolved.isEmpty() ? CompletableFuture.completedFuture(List.of())
                        : server.submit(() -> apply(server, resolved));
                }
                if (!applied.isDone()) {
                    return null;
                }
                List<String> refused = applied.join();
                if (!refused.isEmpty()) {
                    throw new CommandException("command_failed", String.join("; ", refused));
                }
                return Result.ok(new Fields().put("joined", name, "joined " + name));
            }

            @Override
            public String label() {
                return "create";
            }
        };
    }

    /** The game rules this version knows, each with what its value may be. */
    private static Map<String, GameRuleNames.Kind> knownRules() {
        Map<String, GameRuleNames.Kind> known = new HashMap<>();
        //? if <1.21.11 {
        //? if >=1.21.2 {
        /*new GameRules(WorldDataConfiguration.DEFAULT.enabledFeatures()).visitGameRuleTypes(new GameRules.GameRuleTypeVisitor() {
        *///?} else {
        GameRules.visitGameRuleTypes(new GameRules.GameRuleTypeVisitor() {
        //?}
            @Override
            public <T extends GameRules.Value<T>> void visit(GameRules.Key<T> key, GameRules.Type<T> type) {
                known.put(key.getId(), kind(type.createArgument("value").getType()));
            }
        });
        //?} else {
        /*new GameRules(WorldDataConfiguration.DEFAULT.enabledFeatures()).visitGameRuleTypes(new GameRuleTypeVisitor() {
            @Override
            public <T> void visit(GameRule<T> rule) {
                known.put(rule.id(), kind(rule.argument()));
            }
        });
        *///?}
        return known;
    }

    /** What a rule's argument takes, as an error names it, and whether a value parses as it in full. */
    private static GameRuleNames.Kind kind(ArgumentType<?> argument) {
        String takes;
        if (argument instanceof BoolArgumentType) {
            takes = "true or false";
        } else if (argument instanceof IntegerArgumentType whole) {
            takes = "a whole number" + (whole.getMinimum() == Integer.MIN_VALUE ? "" : " from " + whole.getMinimum())
                + (whole.getMaximum() == Integer.MAX_VALUE ? "" : " to " + whole.getMaximum());
        } else if (argument.getExamples().isEmpty()) {
            takes = "a value the gamerule command accepts for it";
        } else {
            takes = "a value like " + String.join(" or ", argument.getExamples());
        }
        return new GameRuleNames.Kind(takes, value -> {
            StringReader reader = new StringReader(value);
            try {
                argument.parse(reader);
                return !reader.canRead();
            } catch (CommandSyntaxException e) {
                return false;
            }
        });
    }

    /** Sets each rule by command on the server thread, and returns what the game refused. */
    private static List<String> apply(MinecraftServer server, List<GameRuleNames.Rule> rules) {
        List<String> refused = new ArrayList<>();
        var source = server.createCommandSourceStack().withSuppressedOutput();
        for (GameRuleNames.Rule rule : rules) {
            String command = "gamerule " + rule.name() + " " + rule.value();
            try {
                //? if >=26.4 {
                /*ParseBox.Result parsed = server.getCommands().parseBox().parse(command, ParseContext.of(source));
                parsed.unpack();
                Commands.performCommand(source, parsed, command);
                *///?} else {
                server.getCommands().getDispatcher().execute(command, source);
                //?}
            } catch (CommandSyntaxException e) {
                refused.add(command + ": " + e.getMessage());
            }
        }
        return refused;
    }
}
