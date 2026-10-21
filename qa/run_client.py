#!/usr/bin/env python3
"""Run the opt-in client acceptance probe on a disposable existing world."""
import argparse,os,re,signal,subprocess
from pathlib import Path
p=argparse.ArgumentParser()
for name in ("host","runtime","minecolonies-jar","run-root","log"):
 p.add_argument("--"+name,type=Path,required=True)
p.add_argument("--world",required=True)
a=p.parse_args()
assert (a.run_root/"client/saves"/a.world/"level.dat").is_file(),"Existing disposable world required"
a.log.parent.mkdir(parents=True,exist_ok=True)
init=a.log.with_suffix(".init.gradle")
root=str(a.run_root.resolve()).replace("\\","\\\\").replace("'","\\'")
with init.open("x") as f:
 f.write("gradle.projectsEvaluated { rootProject.runs.configureEach { workingDirectory file('"+root+"/' + name); jvmArguments.addAll('-Xmx2200m', '-Dfruits.qa.skipNetwork=true', '-Dfruits.qa.completion=true') } }\n")
cmd=["xvfb-run","-a","-s","-screen 0 1280x720x24","./gradlew","runClient","--no-daemon","--console=plain","-I",str(init.resolve()),"-PminecoloniesJar="+str(a.minecolonies_jar.resolve()),"-PqaRuntimeDir="+str(a.runtime.resolve()),"-PqaWorld="+a.world]
with a.log.open("x") as out:
 child=subprocess.Popen(cmd,cwd=a.host,env=dict(os.environ,JAVA_HOME="/usr/lib/jvm/java-25-openjdk-amd64"),stdout=out,stderr=subprocess.STDOUT,start_new_session=True)
try:
 assert child.wait(timeout=480)==0,"Client failed; inspect log"
 text=a.log.read_text(errors="replace")
 for marker in ("CLIENT_EMI_PASS","CLIENT_ITEM_MODELS_PASS","CLIENT_EFFECTS_PASS","CLIENT_COMPLETION_PASS"):
  assert "FRUITS_QA "+marker in text,"Missing "+marker
 assert re.search(r"FRUITS_QA SUMMARY checks=\d+ failures=0",text),"Server gameplay suite did not pass"
 assert "All dimensions are saved" in text,"Integrated world save missing"
 print("Client acceptance passed (Xvfb software rendering)")
finally:
 if child.poll() is None:
  os.killpg(child.pid,signal.SIGTERM)
  try:child.wait(timeout=20)
  except subprocess.TimeoutExpired:os.killpg(child.pid,signal.SIGKILL)
