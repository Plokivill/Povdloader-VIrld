# Povdloader VIrld (Minecraft 26.3 Fabric Port)

> **Disclaimer:** This is an **unofficial port** to **Minecraft 26.3** maintained by **Plokivill**. I am **not** the original author of this mod. The original *World Downloader* mod was created by **Kuudraloremaster** and released into the public domain under the **CC0-1.0** license.

**Povdloader VIrld** is a client-side Fabric mod for **Minecraft 26.3** (Java 25) that allows you to save loaded chunks, entities, containers, and server resource packs into a playable singleplayer world.

## Features
- Saves loaded terrain chunks, block states, and biomes into `.mca` region files
- Captures entities, tile entities, and opened container contents (chests, barrels, etc.)
- Generates a ready-to-play singleplayer save (`level.dat`, `playerdata`, safe spawn height)
- Adds a **Downloaded Worlds** toggle directly in the Singleplayer world selection screen

## Controls
- **I** — Start / Stop recording chunks
- **J** — Manually export cached chunks, entities, and containers
- **K** — Clear cached data from memory

## Requirements
- **Minecraft:** 26.3
- **Mod Loader:** Fabric Loader `>=0.19.0`
- **Dependencies:** Fabric API (`0.170.0+26.3` or newer)
- **Java:** Java 25

## Credits & License
- **Original Author:** Kuudraloremaster (*World Downloader*, CC0-1.0)
- **26.3 Port:** Plokivill
- **License:** CC0-1.0 Universal (Public Domain)
