# Proposal

## Why

A capture shows how long frames take on the CPU, but not on the GPU, so a
render-heavy mod's cost on the graphics card can't be told from a slow CPU.
Play tests on a busy machine also have to read the load average by hand to
drop rounds the machine slowed down.

## What Changes

- `perf` captures time frames on the GPU with the game's own timer query, the
  one behind the debug screen's GPU line, and report the GPU time per frame
  (average, p95, max) and how many frames were timed.
- They report the machine's 1-minute load average at their start and end.
- The `perf stop` line names both.

Out of scope: `depth @pos`. It projects a world point to a screen pixel and
reads one pixel back, as the single-pixel read of the frame-exact reads will,
so it goes with that change.

## Capabilities

### New Capabilities

None.

### Modified Capabilities
- `performance-capture`: a capture reports GPU time per frame and the load
  average.

## Impact

- **Code:** a mixin on the game's frame that turns its GPU timing on while a
  capture runs and passes each measurement on; `PerfCapture`, `Perf` and
  `PerfCommands`.
- **Tests:** `tools/smoke_test.py`'s perf check.
- **Docs:** `docs/commands.md`, the changelog.
