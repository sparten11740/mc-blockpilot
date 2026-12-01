## ADDED Requirements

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
