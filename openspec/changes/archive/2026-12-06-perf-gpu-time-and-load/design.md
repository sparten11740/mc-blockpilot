# Design

## Context

Every version from 1.20.1 to 26.4 times frames on the GPU itself, for the
debug screen's GPU line: in its frame method (`runTick` before 26.1,
`renderFrame` from 26.1) it starts a timer query when that line is shown and
the last query is done, and once a query is done it reads its nanoseconds
(`TimerQuery.FrameProfile.get()`) into `gpuUtilization`. From 26.2,
`TimerQuery.getStatus()` stores each done query and the frame method reads
`TimerQuery.get()`, the average of the last three, on every frame. What turns
it on, each read once in the frame method:

- 1.20.1: `Options.renderDebug`;
- 1.21 to 1.21.1: `DebugScreenOverlay.showDebugScreen()`;
- 1.21.11 on: `DebugScreenEntryList.isCurrentlyEnabled(GPU_UTILIZATION)`, or
  the metrics recorder running.

## Goals / Non-Goals

**Goals:**
- GPU time per frame on every target, with no timer code of Blockpilot's own.

**Non-Goals:**
- Timing every frame: a query is read a few frames after it started, and the
  game starts the next one only then.
- Showing anything on screen.

## Decisions

### D1. The game's timer, turned on during a capture

A mixin on `Minecraft` makes the frame method see its switch as on while a
capture runs, and records the nanoseconds each time the game reads a finished
query. The debug screen itself stays hidden: only the frame method's own read
of the switch changes. From 26.2 a mixin on `TimerQuery` takes each query as
`getStatus()` stores it instead of the frame method's average. A reading of 0
counts as none: no frame takes no GPU time.

- *Alternative:* timer queries of Blockpilot's own. Rejected: OpenGL calls up
  to 26.1 and the game's query pools after, per backend, for what the game
  already measures.

### D2. Summary fields

`client.gpu_ms` holds `avg`, `p95` and `max`, null when no frame was timed,
and `frames`, the frames timed. `load_1m` holds `start` and `end`, null where
the system has no load average (Windows). The `perf stop` line adds
`gpu_ms=<avg>/<p95>/<max>`, or `gpu_ms=-` with none, and `load=<start>/<end>`
where there is one.

## Risks / Trade-offs

- [A driver or backend without timer queries] → `frames` is 0 and the times
  are null, rather than an error. macOS's OpenGL gives no time for the
  timestamps the game times frames by from 26.2, so it reports none there.
- [Another mod redirects the same read] → the mixin fails to apply; the reads
  are the game's own debug code, which mods rarely touch.
