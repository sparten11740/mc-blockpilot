# Design

## Context

See `proposal.md` for why. 26.4 has no release yet; the newest build is
26.4-pre-3. The facts below come from a mod port to 26.4-pre-3 and from
reading Blockpilot's sources; no node has been compiled here yet.

- **Dependencies:** Fabric Loader 0.20.1 and Fabric API 0.168.1+26.4, whose
  metadata accepts Minecraft `~26.4-` and Loader `>=0.20.0`. Fabric Loom
  1.19.1, which every Fabric node uses today, fails to configure on the
  pre-release (`NumberFormatException: For input string: "3-mojang"`); 1.19.7
  works. 26.4 ships unobfuscated, like 26.1 to 26.3.
- **API changes known to touch Blockpilot:** the screen and block entity
  render-state hooks lose their mouse and partial-tick parameters, which come
  from the graphics extractor instead; `blit` and `blitSprite` take a GUI
  pipeline and `RenderPipelines` moves to
  `net.minecraft.client.renderer.pipeline`; `KeyEvent` gains a repeat flag;
  `SimpleSoundInstance.forUI(Holder, float)` is gone; `StructureTemplate.load`
  is static. Found by grep in `BlockEntityRenderDispatcherMixin`,
  `QuadParticleGroupMixin`, `FrameReadback`, `Gpu`, `KeyboardHandlerMixin`,
  `GameTests` and `ObservationCommands`.
- **Flat worlds:** `NoiseColumn` no longer stores solid block states, but the
  flat generator still places its layers by height, and `create world` builds
  flat and void worlds through `FlatLevelSource`, so test worlds should come
  out the same; the smoke test confirms it.
- **Tools:** `smoke_test.game_version` turns the game's version into a tuple
  of integers and fails on `26.4-pre-3`. `test_targets.py` checks that every
  loader target has a CurseForge row in `release.yml`.
- **Release:** `release.yml` already treats `-alpha` and `-beta` versions as
  GitHub pre-releases and uploads every CurseForge row as an alpha or beta
  file. It counts the jars it expects from the nodes.

## Goals / Non-Goals

**Goals:**
- The `26.4-fabric` jar passes the test script on 26.4-pre-3 with the JSON
  shapes of `26.3-fabric`.
- The fifteen existing jars keep their behaviour with the new Loom.
- Moving the node to 26.4's release later changes its properties, not code.

**Non-Goals:**
- Keeping one jar working across every 26.4 pre-release: a later pre-release
  that breaks it gets a rebuilt jar on request.

## Decisions

### D1. Compared as 26.4, named after the build

`settings.gradle.kts` declares `target("26.4", "fabric")`, so Stonecutter
compares the node as `26.4` and `//? if >=26.4` holds on it. The node's
`minecraft_version` is `26.4-pre-3`, which the jar name, the dev client and
the metadata use. At 26.4's release only the properties change.

- *Alternative:* compare as `26.4-pre-3`. Rejected: as a semantic version it
  sorts before `26.4`, so every condition would have to name the pre-release
  and change again at the release.

### D2. Metadata accepts 26.4's pre-releases and releases

`minecraft_version_range=~26.4-`, as Fabric API declares. A mod developer on a
later pre-release can then try the jar instead of being refused outright.

- *Alternative:* `26.4-pre-3` exactly. Rejected for a test build: it refuses
  pre-4 even where nothing Blockpilot uses changed. The cost is that a
  breaking pre-release fails in a mixin rather than at load, which the Risks
  cover.

### D3. One Loom for every Fabric node

The root build script moves both Loom plugins (`fabric-loom` and
`fabric-loom-remap`) to 1.19.7. Plugin versions are declared once for the
whole build, so a per-node Loom isn't available.

### D4. Sources and conditions

The node builds from `src/26.1/` (`version_sources=26.1`) like 26.2 and 26.3.
Each compile error gets a `//? if >=26.4` branch, or a rename rule where only
a name or package moved (`RenderPipelines`). Mixin targets the compiler can't
check are read against 26.4-pre-3's sources. No Baritone build exists for
26.4, so the node names none and the Baritone checks skip as they do without
`--baritone`.

### D5. Pre-releases ship on GitHub only

- **Targets:** a node whose `minecraft_version` has a pre-release suffix gets
  no CurseForge row, since CurseForge lists no such game version. The release
  check in `test_targets.py` skips those nodes and still requires a row for
  every other loader target.
- **Releases:** `release.yml` stays as it is (the maintainer's call). A
  `v1.6.0-alpha.1` tag makes a GitHub pre-release with all sixteen jars and
  uploads the twelve CurseForge rows as alpha files.
- *Alternative:* skip CurseForge for alpha and beta tags. Not now: it changes
  the workflow for every later pre-release.

### D6. Version 1.6.0-alpha.1

A new target is a feature, so the next version is 1.6.0. The alpha sets
`mod_version=1.6.0-alpha.1` and the CHANGELOG gets a `## 1.6.0-alpha.1`
section, which the release notes read. `api_version` stays 2.2.0. 1.6.0
later lists everything since 1.5.0, the 26.4 target included.

### D7. Versions in the test tools

`game_version` reads the leading numbers, so `26.4-pre-3` compares as
`(26, 4)`. Nothing in the smoke test needs to tell pre-releases apart. The jar
check expects a pre-release node's metadata to name its range (`~26.4-`) and
a release node's its exact version. The roll check judges the sky side by its
blue share against the ground side's, as 26.4 draws the frozen dawn's ground
green-blue rather than red.

### D8. Creative tabs from the tab bars

26.4 draws the creative tabs as buttons in two tab bars and drops the methods
that placed them. On 26.4, `screen` takes a tab's bounds from its button, and
leaves the two bars out of the widget rows, so the rows are those of 26.3. A
button's tab sits in an adapter private to the screen; its public `tab()` is
called by reflection.

- *Alternative:* an accessor mixin on the adapter. Rejected: the class is new
  in 26.4, and the remapped 1.21.11 Fabric node shares the mixin config.

### D9. The game's version id

`endpoint.json` and `client` report the game's version id rather than its name.
They are the same for a release; for a pre-release the id is `26.4-pre-3` and
the name `26.4 Pre-Release 3`, whose spaces would split the `client` reply.

## Risks / Trade-offs

- [A later pre-release changes a class a mixin targets] → the game fails at
  start, naming the mixin; rebuild against that pre-release when asked.
- [Loom 1.19.7 changes remapping for the older Fabric nodes] → all fifteen
  jars build, and the test script runs on `1.21.1-fabric` (remapped) and
  `26.3-fabric` (unremapped) before release; CI covers the rest on push.
- [26.4's GPU or GUI changes break frame capture or the HUD readout] → the
  smoke test's capture, video and HUD checks run on 26.4.
- [An alpha tag puts alpha files of the twelve other jars on CurseForge] →
  accepted (D5); they match 1.5.0 apart from the Loom bump.

## Migration Plan

At 26.4's release: set `minecraft_version=26.4` and a release Fabric API,
narrow the range to `~26.4` if wanted, add the CurseForge row, and add the
NeoForge and vanilla nodes once NeoForge has 26.4 builds. Rollback before then
is dropping the node; the Loom bump can stay.
