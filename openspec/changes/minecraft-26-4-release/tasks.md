# Tasks

## 1. Targets

- [ ] 1.1 Move `26.4-fabric` to the 26.4 release and declare `26.4-neoforge`, `26.4-vanilla`, `26.4.1-fabric` and `26.4.1-vanilla` in `settings.gradle.kts` with their properties (D1-D3); verify `./gradlew build` makes twenty-two mod jars and passes the unit tests
- [ ] 1.2 Give the vanilla `GuiMixin` its 26.4 branch (D4), and read every other mixin target that only the new nodes use against the 26.4 and 26.4.1 classes; verify the vanilla jars' clients reach a screen
- [ ] 1.3 Move NeoForge's HUD event by a rename rule, and read the creative pages on 26.4 (D5); verify `26.4-neoforge` compiles and `RenameRulesTest` passes
- [ ] 1.4 Add the CurseForge rows for `26.4` NeoForge and Fabric and `26.4.1` Fabric; verify `python3 tools/test_targets.py --list` accepts them

## 2. Docs

- [ ] 2.1 Name 26.4 and 26.4.1 in `README.md`, `docs/building.md`, `docs/connecting.md` and `docs/testing.md`, drop the pre-release jar, add the changelog's 1.10.0 section, and replace the item in `docs/backlog.md` with what is left

## 3. Integration

- [ ] 3.1 Check in `tools/smoke_test.py` that the creative tabs are listed and that a click opens one in each row; verify it passes on a target of each way the tabs are drawn: before 26.4 on Fabric, NeoForge and Forge, and from 26.4 on Fabric, NeoForge and vanilla
- [ ] 3.2 Run `tools/test_targets.py` on the five 26.4 and 26.4.1 targets, as the code of the others is unchanged; verify every run passes
