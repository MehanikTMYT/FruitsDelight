#!/usr/bin/env python3
from pathlib import Path
import os,subprocess,sys
p=Path(__file__).resolve().parents[1]
cp=Path(os.environ.get("PLATFORM_CLASSPATH",str(p.parent/"compat-emi-fluid-fd/qa/logs/classpath.txt"))).read_text().splitlines()
cp = [x for x in cp if not any(part in x for part in ("/com/simibubi/", "/net/createmod/", "/dev/engine-room/", "/com/tterrag/"))]
cp += [str(x) for x in (p/"port-bundle").glob("*.jar")]
version=next(line.split("=",1)[1].strip() for line in (p/"gradle.properties").read_text().splitlines() if line.startswith("mod_version="))
cp += [str(p/"runs/qa-nocreate/farmersdelight.jar"),os.environ.get("FRUITS_JAR",str(p/"build/libs"/("fruitsdelight-"+version+".jar")))]
out=p/"build/qa-classes";out.mkdir(parents=True,exist_ok=True)
result=subprocess.run(["/usr/lib/jvm/java-25-openjdk-amd64/bin/javac","-cp",":".join(cp),"-d",str(out),*[str(f) for f in (p/"src/qa/java").rglob("*.java")]],check=False)
if result.returncode: sys.exit(result.returncode)
subprocess.run(["/usr/lib/jvm/java-25-openjdk-amd64/bin/jar","--create","--file",str(p/"build"/(sys.argv[1] if len(sys.argv)>1 else "fruits-runtime-qa.jar")),"-C",str(out),".","-C",str(p/"src/qa/resources"),"."],check=True)
