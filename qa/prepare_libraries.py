#!/usr/bin/env python3
"""Extract only the real libraries used by Fruits; never modify the source jars."""
import argparse
import hashlib
from pathlib import Path
import shutil
import zipfile

parser = argparse.ArgumentParser()
parser.add_argument("l2library", type=Path, help="Original L2Library 26.1.2.1+2 jar")
parser.add_argument("l2harvester", type=Path, help="Built 26.1.2 L2Harvester jar with concrete Client datagen event")
parser.add_argument("--output", type=Path, default=Path(__file__).resolve().parents[1] / "port-bundle")
args = parser.parse_args()
names = ["Registrate-MC26.1-1.5.7.jar", "l2core-26.1.2.0+20.jar", "l2serial-26.1.0.9.jar"]
# Read all inputs first so a missing member cannot leave a partial output set.
with zipfile.ZipFile(args.l2library) as archive:
    payloads = {name: archive.read("META-INF/jarjar/" + name) for name in names}
with zipfile.ZipFile(args.l2harvester) as archive:
    assert "dev/xkmc/l2harvester/api/HarvestableBlock.class" in archive.namelist(), "Not L2Harvester"
payloads["l2harvester-3.0.0-26.1.2-port.1.jar"] = args.l2harvester.read_bytes()
args.output.mkdir(parents=True, exist_ok=True)
checksums = []
for name, data in payloads.items():
    (args.output / name).write_bytes(data)
    checksums.append(hashlib.sha256(data).hexdigest() + "  " + name)
(args.output / "SHA256SUMS").write_text("\n".join(checksums) + "\n")
print("Prepared four libraries in", args.output)
