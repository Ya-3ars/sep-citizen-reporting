// Loopback-only bounded QA. Caller supplies a disposable QA database/server.
import assert from 'node:assert/strict';
import { randomUUID, createHash } from 'node:crypto';
import { createServer } from 'node:http';
import { execFileSync } from 'node:child_process';
import { writeFileSync } from 'node:fs';
const base = process.env.QA_BASE_URL || 'http://127.0.0.1:8081';
assert.equal(new URL(base).hostname, '127.0.0.1');
assert.equal(process.env.QA_DISPOSABLE, 'yes', 'Run via qa-recovery.py so the database is isolated.');
const output = process.env.QA_OUTPUT || '/tmp/sep-qa-http.json';
const image = Buffer.from('iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+jRZkAAAAASUVORK5CYII=', 'base64');
const sample = () => ({ clientRequestId: randomUUID(), description: 'QA synthetic report', category: 'DEFECT', latitude: 49.4774, longitude: 8.4452 });
function multipart(value, bytes, mime='image/png', filename='test.png') {
  const form = new FormData(); form.set('report', new Blob([JSON.stringify(value)], { type: 'application/json' }));
  if (bytes) form.set('photo', new Blob([bytes], { type: mime }), filename); return form;
}
const post = (value, bytes, mime, filename) => fetch(base+'/api/reports', { method: 'POST', body: multipart(value,bytes,mime,filename), signal: AbortSignal.timeout(15000) });
const list = async () => { const r=await fetch(base+'/api/reports'); assert.equal(r.status,200); return r.json(); };
const result = { date: new Date().toISOString(), node: process.version, base, seed: 42, checks: {}, load: [] };
let seed=42; function random() { seed=(Math.imul(seed,1664525)+1013904223)>>>0; return seed/4294967296; }
const before = (await list()).length; let valid=0,invalid=0;
for(let i=0;i<100;i++) {
  const input=sample(); const kind=Math.floor(random()*8); let expected=201;
  if(kind===0) input.description='';
  if(kind===1) input.latitude=90.000001;
  if(kind===2) input.category='PARKING';
  if(kind===3) input.description='x'.repeat(2001);
  if(kind===4) { input.latitude=0; input.longitude=0; }
  if(kind===5) input.description='😀'.repeat(1000);
  if(kind===6) { input.latitude=-90; input.longitude=180; }
  if(kind<4) expected=400;
  const response=await post(input); assert.equal(response.status,expected,'seed42 case '+i);
  if(expected===201) valid++; else { invalid++; assert.equal((await response.json()).code,'VALIDATION_ERROR'); }
}
assert.equal((await list()).length,before+valid); result.checks.fuzz={cases:100,valid,invalid,countsCorrect:true};
const hostile=sample(); hostile.description="' OR 1=1; DROP TABLE report; -- <script>alert(1)</script>";
let response=await post(hostile,image,'image/png','../../outside.png'); assert.equal(response.status,201);
const stored=await response.json(); assert.equal(stored.description,hostile.description);
const bytes=Buffer.from(await (await fetch(base+stored.photoUrl)).arrayBuffer()); assert.deepEqual(bytes,image);
assert.equal((await post(sample(),image,'image/jpeg')).status,415);
assert.equal((await post(sample(),Buffer.from('not an image'))).status,400);
assert.equal((await post(sample(),Buffer.alloc(5242881))).status,413);
assert.equal((await post({...sample(),status:'RESOLVED'})).status,400);
for(const id of ['-1','abc','0']) assert.equal((await fetch(base+'/api/reports/'+id)).status,400);
result.checks.security={sqlAndHtmlStoredLiterally:true,pathFilenameIgnored:true,mimeMismatch:415,corruptImage:400,httpByteLimit:413,unknownFields:400,invalidIds:400};
const original=sample();
const proxy=createServer(async (req,res) => {
  const chunks=[]; for await(const chunk of req) chunks.push(chunk);
  const upstream=await fetch(base+req.url,{method:req.method,headers:{'Content-Type':req.headers['content-type']},body:Buffer.concat(chunks)});
  await upstream.arrayBuffer(); res.destroy(); // Commit completed, deliberately lose its response.
});
await new Promise(resolve=>proxy.listen(0,'127.0.0.1',resolve));
try { await assert.rejects(fetch('http://127.0.0.1:'+proxy.address().port+'/api/reports',{method:'POST',body:multipart(original,image)})); }
finally { await new Promise(resolve=>proxy.close(resolve)); }
response=await post(original,image); assert.equal(response.status,200); const replay=await response.json();
assert.equal((await post({...original,description:'different'},image)).status,409);
result.checks.lostResponse={retryStatus:200,id:replay.id,imageHash:createHash('sha256').update(image).digest('hex')};
const resources=[]; let monitor;
if(process.env.QA_JAVA_PID) monitor=setInterval(()=>{
  try { const [cpu,rss]=execFileSync('ps',['-p',process.env.QA_JAVA_PID,'-o','%cpu=,rss='],{encoding:'utf8'}).trim().split(/\s+/).map(Number); resources.push({cpu,rssKiB:rss}); } catch { /* process may have ended */ }
},1000);
try {
  for(const concurrency of [5,10,20]) {
    const duration=Number(process.env.QA_STAGE_SECONDS || 30), start=performance.now(), latencies=[];
    let requests=0,errors=0,created=0,reserved=0; const initial=(await list()).length;
    await Promise.all(Array.from({length:concurrency},async () => {
      while(performance.now()-start<duration*1000) {
        const write=random()<.1 && reserved<200; if(write) reserved++;
        const begin=performance.now();
        try {
          const res=write ? await post(sample()) : await fetch(base+'/api/reports',{signal:AbortSignal.timeout(15000)});
          await res.arrayBuffer(); if(res.status!==(write?201:200)) errors++; else if(write) created++;
        } catch { errors++; }
        latencies.push(performance.now()-begin); requests++; await new Promise(resolve=>setTimeout(resolve,150));
      }
    }));
    latencies.sort((a,b)=>a-b); assert.equal((await list()).length,initial+created); assert.equal(errors,0);
    const stage={concurrency,seconds:duration,requests,created,errors,requestsPerSecond:requests/((performance.now()-start)/1000),p50ms:latencies[Math.floor(latencies.length*.5)],p95ms:latencies[Math.floor(latencies.length*.95)],countCorrect:true};
    result.load.push(stage); console.log(JSON.stringify(stage));
  }
} finally { if(monitor) clearInterval(monitor); }
result.resources={samples:resources.length,maxCpuPercent:Math.max(0,...resources.map(r=>r.cpu)),maxRssKiB:Math.max(0,...resources.map(r=>r.rssKiB)),measurement:'ps process CPU percentage and resident memory sampled each second; CPU is OS-reported process average'};
result.checks.recoveryAfterLoad=(await list()).length;
writeFileSync(output,JSON.stringify(result,null,2)+'\n'); console.log('QA HTTP checks passed; '+output);
