# Design

## Context

See `proposal.md` for why. A spike set the 1.21.1 nodes to Minecraft 1.21,
NeoForge 21.0.167, Fabric API 0.102.0+1.21 and Parchment 2024.11.10, compiled
them and ran the test script on them.

- **NeoForge:** compiles unchanged.
- **Fabric:** one error: `ServerChunkEvents.CHUNK_GENERATE` is missing from
  Fabric API for 1.21. 1.20.1's Fabric API lacks it too, where `NewChunkMixin`
  reports a chunk that became full from a proto chunk instead.
- **Tests:** with that fixed, both passed every assertion, as did the 1.21.1
  nodes with the same code.

## Goals / Non-Goals

**Goals:**
- 1.21 jars tested in CI and released like every other target.

**Non-Goals:**
- Sable and Baritone on 1.21: neither publishes a build the nodes could name.

## Decisions

### D1. Nodes of their own on the 1.21.1 sources

`target("1.21", "neoforge", "fabric")` with `version_sources=1.21.1`. Each jar
pins its own version, so CI and the release take them up with no workflow
change beyond two CurseForge rows.

- *Alternative:* the 1.21.1 jars accepting 1.21 too. Rejected: CI would never
  run 1.21, and CurseForge would list one jar under two versions.

### D2. NewChunkMixin up to 1.21.1

`NewChunkMixin`, in the tree only 1.20.1 to 1.21.1 build from, reports new
chunks for every loader there, with no condition. Fabric's `CHUNK_GENERATE` and
NeoForge's new-chunk flag are read only after 1.21.1.

- *Alternative:* the mixin for Fabric only. Rejected: a loader condition
  outside the platform package, which `ArchitectureTest` forbids, while NeoForge
  counts the same chunks either way.

### D3. The jar check reads the node's range

The check that a jar declares its game versions compares the metadata with the
node's `minecraft_version_range`, so 26.4's wider range needs no case of its
own.

## Risks / Trade-offs

- [The mixin counts a new chunk differently from the loaders' events] → it
  counts the same chunks on 1.20.1, and only `perf` reads the count.
