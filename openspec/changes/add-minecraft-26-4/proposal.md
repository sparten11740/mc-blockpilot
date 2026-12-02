# Proposal

## Why

Mods are porting to Minecraft 26.4 now, to be ready on its release day, but
Blockpilot stops at 26.3, so they can't be play-tested on 26.4 until it is out.
A Fabric jar built against the current 26.4 pre-release closes that gap;
NeoForge has no 26.4 builds yet.

## What Changes

- A new target, `26.4-fabric`, built against Minecraft 26.4-pre-3 with Fabric
  Loader 0.20.1 and Fabric API 0.168.1+26.4 on Java 25. Version conditions
  compare it as 26.4, so they stay right when the node moves to the release.
- Its jar is named after the game version it was built against,
  `blockpilot-<version>+26.4-pre-3-fabric.jar`, like every other jar. Its
  metadata accepts 26.4's pre-releases and releases (`~26.4-`), as Fabric API's
  does.
- Every command answers on 26.4 as on 26.3. It builds from `src/26.1/` with
  inline conditions for what 26.4 changes, among them the screen and block
  entity render-state hooks, `blit` taking a GUI pipeline, `RenderPipelines`
  moving package, `KeyEvent` gaining a repeat flag, the UI sound factory and
  `StructureTemplate.load` becoming static.
- Fabric Loom goes from 1.19.1 to 1.19.7 for every Fabric target, since 1.19.1
  can't read the pre-release's version.
- A target built against a pre-release ships on GitHub only: it has no
  CurseForge row, and the release check accepts that. The release workflow
  stays as it is.
- `screen` reads 26.4's creative tabs from their new tab bars, with the same
  rows as on 26.3.
- `endpoint.json` and `client` report the game's version id, which is a
  release's name and a pre-release's `26.4-pre-3`.
- The test tools read a game version with a pre-release suffix.
- Released as `1.6.0-alpha.1`, a GitHub pre-release.

Out of scope: NeoForge and vanilla 26.4 targets, Baritone on 26.4, Sable on
26.4, and CurseForge rows for 26.4, which come once 26.4 is out and the node
moves to the release.

## Capabilities

### New Capabilities

None.

### Modified Capabilities
- `multi-target-build`: the targets include `26.4-fabric`; a target built
  against a pre-release is named after it, accepts that version's other
  pre-releases and its release, and ships on GitHub only.
- `extension-api`: the one API jar works with the 26.4 jar too.

## Impact

- **Build:** a new node `blockpilot/versions/26.4-fabric`; Loom 1.19.7 in the
  root build script.
- **Code:** inline `26.4` conditions in `src/26.1/` and the shared code, at
  least in `BlockEntityRenderDispatcherMixin`, `QuadParticleGroupMixin`,
  `FrameReadback`, `Gpu`, `KeyboardHandlerMixin`, `GameTests` and
  `ObservationCommands`; more turn up when the node first compiles.
- **Dependencies:** Fabric API 0.168.1+26.4, Loom 1.19.7.
- **Tests:** `tools/smoke_test.py` and `tools/test_targets.py` read
  `26.4-pre-3`; CI tests the new target with no workflow change.
- **Release:** `.github/workflows/release.yml` is unchanged; it counts the
  jars from the nodes, so it expects sixteen.
- **Docs:** `README.md`, `docs/building.md`, the changelog.
- **Existing jars:** the Fabric jars rebuild with the new Loom, so a remapped
  one (`1.21.1-fabric`) and an unremapped one (`26.3-fabric`) are tested again.
