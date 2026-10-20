#!/usr/bin/env python3
"""Check regenerated recipe identity and FD/Create parity against original 1.2.14."""
import io
import json
from pathlib import Path
import subprocess
import tarfile

ROOT = Path(__file__).resolve().parents[1]
PREFIX = "src/generated/resources/"
BASE = "f9ec48a2e05399495e8b7a34fe35bd1861b2446b"
archive = subprocess.check_output(["git", "archive", BASE, PREFIX], cwd=ROOT)
with tarfile.open(fileobj=io.BytesIO(archive)) as tar:
    original = {m.name[len(PREFIX):]: json.load(tar.extractfile(m))
                for m in tar if m.isfile() and m.name.endswith(".json")}
resources = ROOT / PREFIX
current = {str(p.relative_to(resources)): json.loads(p.read_text())
           for p in resources.rglob("*.json")}


def normalize(value):
    if isinstance(value, list):
        return [normalize(entry) for entry in value]
    if not isinstance(value, dict):
        return value
    # 1.21 Ingredient and FD ChanceResult wrappers became direct values.
    if value.get("type") == "fluid_stack":
        return {"amount": value["amount"], "ingredient": value["fluid"]}
    if isinstance(value.get("item"), dict) and set(value) <= {"item", "count", "chance"}:
        return normalize({**value["item"], **{key: entry for key, entry in value.items() if key != "item"}})
    if set(value) == {"item"}:
        return normalize(value["item"])
    if set(value) == {"tag"}:
        return "#" + value["tag"]
    return {key: normalize(entry) for key, entry in value.items()
            if not (key == "count" and entry == 1)}

recipes = {key for key in original if "/recipe/" in key}
blocked = {key for key in recipes if original[key].get("type") == "botanypots:crop"}
for key in blocked | {key for key in original if "/cuisinedelight_config/" in key}:
    assert json.loads((ROOT / "src/disabled/resources" / key).read_text()) == original[key], f"Lost archived recipe: {key}"
missing = sorted(recipes - blocked - current.keys())
assert not missing, f"Missing original recipe IDs: {missing}"
checked = 0
for key in sorted(recipes - blocked):
    assert original[key].get("type") == current[key].get("type"), f"Changed recipe type: {key}"
    if original[key].get("type", "").startswith(("farmersdelight:", "create:")):
        assert normalize(original[key]) == normalize(current[key]), f"Changed FD/Create recipe: {key}"
        checked += 1
for name in ("durian_flesh", "fig_pudding_slice"):
    assert f"data/fruitsdelight/recipe/cutting/{name}.json" not in current, "Duplicate cutting recipe"
items = [key for key in current if key.startswith("assets/fruitsdelight/items/")]
assert len(items) >= 274, f"Missing native item definitions: {len(items)}"
legacy_patches = [key for key, value in current.items()
                  if "/worldgen/configured_feature/" in key and value.get("type") == "minecraft:random_patch"]
assert not legacy_patches, f"Removed random_patch feature remains: {legacy_patches}"
print(f"PASS: {len(recipes) - len(blocked)} active recipe IDs retained; {len(blocked)} BotanyPots recipes archived; {checked} FD/Create recipes preserve inputs, outputs and settings")
print(f"PASS: {len(items)} native item definitions; no duplicate cutting IDs or removed random_patch features")
print("This checks resource structure and FD/Create parity, not runtime codecs or gameplay.")
