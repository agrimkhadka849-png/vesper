# Vesper (Minecraft 26.3, Fabric)

A utility client for anarchy servers, private servers and singleplayer.
Most public servers ban clients like this, so only use it where it is allowed.

## Build the jar

Easiest way (nothing to install): create a GitHub repository, upload these files
(keep the `.github` folder), open the **Actions** tab, wait for `build`, then
download **Artifacts**.

On your own PC (needs Java 25): run `gradlew build` (Windows) or `./gradlew build`.

The jar is in `build/libs/` (use the one without `-sources`).

## Install

Install Fabric Loader for 26.3, then put the jar and Fabric API in `.minecraft/mods`.

## Controls

| Action | Input |
| --- | --- |
| Open menu | Right Shift |
| Toggle module | Left click |
| Settings | Right click |
| Bind a key | Middle click, then press the key (Delete clears) |
| Move a panel | Drag its title |

## Modules

* Combat: Auto Crystal, Hitboxes, Auto Totem, Trigger Bot
* Base finding: Base Finder, Storage ESP, Spawner Finder, Hole ESP
* Visuals: Player ESP, Tracers, Fullbright
* Utility: Auto Sprint

Settings are saved to `config/vesper.json`. Colours are in `ui/Theme.java`.
