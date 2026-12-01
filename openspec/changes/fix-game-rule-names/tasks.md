# Tasks

## 1. Rule names (test-worlds)

- [x] 1.1 Add `GameRuleNames` with the rename table from the game's fix and the resolution of a name and value against the rules a version knows (D1, D2); verify with unit tests for both directions, the inverted and fire spread rules, `minecraft:`, an unknown rule and a bad value

## 2. Create world (test-worlds)

- [x] 2.1 List the rules each version knows with their arguments, resolve every `rule:` option before leaving the world or making a folder, and set them through the dispatcher with the answer after (D2, D3); verify all 15 targets compile and their unit tests pass
- [x] 2.2 Update the `create` help text, `docs/commands.md` and the changelog; verify `help create` shows the new example
- [x] 2.3 Make the smoke test create its world with an old name, a new name and an inverted rule, read them back with `server gamerule`, and check an unknown rule is refused without a world; verify on 1.21.1 NeoForge, 1.20.1 Forge, 1.21.11 Fabric and 26.3 vanilla
