# <img src="docs/logo/blockpilot-logo-400.png" alt="" width="48" height="48" align="absmiddle"> Blockpilot

[![release](https://github.com/sparten11740/mc-blockpilot/actions/workflows/release.yml/badge.svg)](https://github.com/sparten11740/mc-blockpilot/actions/workflows/release.yml)
[![game tests](https://github.com/sparten11740/mc-blockpilot/actions/workflows/game-tests.yml/badge.svg?branch=main)](https://github.com/sparten11740/mc-blockpilot/actions/workflows/game-tests.yml?query=branch%3Amain)

Blockpilot lets AI agents and scripts play Minecraft Java Edition through MCP or the command line.
It runs in the client, so a mod test can click a button, check the player's inventory and take a screenshot.

![A script chops a tree, crafts a crafting table and places it, with the replies below the game](docs/images/01-scripted-play.png)

## Install

From [Releases](https://github.com/sparten11740/mc-blockpilot/releases), download the jar that matches
your loader and Minecraft version. A range in the filename includes both ends.

| Minecraft | Builds |
| --- | --- |
| 1.20.1 | Fabric, Forge (also works on NeoForge 47.1) |
| 1.21–1.21.11 | Fabric, NeoForge |
| 26.1.2–26.4.1 | Fabric, NeoForge, vanilla |

- **[With a mod loader](docs/connecting.md#with-a-mod-loader)**, put the jar in the client's `mods` folder.
  Fabric also requires Fabric API.
- **[Without a mod loader](docs/connecting.md#without-a-mod-loader)**, put the vanilla jar in the game directory
  and append `-javaagent:<filename>` to the installation's JVM arguments. Replace `<filename>` with the jar's name.
- **For mod development**, [add Blockpilot as a runtime dependency](docs/dev-environment.md).

## Connect

Start Minecraft once. Blockpilot creates a launcher in your [game directory](docs/connecting.md#game-directory).
It uses Minecraft's own Java, so there's nothing else to install.

Minecraft can run in the background. Keyboard or mouse input in the game interrupts the current action.
**F8** toggles agent control.

### AI agents over MCP

Add the launcher to your MCP client as a stdio server with the `--mcp` flag. For Claude Code, replace
`<game dir>` with the full path and run this once.

```sh
claude mcp add --transport stdio blockpilot -- "<game dir>/blockpilot/blockpilot" --mcp
```

Your agent can now use `run` to execute scripts, `screenshot` to see the game and `help` to look up commands.
The tools stay available across game restarts. See [MCP setup](docs/connecting.md#over-mcp) for Windows and HTTP.

### From a shell

Join a world, then run this from the game directory to check your position, health and surroundings.

```sh
./blockpilot/blockpilot "status; look"
```

In PowerShell or Command Prompt, use `.\blockpilot\blockpilot.cmd`. For longer scripts, use
[`--script-file` or standard input](docs/connecting.md#from-a-shell).

MCP and the shell use the same [command language](docs/command-language.md). Separate commands with `;`.
For example, `mine #logs x3; inv` chops three logs and lists your inventory. Each command returns a short reply
like `ok mine 3/3 oak_log`. By default, the first `err` stops the script. The launcher exits with code 0 only if
every command succeeds.

`screenshot burst=8 every=7t sheet` combines eight frames, seven game ticks apart, in a single PNG.

![Eight frames of a TNT blast, each labelled with its frame number and game tick](docs/images/03-a-contact-sheet-of-a-blast.png)

## Commands

Use `help <command>` for syntax and reply fields, or browse the [command reference](docs/commands.md).
Target entities by ID (`e<id>`) or by tag or custom name (`@<name>`).

| Group | Command | What it does |
| --- | --- | --- |
| [perception](docs/commands.md#perception) | `status` | Check your position, health and crosshair target |
| | `look` | List nearby blocks and entities |
| | `entity` | Inspect an entity's position, motion and updates |
| | `find` | Find nearby blocks or entities by ID, tag, pattern or block state |
| | `block` | Inspect a block's state and light levels |
| | `blocks` | List the blocks in a region |
| | `inv` | List inventory contents |
| [movement](docs/commands.md#movement) | `face` | Aim at a position or entity |
| | `turn` | Set the camera's yaw and pitch |
| | `move` | Walk a set distance or for a number of ticks |
| | `jump` | Jump |
| | `sneak` | Hold or tap sneak |
| | `sprint` | Sprint |
| | `fly` | Toggle flight in creative mode |
| | `goto` | Walk to a position or entity, using Baritone if installed |
| [interact](docs/commands.md#interact) | `use` | Use a block, entity or item |
| | `attack` | Hit entities |
| | `mine` | Mine blocks by position or type, using Baritone if installed |
| | `place` | Place an item against a block |
| [inventory](docs/commands.md#inventory) | `select` | Select a hotbar slot or item |
| | `swap` | Swap two inventory slots |
| | `drop` | Drop items |
| | `offhand` | Move an item to the offhand |
| | `equip` | Put on armour |
| | `open` | Open a container |
| | `take` | Take items from the open container |
| | `put` | Put items into the open container |
| | `craft` | Craft through the recipe book |
| [gui](docs/commands.md#gui) | `screen` | Inspect the current screen, widgets and slots |
| | `cursor` | Move the mouse pointer |
| | `click` | Click a widget, slot or point |
| | `close` | Close the screen |
| [input](docs/commands.md#input) | `mouse` | Press, release or move the mouse |
| | `drag` | Drag with a mouse button |
| | `scroll` | Scroll the mouse wheel |
| | `key` | Press or hold keys and key chords |
| | `type` | Type text |
| | `release` | Let go of held keys, buttons and movement |
| [talk](docs/commands.md#talk) | `chat` | Send a chat message |
| | `cmd` | Send a command as the player |
| | `trust` | List trusted players and show who is online |
| [session](docs/commands.md#session) | `worlds` | List saved worlds |
| | `servers` | List saved servers |
| | `join` | Join a world or server |
| | `leave` | Leave the world or server |
| | `quit` | Close the game |
| | `respawn` | Respawn after dying |
| | `create` | Create a test world |
| | `snapshot` | Save and restore a world's state |
| | `delete` | Delete a test world |
| | `config` | Read and change NeoForge and Forge mod configs in memory |
| | `client` | Show game and loader versions, GPU and graphics backend |
| | `mods` | List loaded mods, their files and SHA-256 hashes |
| [integrated](docs/commands.md#integrated) | `server` | Run a server command and get its output |
| | `nbt` | Read NBT data from an entity or block entity |
| | `tick` | Freeze, step or change the game's tick rate |
| | `gametest` | Run GameTests and report each result |
| [observe](docs/commands.md#observe) | `screenshot` | Save frames, bursts or contact sheets, optionally hiding the HUD and effects |
| | `camera` | Move, orbit, zoom or tilt the camera, follow a target or play a shot list |
| | `settle` | Wait until the chunks in view have loaded |
| | `sounds` | List recent or currently playing sounds |
| | `sound` | Play a sound on this client, at a position or as an interface sound |
| | `messages` | Read chat, action bar and title messages |
| | `particles` | List particles by type or pattern |
| | `option` | Temporarily change video and sound settings |
| | `pixels` | Measure colours in a region of the frame |
| | `flicker` | Measure brightness and flicker frequency over time |
| | `record` | [Record an MP4 with sound](docs/recording.md) |
| | `log` | Read the game log |
| [performance](docs/commands.md#performance) | `perf` | Capture server, client and network performance |
| | `load` | Simulate a busy server, a slow client or a laggy network |
| [meta](docs/commands.md#meta) | `help` | Look up commands and errors |
| | `fmt` | Choose text or JSON replies |
| | `sub` | Push events and log lines as they happen |
| | `stop` | Stop all actions |
| | `wait` | Wait a set number of ticks or until a query matches |
| | `sample` | Read queries every few ticks, alone or during an action |
| | `assert` | Fail the script unless a query matches |
| | `if` | Run a command only when a query matches |
| [sable](docs/sable.md) | `sable:list` | List nearby Sable ships and other sub-levels |
| | `sable:info` | Check a sub-level's pose, speed and height above ground |
| | `sable:find` | Find blocks aboard a sub-level |
| | `sable:world` | Convert ship coordinates to world coordinates |
| | `sable:plot` | Convert world coordinates to ship coordinates |
| | `sable:tp` | Put the player aboard, next to a block |

## Building a lighthouse

Watch a script build a lighthouse block by block. The video shows each command and reply alongside the game.
Blockpilot [recorded the video and game audio](docs/recording.md).

https://github.com/user-attachments/assets/cfaabba8-f8eb-48d2-9dc7-678127e7bf45

## Security

By default, Blockpilot listens on `127.0.0.1`, requires a token and allows agents to run all commands.
It hides other players' chat from agents unless you add their names to `trustedPlayers` in
`config/blockpilot/config.json`.

Before playing with others, set `"agentCommands": "play"` in that file. This blocks agents from deleting worlds
or switching servers and limits slash commands to those you allow. Leave `dangerouslyAllowAll` off.
Blockpilot only controls access through the game. See [multiplayer safety and agent permissions](docs/safety.md)
for how to limit access to your computer.

## More

- [Testing a mod and running GameTests in CI](docs/testing.md)
- [Adding commands from another mod](docs/extending.md)
- [Building and releasing](docs/building.md)
- [Changelog](CHANGELOG.md)

## License

Choose [Apache-2.0](LICENSE-APACHE) or [MIT](LICENSE-MIT). Neither license covers the Blockpilot name.
Forks need their own name.

When installed separately, [Baritone](https://github.com/cabaletta/baritone) (LGPL-3.0) provides pathfinding
for `goto` and `mine`. Blockpilot calls its public API at runtime and does not bundle it.

Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.
