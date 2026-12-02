# test-worlds Specification

## Purpose

Lets agents create disposable singleplayer test worlds and reset them to a saved
state between runs. Experiments then start from the same world every time,
including other mods' saved data.

## Requirements

### Requirement: Create a test world
`create world <name> [flat|void|normal] [peaceful|easy|hard|difficulty=<level>]
[mode=creative|survival] [seed=<seed>] [rule:<gamerule>=<value>…]` SHALL
create a singleplayer world with commands allowed, then join it. A bare
`normal` names the world type, so normal difficulty is written
`difficulty=normal`. The result returns once the player can act. Defaults are
`flat`, `peaceful` and `creative`. A name that already exists fails with `err
exists`, unless a creation cut short left it.

#### Scenario: Flat peaceful world
- **WHEN** an agent runs `create world mymod-test flat peaceful
  rule:doDaylightCycle=false`
- **THEN** a flat, peaceful world with commands allowed and the daylight cycle
  off is created and joined, and the result is `ok joined mymod-test`

#### Scenario: Name taken
- **WHEN** a save folder named `mymod-test` already exists
- **THEN** `create world mymod-test` fails with `err exists` and the
  existing world is untouched

### Requirement: A creation cut short is replaced
`create world <name>` SHALL replace a save folder of that name that carries the
test-world marker and no `level.dat`, which only a creation cut short leaves,
rather than fail with `err exists`. A folder with `level.dat`, or without the
marker, SHALL still fail.

#### Scenario: A creation cut short
- **WHEN** the game was killed while `create world mymod-test` loaded its data
  packs, leaving a marked `mymod-test` folder without `level.dat`, and an
  agent runs `create world mymod-test` in the next game
- **THEN** the folder is replaced by a new world, and the result is `ok joined
  mymod-test`

### Requirement: Blockpilot-created worlds are marked
Worlds made by `create world` SHALL carry a marker in their save folder,
written before the game starts making the world, so a folder that a creation
cut short leaves carries it too. `worlds` SHALL show the marker as a `test`
flag, and list the world loaded right now first, with a `loaded` flag.

#### Scenario: Worlds listing
- **WHEN** an agent runs `worlds` after creating a test world
- **THEN** that world's line includes `test` and `loaded`

#### Scenario: Deleting a creation cut short
- **WHEN** the game was killed while `create world mymod-test` ran, and an
  agent runs `delete world mymod-test` in the next game
- **THEN** the folder is removed and the result is `ok deleted mymod-test`

### Requirement: Save and restore snapshots
`snapshot save <name>` SHALL copy the current world's whole save folder (all
dimensions, player data and other mods' data) into a named snapshot. `snapshot
restore <name>` SHALL put the world back to that copy. Both save and leave the
world, do the copy, and rejoin, and return once the player can act again.
Snapshot names use letters, digits, `_`, `.`, `+` and `-`, up to 64, and don't
start with `.`; any other name fails with `err syntax` naming it.

#### Scenario: Reset between runs
- **WHEN** an agent runs `snapshot save base`, changes the world, and then runs
  `snapshot restore base`
- **THEN** after the restore, blocks, entities, the player's position and
  inventory, and other mods' saved data match the moment of `snapshot save base`

#### Scenario: Unknown snapshot
- **WHEN** an agent runs `snapshot restore nope`
- **THEN** the result is `err no_snapshot nope`, and the world stays loaded and
  unchanged

### Requirement: Snapshots belong to their world
Snapshots SHALL be stored per world, outside the save folder. `snapshot list`
SHALL list the current world's snapshots with creation time and size, and
`snapshot delete <name>` SHALL remove one. Restoring a snapshot into a different
world is not possible.

#### Scenario: List snapshots
- **WHEN** a world has snapshots `base` and `after-build`
- **THEN** `snapshot list` returns both as rows with time and size

### Requirement: Snapshots need the cheats gate
`snapshot` (every subcommand) SHALL follow the server-bridge gate, so it is
available only in singleplayer worlds that allow commands.

#### Scenario: Survival world
- **WHEN** an agent runs `snapshot save x` in a survival world without commands
- **THEN** the result is `err no_cheats`, and nothing is copied

### Requirement: Delete only test worlds
`delete world <folder>` SHALL delete a save only if it carries the Blockpilot
test-world marker and isn't loaded. Any other save fails with `err
not_test_world`, and a loaded one with `err syntax` asking to leave first.

#### Scenario: Delete a user's world
- **WHEN** an agent runs `delete world New World` on a world the user created
- **THEN** the result is `err not_test_world`, and the save is untouched

#### Scenario: Delete a test world
- **WHEN** an agent runs `leave; delete world mymod-test`
- **THEN** the test world's save folder and its snapshots are removed

### Requirement: Game rules by either name
`create world` SHALL take each `rule:<name>=<value>` by the name this
version knows it by, or by its name on the other side of 1.21.11, which
renamed the camelCase rules to snake_case ids, with `minecraft:` allowed in
front. Where the rename turned a rule around, the value is inverted.
`doFireTick` true or false is `fire_spread_radius_around_player` 128 or 0;
the other way, a radius of 0 is `doFireTick=false` and any other `true`.

#### Scenario: An old name on a new version
- **WHEN** an agent runs `create world w1 rule:doDaylightCycle=false
  rule:doMobSpawning=false` on 26.3
- **THEN** the world is made with `advance_time` and `spawn_mobs` false, and
  the result is `ok joined w1`

#### Scenario: A new name on an old version
- **WHEN** an agent runs `create world w1 rule:advance_time=false` on 1.21.1
- **THEN** the world is made with `doDaylightCycle` false

#### Scenario: A rule the rename turned around
- **WHEN** an agent runs `create world w1 rule:disableRaids=true` on 26.3
- **THEN** the world is made with `raids` false

### Requirement: Game rules checked before the world is made
A rule this version knows by neither name, or a value the rule doesn't take,
SHALL fail `create world` with `err syntax` before anything changes: no
world is made and a world the player is in stays loaded.

#### Scenario: A rule this version doesn't know
- **WHEN** an agent in a world runs `create world w2 rule:noSuchRule=true`
- **THEN** the result is `err syntax unknown game rule noSuchRule`, no
  folder `w2` is made, and the agent is still in the world it was in

#### Scenario: A value the rule doesn't take
- **WHEN** an agent runs `create world w2 rule:randomTickSpeed=fast`
- **THEN** the result is `err syntax` naming the rule and what it takes, and
  no world is made

### Requirement: Game rules set before the answer
`create world` SHALL answer once its rules are set, and fail with
`err command_failed` if the game refuses one, the world staying made.

#### Scenario: Rules set before the answer
- **WHEN** `create world w1 rule:keepInventory=true` answers `ok joined w1`
- **THEN** a `gamerule` query in the next command already reads the rule as
  true
