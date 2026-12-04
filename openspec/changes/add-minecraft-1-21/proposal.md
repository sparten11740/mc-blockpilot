# Proposal

## Why

Minecraft 1.21 still has players and modpacks that never moved to 1.21.1, but
Blockpilot has no jar for it, so mods built for it can't be play-tested there.

## What Changes

- Two new targets, `1.21-neoforge` (NeoForge 21.0.167) and `1.21-fabric`
  (Fabric API 0.102.0+1.21), on Java 21, built from the 1.21.1 sources with no
  code of their own. The existing targets stay.
- Up to 1.21.1, every loader takes newly generated chunks from the mixin that
  already reports them on 1.20.1, as Fabric API for 1.21 has no event for it.
- CI tests the new targets with the others, and the release builds their jars
  and uploads them to CurseForge for 1.21.
- The jar check compares each jar's game version range with the one its node
  declares.
- README and docs list the new targets.

Out of scope: Sable and Baritone on 1.21, and cutting a release.

## Capabilities

### New Capabilities

None.

### Modified Capabilities
- `multi-target-build`: the targets include `1.21-neoforge` and `1.21-fabric`,
  and the test script reports all eighteen.

## Impact

- **Build:** two new nodes.
- **Code:** `NewChunkMixin` and the loader entrypoints, by version condition.
- **Tests:** `tools/test_targets.py`'s jar check.
- **Release:** two CurseForge rows; fourteen loader jars.
- **Docs:** `README.md`, `docs/building.md`, the changelog.
