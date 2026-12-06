#!/usr/bin/env python3
"""Owns disposable databases and loopback servers; preserves the application database.
Requires running Compose PostgreSQL, built backend JAR, Java17, Python3, Node.
The recovery exercise briefly restarts the existing PostgreSQL container.
"""
from pathlib import Path
import subprocess,os,time,json,urllib.request,urllib.error,uuid,hashlib,shutil,tempfile
ROOT=Path(__file__).resolve().parents[1]
COMPOSE=['docker-compose','-f',str(ROOT/'compose.yaml')]
JAVA=os.environ.get('JAVA17_HOME',os.environ.get('JAVA_HOME',''))
JAVA=str(Path(JAVA)/'bin/java') if JAVA else 'java'
name='sep_qa_'+uuid.uuid4().hex[:12]; restored=name+'_restore'
work=Path(tempfile.mkdtemp(prefix='sep-qa-'))
jar=work/'backend.jar'; shutil.copy2(ROOT/'backend/target/cityreports-backend-0.0.1-SNAPSHOT.jar',jar)
processes=[]; handles=[]; created=[]
evidence_date=os.environ.get('QA_EVIDENCE_DATE',time.strftime('%Y-%m-%d'))
def cmd(args,**kw): return subprocess.run(args,check=True,capture_output=True,**kw).stdout
def sql(database,statement): return cmd(COMPOSE+['exec','-T','postgres','psql','-U','cityreports','-d',database,'-v','ON_ERROR_STOP=1','-Atc',statement]).decode().strip()
def wait_db():
    for _ in range(40):
        try: sql('cityreports','SELECT 1'); return
        except subprocess.CalledProcessError: time.sleep(.5)
    raise RuntimeError('PostgreSQL did not become ready')
def http(path,port=8081,data=None):
    try:
        request=urllib.request.Request('http://127.0.0.1:'+str(port)+path, data=json.dumps(data).encode() if data is not None else None, headers={'Content-Type':'application/json'})
        with urllib.request.urlopen(request,timeout=15) as response: return response.status,response.read()
    except urllib.error.HTTPError as error: return error.code,error.read()
def start(database,port):
    log=open(work/(database+'.log'),'ab'); handles.append(log)
    env={**os.environ,'DB_URL':'jdbc:postgresql://127.0.0.1:5432/'+database}
    p=subprocess.Popen([JAVA,'-jar',str(jar),'--server.port='+str(port)],stdout=log,stderr=subprocess.STDOUT,env=env); processes.append(p)
    for _ in range(60):
        if p.poll() is not None: raise RuntimeError('QA backend failed; see '+str(work))
        try:
            if http('/api/reports',port)[0]==200: return p
        except OSError: pass
        time.sleep(.5)
    raise RuntimeError('QA startup timeout')
def stop(p): p.terminate(); p.wait(timeout=15); processes.remove(p)
def snapshot(port=8081):
    status,body=http('/api/reports',port); assert status==200
    reports=json.loads(body); photos={}
    for r in reports:
        if r['photoUrl']:
            status,data=http(r['photoUrl'],port); assert status==200
            photos[str(r['id'])]=hashlib.sha256(data).hexdigest()
    ledger=json.loads(sql(restored if port==8082 else name, "SELECT COALESCE(json_agg(r ORDER BY report_id),'[]') FROM report_reservation r"))
    return {'reports':reports,'photos':photos,'reservations':ledger}
result={'date':time.strftime('%Y-%m-%dT%H:%M:%S%z'),'revision':cmd(['git','rev-parse','HEAD'],cwd=ROOT).decode().strip()}
try:
    for database in [name,restored]: sql('cityreports','CREATE DATABASE '+database); created.append(database)
    p=start(name,8081)
    print('Running bounded HTTP QA on disposable database '+name,flush=True)
    env={**os.environ,'QA_DISPOSABLE':'yes','QA_BASE_URL':'http://127.0.0.1:8081','QA_OUTPUT':str(ROOT/('docs/evidence/'+evidence_date+'-qa-http.json')),'QA_JAVA_PID':str(p.pid)}
    subprocess.run(['node',str(ROOT/'scripts/qa-http.mjs')],env=env,check=True)
    reservation={'clientRequestId':str(uuid.uuid4())}
    status,body=http('/api/report-reservations',data=reservation); assert status==200
    reserved=json.loads(body)['id']; assert http('/api/report-status/'+str(reserved))[0]==404
    before=snapshot(); stop(p); p=start(name,8081); assert snapshot()==before
    assert json.loads(http('/api/report-reservations',data=reservation)[1])['id']==reserved
    result['reservationRestart']='same unsubmitted ID after backend restart'
    result['backendRestart']='all fields/IDs/photo hashes match'
    try:
        cmd(COMPOSE+['stop','postgres'])
        status,body=http('/api/reports'); assert status==503,(status,body)
        assert json.loads(body)['code']=='DATABASE_UNAVAILABLE'; result['databaseOutage']=503
    finally: cmd(COMPOSE+['start','postgres']); wait_db()
    for _ in range(20):
        if http('/api/reports')[0]==200: break
        time.sleep(.25)
    assert snapshot()==before; result['databaseRestart']='all fields/IDs/photo hashes match'
    dump=cmd(COMPOSE+['exec','-T','postgres','pg_dump','-U','cityreports','-d',name,'--no-owner','--no-privileges'])
    cmd(COMPOSE+['exec','-T','postgres','psql','-U','cityreports','-d',restored,'-v','ON_ERROR_STOP=1'],input=dump)
    restored_process=start(restored,8082); assert snapshot(8082)==before
    assert json.loads(http('/api/report-reservations',8082,reservation)[1])['id']==reserved
    result['reservationRestore']='all ledger rows match; same unsubmitted ID after restore'
    result['backupRestore']={'reports':len(before['reports']),'photoHashes':before['photos'],'dumpBytes':len(dump),'comparison':'all fields and image hashes match in a separate restored database'}
    (ROOT/('docs/evidence/'+evidence_date+'-qa-recovery.json')).write_text(json.dumps(result,indent=2)+'\n')
    print('Recovery/backup/restore passed',flush=True)
finally:
    for p in processes:
        p.terminate()
        try: p.wait(timeout=15)
        except subprocess.TimeoutExpired: p.kill(); p.wait()
    for handle in handles: handle.close()
    wait_db()
    for database in reversed(created): sql('cityreports','DROP DATABASE '+database+' WITH (FORCE)')
    print('Only owned QA databases removed. Logs retained at '+str(work),flush=True)
