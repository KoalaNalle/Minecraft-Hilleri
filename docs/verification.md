# Verification

Verified locally on Windows on 2026-09-06 with Minecraft 26.2, NeoForge 26.2.0.79, Gradle 9.2.1, and Java 25.

## Build and dedicated server

`gradlew.bat build --console=plain` compiles the mod, packages the JAR, checks the resource JSON and preserved texture, and launches NeoForge's dedicated GameTest server. All **ten Hilleri tests**, plus Minecraft's built-in test, passed after doubling movement speed:

| Test | Behavior verified |
| --- | --- |
| feeding | One flower tames; exactly one item is consumed per feed; later feeding enables love mode; two meals yield two dyes at 120 ticks, with no early output. |
| saved_digestion | Ownership, hunger, dye color, and the remaining digestion time survive serialization and reload. |
| breeding | Two fed tamed adults produce one baby through their actual AI goals; it inherits ownership and the parents enter breeding cooldown. |
| foraging | A hungry wild Hilleri walks to a flower, eats it without an extra flower drop, becomes satiated, and later produces the correct dye. |
| griefing_disabled | Hungry Hilleris leave planted flowers intact when mob griefing is disabled. |
| biomes_and_registration | All eleven requested biomes have exactly one weight-6 spawn entry with group size 1–2; other biomes have none; the egg resolves to Hilleri; Nether natural spawning is rejected. |
| flower_colors | All vanilla-tagged flowers are edible and resolve to valid dyes; representative black/cyan/light-blue mappings and nonflower rejection are checked. |
| shelter | A tamed Hilleri detects a zombie and navigates behind its owner, away from the monster, without acquiring an attack target. |
| swimming | A submerged Hilleri surfaces or leaves the pool, retains full health, and rejects fire/lava path types. |
| movement_speed | New Hilleris have base speed 0.46, saved animals with the former 0.23 default upgrade, and customized saved speeds remain unchanged. |

The test server loads common code without client rendering classes. Test code and its development-only mod metadata are excluded from the distributable JAR.

The Windows wrapper was also tested with JAVA_HOME deliberately pointing at the installed Java 8 runtime. It successfully selected an installed Java 25 JDK and completed the build and all 11 tests. The normal `.\gradlew.bat runclient --console=plain` command was then launched successfully: Minecraft loaded the mod resources and opened a responding `Minecraft NeoForge* 26.2` window. The correct PowerShell filename is `.\gradlew.bat`, without a slash before `.bat`.

## Client

`build.ps1 runClient -PclientSmokeTest --console=plain` opens Minecraft, uses its real renderer to display six Hilleri states, saves `run/screenshots/hilleri-client-smoke.png`, and exits. It verifies renderer registration, adult/baby layer baking, the ten leg joints and ears, the 32 × 32 texture, and resetting animation transforms between frames. The screenshot was visually inspected for missing texture, missing parts, and animation poses.

![Hilleri rendered by Minecraft](hilleri-preview.png)

This is a client render test, not a survival or multiplayer play session. The provided Java model contains no animation clips; the movement is implemented procedurally, so NeoForge reporting zero JSON animation files is expected.

## Resource and log checks

- Every resource JSON and `pack.mcmeta` parses successfully.
- The original texture, archived copy, and integrated resource have matching SHA-256 hashes.
- Client and server successfully load entity, attributes, biome modifiers, tags, sounds, translations, loot table, and spawn egg resources.
- No Hilleri loading or rendering errors remain. The development client logs some upstream command-ambiguity, shader-sampler, and deprecated vanilla translation warnings. The normal launch also reported an OSHI/Windows Perflib system-information error but continued to a working Minecraft window; none of these messages refer to Hilleri resources.
- The final JAR is checked to include the model texture and mod metadata and to exclude test classes/metadata and original development assets.

## Remaining manual checks

Explore newly generated chunks in the eleven allowed biomes to assess spawn balance, and confirm dense forests and hills feel natural at normal gameplay speed. Check ear aiming, swimming transitions, baby movement, waiting/following, and owner cover on uneven or obstructed terrain. Test two connected clients for feeding particles, saved ownership, and animation synchronization.

The mod intentionally reuses pitched vanilla sounds and the fox spawn-egg icon. Unknown modded flowers are edible through `minecraft:flowers` and produce pink dye unless a data pack supplies a color assignment. No model or texture redesign was performed.
