# Connecting

## Game directory

Use the game directory for the installation you want to control. The default is
`~/Library/Application Support/minecraft` on macOS, `%APPDATA%\.minecraft` on Windows and `~/.minecraft` on Linux.
For Prism or CurseForge, use the instance's game directory. In a [mod development environment](dev-environment.md),
it's usually `run`.

After you [install Blockpilot](../README.md#install) and start Minecraft, the game writes the launcher and
`blockpilot/endpoint.json` in that directory. The file lists the port (25599 or the next free port) and the path to
the token. By default, Blockpilot listens on `127.0.0.1` and requires the token.

## With a mod loader

Put the jar for your loader and Minecraft version in the client's `mods` folder. Fabric also needs Fabric API.
A filename such as `blockpilot-<version>+1.21.6-1.21.8-fabric.jar` covers every release from 1.21.6 through 1.21.8.
Use the Fabric API for the version you play. The Forge jar works on NeoForge 47.1 as well. The NeoForge builds for
Minecraft 1.21.2, 1.21.6–1.21.7, 1.21.9 and 26.4–26.4.1 use NeoForge betas.

Blockpilot works alongside Sodium. On Forge it also works with Embeddium.

## Without a mod loader

The vanilla build runs as a Java agent. Use it only with a plain Minecraft installation.

1. From [Releases](https://github.com/sparten11740/mc-blockpilot/releases), download the jar for your exact
   Minecraft version ending in `-vanilla.jar`. Put it directly in the [game directory](#game-directory).
2. In the Minecraft Launcher, open **Installations**, edit that installation and expand **More Options**.
3. Append a space and `-javaagent:<filename>` to **JVM Arguments**, keeping the existing arguments. Use the actual
   jar name, for example `-javaagent:blockpilot-1.13.0+26.4.1-vanilla.jar`.
4. Save and start the installation. If the versions don't match, the agent logs the version it needs and
   Minecraft starts without Blockpilot.

Java resolves the filename from its working directory, so spaces in the game directory are fine. If your launcher
starts Java elsewhere, use the full path and make sure the launcher passes the entire `-javaagent` option as one
argument.

In CurseForge, use a vanilla instance and add the same option to its Java arguments. If you put the jar in the
instance's `mods` folder, use `-javaagent:mods/<filename>`. The CurseForge setup has been tested only on
Minecraft 26.1.2.

Vanilla has no mod configs, so `config` returns `err unsupported`. Only mod loaders support extension commands.

## From a shell

Blockpilot writes `<game dir>/blockpilot/blockpilot` at each start. The script uses the game's own Java and jar,
so you can run it without installing anything else. On Windows, use `blockpilot.cmd` in PowerShell or Command Prompt.
In Git Bash, use the `blockpilot` script beside it so paths with spaces work.

```sh
"<game dir>/blockpilot/blockpilot" --wait-ready 300 --wait-world "status; look"
"<game dir>/blockpilot/blockpilot" --json "inv"
```

A long script can come from a UTF-8 file with `--script-file <path>`, or from standard input with `-` in place of the
script. On Windows a command line ends at 8,191 characters through `blockpilot.cmd` and at 32,767 from Git Bash, both
counting the launcher's own part; a file or standard input may hold up to 1 MiB, the longest script the game reads,
where a line break counts as two bytes. Each line break ends a step as `;` does, even after a `\`, and blank lines are
skipped. There are no comments: a `#id` at the very start is a request id, and a `#` line anywhere else is an unknown
command.

```sh
"<game dir>/blockpilot/blockpilot" --script-file probe.txt
generate-probe | "<game dir>/blockpilot/blockpilot" -
```

`--wait-ready <seconds>` waits for the game to come up, and `--wait-world` also for the player to be in a world. A crash
report the game writes meanwhile ends the wait at once, with exit code 2 and the report's path. A client that can't open
its window fails before any mod loads, so nothing reports that and the wait runs to its timeout; on macOS that is a
client started while the display sleeps ("Failed to locate a primary monitor"), which `caffeinate -u -t 300` before the
start avoids by waking the display. `--game-dir <dir>` talks to the game in another directory, and `--help` lists the
options.

Exit codes: 0 every command returned `ok`, 1 one returned `err`, 2 the script could not be read or the game not reached
(or the wait timed out, or no reply came within `--timeout`, default 300, which cancels the script; stderr says after
how many seconds). When the game's client thread finishes no tick for 30 s outside Blockpilot's own commands, for
example flooded with chat by a command block, every waiting script answers `err stalled` with how long and how many chat
lines arrived. When a step failed or was skipped, one line on stderr counts them, names the failed steps (from 1) and
says whether anything ran, e.g. `blockpilot: 1 err (step 3), 2 skip (nothing after the error ran)`. After a `quit` the
CLI returns only once the game process has exited (within `--timeout`, else exit code 2), so a restart can follow
straight away.

## Over MCP

The launcher also serves MCP over stdio, with three tools: `run` (a script of commands), `screenshot` and `help`. The
MCP client starts it once per session, so the tools are there before the game is and keep working through every restart
of the game, with no reconnect. Start the game once first, so the launcher exists, then add it with its full path (in a
mod's dev environment, `"$PWD/run/blockpilot/blockpilot"` from the project directory):

```sh
claude mcp add --transport stdio blockpilot -- "<game dir>/blockpilot/blockpilot" --mcp
```

On Windows the command is `cmd /c <game dir>\blockpilot\blockpilot.cmd --mcp`. While no game runs, a tool call answers
with an error naming the game directory, and the first call after the game is up works. A restarted game gets a new
session, so per-session settings such as `fmt json` start from their defaults again.

The game also serves MCP itself, over Streamable HTTP, for clients that can't launch a process. That server goes away
with each restart of the game, and Claude Code doesn't retry an HTTP server that was down when its session started:

```sh
claude mcp add --transport http blockpilot http://127.0.0.1:25599/mcp --header "Authorization: Bearer $(cat "<game dir>/config/blockpilot/token")"
```

The port is in `endpoint.json` (another game may already hold 25599). As a baseline, a Claude Code session that created
a survival world, mined four logs, collected the drops, crafted planks and a crafting table and placed it needed six
`run` calls and about 1,300 characters (roughly 500 tokens) of tool input and output, with no screenshots.

## Line protocol

Connect to the port (`nc 127.0.0.1 25599`), send `auth <token>`, then one script per line, optionally prefixed with
`#<id> `. Text replies end with a line holding only `.`; after `fmt json` each reply is one JSON line. `sub on` pushes
events as they happen.

## While an agent is connected

The window can stay in the background: while an agent is connected, and for a minute after its last connection closed
(the CLI opens one per call), the game does not pause and keeps handling input. Real keyboard or mouse input to the
focused window cancels running agent actions with `err interrupted`, which names the input (`input=key key=w`,
`input=button button=left`, `input=scroll`, or `input=move dx=<px> dy=<px>`); F8 toggles agent control off and on. A
line in the top-left corner shows when an agent is active and what it is doing. Moving the real pointer over a window
in the background doesn't cancel anything, but it can move the game's cursor, so a click that follows lands there.

[Back to the README](../README.md)
