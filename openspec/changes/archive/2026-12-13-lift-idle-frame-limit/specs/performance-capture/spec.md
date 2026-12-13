## ADDED Requirements

### Requirement: No idle frame-rate limit during a capture
From 1.21.11 on, while a capture runs, the game's frame-rate limit for a player
without keyboard or mouse input SHALL NOT apply, also once no agent is present.
The caps for a minimized window and for a menu outside a world, and `maxFps`,
still apply.

#### Scenario: A long capture without a session
- **WHEN** on 26.3 an agent runs `perf start` and disconnects, nobody touches
  the keyboard or mouse for three minutes, and an agent then runs `perf stop`
- **THEN** the capture's FPS isn't held at 30, and no frames count as capped
  for `afk`

### Requirement: Frames under the game's own cap
From 1.21.11 on, the summary SHALL count the frames the game drew while it
capped the frame rate by itself, by reason as `status` names it, in
`client.capped`: `minimized` for a minimized window, `menu` for a menu outside
a world. It is empty when no frame was capped. The `perf stop` line SHALL
then name them as `capped=<reason>:<frames>`, reasons joined by `,`.

#### Scenario: Minimized during a capture
- **WHEN** on 26.3 the window is minimized for part of a capture
- **THEN** `client.capped.minimized` counts the frames drawn meanwhile, and
  the `perf stop` line names them as `capped=minimized:<frames>`

#### Scenario: Nothing capped
- **WHEN** a capture runs in a world with the window shown
- **THEN** `client.capped` is empty and the `perf stop` line names no
  `capped=`
