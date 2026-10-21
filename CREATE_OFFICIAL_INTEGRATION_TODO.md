# WAIT_OFFICIAL_CREATE

The unfinished local Create port is excluded from all new Fruits Delight QA. Do not fix or compare against it. Independent functionality remains eligible for release after its own QA.

| Project | Deferred optional feature | Checks after official release |
| --- | --- | --- |
| Fruits Delight | Create mixing, filling, emptying and cutting recipes; harvester interoperability | Compile against official API; regenerate recipes; verify fluid types, components, amounts, yields and heat; client recipe display; actual machine processing |
| MineColonies Compatibility | Create-dependent modules, including stock keeper | Safe conditional registration, resource requests and teaching with Create present and absent; no duplicate EMI categories |
| Regrowth | Mechanical saw adapter | Harvest and replant behavior with official saw; unchanged independent regrowth |
| Staaaaaaaaaaaack | Mixed Aggregation interoperability with Create | Repeat previous tests without changing Mixed Aggregation for the temporary fork |

Agree the exact official Minecraft 26.1.2 / NeoForge version, Java 25, Registrate, Catnip, Ponder and Flywheel requirements before enabling any of these checks. Resolve shared nested libraries using official metadata.

Review Fruits `FruitCreateRecipes` and its template-output helpers against the official API. Remove only adapters made obsolete by that API, retaining original recipe semantics. Keep current optional integration source and generated recipes; the absence of Create must not load its classes or enable its recipes.

Optimization Compendium independent optimizations and non-Create Compatibility modules are not blocked by this list. No global roadmap or another agent's working tree was changed by this document.
