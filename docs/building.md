# Building and releasing

```sh
./gradlew build
```

Gradle runs on JDK 25 and fetches the JDK each build needs: 17 for 1.20.1, 21 for 1.21–1.21.11, and 25 for
26.x. Every jar lands in `build/libs/`, tagged with the Minecraft version and loader, e.g.
`blockpilot-1.12.0+1.21.1-neoforge.jar` or `blockpilot-1.12.0+26.1.2-fabric.jar`. The Forge jar there is the one
remapped to the game's intermediate names, which Forge 1.20.1 runs mods with; the development jar stays in the node's
`build/devlibs/`. `./gradlew :blockpilot:1.21.1-neoforge:runClient` (or another `<minecraft>-<loader>` node) starts a
dev client; a `-vanilla` node starts the plain client with the freshly built agent jar. `-Pblockpilot.baritone` starts a
NeoForge or Fabric dev client with Baritone: it fetches the build that node's `gradle.properties` names
(`baritone_version`) from cabaletta's GitHub releases and checks it against `baritone_sha1`, the SHA-1 in that release's
`checksums.txt`. It goes on the dev client's runtime classpath only, never into a jar. NeoForge and Forge dev clients
start with `-Dneoforge.enableGameTest=true` or `-Dforge.enableGameTest=true`, which `gametest run` needs there, and the
1.20.1 to 1.21.4 dev clients include `src/gameTests/`, two GameTests of Blockpilot's own (one fails on purpose) that
the smoke test runs; the published jars leave them out.

The mod is one source tree, built with [Stonecutter](https://stonecutter.kikugie.dev/) once per Minecraft version and
loader: each build is a subproject named `<minecraft>-<loader>` under `blockpilot/versions/` with its own
`gradle.properties`. Loader-specific code lives in `dev.blockpilot.platform.neoforge`, `.forge` and `.fabric` and only
goes into that loader's jar; the rest reaches the loader through `ClientPlatform`. Forge is built for 1.20.1 alone, with
ModDevGradle's plugin for the Forge before NeoForge, and its jar carries MixinExtras, which Forge 47 lacks. A `-vanilla`
node builds a Java agent for the plain client instead of a loader's jar: its `dev.blockpilot.platform.vanilla` (the
agent, its Mixin service and the mixins that stand in for a loader's events) lives in `src/vanilla/`, written against
26.x directly. `dev.blockpilot.api` and `dev.blockpilot.protocol` are free of Minecraft classes (enforced by a test);
`dev.blockpilot.cli`, the launcher's client, and `dev.blockpilot.wire`, what it shares with the game, need only the JDK.
`dev.blockpilot.game` holds the commands, which use its subpackages, which use `game.common` (enforced by a test too).
The sources are checked in for `1.21.1-neoforge`. Code that differs between builds is marked with Stonecutter comments
such as `//? if neoforge {` or `//? if >=26.1 {`, and plain renames (`ResourceLocation` to `Identifier`, …) are rules in
`blockpilot/stonecutter.gradle.kts`, with `older(...)` rules for 1.20.1's older names. What differs most between
versions lives in `src/1.21.1/` and `src/26.1/`: mixins too different for a condition or two, and a few classes with the
same name and methods in each (`CraftingRecipes`, `FrameCapture`). Mixins that work on every version are in `src/main/`,
and each tree's `blockpilot.mixins.json` lists both kinds. `src/1.21.1/` serves 1.20.1 too, through `//? if >=1.21`
blocks, and holds what only 1.20.1 needs: its port of the tick rate manager, which arrived in 1.20.3, and its packet
ids. From 1.21.5 the main tree beside `src/main/` is `src/26.1/`. The APIs changed at different times, so
`blockpilot/version-sources.gradle.kts` takes individual classes from the other tree where needed and adjusts the
mixin list. For example, 1.21.2–1.21.4 already use the newer recipe book but still run GameTests written in Java.
Fabric Loom gives the access widener the right namespace header for the mapped 1.21.x builds. These trees and
`src/vanilla/` go through Stonecutter too, so the same comments and rules work in them, but they aren't on every node,
so switching the active node leaves them as checked in. So a node from 26.2 on doesn't compile
as the active node, in an IDE too: build it by its Gradle path, with another node active.

To add a target: add it with `target(...)` in `settings.gradle.kts`, create
`blockpilot/versions/<minecraft>-{neoforge,forge,fabric,vanilla}/gradle.properties`, with `version_sources` naming the
tree it builds from, and add rename rules and `//? if` blocks for what changed, as was done for 26.2 to 26.4. A
difference goes in the class that already holds its kind where there is one: `ClientScreens` for the open screen,
`WindowSystem` for GLFW or SDL, `Gpu` for the GPU API. Copy a tree only when a range of versions has diverged too far
for that, as 26.1 did from 1.21.1. A rename rule's new text must not already appear in the shared sources: switching
versions applies the rules backwards, which would rename that text too. `RenameRulesTest` checks this, and that every
rule has a use, while the checked-in node is the active one. Set `sable_companion_version` only for versions Sable
publishes its companion API for. The test and release workflows both read the targets from `settings.gradle.kts`.

Each target keeps its own build, dev run and Maven coordinate. For releases, `tools/targets.py` collects one jar
per loader and Minecraft range. The 1.21.2–1.21.3, 1.21.6–1.21.8 and 1.21.9–1.21.10 ranges each share a jar on
each loader. Set the same `minecraft_version_range` and minimum dependencies on every member of a range. Test the
packaged jar on each version. Collection fails if any patch is missing or any jar entry differs, apart from the
version stamps Stonecutter and Loom write to the manifest. To check locally after a full build, run
`mkdir -p build/release && python3 tools/targets.py build/release` and inspect the printed CurseForge matrix.

A target can build against a pre-release, as `26.4-fabric` did until 26.4 was out. It is declared as the release
(`target("26.4", "fabric")`), so `//? if >=26.4` holds on it, while its `minecraft_version` names the pre-release
(`26.4-pre-3`), as do its jar and dev client, and its `minecraft_version_range` takes every pre-release and the release
(`~26.4-`). The jar ships on GitHub only until its properties name the release. Then the workflow includes it on
CurseForge too.

Code every target compiles, and the API jar, keeps to Java 17's language and library, as 1.20.1 is played on Java 17:
no `switch` patterns, no `List.getFirst()`. The 1.20.1 nodes compile it with Java 17, so such code fails their build;
their unit tests, which don't ship, compile and run on Java 21.

Measured on a dev client: `status` round trip over the line protocol about 15-30 ms.

## Testing every target

```sh
python3 tools/test_targets.py
python3 tools/test_targets.py --targets 26.3-fabric,26.3-neoforge
python3 tools/test_targets.py --baritone --targets 1.21.1-neoforge,26.3-fabric
python3 tools/test_targets.py --suite security --targets 1.21.1-neoforge
```

One target at a time, this builds it with its unit tests, checks its jar, starts its dev client, runs
`tools/smoke_test.py` in text and JSON mode and then `tools/security_smoke_test.py`, and closes the client. `--suite
smoke` or `--suite security` runs only one of the two (the default is `all`). It ends with a table of the targets and
exits non-zero if any assertion failed, naming the target and the assertion; a failure doesn't stop the targets after
it. JSON shapes must match those of the other targets of the loader, where the vanilla targets count as Fabric and the
Forge target as NeoForge, as saved in `build/test-targets/<target>/` along with the logs and each target's
`results.json`. Leave the game windows alone meanwhile: real input takes control
back from the test. Ctrl-C closes the client under way, and a target whose client is already running fails rather than
start a second one. It runs on macOS and Linux; on Windows it can't yet stop a client, so it refuses to start.

With `--baritone`, each client starts with Baritone and the smoke test runs only its check that `goto` and `mine` walk
through it, as the other steps expect the built-in pathfinder; without a list, on every target with a Baritone build.

`--combine` starts no client: it reads the `results.json` files in `build/test-targets/`, from this machine or copied
from others, fails a target that has none as unfinished, and compares shapes and skips across the targets as one run
would; CI tests each target on its own machine and combines them so. `--strict-skips` fails a target for each assertion
it skipped, unless only a Baritone or two-client run would run it: on a machine that should lack nothing, as in CI, a
lost ffmpeg would otherwise skip recording on all targets alike, which the comparison of skips can't see.

In CI, `.github/workflows/game-tests.yml` runs the game tests on every push to main: each target in its own job on a
Linux runner, under a virtual display with Mesa's software OpenGL and Vulkan, ffmpeg and OpenAL Soft's silent output,
with `--strict-skips`. The clients draw four chunks far there, so that software rendering keeps up with the checks of
camera moves; from 26.3 the game finds no OpenGL visual under the virtual display and draws with Vulkan, which from 26.4
takes Mesa's CPU device only with `-Drenderpearl.vulkan.allowcpudevice=true`, which the workflow sets as a Gradle
property the NeoForge and vanilla runs pass on (Fabric Loom sets it itself under xvfb). A last job combines the results,
fails the run for any target that failed or left none, and shows the table in the run's summary; each target's logs are
kept as the artifact `game-tests-<target>`. Run workflow on the game tests' Actions page runs it by hand for the targets
you name. Releases don't wait for it.

`tools/smoke_test.py --game-dir <run dir>` tests a game already running. Besides replies, it checks what commands do in
the game: what each mouse button does to a block and a slot, the camera, the cursor, typing and select-all, a key the
game polls, that frames and videos are upright, the HUD, and perf timings. Recording needs ffmpeg, and recording with
sound the game's audio capture. Without one those checks are reported as skipped, but a target fails if it skips what
another ran.

`tools/security_smoke_test.py --game-dir <run dir> [--json]` runs the security checks against a game already running:
nobody trusted by default, `trustedPlayers` and `allowedExtensions` read from the config file within a second, no
command that changes them, and `agentCommands: "play"` down to slash commands an agent types, the screens its input
reaches and links. It writes the client's config file for that and puts it back afterwards, also on a failure or Ctrl-C,
so it can run before or after the smoke test. The two-client checks need `--clients 2` and are skipped without it.

A script can't check real input taking control back, a real press of F8 (agents are refused it), or installing through
the Minecraft Launcher or the CurseForge app, so those are tested by hand. Whether a video looks right beyond its
orientation and colours is too. So is capture on OpenGL 4.4 or newer, whose buffers work differently from those of a
Mac's OpenGL 4.1. Otherwise Windows and Linux are left to what players report, until someone runs the script on Linux.

## Releasing

Set `mod_version` in `blockpilot/gradle.properties`, add a `## <version> (<date>)` section to `CHANGELOG.md`, commit,
and push a tag `v<version>`. The `release` workflow checks that the tag matches `mod_version`, builds and tests every
target, and uploads the loader jars to CurseForge with
[mod-publish-actions](https://github.com/sparten11740/mod-publish-actions); CurseForge has no loader for the vanilla
agent. Once the uploads have gone through, it creates the GitHub release with the mod jars and the API jar. A version
ending in `-alpha…` is a GitHub pre-release only, with no CurseForge uploads; one ending in `-beta…` goes to
CurseForge as a beta and to GitHub as a pre-release; anything else is a release on both. The upload jobs run in the
`release` environment, which holds the secret `CURSEFORGE_TOKEN` and the variable `CURSEFORGE_PROJECT_ID`. When an
upload fails, fix its cause and use Re-run failed jobs on the run: the uploads that went through stay done, and the
GitHub release follows.

[Back to the README](../README.md)
