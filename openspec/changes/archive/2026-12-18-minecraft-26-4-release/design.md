# Design

## Context

See `proposal.md` for why. What the published builds and the game's classes
say, as of 2026-12-17:

- **Loaders:** Fabric API has builds for both versions (0.169.4+26.4 and
  0.169.5+26.4.1). NeoForge has betas for 26.4 only, the newest
  26.4.0.34-beta. NeoForm has 26.4-1 and 26.4.1-1.
- **26.4-pre-3 to 26.4:** nine classes changed, in their bodies only.
- **26.4 to 26.4.1:** 56 classes changed. Of those Blockpilot hooks or calls,
  `Minecraft`, `Camera`, `LevelChunk` and `ServerGamePacketListenerImpl`, only
  `Camera` differs in its members, by an added constant. The rest is Realms
  uploads, GPU debug labels and the game rule packet, which Blockpilot leaves
  alone.
- **The vanilla mixins**, which 26.4-pre-3 never built: on 26.4
  `Hud.extractRenderState` takes no `DeltaTracker`. Every other target they
  name is as on 26.3.
- **NeoForge's API** changed in two places the mod uses: `RenderGuiEvent` is
  now `RenderHudEvent`, with the same `Post` and `getGuiGraphics()`, and
  `CreativeModeInventoryScreen.getCurrentPage()` is gone. The screen holds a
  `CreativeModeTabPageManager` in a private field instead, with no getter.

## Goals / Non-Goals

**Goals:**
- Each new jar passes the test script on its version, with the JSON shapes of
  its loader's 26.3 jar.
- The jars of the other versions stay as they are.

**Non-Goals:**
- One jar for both 26.4 and 26.4.1.

## Decisions

### D1. A target for each of 26.4 and 26.4.1

`settings.gradle.kts` declares `target("26.4", "neoforge", "fabric",
"vanilla")` and `target("26.4.1", "fabric", "vanilla")`. Each jar is built
against, tested on and named after one version, as 1.21 and 1.21.1 are.

- *Alternative:* one Fabric jar that accepts both versions. Rejected: the
  classes suggest it would run on both, but each of the test script's runs
  covers one version, so the claim for the other would go untested, and the
  vanilla agent would need a list of versions to accept.
- *Alternative:* 26.4.1 only, as `26.1` is built for 26.1.2 alone. Rejected:
  NeoForge is still on 26.4, so its players would get nothing.

### D2. The release's version range

`26.4-fabric` accepts `26.4` and no longer `~26.4-`, which let it load on
26.4.1 and on pre-releases. Both have a better answer now: 26.4.1 has its own
jar, and the pre-releases are over.

### D3. NeoForge's beta

The node builds against 26.4.0.34-beta, the newest, and its metadata asks for
that or newer, as on every NeoForge node. The jar goes to CurseForge as a
release file like the others: the beta is NeoForge's, and Blockpilot's own
state is what the test script shows. A `26.4.1-neoforge` node follows once
NeoForge publishes a 26.4.1 build; the backlog keeps it.

### D4. The HUD hook on vanilla

`GuiMixin` takes a `//? if >=26.4` branch without the `DeltaTracker`
parameter, which it never used.

### D5. NeoForge's creative pages

`NeoForgeServices` reads the screen's `pages` field with NeoForge's own
`ObfuscationReflectionHelper` and takes the manager's current tabs: the page's
tabs, then the default ones, as `getVisibleTabs()` gave them. So `screen`
numbers the tabs as on 26.3.

- *Alternative:* an accessor mixin. Rejected: the field exists on NeoForge 26.4
  only, so it would need a mixin config of its own for one getter.
- *Alternative:* read the tabs off the two tab bars. Rejected: they hold the
  default tabs between the page's, which would number them differently.

The manager is internal to NeoForge and can change in a later beta, so the
smoke test now opens the creative inventory, checks that its tabs are listed
and clicks one of each row. It runs on every target.

### D6. Baritone

No Baritone build exists for 26.4 or 26.4.1, so the nodes name none.

### D7. Version 1.10.0

New targets are a feature, so the changelog collects them under 1.10.0. The
API stays 2.2.0.

### D8. NeoForge's sound hook

NeoForge 26.4 moves the body of `SoundEngine.play` into a method of its own,
`playWithoutEvent`, and leaves `play` firing its event only. So the mixin that
logs each sound names both methods from 26.4: it lands in `playWithoutEvent`
on NeoForge and in `play` on Fabric and vanilla, which have no other.

- *Alternative:* a `neoforge` condition. Rejected: loader conditions stay in
  the platform folder, which `ArchitectureTest` checks.

## Risks / Trade-offs

- [A later NeoForge 26.4 build changes an event the jar uses] → the game fails
  at load, naming it; rebuild against that build. If it moves the pages field,
  only `screen` in the creative inventory fails (D5).
- [Four more targets lengthen a full run and CI] → CI runs each target in its
  own job, so it costs machines and not time; a full run on one machine takes
  about six minutes more.
- [CurseForge doesn't list a game version yet] → the upload job for that row
  fails naming it, and Re-run failed jobs finishes the release later.
