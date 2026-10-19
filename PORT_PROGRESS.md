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
