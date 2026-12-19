# Proposal

## Why

The launcher takes its script as one argument. Windows limits a command line
to 32,767 characters, and cmd.exe, which runs `blockpilot.cmd`, to 8,191, so a
longer script arrives cut off or not at all, though the game reads up to 1 MiB.

## What Changes

- `--script-file <path>` reads the script from a UTF-8 file.
- `-` in place of the script, or as the path, reads it from standard input.
- A script longer than the game reads is refused. Until now the game closed
  the connection without a word.
- A backslash at the end of a line no longer escapes the semicolon the line
  break becomes, which joined the next step to it.

## Capabilities

### New Capabilities

None.

### Modified Capabilities
- `dev-integration`: the CLI reads a script from a file or standard input.

## Impact

- **Code:** the `cli` package, and the line limit moved to `wire`, which the
  client and the endpoint share. No Minecraft or loader code.
- **Docs:** `docs/connecting.md`, the README, the changelog.
