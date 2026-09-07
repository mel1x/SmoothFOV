# SmoothFOV

Сlient-side Fabric mod that makes FOV react naturally to movement without vanilla-style snapping.

<img src="https://raw.githubusercontent.com/mel1x/SmoothFOV/refs/heads/main/demo.gif" alt="SmoothFOV preview">

## Features

- Smooth FOV changes based on speed, altitude and vertical movement.
- Separate effects for sprinting, elytra flight, swimming, underwater movement and riding.
- Compatible transitions with vanilla effects, spyglass and smooth zoom mods.
- In-game configuration through Mod Menu.

## Installation

1. Install Fabric Loader for your Minecraft version.
2. Put the SmoothFOV JAR into the `mods` folder.
3. Install `Mod Menu` if you want to change settings in game.

## Configuration

Open **Mods → SmoothFOV → Configure**. Changes are applied immediately and saved to `config/smoothfov.json`.

## Building

Use JDK 25 to build every supported version:

```powershell
.\gradlew.bat collectJars
```

Release JARs are collected in `build/libs/`.

## Credits

Original author and idea: [mel1x](https://www.curseforge.com/members/mel1x/projects)
