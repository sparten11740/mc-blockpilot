# Design

## Context

- From 1.21.2 the game's `FramerateLimitTracker` decides each frame's cap from
  `getThrottleReason()`: `WINDOW_ICONIFIED` (10), `LONG_AFK` (10),
  `SHORT_AFK` (`min(maxFps, 30)`), `OUT_OF_LEVEL_MENU` (60) or `NONE`
  (`maxFps`). The `afk` reasons come from the time since the keyboard or
  mouse handler last called `onInputReceived()`, and only while
  `inactivityFpsLimit` is `afk`. That time starts at 0, so until the first
  input the game counts the player idle since its start. Blockpilot's own
  key and mouse input goes through those handlers, so it counts.
- A mixin in the 26.1 tree, built for 1.21.11 and 26.x, already answers
  `NONE` for the `afk` reasons while a recording runs.
- `AgentPresence` counts an agent present while a session is connected and
  for 60 s after the last one closed. `BlockpilotClient` sets
  `Focus.keepActive()` each tick to agent control on and present, or a
  recording running, and the game then acts as focused.
- The 1.21.1 tree builds 1.20.1, 1.21 and 1.21.1, which have no idle limit.

## Goals / Non-Goals

**Goals:**
- A client an agent drives renders as fast as for a player at the keyboard.
- An agent can tell when the game caps the frame rate by itself, and a
  capture says how many of its frames were capped.

**Non-Goals:**
- Reporting the menu cap of 60 before 1.21.11, which those versions keep in
  a private method of `Minecraft`.
- A way to keep the idle limit while an agent is present. An agent that wants
  to see it leaves the game alone for a minute.
- An extension API for the cap; extensions can run `status`.

## Decisions

### D1: Lift the limit where the game asks for its reason

The existing mixin on `getThrottleReason` answers `NONE` for `SHORT_AFK` and
`LONG_AFK` also while `Focus.keepActive()` holds or `Perf.active` is set. It
covers what an agent is present for, a `wait`, a camera move or an extension's
command alike, and what a capture runs through, with no change to the game's
input timer. The game checks for an idle player before a menu, so where it would
have answered `OUT_OF_LEVEL_MENU` without the idle check, the mixin answers that
instead of `NONE`. Once no agent is present, the game's own timer applies, from
the last real input, as before. `Focus.keepActive()` already means "an agent
drives the game", so the lift follows it and doesn't keep a copy of the
condition.

Rejected: calling `onInputReceived()` for each command. A long `wait`, a
`perf start` followed by nothing, or a script that sleeps on the agent's side
would be capped again after a minute. Faking input would also change what the
game thinks the player did.

### D2: `FrameCaps` in both version trees

`FrameCaps.current()` gives an `Optional<FrameCap>`: the limit in frames a
second and a `Reason`, `MINIMIZED`, `MENU` or `AFK`, empty when the game puts no
cap of its own on. `FrameCap` lives in `src/main`; only the reader differs by
version. The 26.1 tree reads `Minecraft.getFramerateLimitTracker()`, which goes
through the mixin, so what it reports is the cap after the lift. The 1.21.1 tree
answers empty. Both `afk` reasons are `AFK`, as the option names them; the limit
tells 30 from 10.

### D3: `status` names the cap only when there is one

`status` adds `fps_cap=<n>(<reason>)` the way it adds `burning` or a vehicle:
only when it applies. In JSON it is `fps_cap` and `fps_cap_by`. `maxFps` is
the agent's own setting and `option maxFps` reads it, so it isn't named.

### D4: A capture counts its capped frames

`Perf.frame()` asks `FrameCaps.current()` each frame, which costs a field read
and a switch, and `PerfCapture` counts the frames by reason. The summary gives
`client.capped` as an object of reason to frames, `{}` with none, so a reader
needs no null check. The `perf stop` line adds `capped=<reason>:<frames>` only
when there are some.

## Risks / Trade-offs

- [A harness that leaves the game connected but idle for hours keeps it
  uncapped.] → It holds a connection open, and the game already acts as
  focused then; closing the connection brings the limit back after a minute.
- [Another mod also hooks `getThrottleReason`.] → The mixin changes the
  return value only for the `afk` reasons, as it already does for recordings.
- [The suite can't see the lift: its key and mouse input resets the game's
  timer, and a minute's wait in every run costs too much.] → One run on
  26.3-fabric waits past the minute, with and without the lift.
