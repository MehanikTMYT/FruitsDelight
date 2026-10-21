#!/usr/bin/env python3
"""Inspect the shipped nested jars without rewriting them."""
import hashlib, io, json, sys, zipfile
from collections import defaultdict
from pathlib import Path
jar = Path(sys.argv[1])
owners = defaultdict(list)
report = {"artifact": str(jar), "sha256": hashlib.sha256(jar.read_bytes()).hexdigest(), "libraries": []}
with zipfile.ZipFile(jar) as outer:
    metadata = json.loads(outer.read("META-INF/jarjar/metadata.json"))
    assert len(metadata["jars"]) == 4
    for name in outer.namelist():
        if name.endswith(".class") and name != "module-info.class": owners[name].append("fruitsdelight")
    for entry in metadata["jars"]:
        data = outer.read(entry["path"])
        with zipfile.ZipFile(io.BytesIO(data)) as lib:
            names = lib.namelist()
            assert len(names) == len(set(names)), "Duplicate zip members"
            classes = [n for n in names if n.endswith(".class") and n != "module-info.class"]
            for name in classes: owners[name].append(entry["path"])
            services = {}
            for name in names:
                if name.startswith("META-INF/services/") and not name.endswith("/"):
                    providers = [s.split("#")[0].strip() for s in lib.read(name).decode().splitlines()]
                    providers = [s for s in providers if s]
                    for provider in providers:
                        assert provider.replace(".", "/") + ".class" in names, "Missing service provider " + provider
                    services[name] = providers
            report["libraries"].append({"metadata":entry,"sha256":hashlib.sha256(data).hexdigest(),"class_count":len(classes),"resource_count":len(names)-len(classes),"services":services,"has_manifest":"META-INF/MANIFEST.MF" in names,"mod_metadata":[n for n in names if n.endswith("mods.toml")]})
    report["license_notices"] = [n for n in outer.namelist() if n.startswith("META-INF/licenses/") and not n.endswith("/")]
    assert len(report["license_notices"]) >= 5
report["duplicate_classes"] = {k:v for k,v in owners.items() if len(v)>1}
assert not report["duplicate_classes"], report["duplicate_classes"]
print(json.dumps(report,indent=2))
