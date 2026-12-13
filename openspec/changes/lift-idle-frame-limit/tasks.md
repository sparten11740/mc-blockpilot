# Tasks

## 1. The idle limit (player-control, performance-capture)

- [x] 1.1 Lift the `afk` reasons in `FramerateLimitTrackerMixin` while `Focus.keepActive()` holds or `Perf.active` is set (D1); compile on every target

## 2. The cap in replies (game-perception, performance-capture)

- [x] 2.1 Add `FrameCap` and `FrameCaps` in both version trees (D2) and `fps_cap` to `status`, in and outside a world (D3)
- [x] 2.2 Count capped frames per reason in `PerfCapture`, give `client.capped` in the summary and `capped=` on the `perf stop` line (D4); unit-test the summary and the line
- [x] 2.3 Add smoke checks: `status` names no `fps_cap` in a world with the window shown; at the title screen it names `fps_cap=60(menu)` from 1.21.11 and none before; `perf` names no `capped=` and saves `client.capped` empty

## 3. Docs

- [x] 3.1 Describe the lift, `fps_cap` and `capped` in `docs/commands.md`, the help, README and a "1.9.0 (unreleased)" section of `CHANGELOG.md`; regenerate the grammar files if the help changed them

## 4. Integration checks

- [ ] 4.1 Run `tools/test_targets.py` on 26.3-fabric (26.1 tree: mixin and `FrameCaps`) and 1.21.1-neoforge (1.21.1 tree's `FrameCaps`); the code has no loader-specific part. The suite sends key and mouse input, which resets the game's idle timer, and a minute's wait isn't worth adding to every run, so on 26.3-fabric verify once, with a `wait 61s; status` step added for the run, that `status` names no `fps_cap` with the lift and `fps_cap=30(afk)` without it

## Workflow follow-up

- Archive this change.
- Pushing needs the maintainer's go-ahead.
