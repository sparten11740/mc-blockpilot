# Proposal

## Why

Blockpilot has jars for 26.4.1 on Fabric and without a loader, but not on
NeoForge, which had no 26.4.1 build when 26.4.1 came out on 2026-12-17.
NeoForge has since published betas for it, up to 26.4.1.5-beta, so players on
NeoForge 26.4.1 can't use Blockpilot only for want of a target.

## What Changes

- A new target, `26.4.1-neoforge`, built against NeoForge 26.4.1.5-beta, as
  `26.4-neoforge` is built against NeoForge's beta for 26.4. Its jar,
  `blockpilot-<version>+26.4.1-neoforge.jar`, runs on 26.4.1 only.
- It builds from `src/26.1/` with the conditions 26.4 already has, so no code
  changes are expected.
- It gets a CurseForge row, eighteen in all.

Out of scope: the NeoForge betas for 26.1 and 26.1.1, which the `26.1-neoforge`
jar doesn't claim; the release itself.

## Capabilities

### New Capabilities

None.

### Modified Capabilities
- `multi-target-build`: twenty-three targets, with 26.4.1 on NeoForge too.

## Impact

- **Build:** a new node under `blockpilot/versions/` and its line in
  `settings.gradle.kts`.
- **Release:** one more CurseForge row in `.github/workflows/release.yml`.
- **Tests:** CI tests the new target with no workflow change.
- **Docs:** `README.md`, `docs/building.md`, the changelog; the item leaves
  `docs/backlog.md`.
- **Existing jars:** unchanged.
