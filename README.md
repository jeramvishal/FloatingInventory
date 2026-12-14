# FloatingInventory (Paper 26.4)

A server-side-only prototype that displays a player's inventory as floating item displays in front of their character. Other vanilla clients can see the display entities. No client mods are required.

## Displayed slots
- Armor: helmet, chestplate, leggings, boots.
- Offhand item.
- All 36 storage slots (including the hotbar).

## Important limitation
Vanilla clients do not send a server packet just because the player presses E to open their own inventory. Therefore this plugin uses `/invpanel` to show/hide the panel. It cannot automatically follow the E key without a client mod or a different client-visible trigger.

## Build
Requires JDK 25 and Gradle 9+ (or an installed Gradle distribution).

From this folder run:

```bash
gradle build
```

The plugin jar will be at `build/libs/FloatingInventory-1.0.0.jar`.

## Install
1. Stop the Paper server.
2. Upload `FloatingInventory-1.0.0.jar` into the server's `plugins` folder.
3. Start the server.
4. Run `/invpanel` to show or hide your floating inventory.

Permission: `floatinginventory.use` (default: everyone).

## Prototype notes
- The top row shows helmet, chestplate, leggings, boots, and offhand.
- The 36 storage slots appear below.
- Updates every 5 ticks.
- The panel is a world-space hologram, not an interactive second inventory.
- Test on a backup server first. This project source has not been compiled or runtime-tested in this environment.
