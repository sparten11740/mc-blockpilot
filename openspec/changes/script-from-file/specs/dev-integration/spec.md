## ADDED Requirements

### Requirement: A script from a file or standard input
With `--script-file <path>` the CLI SHALL read its script from that UTF-8
file, and with `-`, as the path or in place of the script, from standard
input to its end. Each line break SHALL end a step as `;` does, also after a
backslash and in a script given as an argument, and a leading byte order mark
SHALL be dropped. A script given both ways SHALL be a usage error.

#### Scenario: A script longer than a Windows command line
- **WHEN** an agent pipes a script of 80,000 characters to the launcher with
  `-`
- **THEN** every step runs, as from an argument

#### Scenario: A file with Windows line endings
- **WHEN** an agent runs the CLI with `--script-file probe.txt`, whose lines
  `status` and `inv` end in CR LF
- **THEN** both steps run and the reply holds two results

#### Scenario: A line that ends in a backslash
- **WHEN** a script's first line is `type C:\mods\` and its second `status`
- **THEN** two steps run, and the first types `C:\mods\`

### Requirement: A script the CLI can't send
The CLI SHALL read the script before it looks for the game. A file it can't
read, text that isn't UTF-8, and any script longer than the 1 MiB the game
reads SHALL end it with exit code 2 and one stderr line saying why, without
the hint at `--help` a usage error gets.

#### Scenario: A missing file
- **WHEN** an agent runs the CLI with `--wait-ready 300 --script-file
  missing.txt` and no such file exists
- **THEN** it exits with code 2 at once, and stderr names the file

## MODIFIED Requirements

### Requirement: Usage errors in one line
A command line the CLI refuses as it reads its arguments SHALL get exactly one
line on stderr,
`blockpilot: <what is wrong>; see --help`, nothing on stdout, and exit code
2. The usage text SHALL be printed only for `--help` or `-h`.

#### Scenario: A script in several arguments
- **WHEN** an agent runs `blockpilot "status" "inv"`
- **THEN** stderr is the one line `blockpilot: only one script: put its
  commands in one argument, separated by semicolons; see --help`, and the
  exit code is 2

#### Scenario: Help
- **WHEN** an agent runs `blockpilot --help`
- **THEN** the usage text is printed to stdout, and the exit code is 0
