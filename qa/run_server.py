#!/usr/bin/env python3
"""Run the opt-in gameplay probe on an isolated NeoGradle server, never with Create."""
import argparse, os, re, signal, subprocess, time, zipfile, tomllib
from pathlib import Path
parser=argparse.ArgumentParser()
parser.add_argument("--host",type=Path,required=True)
parser.add_argument("--runtime",type=Path,required=True)
parser.add_argument("--minecolonies-jar",type=Path,required=True)
parser.add_argument("--run-root",type=Path,required=True)
parser.add_argument("--log",type=Path,required=True)
a=parser.parse_args()
for jar in a.runtime.glob("*.jar"):
    with zipfile.ZipFile(jar) as z:
        if "META-INF/neoforge.mods.toml" in z.namelist():
            mods=tomllib.loads(z.read("META-INF/neoforge.mods.toml").decode()).get("mods",[])
            assert all(m.get("modId")!="create" for m in mods),"Create is excluded from this QA"
properties=a.run_root/"server/server.properties"
assert properties.exists() and (a.run_root/"server/eula.txt").exists(), "Prepare isolated server configuration first"
a.log.parent.mkdir(parents=True,exist_ok=True)
init=a.log.with_suffix(".init.gradle")
path=str(a.run_root.resolve()).replace("\\","\\\\").replace("'","\\'")
with init.open("x") as f:f.write("gradle.projectsEvaluated { rootProject.runs.configureEach { workingDirectory file('"+path+"/' + name); jvmArguments.add('-Xmx1200m') } }\n")
cmd=["./gradlew","runServer","--no-daemon","--console=plain","-I",str(init.resolve()),"-PminecoloniesJar="+str(a.minecolonies_jar.resolve()),"-PqaRuntimeDir="+str(a.runtime.resolve())]
env=dict(os.environ,JAVA_HOME="/usr/lib/jvm/java-25-openjdk-amd64")
with a.log.open("x") as out:
    process=subprocess.Popen(cmd,cwd=a.host,env=env,stdout=out,stderr=subprocess.STDOUT,start_new_session=True)
try:
    end=time.monotonic()+300
    summary=None
    while process.poll() is None and time.monotonic()<end:
        summary=re.search(r"FRUITS_QA SUMMARY checks=(\d+) failures=(\d+)",a.log.read_text(errors="replace"))
        if summary:break
        time.sleep(2)
    props=dict(line.split("=",1) for line in properties.read_text().splitlines() if "=" in line and not line.startswith("#"))
    if summary:
        result=subprocess.run(["python3","/root/home/forks/.port-tools/rcon.py",props["rcon.port"],props["rcon.password"],"list","save-all flush","stop"],capture_output=True,text=True,timeout=35)
        with a.log.with_suffix(".rcon.log").open("x") as f:f.write(result.stdout+result.stderr)
        assert result.returncode==0,"RCON failed"
        assert process.wait(timeout=60)==0,"Server did not shut down cleanly"
    assert summary,"QA summary missing"
    assert summary.group(2)=="0",summary.group(0)
    assert "All dimensions are saved" in a.log.read_text(errors="replace"),"World save not confirmed"
    print(summary.group(0))
finally:
    if process.poll() is None:
        os.killpg(process.pid,signal.SIGTERM)
        try:process.wait(timeout=20)
        except subprocess.TimeoutExpired:os.killpg(process.pid,signal.SIGKILL)
