# Proposal

## Why

From 1.21.2 the game caps the frame rate at 30 after a minute without
keyboard or mouse input, and at 10 after ten minutes. Blockpilot's commands
other than `key` and `mouse` don't count as input, so a client an agent
drives through `camera`, `wait`, `server` or an extension's commands is
capped as if nobody were there. The game even counts a player idle from its
start until the first key or mouse input, so a client nobody touched is
capped from the beginning. A benchmark on 1.21.11 got 30 fps where the same
scene ran at 113 to 120, and nothing in the replies said the game was
capped. `option inactivityFpsLimit minimized` (1.8.0) lifts the cap, but
only for agents that know about it.

## What Changes

- From 1.21.11, the idle frame-rate limit doesn't apply while an agent is
  present (a session connected, or one closed less than 60 s ago, as for
  input without window focus), nor while a `perf` capture runs, as already
  while a recording runs. The cap for a minimized window stays.
- From 1.21.11, `status` names a frame-rate cap the game puts on by itself,
  for a minimized window, an idle player or a menu outside a world:
  `fps_cap=<n>(<reason>)`, also on the menu line.
- From 1.21.11, a `perf` capture counts the frames drawn under such a cap by
  reason (`client.capped`), and the `perf stop` line names them, so a
  capture skewed by the cap says so.

## Capabilities

### New Capabilities

None.

### Modified Capabilities
- `player-control`: the idle limit is lifted while an agent is present.
- `client-observation`: the `inactivityFpsLimit` option's text says so.
- `game-perception`: `status` names the game's own frame-rate cap.
- `performance-capture`: no idle limit during a capture, and frames drawn
  under a cap are counted.

## Impact

- **Code:** `FramerateLimitTrackerMixin` (26.1 tree, built for 1.21.11 and 26.x)
  lifts the idle limit while an agent is present or a capture runs. A new
  `FrameCaps` in both version trees reads the game's cap as an
  `Optional<FrameCap>` (empty before 1.21.11). `PerceptionCommands.status`,
  `PerfCapture`, `PerfCommands`.
- **Tests:** unit test of the summary's `capped`; `tools/smoke_test.py`
  checks `status` before any input and at the title screen, and `perf`.
- **Docs:** `docs/commands.md`, README, CHANGELOG
  (1.9.0, a feature).
