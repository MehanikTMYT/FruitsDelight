# Fruits Delight 26.1.2 follow-up

Work continues on isolated branch `codex/followup-26.1.2`, after snapshot `08418bd` of Claude's staged work and the earlier `a19f9cf` baseline. Original working directories are untouched.

Cultural Delights is excluded by the user (ARR): no further porting, runtime inclusion, or integration activation.

## Reference implementations inspected on NL

- ModularGolems: `/root/home/forks/upstream-refs/lightland/ModularGolems`, commit `9dee3ce`, branch 26.1. Uses Minecraft 26.1.2, L2Core 26.1.2.0+22 and Registrate MC26.1-1.5.0.
- GensokyoLegacy: `/root/home/forks/upstream-refs/lightland/GensokyoLegacy`, commit `0941781`.
- L2Core: `/root/home/forks/upstream-refs/lightland/L2Core`, commit `7d78f7b`.
- Current compile dependencies: real L2Core 26.1.2.0+20, Registrate MC26.1-1.5.7 and L2Serial 26.1.0.9, extracted from the L2 Library target release. No substitute API implementations.

## Work in progress (not release-ready)

- Native EMI cauldron/heated-cauldron categories replace the old JEI plugin. Preserve input/output counts and heat distinction; runtime registration has not yet been tested.
- Bush and leaf models use the new Registrate generators and vanilla blockstate generators. Original texture names, growth stages and multipart conditions retained; generated output needs comparison and client QA.
- Registration passes supplied properties through to bushes, retaining registry IDs.
- Food effects use Consumable components; jam mixtures derive their effects from the fruit component, without replacing stack components. Needs runtime regression tests.
- Fluid visuals use FluidModel and FluidTintSources rather than removed IClientFluidTypeExtensions texture/color methods.
- Jam recipe serializers follow the updated L2 abstract recipe API.
- Biome and seasonal tag generators remain enabled because they use optional identifiers, not external game classes. Cuisine Delight's old config generator remains disabled pending its target API.

## Validation

Full Gradle build passed (Java 25, NeoForge 26.1.2.114) in `port-logs/followup-11-build.log`. Static mixin check: 10 mixins, 1 accessor, zero reported problems (`port-logs/mixin-check-1.log`). Manual inspection additionally found the LivingEntity friction call moved from `travel` to `travelInAir`; corrected after that build. No dedicated-server or client success is claimed. The complete build, mixin/Accessor/Invoker checks, server startup, Xvfb client and gameplay/EMI QA remain required.

Build on NL:

```sh
JAVA_HOME=/usr/lib/jvm/java-25-openjdk-amd64 ./gradlew build \
  -PplatformClasspath=/root/home/forks/worktrees/compat-emi-fluid-fd/qa/logs/classpath.txt \
  --no-daemon --console=plain
```

`port-libs` is an ignored local link to the already downloaded real dependencies, not a distributable or committed dependency path.

## Upstream check — 2026-10-19

Checked official remote heads with `git ls-remote --heads https://github.com/Minecraft-LightLand/FruitsDelight.git`.
`1.21` is still `f9ec48a2e05399495e8b7a34fe35bd1861b2446b` (our original 1.2.14 baseline).
Default `HEAD` points at the separate `1.20` branch (`fc274ff5932330dfcc71dc787217207d87ef9f33`).
No `26.1` or `26.1.2` branch exists. Recheck official commits periodically and record applicable fixes separately; do not mass-sync upstream.

Additional follow-up: native cauldron dispatchers, Create sized-fluid recipe inputs,
FD recipe data generation through actual shipped recipe classes, and replacement
of removed random patches with count/triangular-offset placements. Counts and
spreads retained; generated resources and runtime behavior still require QA.

## Runtime follow-up

- `followup-15-build.log`: full build successful after runtime fixes.
- `server-1.log`: first dedicated startup failed on the obsolete `@Shadow is(TagKey)`;
  the method now comes from `TypedInstance`. Replaced with a normal `BlockState` call.
- `data-5.log`: bootstrap exposed unbound tag access while vanilla builds collision caches.
  Leaf-tag testing now happens only after identifying an affected projectile.
- Metadata requires actual `l2library`, `l2core`, `l2harvester`, and Farmer's Delight mods.
  `l2serial`/`l2modularblock` are library artifacts, not independently declared mod IDs.
- Pack metadata now covers resource format 84 and data format 101.1 from the exact target jar.
- Effect immunity checks dereference the effect holder before checking `EffectRemovalEffect`.
- The current archived generated resources still contain legacy random patches and lack native
  item definitions. Regeneration is in progress; successful compilation is NOT release readiness.

## Datagen follow-up — 2026-10-20

- Official upstream `1.21` remains `f9ec48a`; no `26.1` or `26.1.2` heads.
- Full build passed in `port-logs/followup-22-build.log`.
- FD cooking uses its public recipe codec and `ItemStackTemplate`, preserving forward tag references without creating live stacks before components are bound.
- FD cutting uses real `ChanceResult` templates. Original `cutting/durian` and `cutting/fig_pudding` IDs are retained explicitly.
- Pineapple overrides the copied wheat map-color function, which reads an incompatible AGE property. Durian seed keeps its original item translation key.
- The L2Core `intRangeState` helper accesses a private Minecraft constructor at runtime. Fruits uses public exact predicates for bush ages 2, 3 and 4 instead; the accepted states are unchanged.
- `python3 qa/check_generated.py` compares against the original git commit: 480 recipe IDs retained, 51 FD recipes checked, 274 native item definitions, no old random-patch features. Re-run after complete datagen; this does not validate game codecs or gameplay.
- Create-enabled datagen exposed an unrelated Compatibility `CitizenStockKeeperBlock` registration without an ID (`data-13.log`). The datagen harness now excludes the host Compatibility mod while retaining real dependency jars. Combined runtime still needs verification.
- Full datagen, final packaged resources, dedicated-server and Xvfb client QA are still pending. No release-ready claim.

## Generated resources verified — 2026-10-20

- `followup-25-build.log`: full build passed. `data-18.log`: complete datagen with real FD and Create passed.
- `resource-parity.log`: 462 active original recipe IDs/types retained; 312 FD/Create recipes preserve ingredients, counts, fluid types/volumes, heat, container and component data after codec-format normalization.
- 18 original BotanyPots recipes are preserved in `src/disabled/resources`; their generator remains disabled pending a tested target BotanyPots API. They are intentionally not packaged as validated target recipes.
- 274 native item definitions generated. Legacy item model wrappers were replaced by direct block-model references where appropriate. All five old random-patch features were regenerated.
- Create fluid inputs explicitly use still fluids, matching the original API; fluid outputs use templates during datagen. Cutting IDs stay separate for FD and Create.
- Compatibility stock keeper registration fix is separate commit `0917ad6b` in its own worktree. Compilation passed; combined runtime remains pending.
- Create's nested Registrate is selected as `MC26.1-1.5.0+nknown`; adding a loose `MC26.1-1.5.7` produces a duplicate-module failure. Do not install both loose and nested copies.
- Final packaging/build after regeneration, mixin check, dedicated server and Xvfb gameplay QA remain pending. Dependency minimization is the next authorized task.


## Reduced library package and server QA — 2026-10-20

- DONE: `followup-30-build.log` passes full Gradle build. Four actual libraries are nested in the Fruits jar; the L2Library umbrella and five unused modules are no longer required. Integrations are retained. See `DEPENDENCIES.md` for reproducible library preparation and source/license notices.
- DONE: pudding shape rotation now uses native Minecraft shapes. Client aura interfaces are isolated in client subclasses; common registration no longer verifies client-only tint classes. Cauldron output registration retains immutable `ItemStackTemplate` values until components are bound, creating fresh gameplay stacks with their components.
- DONE: `server-6.log` reaches ready state with real FD/Create plus MineColonies, Compatibility, Tweaks and Domum Ornamentum. `server-6-rcon.log` confirms apple cauldron and mature pineapple placement. Server stops and saves all dimensions cleanly. This also exercises Compatibility stock keeper fix `0917ad6b`.
- DONE: `mixin-final.log`: ten mixins, one Accessor, zero Invokers, zero problems. Resource parity script passes again, including archived Cuisine configuration.
- BLOCKED: BotanyPots, Cuisine Delight and Thirst integrations await verified target APIs; their sources/resources remain archived. Cultural Delights remains excluded by request.
- QA: client/EMI loading, rendering, cauldron interactions, effects and harvest interoperability still require runtime verification. Server smoke and resource parity do not establish full gameplay correctness. No release-ready claim.


## Initial client findings — 2026-10-20

- `client-1.log`: Xvfb client reaches the world, then the installed Create 6.0.11 jar overflows the stack in recursive `CreateClientAccess.level()` calls. This blocks the combined client test; Create source is not modified here.
- Both server/client logs report 12 recipe parse failures in Farmer's Delight's own `farmersdelight:integration/create` resources, not Fruits recipes. Server smoke is successful startup/save, not a clean bill of health for these external integrations.
- Client also reports missing Domum Ornamentum `materially_textured` model loader and Mesa GLSL 4.60 support errors. These are separate environment/dependency findings.
- Fruits durian helmet mixed item and block atlases. Its top now uses a byte-identical texture under the item atlas, with both generator and generated model updated. `followup-31-build.log` passes; a second client run without optional Create checks the fix and EMI.
- Original Fruits `1.21` head rechecked: `f9ec48a2e05399495e8b7a34fe35bd1861b2446b`; no `26.1`/`26.1.2` branch heads.


## Client smoke without optional Create — 2026-10-20

- DONE: `client-2.log` reaches the saved world with the four embedded libraries, real FD, EMI, MineColonies, Compatibility, Tweaks and Domum Ornamentum. Fruits EMI plugin reloads successfully; EMI completes reload in 8650 ms.
- DONE: corrected durian helmet model bakes without the previous missing-model/mixed-atlas errors. Inventory and item search render. `port-logs/client-2-cauldron.png` captures the selected apple jam cauldron recipe: input cauldron plus three bottles, empty cauldron plus three jam jars. One cauldron category tab is visible for that result; this is not an exhaustive category uniqueness test.
- QA: actual crafting/cauldron interactions, aura effects, harvest controller interoperability, exhaustive category checks and combined Create client remain unverified. EMI dev mode also reports missing tag translations and pre-existing synthetic MineColonies recipe ID warnings. This is a successful limited smoke test, not full release QA.


## No-Create gameplay QA — 2026-10-21 (in progress)

All new runtime tests exclude the unfinished Create fork. Its optional integration is WAIT_OFFICIAL_CREATE; see CREATE_OFFICIAL_INTEGRATION_TODO.md. The main Fruits status remains QA until remaining independent checks are complete.

- DONE: bundle audit (`qa/audit_bundle.py`, `port-logs/bundle-audit.json`) finds no duplicate classes across Fruits and its four nested libraries, no duplicate ZIP entries, and verifies declared ServiceLoader providers exist. Metadata, SHA-256 values and packaged license notices are recorded. This is not a blanket conflict guarantee for untested pack mods.
- DONE: `gameplay-2.log` runs 2448 assertions without failure: 22 fruit cauldron chains (jam/jello, heat requirement, consumed inputs, actual output counts), 3 bush growth/harvest/regrowth cases, helmet equipment/aura behavior, 68 food consumption cases, 144 crafting cases, 45 actual heated cooking-pot processes, 6 cutting recipe match/assembly cases and 26 configured tree placements.
- Scope: cutting tests currently call the real recipe matching/assembly methods, not full board interaction. Crafting tests call real recipe matching/assembly, not every crafting menu. Tree placement tests do not establish natural biome frequencies. Guaranteed food effects and nutrition are checked; all effect mechanics are not yet fully covered.
- DONE: `gameplay-3.log` additionally passes effect-removal/immunity, appetizing, lozenge food speed, heal aura, astringent friction and digesting saturation checks, plus NBT/network codec round trips for fruit components and custom names.
- QA harness corrections: three initial juice failures used missing potion components in the test inputs. Inputs now preserve the exact stack display. Harvest assertions on saved-world startup are being rerun after chunk/entity warm-up; they now count dropped item quantities rather than entity counts, allowing item merging.
- QA: separate client/dedicated-server transport, full EMI recipe/category validation, remaining effects, natural plant distribution and expanded mod interoperability. Xvfb is software-rendered smoke QA, not real-GPU visual certification.

Test-only source is in `src/qa`, excluded from the main Gradle source set and release jar. No production gameplay code changed during this QA pass so far.


## Extended no-Create validation and artifact — 2026-10-21

- DONE: combined client with real FD, AE2/GuideME, Polymorph+, CPE and EMI Compendium completes 2750 Fruits assertions, exact comparison of 133 EMI cauldron recipes, Compatibility real water/lava teaching packets and 97 unique categories; world save and clean exit confirmed (`compat-client-1.log`).
- DONE: separate dedicated/client run verifies actual inventory/component synchronization and consumption with bottle remainder. Saved server player NBT independently confirms count 2 and preserved APPLE/PEAR/custom-name components.
- DONE: clean rebuild and current mixin check pass. Artifact is byte-identical to the tested baseline; SHA-256 `f9b3b56a07fb393c658ae86e6aaed7db6cacf0e086deab814233be4bce6c38ee`. Preserved under `artifacts/20261021/`.
- QA: main status remains QA for independent coverage gaps; it is not blocked by Create. See `QA_NO_CREATE.md` for exact verified functions, external pack findings and remaining work. Do not equate test counts or software-rendered Xvfb smoke with exhaustive gameplay/GPU validation.
- WAIT_OFFICIAL_CREATE: all optional Create work. WAIT_DEPENDENCY: BotanyPots/Cuisine/Thirst target integrations. Required FD is present.
- The four existing Compatibility Fruits adapters compile against the real port; activation and colonist behavior are separate pending work. No profession mechanics, recipe balance or active Claude tree changed.

### Additional entity-mechanics QA

Dedicated run port-logs/gameplay-effects-10.log: 2768 assertions, zero failures, clean save/shutdown. Verified disgusted breeding prevention, alienating neighbor effects/source immunity, rage targeting an attackable entity, cycling XP level removal/orbs, safe chorus teleport and leaf-piercing collision/tag propagation (stone still collides). Tests are isolated in src/qa and absent from the release jar. Full projectile flight and remaining client/colony mechanics remain QA. Historical fixture failures are retained in logs; production code and artifact hash are unchanged.

## Final standalone acceptance — port.2, 2026-10-21

**QA_PASSED_NO_CREATE** for Fruits Delight's documented standalone test matrix. This supersedes the preceding standalone QA status; optional/disabled integrations retain their own statuses.

- Fixed a reproduced production defect in EffectHandlers: shrinking removal/expiry refreshed dimensions before NeoForge removed the effect. Queue a weakly referenced refresh for entity tick end. Production commit b0994d1; no balance/recipe changes.
- Actual generation: 18 feature bindings across 23 biomes, naturally generated Fruits blocks in nine forest chunks. Completed hamimelon/durian lifecycle, actual arrow flight and Sliding boat-friction checks.
- 144 actual crafting-menu result withdrawals/ingredient consumption; 45 heated-pot recipes; six cutting-board processing paths including tool damage; placed cakes/pudding and four pineapple-rice portions.
- Client regression under Xvfb passes 274 nonempty item render states, 133 EMI recipes, shrinking/restoration and suspicious-block particle hook. Software rendering, not real-GPU certification.
- Dedicated and integrated acceptance both pass 3242 counted assertions plus advanced scenario checks. Final port.2 multiplayer run repeats 3242 assertions, verifies real client consumption/component synchronization, and cleanly saves/stops the server. Saved player NBT independently checked.
- Fresh Gradle build, full-classpath mixin check (10 mixins, one Accessor, zero problems), embedded-library audit and release binary parity passed.
- Artifact: artifacts/20261021-qa-final/fruitsdelight-1.2.14-26.1.2-port.2.jar
- SHA-256: 33ddf7eeff3dd77d5336684ecb6f64a91fbcbb8ee690655aa0b2de8f8df1ba2a
- QA: disabled MineColonies Fruits worker adapters/autonomous harvesting/resource requests. WAIT_DEPENDENCY: optional BotanyPots/Cuisine/Thirst APIs. WAIT_OFFICIAL_CREATE: optional Create integration.
- Exact evidence, limitations and historical failures are in QA_NO_CREATE.md and qa/BASELINE_NO_CREATE_20261021.md. Prior artifacts/logs preserved. No push or modifications to Claude's active trees.
