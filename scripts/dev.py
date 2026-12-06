#!/usr/bin/env python3
"""Start the local demo without resetting PostgreSQL or removing its volume."""
from pathlib import Path
import os,shutil,socket,subprocess,sys,time,urllib.request
ROOT=Path(__file__).resolve().parents[1]
def run(command,**kwargs): subprocess.run(command,check=True,**kwargs)
def java17():
    home=os.environ.get('JAVA17_HOME')
    if not home and sys.platform=='darwin': home=subprocess.check_output(['/usr/libexec/java_home','-v','17'],text=True).strip()
    java=str(Path(home)/'bin/java') if home else shutil.which('java')
    if not java: raise SystemExit('Install JDK 17 or set JAVA17_HOME.')
    version=subprocess.run([java,'-version'],capture_output=True,text=True).stderr
    if 'version "17.' not in version: raise SystemExit('Backend requires JDK 17; set JAVA17_HOME.')
    return java,str(Path(java).resolve().parents[1])
def ready(url,process):
    for _ in range(80):
        if process.poll() is not None: raise RuntimeError('A service exited. Inspect .run/*.log.')
        try:
            with urllib.request.urlopen(url,timeout=2) as response:
                if response.status==200: return
        except OSError: pass
        time.sleep(.25)
    raise RuntimeError('Startup timed out. Inspect .run/*.log.')
for port in [8080,5173]:
    with socket.socket() as probe:
        try: probe.bind(('127.0.0.1',port))
        except OSError: raise SystemExit('Port '+str(port)+' is already in use. Stop that service first; this script never kills existing processes.')
java,home=java17()
compose=['docker','compose'] if subprocess.run(['docker','compose','version'],capture_output=True).returncode==0 else ['docker-compose']
run(compose+['-f',str(ROOT/'compose.yaml'),'up','-d','--wait','postgres'],cwd=ROOT)
if '--no-build' not in sys.argv:
    run([str(ROOT/'backend/mvnw'),'-q','-DskipTests','package'],cwd=ROOT/'backend',env={**os.environ,'JAVA_HOME':home})
    run(['npm','ci'],cwd=ROOT/'web')
logs=ROOT/'.run'; logs.mkdir(exist_ok=True)
processes=[]; handles=[]
try:
    for name,command,cwd in [
        ('backend',[java,'-jar',str(ROOT/'backend/target/cityreports-backend-0.0.1-SNAPSHOT.jar')],ROOT),
        ('web',['node','node_modules/vite/bin/vite.js','--host','127.0.0.1','--port','5173','--strictPort'],ROOT/'web')]:
        handle=open(logs/(name+'.log'),'w'); handles.append(handle)
        process=subprocess.Popen(command,cwd=cwd,stdout=handle,stderr=subprocess.STDOUT); processes.append(process)
        ready('http://127.0.0.1:'+('8080/api/reports' if name=='backend' else '5173'),process)
    print('Staff website: http://127.0.0.1:5173\nAPI: http://127.0.0.1:8080/api/reports\nLogs: .run/\nFor Android follow docs/demo.md. Ctrl+C stops these two services; PostgreSQL and its data remain.',flush=True)
    while all(p.poll() is None for p in processes): time.sleep(1)
except KeyboardInterrupt: pass
finally:
    for p in processes:
        if p.poll() is None: p.terminate()
    for p in processes:
        try: p.wait(timeout=15)
        except subprocess.TimeoutExpired: p.kill(); p.wait()
    for handle in handles: handle.close()
