# Design

## Context

- Up to 1.21.1 a rule is a `GameRules.Key` with a camelCase id; the static
  `GameRules.visitGameRuleTypes` visits each with its `Type`, whose
  `createArgument` gives the brigadier argument its value parses as.
- From 1.21.11 a rule is a registered `GameRule` with a snake_case id;
  `new GameRules(features).visitGameRuleTypes` visits the ones the features
  enable, and `GameRule.argument()` is its value's argument. The `gamerule`
  command takes the short id and the `minecraft:` one. 26.1 to 26.3 have the
  same 59 rules as 1.21.11.
- The game's `GameRuleRegistryFix` renames the old names when it loads an
  old save. Besides plain renames it inverts three (`disableRaids`,
  `disableElytraMovementCheck`, `disablePlayerMovementCheck`), maps both
  `enableCommandBlocks` and `commandBlocksEnabled` to `command_blocks_work`,
  folds `doFireTick` and `allowFireTicksAwayFromPlayer` into
  `fire_spread_radius_around_player`, and drops `spawnChunkRadius` and
  `entitiesWithPassengersCanUsePortals`.
- 26.1 moved game rules out of `LevelSettings`, so they can't be handed to
  the world as it's made on every version; `create world` sets them by
  command once the player is in.

## Goals / Non-Goals

**Goals:**
- One script's `rule:` options work on every build.
- A rule that can't be set fails the command, before anything changes where
  possible.

**Non-Goals:**
- `allowFireTicksAwayFromPlayer`, `spawnChunkRadius` and
  `entitiesWithPassengersCanUsePortals` on 1.21.11 and later: the game has no
  rule for them, so they are unknown there.
- Rules set later with `server gamerule`: that is the game's own command,
  with the game's names.

## Decisions

### D1: The rename table in Blockpilot, from the game's fix
`GameRuleNames` holds each old name, its new id and how the value converts
(the same, inverted, or the fire spread radius), taken from
`GameRuleRegistryFix`. Reading the fix at run time would mean running a data
fixer on a made-up save, and the fix only goes one way. A name resolves to
itself if this version knows it; else, through the table, to the one name
on the other side this version knows. A version that never had a rule (an
old name added after 1.21.1, say) finds neither and refuses it.

### D2: Checked before the world is made
`create world` lists the rules this version knows, each with its value's
argument, and resolves and parses every `rule:` option before it leaves the
current world or makes a folder. The argument's own parse checks the value,
so a modded rule of another type is checked too; the error names what the
rule takes (`true or false`, `a whole number from 0`).

### D3: Set through the dispatcher, answered when done
Once in, the rules run as `gamerule` commands through the server's command
dispatcher on the server thread, and `create world` answers when they have
run. The dispatcher throws for a command the game refuses, which the old
`performPrefixedCommand` swallowed; a refusal fails the command with
`err command_failed`, the world staying made.

## Risks / Trade-offs

- [The table can fall behind a later rename] → A renamed rule this version
  doesn't know by either name fails loudly instead of being lost.
- [A rule set by command after the world is made] → The world exists before
  the rules apply, as now; with the names checked up front, only a game
  refusing a valid command fails late.
