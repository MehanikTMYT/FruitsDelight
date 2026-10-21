# Fruits Delight 26.1.2 — final QA without Create

Status: **QA_PASSED_NO_CREATE** for the standalone Fruits acceptance matrix below. The disabled MineColonies worker adapters remain a separate **QA** item; optional Create compatibility is **WAIT_OFFICIAL_CREATE**.

## Artifact and source

- NL: /root/home/forks/worktrees/fruits-delight-26.1.2-codex-followup/artifacts/20261021-qa-final/fruitsdelight-1.2.14-26.1.2-port.2.jar
- SHA-256: 33ddf7eeff3dd77d5336684ecb6f64a91fbcbb8ee690655aa0b2de8f8df1ba2a
- Production commit: b0994d1; branch: codex/followup-26.1.2.
- Java 25 / Minecraft 26.1.2 / NeoForge 26.1.2.114 / real Farmer's Delight 1.3.3-fix7.
- Previous port.1 artifact is preserved. No push, no modifications to Claude's trees.

## Fixed production defect

Shrinking halved crouched player dimensions, but removing it left the player small. NeoForge removal/expiry events fire before the active-effect map is updated. EffectHandlers now queues one dimension refresh at the entity's tick end, on its logical side. Weak references avoid retaining unloaded entities. No size multiplier, duration, food value or recipe was changed.

The regression was reproduced in completion-client-13.log, then passed in completion-client-17.log: crouched height 1.5 → 0.75 → restored after removal. The same premature refresh exists in original upstream f9ec48a; it was not introduced by this QA patch.

## Executed acceptance matrix

| Status | Area | Actual check |
|---|---|---|
| DONE | Build | release2-build.log: BUILD SUCCESSFUL, all four tasks executed |
| DONE | Mixins | completion-mixin-full.log: 10 mixins, 1 Accessor, 0 Invokers, 0 problems; includes NeoForge default-interface methods |
| DONE | Final binary identity | release2-binary-parity.log: all classes, game resources and nested jars identical to tested fixed build; only mod version metadata differs; QA classes absent |
| DONE | Libraries | release2-bundle.json: four real nested libraries, duplicate-class/ZIP checks, service-provider resolution, metadata, license/NOTICE checks; no repackaging |
| DONE | Natural generation | Live biome bindings: 18 features in 23 biomes. Nine naturally generated forest chunks contain 69 Fruits blocks on dedicated server and 73 on the separate client world |
| DONE | All tree definitions | 26 normal/wild configured trees actually placed |
| DONE | Growth/harvest/regrowth | Three bushes, twelve passable fruit leaves, natural peach random ticks, pineapple; hamimelon stem → fruit → harvest → reattachment; durian budding → hanging flower → ripening/falling fruit and manual ripe-fruit harvest |
| DONE | Food | Actual consumption of 107 edible items, nutrition/counts and guaranteed effects; both BaseCakeBlock types consumed through all portions; four pineapple-rice servings obtained with bowls |
| DONE | Crafting | 144 recipes: real CraftingMenu output slot, taking result, ingredient consumption, empty-input rejection; component-bearing potion inputs retained |
| DONE | Cooking | 45 real heated FD cooking-pot recipes, actual ticking, input/container consumption and output checks |
| DONE | Cutting | Six actual FD cutting-board processing paths, output item entities, input consumption, missing-tool rejection and damageable-tool wear |
| DONE | Effects | Removal/immunity, appetizing, lozenge duration, healing, astringent friction, digesting saturation, alienating, rage targeting, disgusted breeding prevention, cycling XP/orbs and safe chorus teleport |
| DONE | Movement | Actual arrow ticks: normal arrow stops at leaves; leaf-piercing arrow crosses leaves and stops at stone. Actual boat ground-friction method changes for a passenger with Sliding |
| DONE | Client effects | Shrinking/restoration; suspicious-sand animation hook produces zero particles without effect and four with Suspicious Smell |
| DONE | Client models | All 274 Fruits item models resolve to nonempty render states. Durian helmet slot/aura and atlas fix covered; no claim of exhaustive visual approval |
| DONE | EMI | All 133 cauldron recipes match typed input/output items, quantities and components; no duplicate category IDs |
| DONE | Components | NBT and stream round trips for all 22 fruits, custom names and mixed fruit data |
| DONE | Final release multiplayer | network-release2-server/client/rcon logs: dedicated server 3242 assertions, zero failures; real client receives custom-name/mixed-fruit stack, consumes one serving, preserves components and receives one bottle; server saves and stops cleanly |
| DONE | Final persisted inventory | network-release2-saved-inventory.log: actual server player NBT contains two apple jams, APPLE/PEAR components, custom name and one glass bottle |
| DONE | Save/load | Repeated existing-world starts and clean dimension saves; previous real multiplayer saved player NBT retains jam components/count and glass-bottle remainder |
| DONE | FD integration | Real cooking-pot, cutting-board and feast APIs exercised against target FD jar |

Dedicated gameplay-final15.log and Xvfb completion-client-17.log both end with **3242 counted assertions, zero failures**, plus the advanced scenario assertions. The client exits normally and saves its world. Tests use disposable worlds; they are not shipped in the release jar.

## Integration boundary and remaining limitations

- **QA — MineColonies Fruits worker adapter:** four disabled adapter classes compile against the real API but remain disabled. Autonomous colonist harvesting/resource requests were not tested. This is not a supported enabled feature of this Fruits release and is not covered by the standalone acceptance result.
- Existing Compatibility EMI teaching tests from the previous extended pack remain recorded in qa/BASELINE_NO_CREATE_20261021.md: water/lava actions, packets, ghost slots, data preservation and 97 unique categories. The new release does not change that integration code.
- Xvfb uses software rendering. Item-model resolution and client effect tests do not certify every texture/animation on a real GPU.
- Natural generation is a smoke sample, not statistical certification of biome frequencies. Multiplayer is a controlled functional test, not a long-duration/many-player load test.
- Earlier extended-pack findings remain external: Domum/MineColonies material models, optional Farlanders fake-loot resources in EMI Compendium and a CPE overwrite warning. This report does not declare the whole modpack free of errors.
- **WAIT_DEPENDENCY:** disabled BotanyPots, Cuisine Delight and Thirst integrations lack verified target APIs/jars.
- **WAIT_OFFICIAL_CREATE:** optional Create integrations only; see CREATE_OFFICIAL_INTEGRATION_TODO.md. No unfinished Create was used or modified.

## Reproduction and historical failures

See qa/README.md. FRUITS_JAR can select the exact production jar when compiling the opt-in probe. Runtime logs and separate test jars remain under ignored port-logs/ and build/.

The original baseline report is preserved in qa/BASELINE_NO_CREATE_20261021.md. Later fixture corrections: default durian settings immediately release the fruit (not a persistent ripe stage); its falling entity is observed through EntityJoinLevelEvent to avoid relying on chunk entity-tracking timing; there are two custom BaseCakeBlock classes. Initial failures and the genuine Shrinking failure remain in their original logs.

Upstream rechecked on 2026-10-21: 1.21 remains f9ec48a2e05399495e8b7a34fe35bd1861b2446b; no 26.1/26.1.2 heads.

The multiplayer runner terminates its client after the consumption marker and server save; the trailing OpenAL broken-pipe message belongs to that teardown. The separate integrated-client acceptance run exits normally. No long-duration load-test claim is made.
