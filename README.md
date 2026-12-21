# Autonomous Drones

Standalone Minecraft mod for Minecraft 1.20.1, Minecraft Forge 47.x, Java 17.

## Drone roster

- **Scout** — flying reconnaissance drone.
- **Defender** — flying player/base protection drone.
- **Transport** — flying item transport drone.
- **Miner** — ground mining drone.
- **Builder** — ground construction drone.
- **Repair** — ground repair and maintenance drone.

## Core design

- Simple, recognizable, vanilla-compatible visual style.
- Portable Drone Controller carried in the player's inventory.
- Player-owned drones with server-authoritative multiplayer permissions.
- Independent mod; no required companion mods.

## Planned implementation

1. Forge project foundation, registries, configuration and assets.
2. Portable controller and secure ownership model.
3. Fully functional Scout vertical slice.
4. Flying and ground navigation/AI.
5. Remaining drone roles, energy, jobs, persistence and upgrades.
6. Multiplayer validation, automated tests and release build.

## Build

- Minecraft 1.20.1
- Forge 47.x
- Java 17
- GeckoLib 4.x (Forge)

Build with `./gradlew build`.
