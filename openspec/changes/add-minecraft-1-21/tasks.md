# Tasks

## 1. Build and code

- [ ] 1.1 Report new chunks through `NewChunkMixin` for every loader up to 1.21.1 (D2); verify `ArchitectureTest` passes and the 1.21.1 nodes compile
- [ ] 1.2 Declare `target("1.21", "neoforge", "fabric")` with nodes on Minecraft 1.21, NeoForge 21.0.167, Fabric API 0.102.0+1.21, Parchment 2024.11.10 and `version_sources=1.21.1` (D1); verify all eighteen jars build and pass their unit tests

## 2. Tests, release and docs

- [ ] 2.1 Compare the jar check's game versions with the node's `minecraft_version_range` (D3); verify it passes on every jar
- [ ] 2.2 Add CurseForge rows for the 1.21 jars; verify the release check passes
- [ ] 2.3 List the new targets in `README.md`, `docs/building.md` and a `## 1.6.0 (unreleased)` changelog section; verify the counts read eighteen targets and fourteen loader jars

## 3. Integration checks

- [ ] 3.1 Run `tools/test_targets.py --targets 1.21-neoforge,1.21-fabric,1.21.1-neoforge,1.21.1-fabric`; verify all four pass

## Workflow follow-up

- Archive this change.
- Pushing needs the maintainer's go-ahead.
