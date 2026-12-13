## ADDED Requirements

### Requirement: The game's own frame-rate cap in status
From 1.21.11 on, while the game caps the frame rate by itself, `status` SHALL
name the cap and its reason (`minimized`, `menu` or `afk`) as
`fps_cap=<n>(<reason>)`, outside a world too; in JSON, `fps_cap` and
`fps_cap_by`. Otherwise it SHALL name none, also when `maxFps` limits the
frame rate.

#### Scenario: Minimized window
- **WHEN** on 26.3 the game window is minimized and an agent runs `status`
- **THEN** the line names `fps_cap=10(minimized)`

#### Scenario: Title screen
- **WHEN** on 1.21.11 an agent runs `status` at the title screen
- **THEN** the line names `fps_cap=60(menu)`

#### Scenario: Before 1.21.11
- **WHEN** on 1.21.1 an agent runs `status` at the title screen
- **THEN** the line names no `fps_cap`
