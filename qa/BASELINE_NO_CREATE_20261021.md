# Fruits Delight: QA without Create — 2026-10-21

**Current status: QA.** Create compatibility is a separate **WAIT_OFFICIAL_CREATE** item. Remaining independent gameplay gaps, not Create, prevent a blanket `QA_PASSED_NO_CREATE` designation.

## Artifact

NL: `/root/home/forks/worktrees/fruits-delight-26.1.2-codex-followup/artifacts/20261021/fruitsdelight-1.2.14-26.1.2-port.1.jar`

SHA-256: `f9b3b56a07fb393c658ae86e6aaed7db6cacf0e086deab814233be4bce6c38ee`

Production code baseline: `4fb96a0` (after `c26baa2`), branch `codex/followup-26.1.2`. The fresh Gradle build is byte-identical to the jar used in runtime tests. QA code lives in `src/qa`, is separately compiled and is absent from the release jar. No old artifact was overwritten or pushed.

Environment: NL, Java 25, Minecraft 26.1.2, NeoForge 26.1.2.114. All new runtime checks exclude Create. Xvfb uses software rendering and does not certify real-GPU appearance/performance.

## Verified checks

| Status | Check | Evidence / limit |
|---|---|---|
| DONE | Fresh Gradle build | `port-logs/verify-build-20261021.log`; all 4 tasks executed; identical SHA-256 |
| DONE | Mixin type/reference validation | `mixin-20261021.log`: 10 mixins, 1 Accessor, 0 Invokers, 0 problems |
| DONE | Four embedded libraries | `bundle-audit.json`: no duplicate classes/ZIP members, declared services exist, metadata and license notices present; binaries unchanged |
| DONE | 22 complete fruit cauldron chains | Real interactions create jam and jello, consume fruit/sugar/bottles/bowls, enforce heat and return expected counts |
| DONE | Three bushes | Actual stages 0–4, harvest drops, reset to age 2, regrowth, mature L2Harvester API result |
| DONE | Twelve fruit leaf types | Flower-to-fruit and harvest; natural peach uses its random-tick rule, not bone meal |
| DONE | Pineapple | Valid coarse-dirt substrate, stages, mature-only harvest API and block-break drops |
| DONE | 107 edible Fruits items | Real consumption, nutrition, count decrement and guaranteed configured effects |
| DONE | Teleport and leaf collision | Chorus changes position to collision-free, dry, supported ground; projectile inherits leaf-piercing tag, ignores oak-leaf collision and retains stone collision. Full arrow flight remains QA. |
| DONE | Entity effects | Disgusted prevents cow breeding; Alienating applies weakness/disgusted to neighbors and exempts its source; Rage targets an attackable cow; Cycling removes one level and emits XP orbs (dedicated run 10) |
| DONE | Selected effect mechanics | Existing-effect removal and immunity, appetizing, lozenge food duration, heal aura, astringent friction calculation, digesting overflow saturation |
| DONE | Durian helmet behavior | HEAD slot, no activation in hand, alienating aura when equipped; previous mixed-atlas error absent in client logs |
| DONE | 144 crafting recipes | Real matcher and assembler with valid ingredients; empty input rejected; component-sensitive potion ingredients preserved |
| DONE | 45 cooking-pot recipes | Actual heated FD block entity ticks, ingredients and containers inserted, actual output stack/count checked |
| DONE | Six cutting recipes | Real match/assemble and missing-tool rejection; not a complete cutting-board click/durability test |
| DONE | 26 configured trees | Real world feature placement for all normal/wild tree definitions; not natural biome frequency sampling |
| DONE | NBT and network codecs | Mixed fruit components, custom names and counts round-trip for all 22 fruits |
| DONE | Separate client and dedicated server | Actual login, controlled stack synchronization, use-item action, remaining stack and bottle remainder; `network-1-*.log` |
| DONE | Authoritative saved inventory | `network-saved-inventory.log`: apple jam count 2, APPLE/PEAR components, custom name and one glass bottle in saved server player NBT |
| DONE | World persistence | Multiple saved-world restarts and clean dimension saves; no world-load error from Fruits |
| DONE | EMI cauldron model parity | All 133 recipes' input/output item types, counts and components compared; 56 unique categories baseline, 97 in extended pack |
| DONE | Extended client compatibility | AE2, GuideME, Polymorph+, CPE, EMI Compendium, MineColonies, Compatibility, Tweaks, Domum Ornamentum and real FD load together; no Create |
| DONE | Compatibility teaching transport | Current Claude QA probe: water/lava EMI action → packet → server ghost slots, storage round trips, unknown fluid rejection, component/amount preservation, 97 unique categories |

The extended integrated-server run (`compat-client-1.log`) finishes **2750 assertions, zero failures**, completes EMI reload, saves the world and exits successfully. Separate multiplayer baseline finishes 2510 server assertions and the live client consumption checks. Test count is not a claim of exhaustive gameplay coverage.

## Remaining independent QA

- Natural biome distributions, random long-term growth and all planting/replanting/tool interactions, including hamimelon and hanging durian.
- Complete behavior coverage for shrinking, sliding boats, full projectile flight through leaves and suspicious-smell rendering. Applying food effects is not proof of each mechanic.
- Every cutting-board interaction and tool durability, every crafting menu, food-placement interactions and all visual/animation states.
- Long multiplayer sessions, concurrent real players, colony workers harvesting Fruits and resource-request flows with real storage networks.
- The four disabled Compatibility Fruits adapters compile against this real target jar (`compat-fruits-api-check.log`) but remain disabled and are not represented as tested colonist behavior. Fruits is not a replacement for Farmer's Delight.

## External findings

The installed Domum Ornamentum/MineColonies combination reports missing `materially_textured` models; EMI Compendium reports an optional Farlanders fake-loot resource referencing absent items; CPE reports a mixin overwrite warning. Missing optional TACZ items and numerous EMI development-mode translations/synthetic-ID warnings remain. These did not prevent the recorded checks, but the complete pack is not declared error-free. No Create investigation or fix was performed.

## Waiting items

- WAIT_OFFICIAL_CREATE: optional machine recipes/harvest integration and combined Create tests, described in `CREATE_OFFICIAL_INTEGRATION_TODO.md`.
- WAIT_DEPENDENCY: disabled BotanyPots, Cuisine Delight and Thirst integrations need verified target APIs/jars. Required Farmer's Delight is available and was used: 1.3.3-fix7. No absent API was replaced with stubs.
- QA: independent remaining checks above. No `BLOCKED` production Fruits failure was reproduced in the completed checks; initial failures were test setup errors, retained in historical logs.

Original upstream `1.21` was rechecked on 2026-10-21: `f9ec48a2e05399495e8b7a34fe35bd1861b2446b`, with no `26.1`/`26.1.2` branch heads.

Final dedicated recheck: gameplay-effects-10.log — **2768 assertions, zero failures**, saved-world reload and clean save/shutdown. Runs 7 and 9 retain fixture failures (FakePlayer target eligibility; teleport incorrectly constrained to platform height); no production changes were required.
