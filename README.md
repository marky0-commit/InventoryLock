# InventoryLock

Client-side Fabric mod for Minecraft **26.3** that lets you lock inventory slots so their items can't be moved or dropped by accident.

## Features

- Lock/unlock the hovered slot from any container screen, or the selected hotbar slot in game.
- Locked slots are tinted and marked with a lock icon, both in the inventory and on the HUD hotbar.
- Clicks, hotbar swaps, off-hand swaps and `Q` drops on locked slots are blocked.
- Locks persist per world/player in `config/inventorylock.json`.

## Controls

| Action | Default key |
|--------|-------------|
| Lock/unlock slot | `L` |
| Open settings | `K` |

Both keys are rebindable in `Options > Controls > Key Binds`.

## Install

1. Install [Fabric Loader](https://fabricmc.net/use/installer/) for Minecraft 26.3.
2. Drop [Fabric API](https://modrinth.com/mod/fabric-api) into `mods/`.
3. Drop `inventorylock-1.0.0.jar` into `mods/`.

Client-side only: nothing is needed on the server.

## Build

```sh
./gradlew build
```

The jar lands in `build/libs/`.

## License

MIT
