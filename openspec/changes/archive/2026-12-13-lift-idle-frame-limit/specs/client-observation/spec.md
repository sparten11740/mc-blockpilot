## MODIFIED Requirements

### Requirement: Idle frame-rate limit option
From 1.21.11 on, `inactivityFpsLimit` SHALL set the game's frame-rate limit for
an idle player: `afk`, the game's default, caps the frame rate at 30 after a
minute without keyboard or mouse input and at 10 after ten minutes, and
`minimized` lowers it only while the window is minimized. Blockpilot's `key`
and `mouse` count as input; walking, `goto` and `wait` don't, but the `afk`
limit doesn't apply while an agent is present, a recording runs or a `perf`
capture runs.

#### Scenario: Frame times without the idle limit
- **WHEN** on 26.3 an agent runs `option enableVsync off; option maxFps 260;
  option inactivityFpsLimit minimized` and disconnects, and nobody touches
  the keyboard or mouse for two minutes
- **THEN** the game renders without a frame-rate cap instead of at 30 frames a
  second
