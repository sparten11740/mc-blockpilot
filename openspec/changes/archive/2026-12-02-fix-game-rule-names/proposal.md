# Proposal

## Why

`create world … rule:doDaylightCycle=false` sets nothing on 1.21.11 and
later, and still answers `ok`. 1.21.11 renamed the game rules to snake_case
ids (`advance_time`, `spawn_mobs`, `mob_griefing`…) and keeps the old
camelCase names only to convert old saves. Blockpilot sends each rule as a
`gamerule` command once the player is in, with its output suppressed, and
doesn't look at the result, so a name the game doesn't know is lost. A play
test made its worlds with `doDaylightCycle` and `doMobSpawning`, and on
1.21.11 and 26.3 the day ran and mobs spawned all along. Our own help, spec
and smoke test use `rule:doDaylightCycle=false` as the example.

## What Changes

- `create world` takes a rule by its name in this version or by the other
  one, on every version: an old camelCase name on 1.21.11 and later, a new
  snake_case id before it, with `minecraft:` allowed in front. Where the
  rename turned a rule's meaning around (`disableRaids` is `raids`) or merged
  it (`doFireTick` is `fire_spread_radius_around_player`), the value is
  converted.
- A rule this version knows by neither name, or a value it doesn't take,
  fails `create world` with `err syntax` before anything changes: no world
  is made and the player stays where they are.
- `create world` answers once the rules are set, and fails with
  `err command_failed` if the game refuses one.
- The help, spec, docs and smoke test show a current rule name, and the smoke
  test reads the rules back.

## Capabilities

### New Capabilities
None.

### Modified Capabilities
- `test-worlds`: game rules by either name, checked before the world is
  made, and set before `create world` answers.

## Impact

- `game/TestWorlds.java`: the rules this version knows, checked up front,
  set through the command dispatcher on the server thread with the result
  awaited.
- A new `game/GameRuleNames.java`: the rename table and the resolution of a
  name and value, with unit tests.
- `docs/commands.md`, the `create` help text, the smoke test, the changelog.
