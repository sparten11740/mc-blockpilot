# Tasks

## 1. Capture

- [ ] 1.1 Add `GpuTimeMixin`: turn on the frame method's GPU timing while a capture runs and pass each finished query's nanoseconds to `Perf`, from 26.2 through `TimerQueryMixin` (D1); verify it applies on every target, with no mixin error in the dev clients
- [ ] 1.2 Report `client.gpu_ms` and `load_1m` in the summary, and both in the `perf stop` line (D2); verify a capture on a dev client names a GPU time and the load average

## 2. Tests and docs

- [ ] 2.1 Check `gpu_ms` and `load_1m` in the smoke test's perf check, with timed frames where the GPU reports them; verify it passes on 1.20.1-forge, 1.21-neoforge, 1.21.11-fabric, 26.1-vanilla and 26.3-fabric
- [ ] 2.2 Describe both in `docs/commands.md` and a `## 1.7.0 (unreleased)` changelog section; verify the docs name the fields the summary has

## Workflow follow-up

- Archive this change.
- Pushing needs the maintainer's go-ahead.
