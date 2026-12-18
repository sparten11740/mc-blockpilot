# Proposal

## Why

Minecraft 26.4 came out on 2026-12-08 and 26.4.1 on 2026-12-17, but Blockpilot
has only a Fabric jar built against 26.4-pre-3, on GitHub. CurseForge has none
for either release, the launcher's current version is one no jar names, and
players on NeoForge or without a loader have nothing for 26.4.

## What Changes

- `26.4-fabric` moves from 26.4-pre-3 to the 26.4 release: its jar is named
  `blockpilot-<version>+26.4-fabric.jar`, accepts 26.4 only, as every other jar
  accepts only its own version, and gets a CurseForge row.
- New targets for 26.4: `26.4-neoforge`, built against NeoForge's 26.4 beta,
  and `26.4-vanilla`.
- New targets for 26.4.1: `26.4.1-fabric` and `26.4.1-vanilla`. NeoForge has no
  26.4.1 build yet, so there is no `26.4.1-neoforge`.
- Every command answers on them as on 26.3. They build from `src/26.1/` and
  `src/vanilla/` with the conditions 26.4 already has. The vanilla HUD mixin
  and two places in the NeoForge platform get one each, for what changed there.
- The smoke test clicks the creative inventory's tabs, which it never did and
  which each loader draws its own way from 26.4.
- The README and docs name 26.4 and 26.4.1 and drop what they said about the
  pre-release jar.

Out of scope: `26.4.1-neoforge`, which comes once NeoForge publishes a build;
Baritone on 26.4 and 26.4.1; Sable; the release itself.

## Capabilities

### New Capabilities

None.

### Modified Capabilities
- `multi-target-build`: twenty-two targets, with 26.4 on NeoForge, Fabric and
  vanilla and 26.4.1 on Fabric and vanilla; the rules for a target built
  against a pre-release stay, without naming `26.4-fabric` as one.
- `vanilla-agent`: agents for 26.4 and 26.4.1, each for its own version only.
- `extension-api`: the one API jar works with the 26.4.1 jars too.

## Impact

- **Build:** four new nodes under `blockpilot/versions/`, and `26.4-fabric` on
  the release.
- **Code:** `platform/vanilla/mixin/GuiMixin`,
  `platform/neoforge/NeoForgeServices` and a rename rule for NeoForge's HUD
  event.
- **Dependencies:** Fabric API 0.169.4+26.4 and 0.169.5+26.4.1, NeoForge
  26.4.0.34-beta, NeoForm 26.4-1 and 26.4.1-1.
- **Release:** three more CurseForge rows in `.github/workflows/release.yml`,
  seventeen in all.
- **Tests:** a check in `tools/smoke_test.py`; CI tests the new targets with
  no workflow change.
- **Docs:** `README.md`, `docs/building.md`, `docs/connecting.md`,
  `docs/testing.md`, the changelog; the item leaves `docs/backlog.md`.
- **Existing jars:** unchanged, apart from `26.4-fabric`.
