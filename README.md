# Hilleri

A Minecraft **26.2** mod for **NeoForge 26.2.0.79**, using KoalaNalle's supplied ten-legged Hilleri model and original 32 × 32 texture. No additional animation library is required. Install the built mod on both client and server.

## Build and run

Java **25** is required by Minecraft. The Gradle wrapper and Java toolchain resolver are included. The Windows wrapper automatically finds an installed JDK, including Gradle-managed Java 25, and avoids an older Java selected on PATH. From this repository's folder in PowerShell, launch with:

```powershell
.\gradlew.bat runClient
```

The filename is `gradlew.bat` with no backslash between `gradlew` and `.bat`. `runclient` also resolves to `runClient`. Additional build commands:

```powershell
.\build.ps1 build                 # Compile, check resources, run dedicated-server integration tests, package
.\build.ps1 runClient             # Open the development client for normal playtesting
.\build.ps1 runGameTestServer     # Run the automated behavior tests
.\build.ps1 runClient -PclientSmokeTest  # Render six states, save a screenshot, and exit
```

The PowerShell helper delegates to the same wrapper. On Linux/macOS, set JAVA_HOME to JDK 25 and use `./gradlew`. The first run downloads Gradle, Minecraft, NeoForge, and the Java toolchain if needed. The mod is built as `build/libs/hilleri-1.0.0.jar`; the `-sources.jar` is for developers.

Summon with `/summon hilleri:hilleri`, or find **Hilleri Spawn Egg** in the Spawn Eggs creative tab. A `runServer` configuration is also provided for manual dedicated-server playtesting; normal Minecraft server setup applies.

## Finding Hilleri

Hilleris spawn in the Overworld, with spawn weight **6** and groups of **1–2**, in:

- Meadow, Cherry Grove, Windswept Hills, Windswept Forest
- Forest, Flower Forest, Birch Forest, Old Growth Birch Forest
- Plains, Sunflower Plains, **Taiga**

Taiga is included because it was explicitly requested in the final requirement. Snowy Taiga and Old Growth Taigas are not included. NeoForge's `add_spawns` biome modifier supplies the spawn entries; a registered ground-placement predicate also enforces the biome tag, Overworld dimension, normal animal spawning surfaces, and brightness above 8. Vanilla creature caps and world-generation rules still apply. New chunks are the easiest place to judge natural population; weight 6 is relative to competing animals, not a percentage or timed guarantee.

## Feeding and behavior

- **12 health points** (6 hearts), wandering, pauses, ear tracking, swimming, damage panic, and ground navigation that avoids fire, lava, powder snow, and damaging blocks. Base movement speed is **0.46**, doubled from 0.23; the same doubling applies to wandering, following, and fleeing through their existing speed multipliers. Previously saved Hilleris with the old default speed upgrade when loaded; custom saved speeds are preserved.
- Wild animals avoid nearby standing players without flowers, wolves, foxes, and hostile mobs. Crouch or offer a flower to approach. They coexist with other passive animals.
- **One flower tames** a wild Hilleri. Later flowers heal 2 health points and put eligible tamed adults into love mode. Feed two nearby tamed adults to breed; babies inherit one parent's owner. Vanilla growth and five-minute breeding cooldowns apply.
- Tamed Hilleris follow their owner. Interact with an empty hand to toggle waiting/following. Monsters take priority over waiting: the animal tries to put its owner between itself and the threat, using a safe reachable position, or flees if cover is unavailable. It never attacks.
- A hungry Hilleri occasionally searches within eight blocks for an accessible planted flower, approaches it, and chews for 40 ticks. After eating it waits **5–6 minutes** before foraging again. Newly spawned animals first get hungry after **1–2 minutes**. Foraging respects `minecraft:mob_griefing` and NeoForge's entity griefing event; manual feeding still works when griefing is disabled.
- Every swallowed flower produces **one vanilla dye item after 120 loaded entity ticks** (about six seconds at 20 TPS). Multiple feeds keep separate timers; pending meals, hunger, ownership, and breeding state survive saving. A full queue of 32 pending flowers temporarily refuses extra food without consuming it. Unloaded entities pause their timers.
- Every item in `minecraft:flowers` is edible, including tall flowers and other flowering plants. Crafted dye colors are used where available. Decorative flowering plants have explicit color assignments. Data packs can extend `data/hilleri/tags/item/flower_dyes/<color>.json`; an unknown modded flower defaults to pink unless assigned a color.
- There are no meat or fur drops. Normal animal experience and breeding experience remain; dye is obtained by feeding or foraging.

## Model and resources

The original supplied files are preserved in `assets-original/`. The integrated model retains every cube, UV coordinate, and original group name. Ten new leg joints separate the original fused leg cubes without changing their neutral positions. Walking uses a traveling wave along five alternating leg pairs. The original `Head` group contains only ears: they turn toward the look target and change pose when afraid or eating. Idle breathing, ear twitches, tail movement, swimming strokes, and scaled babies are supported. Neither supplied Java nor the neighboring Blockbench project contained existing animation clips.

Rendering code lives under `client/` and is loaded through a client-only event subscriber. English and Finnish names and subtitles are included. The sounds reuse pitched vanilla fox/chicken events, and the spawn egg currently reuses the vanilla fox egg icon. The supplied mob texture is unchanged.

## Verification and remaining playtesting

`build` runs the server GameTests as part of `check`; test classes and fixtures are excluded from the distributable JAR. The opt-in client smoke test verifies the registered renderer, both model layers, ten leg joints, ears, texture dimensions, animation reset, and rendering of idle/walk/eat/fear/swim/baby states. Its screenshot is saved under `run/screenshots/`.

See [verification notes](docs/verification.md) and the [Minecraft render preview](docs/hilleri-preview.png). In normal play, assess spawn frequency in newly generated terrain, movement through dense forests, ear tracking from different angles, owner cover on uneven ground, and multiplayer synchronization. Custom sound recordings and a dedicated spawn egg icon can be supplied later.

## Main files

- `build.gradle`, `gradle.properties`, wrapper files, `gradle/find-java.ps1`, `build.ps1`: pinned build, automatic Windows JDK selection, launch, and testing setup.
- `HilleriMod.java`: entity, spawn egg, sounds, attributes, spawn placement, and creative registration.
- `entity/Hilleri.java`, `FlowerDiet.java`, `entity/goal/`: persistent behavior, feeding, dye selection, foraging, and sheltering.
- `client/`: supplied model integration, procedural animation, and renderer.
- `src/main/resources/`: original texture, biome modifier/tags, flower color tags, translations, sounds, item model, and loot table.
- `src/test/`: dedicated-server GameTests and opt-in client rendering check.

All rights reserved. Supplied artwork remains the property of its owner. Build tooling comes from the [official NeoForge 26.2 ModDevGradle MDK](https://github.com/NeoForgeMDKs/MDK-26.2-ModDevGradle); the implementation was checked against the exact downloaded Minecraft/NeoForge dependency sources.
