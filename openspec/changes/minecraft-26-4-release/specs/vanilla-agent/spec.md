## MODIFIED Requirements

### Requirement: Installed as a Java agent
Each vanilla jar SHALL run Blockpilot when the vanilla client of its version is
started with `-javaagent:<path to the jar>` among its JVM arguments, with no
other change to the installation: `26.1-vanilla` on 26.1.2, `26.2-vanilla` on
26.2, `26.3-vanilla` on 26.3, `26.4-vanilla` on 26.4 and `26.4.1-vanilla` on
26.4.1. It SHALL then open the agent endpoint and write the launcher as the
loader builds do.

#### Scenario: Vanilla launcher profile
- **WHEN** a player adds `-javaagent:/path/blockpilot-1.0.0+26.1.2-vanilla.jar`
  to a 26.1.2 profile's JVM arguments in the Minecraft Launcher and starts it
- **THEN** `<game dir>/blockpilot/endpoint.json` and the launcher appear, and
  `status` answers once a world is joined

#### Scenario: Newer vanilla profile
- **WHEN** a player adds `-javaagent:/path/blockpilot-1.0.0+26.3-vanilla.jar`
  to a 26.3 profile's JVM arguments in the Minecraft Launcher and starts it
- **THEN** `<game dir>/blockpilot/endpoint.json` and the launcher appear, and
  `status` answers once a world is joined

### Requirement: Only on its own version
The vanilla agent SHALL check the game's version as it starts. On any other
version than the one its jar was built for, it SHALL log why and leave the game
unchanged, applying no mixins.

#### Scenario: Wrong version
- **WHEN** a 1.21.1 client is started with the 26.1 vanilla agent
- **THEN** the game starts as without it, and its log says the agent supports
  only 26.1.2

#### Scenario: Another 26.x version
- **WHEN** a 26.3 client is started with the 26.2 vanilla agent
- **THEN** the game starts as without it, and its log says the agent supports
  only 26.2

#### Scenario: A patch release of its version
- **WHEN** a 26.4.1 client is started with the 26.4 vanilla agent
- **THEN** the game starts as without it, and its log says the agent supports
  only 26.4
