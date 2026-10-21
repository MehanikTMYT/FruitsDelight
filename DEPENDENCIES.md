# Dependencies of the 26.1.2 port

Farmer's Delight remains an external required gameplay mod. EMI and Create remain optional integrations. Dependency reduction does not remove integrations.

The Fruits jar embeds only these real libraries through NeoForge Jar-in-Jar:

| Library | Embedded version | Usage |
| --- | --- | --- |
| Registrate | MC26.1-1.5.7 | Registration and data generation |
| L2Core | 26.1.2.0+20 | L2Registrate, component/recipe codecs, food effects |
| L2Serial | 26.1.0.9 | Packet serialization and L2Core support |
| L2Harvester | 3.0.0-26.1.2-port.1 | Existing harvest API and controller interoperability |

These are still libraries internally; embedding removes the need to install their jars separately. NeoForge selects shared embedded versions when other mods supply them. Do not add loose Registrate copies next to embedded ones.

The L2Library umbrella, L2DamageTracker, L2ItemSelector, L2MenuStacker, L2Tabs and L2ModularBlock are not required or embedded by Fruits. The only Fruits use of L2ModularBlock was pudding-shape rotation; this now uses Minecraft `Shapes.rotateHorizontal` with the same boxes and directions. L2Core and the harvest API remain intact to retain their existing behavior and public contracts.

## Preparing actual library binaries

Use the original L2Library `26.1.2.1+2` download and the L2Harvester target build containing commit `3082f2f` (concrete `GatherDataEvent.Client`, Java 25 mixin compatibility):

```sh
python3 qa/prepare_libraries.py /path/to/l2library-26.1.2.1+2.jar /path/to/l2harvester-3.0.0-26.1.2-port.1.jar
```

This extracts three unmodified published jars and copies the actual Harvester build into ignored `port-bundle/`. It records SHA-256 hashes. No missing API is substituted. Build fails if an embedded jar is missing. `-PbundledLibsDir=/path/to/binaries` overrides that directory.

On NL the existing exact-target classpath can be reused:

```sh
JAVA_HOME=/usr/lib/jvm/java-25-openjdk-amd64 ./gradlew build --no-daemon \
  -PplatformClasspath=/root/home/forks/worktrees/compat-emi-fluid-fd/qa/logs/classpath.txt
```

Without `platformClasspath`, NeoGradle supplies Minecraft/NeoForge; pass real `-PcreateJar=...`, `-PemiJar=...` and `-PfarmersDelightJar=...` API jars as needed. Optional integration APIs are compile-only and are not bundled. Minecraft, NeoForge and Java are platform requirements.

## Source and notices

- Registrate: https://github.com/tterrag1098/Registrate (MPL-2.0).
- L2Core: https://github.com/Minecraft-LightLand/L2Core (LGPL-2.1).
- L2Serial: https://github.com/Minecraft-LightLand/L2Serial/tree/fd21e90c7f580fa1ce8dad360758ed6c2f270091 (`gradle.properties` declares LGPL-2.1 and version 26.1.0.9).
- L2Harvester: https://github.com/Minecraft-LightLand/L2Harvester (LGPL-2.1), local isolated port branch `codex/runtime-fixes-26.1.2`, commit `3082f2f`.

License texts and source notices are packaged under `META-INF/licenses/`. The original library jars are not shaded or rewritten. The Harvester source change is available separately for review.

## Optional integrations awaiting target APIs

BotanyPots, Cuisine Delight and Thirst were already disabled before dependency minimization. Their source remains in `src/disabled`; original BotanyPots recipes and Cuisine configuration are archived under `src/disabled/resources`. They are not validated target integrations. Cultural Delights is excluded at the user's request.

## Verification

Recipe regeneration and parity checks passed before packaging reduction: 462 active original IDs, 18 archived BotanyPots IDs, 312 FD/Create recipes compared including fluid amounts and components. The reduced package builds. Dedicated-server startup, block placement through RCON and clean world save passed with FD, Create, MineColonies, Compatibility, Tweaks and Domum Ornamentum. Client smoke without optional Create passed world entry, EMI reload and apple jam cauldron recipe display. Create compatibility is WAIT_OFFICIAL_CREATE; the unfinished fork is excluded from all new tests. The port.2 standalone acceptance matrix is QA_PASSED_NO_CREATE; evidence is in QA_NO_CREATE.md. Disabled MineColonies worker adapters remain a separate QA item. See `PORT_PROGRESS.md` for subsequent results.
