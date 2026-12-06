## ADDED Requirements

### Requirement: GPU time and machine load
The summary SHALL report the GPU time per frame (average, p95, max) of the
frames the game timed with its own timer query during the capture, and how
many it timed, with null times when it timed none. It SHALL report the
machine's 1-minute load average at the capture's start and end, null where
the system has none. The debug screen SHALL stay as it was.

#### Scenario: GPU-bound frames
- **WHEN** a capture runs while a mod's shader takes 12 ms per frame on the GPU
- **THEN** `gpu_ms` reports an average of about 12 ms over the frames timed,
  and the `perf stop` line names it

#### Scenario: A busy machine
- **WHEN** a capture starts with a load average of 2 and ends with 9
- **THEN** `load_1m` reports start 2 and end 9

#### Scenario: No timer queries
- **WHEN** the graphics driver offers no timer queries, or answers them with
  no time
- **THEN** `gpu_ms` reports 0 frames timed and null times, and the capture
  succeeds
