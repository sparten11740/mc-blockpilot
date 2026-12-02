# Tasks

## 1. Build

- [ ] 1.1 Move both Loom plugins in the root `build.gradle.kts` to 1.19.7 (D3); verify `./gradlew build` still builds and unit-tests the fifteen existing jars
- [ ] 1.2 Declare `target("26.4", "fabric")` and add `blockpilot/versions/26.4-fabric/gradle.properties` with `minecraft_version=26.4-pre-3`, `minecraft_version_range=~26.4-`, `version_sources=26.1`, Fabric Loader 0.20.1 (min 0.19.3), Fabric API 0.168.1+26.4 and Java 25, no Baritone (D1, D2, D4); verify Gradle configures the node and fetches the game

## 2. Code

- [ ] 2.1 Compile `26.4-fabric` and fix each error with a `//? if >=26.4` branch or a rename rule, starting with the render-state mixins, `FrameReadback`, `Gpu`, `KeyboardHandlerMixin`, `GameTests` and `ObservationCommands` (D4); verify the node builds and its unit tests pass, and that the other fifteen still compile
- [ ] 2.2 Check every mixin target in `src/26.1/` and the shared mixins against 26.4-pre-3's sources (D4); verify the dev client starts with no mixin error and opens its endpoint

## 3. Tools and release

- [ ] 3.1 Make `game_version` in `tools/smoke_test.py` read the leading numbers of a version such as `26.4-pre-3` (D7); verify the smoke test starts against the 26.4 client
- [ ] 3.2 Skip nodes built against a pre-release in `test_targets.py`'s CurseForge-row check, and keep requiring a row for every other loader target (D5); verify the check passes with no `26.4-pre-3` row and fails when a released target's row is removed
- [ ] 3.3 Run `release.yml`'s `curseforge` job for `release` versions only, and let `github-release` run when it was skipped (D5); verify with `actionlint` and by reading the job conditions for an alpha tag and a release tag

## 4. Docs

- [ ] 4.1 List `26.4-fabric` as a pre-release target in `README.md`, `docs/building.md` and `docs/dev-environment.md`, and add a `## 1.6.0-alpha.1 (unreleased)` section to `CHANGELOG.md` (D6); verify every target list names sixteen targets

## 5. Integration checks

- [ ] 5.1 Run `tools/test_targets.py --targets 26.4-fabric`; verify it passes with the same JSON shapes as `26.3-fabric`
- [ ] 5.2 Run `tools/test_targets.py --targets 1.21.1-fabric,26.3-fabric` with the new Loom; verify both pass

## Workflow follow-up

- Archive this change.
- Release `1.6.0-alpha.1`: date the CHANGELOG section, set `mod_version`, tag `v1.6.0-alpha.1`. Pushing and releasing need the maintainer's go-ahead.
- At 26.4's release, follow the design's migration plan.
