# Opt-in runtime QA

These tests are **not** in the release jar. Run only against a disposable world on NL. They place/remove blocks and trees and use a fake player. Network mode gives a real joining test player a controlled inventory. Never install this probe in a live colony/world.

1. Build Fruits normally and prepare its four real bundled libraries as described in `DEPENDENCIES.md`.
2. Put real FD and the built Fruits jar in an isolated runtime directory. The local tested baseline is `runs/qa-nocreate`. No Create jar is allowed.
3. Compile the opt-in probe with `python3 qa/build_runtime_qa.py fruits-runtime-qa-<unique-run>.jar`. `PLATFORM_CLASSPATH` can override the exact-target newline-separated classpath. The helper filters Create/Catnip/Ponder/Flywheel and uses the actual bundled library versions. Set FRUITS_JAR to the exact release artifact when it is outside build/libs.
4. Add the produced QA jar to the test runtime directory, preserving old test artifacts separately. Prepare isolated `server/server.properties` (loopback game/RCON addresses and private credentials) and `server/eula.txt` under a new run root.
5. Run `python3 qa/run_server.py --host ../compat-emi-fluid-fd --runtime <test-jars> --minecolonies-jar <target-minecolonies.jar> --run-root <isolated-runs> --log <new-log-path>`. Existing logs are never overwritten. It waits for gameplay checks, requires zero failures, saves and stops the server.

For client/dedicated-server QA use the same jars on both sides, a loopback multiplayer connection, and Xvfb. The probe verifies every cauldron EMI input/output against its typed model, unique category IDs, a server-issued stack with custom name and mixed fruit components, consumption count and bottle remainder. `-Dfruits.qa.skipNetwork=true` disables controlled inventory/consumption when combining with the Compatibility teaching-menu probe; EMI checks still run.

`qa/audit_bundle.py <fruits.jar>` records embedded metadata, services, classes, notices and hashes without repackaging anything. `qa/check_generated.py` checks original resource/recipe parity.

Evidence and limits are in `QA_NO_CREATE.md`. The historical run scripts/logs under ignored `port-logs/` retain the exact experiments, including failed test fixtures. Tests do not establish real-GPU rendering, natural biome frequency, every custom effect mechanic, or autonomous colonist farming.

## Completion suite

AdvancedFruitsQa adds natural biome generation, hamimelon/durian lifecycle, placed food, actual arrow flight and boat friction. FruitsQa also takes crafting-table results and runs actual cutting-board processing/tool wear.

ClientCompletionQa verifies all item render states, shrinking/restoration and the suspicious-sand particle hook. Run it against an existing disposable world with:

    python3 qa/run_client.py --host ../compat-emi-fluid-fd --runtime <test-jars> --minecolonies-jar <target.jar> --run-root <isolated-runs> --world <existing-world> --log <new-client-log>

The helper enables completion mode, uses Xvfb, requires client markers and a successful integrated-server suite/world save, then exits. It is not a real-GPU visual test. Never use either runner with production worlds or inventories.
