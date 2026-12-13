## ADDED Requirements

### Requirement: No idle frame-rate limit while an agent is present
From 1.21.11 on, while an agent is present and agent control is on, the game's
frame-rate limit for a player without keyboard or mouse input SHALL NOT apply,
as an agent's commands other than `key` and `mouse` don't count as input. The
caps for a minimized window and for a menu outside a world, and `maxFps`, still
apply. Once no agent is present, the game's limit returns, counted from the last
real input.

#### Scenario: A scripted run after a slow start
- **WHEN** on 1.21.11 the game has had no keyboard or mouse input for two
  minutes, `maxFps` is 120, and an agent runs `wait 100t; status`
- **THEN** the game renders up to 120 frames a second during the wait
  instead of 30, and `status` names no frame-rate cap

#### Scenario: No agent left
- **WHEN** on 26.3 no session has been connected for over a minute and
  nobody has touched the keyboard or mouse for two minutes
- **THEN** the game caps the frame rate at 30, as without Blockpilot
