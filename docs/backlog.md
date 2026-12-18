# Backlog

Features and fixes that are wanted but not built, the next one first. An item gets an OpenSpec proposal in
`openspec/changes/` before work on it starts, and leaves this list once it lands.

## Next

- **Minecraft 26.4.1 on NeoForge:** once NeoForge publishes a 26.4.1 build, add a `26.4.1-neoforge` target with its
  CurseForge row. It had betas for 26.4 only when 26.4.1 came out on 2026-12-17.

## Proposed

- **[Recording in game time](../openspec/changes/exact-time-recording/proposal.md):** `record … exact` shows the world
  at each video frame's own instant, however slowly the game draws. Such a take has no sound.
- **[Test runs with two clients](../openspec/changes/two-client-test-runs/proposal.md):** `test_targets.py --clients 2`
  joins a second client to the first one's world. The two-client security check is skipped until then.

## Not designed yet

- **Frame-exact reads:** `wait <N>f` to wait for drawn frames, reads and crops at the framebuffer's full size on a
  HiDPI screen with the scale stated, the one pixel a world point lands on, `depth @pos` for the depth stored there,
  and sampling on every drawn frame.
- **Real user input:** wait until the person at the keyboard has been idle for a while (under another name than
  `wait idle`, which waits for queued actions), start the game without taking focus, and optionally ignore real input
  while a script runs.
- **Chunk loading:** a tool that keeps chunks loaded away from the player. The names `load` and `chunks` are kept for
  it, so the load simulation's `load` command may be renamed.

## Small

- **Muted test clients:** `tools/test_targets.py` starts its clients without audible sound. The smoke test's sound
  steps need sounds that play, so muting the master volume alone fails them.
- **"Saving world" with `hud=off`:** the game draws its autosave text even with the HUD hidden, so it can show up in a
  recording.
- **Range of an option beyond its limit:** with a `guiScale` in `options.txt` too large for the window, `option
  guiScale` names a range up to that value (`takes 0..9`) and then refuses most of it.
- **World switch from a world with its own resource pack:** on 1.21 and 1.21.1, `join`, `create world` and the
  snapshots leave such a world and load the next one in one action, during the resource reload that leaving starts,
  where the game can wait forever. The load has to wait for the reload, as a script's next action does.
- **`wait` options in the grammar:** the core grammar lets an option of `wait` repeat, which the parser refuses. State
  "each once" the next time the core grammar changes.
