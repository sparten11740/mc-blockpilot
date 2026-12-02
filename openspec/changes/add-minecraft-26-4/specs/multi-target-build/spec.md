## MODIFIED Requirements

### Requirement: One jar per target from one source tree
The build SHALL produce one mod jar for each configured `<minecraft>-<loader>`
target from a single shared source tree. The targets are `1.20.1-fabric`,
`1.20.1-forge`, `1.21.1-neoforge`, `1.21.1-fabric`, `1.21.11-neoforge`,
`1.21.11-fabric`, `26.1-neoforge`, `26.1-fabric`, `26.1-vanilla`,
`26.2-neoforge`, `26.2-fabric`, `26.2-vanilla`, `26.3-neoforge`, `26.3-fabric`,
`26.3-vanilla` and `26.4-fabric`. The `-vanilla` targets run without a mod
loader.

#### Scenario: Full build produces every target
- **WHEN** a developer runs the root build task
- **THEN** a jar is produced for each of the sixteen targets
- **AND** each jar's file name includes the mod version, the Minecraft version
  and the loader (e.g. `blockpilot-0.1.0+26.1.2-fabric.jar`,
  `blockpilot-0.1.0+26.3-vanilla.jar`)

#### Scenario: Jar loads only on its own loader
- **WHEN** the `1.21.1-fabric` jar is installed in a Fabric 1.21.1 client
- **THEN** the mod loads and opens its agent endpoint
- **AND** the jar contains no NeoForge-specific classes

#### Scenario: 1.20.1 jar on 1.20.1
- **WHEN** the `1.20.1-fabric` jar is installed in a Fabric 1.20.1 client with
  Fabric API, or the `1.20.1-forge` jar in a Forge 47 client, each on Java 17
- **THEN** the mod loads and opens its agent endpoint

#### Scenario: Forge jar on NeoForge 47.1
- **WHEN** the `1.20.1-forge` jar is installed in a NeoForge 47.1 client
- **THEN** the mod loads and opens its agent endpoint

#### Scenario: 1.21.11 jar on 1.21.11
- **WHEN** the `1.21.11-neoforge` jar is installed in a NeoForge 21.11
  client, or the `1.21.11-fabric` jar in a Fabric 1.21.11 client with Fabric
  API
- **THEN** the mod loads and opens its agent endpoint

#### Scenario: 26.1 jar on 26.1
- **WHEN** the `26.1-neoforge` jar is installed in a NeoForge 26.1.2 client,
  or the `26.1-fabric` jar in a Fabric 26.1.2 client
- **THEN** the mod loads and opens its agent endpoint

#### Scenario: 26.2 jar on 26.2
- **WHEN** the `26.2-neoforge` jar is installed in a NeoForge 26.2 client, or
  the `26.2-fabric` jar in a Fabric 26.2 client
- **THEN** the mod loads and opens its agent endpoint

#### Scenario: 26.3 jar on 26.3
- **WHEN** the `26.3-neoforge` jar is installed in a NeoForge 26.3 client, or
  the `26.3-fabric` jar in a Fabric 26.3 client
- **THEN** the mod loads and opens its agent endpoint

#### Scenario: 26.4 jar on a 26.4 pre-release
- **WHEN** the `26.4-fabric` jar is installed in a Fabric 26.4-pre-3 client
  with Fabric API
- **THEN** the mod loads and opens its agent endpoint

### Requirement: Identical agent-facing behavior across targets
For the same game situation, every target SHALL accept the same commands and
produce the same reply format. Version-specific differences show up only as
documented capability gaps that the target reports through `help`, or in key
names, which are the running game's and are documented in `docs/commands.md`.

#### Scenario: Same reply on both loaders
- **WHEN** the same `status` command is sent to the 1.21.1 NeoForge and 1.21.1
  Fabric builds in equivalent game states
- **THEN** both replies have identical structure and field order

#### Scenario: Same reply on both Minecraft versions
- **WHEN** the smoke test runs against a 1.21.1 jar and a 26.1 jar of the same
  loader
- **THEN** every step passes on both, and the JSON replies have the same
  fields

#### Scenario: Same reply on 1.20.1
- **WHEN** the smoke test runs against the `1.20.1-fabric` jar and the
  `1.21.1-fabric` jar, or the `1.20.1-forge` jar and the `1.21.1-neoforge` jar
- **THEN** every step passes on both, and the JSON replies have the same
  fields

#### Scenario: Same reply on 1.21.11
- **WHEN** the smoke test runs against a 1.21.11 jar and a 26.1 jar of the
  same loader
- **THEN** every step passes on both, and the JSON replies have the same
  fields

#### Scenario: Same reply on 26.2 and 26.3
- **WHEN** the smoke test runs against a 26.1 jar and a 26.2 or 26.3 jar of the
  same loader
- **THEN** every step passes on both, and the JSON replies have the same
  fields

#### Scenario: Same reply on 26.4
- **WHEN** the smoke test runs against the `26.3-fabric` jar and the
  `26.4-fabric` jar
- **THEN** every step passes on both, and the JSON replies have the same
  fields

#### Scenario: Same input names whatever the game numbers them
- **WHEN** an agent runs `mouse click left`, `mouse click right`,
  `mouse click middle` or `key left_shift+left` on a 26.2 and on a 26.3 jar, in
  equivalent game states
- **THEN** the same button or keys act on both, though 26.3 numbers them
  differently

#### Scenario: The cursor stays through a screen change
- **WHEN** an agent puts the cursor on a button and clicks it, on a 26.2 and on
  a 26.3 jar, and the click opens another screen
- **THEN** `screen` reports the cursor where the agent put it on both, though
  26.3 rereads the OS pointer on every new screen

#### Scenario: A background window leaves the pointer alone
- **WHEN** an agent opens or closes a screen in a window without focus, on a
  26.2 and on a 26.3 jar
- **THEN** the player's real pointer stays where it is on both

#### Scenario: Key names are the running game's
- **WHEN** an agent runs `key press f25` on a 26.3 jar, which has no such key
- **THEN** the result is `err syntax` with the closest key names, as for any
  unknown key

### Requirement: Mod metadata generated per target
Each loader's jar SHALL include loader metadata generated from shared mod
properties plus that target's version ranges. The metadata declares the mod as
client-side for this change. The vanilla jar SHALL carry a Java agent manifest
instead, with the mod version and the Minecraft version it runs on.

#### Scenario: Version range enforced by loader
- **WHEN** the 1.21.1 jar is installed on a different Minecraft version
- **THEN** the loader refuses to load it and reports the version mismatch

#### Scenario: Forge metadata
- **WHEN** the `1.20.1-forge` jar is read
- **THEN** it has a `META-INF/mods.toml` naming Minecraft 1.20.1, Forge
  `[47.1,)` and the loader version `[47,)`, and a mixin refmap

#### Scenario: Vanilla jar as an agent
- **WHEN** a vanilla jar's manifest is read
- **THEN** it names the agent's entry class, the mod version and the Minecraft
  version, and the jar has no loader metadata

#### Scenario: A target built against a pre-release
- **WHEN** the `26.4-fabric` jar, built against 26.4-pre-3, is installed on
  another 26.4 pre-release or on a 26.4 release
- **THEN** the loader accepts its version, and the jar is named after the
  version it was built against (`blockpilot-<version>+26.4-pre-3-fabric.jar`)

## ADDED Requirements

### Requirement: Pre-releases ship on GitHub only
A target built against a Minecraft pre-release SHALL ship in the GitHub
release only, never on CurseForge. A release whose version is an alpha or a
beta SHALL be published as a GitHub pre-release with every jar and SHALL NOT
upload to CurseForge. Any other release SHALL upload each target built
against a Minecraft release to CurseForge and every jar to GitHub.

#### Scenario: A release with a pre-release target
- **WHEN** `1.6.0` is released while `26.4-fabric` is built against
  26.4-pre-3
- **THEN** the GitHub release has the `26.4-pre-3` jar beside the others, and
  CurseForge gets every other loader jar but not that one

#### Scenario: An alpha release
- **WHEN** the tag `v1.6.0-alpha.1` is pushed
- **THEN** a GitHub pre-release named Blockpilot 1.6.0-alpha.1 has every jar,
  and nothing is uploaded to CurseForge

#### Scenario: The release check
- **WHEN** the test script checks that every loader target has a CurseForge
  row in the release workflow
- **THEN** it passes with no row for `26.4-fabric`, and fails if a target built
  against a release has none
