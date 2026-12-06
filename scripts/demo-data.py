#!/usr/bin/env python3
"""Add two identifiable synthetic demo reports; never reset existing data."""
from pathlib import Path
import json, struct, urllib.request, urllib.error, uuid, zlib
ROOT=Path(__file__).resolve().parents[1]
manifest=ROOT/'.run/demo-data.json'
manifest.parent.mkdir(exist_ok=True)
if manifest.exists():
    raise SystemExit('Demo data was already created; see .run/demo-data.json for IDs. Delete those reports through the staff UI, then move this manifest before seeding again.')
def chunk(kind,data):
    return struct.pack('!I',len(data))+kind+data+struct.pack('!I',zlib.crc32(kind+data)&0xffffffff)
pixels=b''.join(b'\0'+bytes([210,210,210] if y<200 else [100,100,100])*640 for y in range(400))
photo=b'\x89PNG\r\n\x1a\n'+chunk(b'IHDR',struct.pack('!IIBBBBB',640,400,8,2,0,0,0))+chunk(b'IDAT',zlib.compress(pixels))+chunk(b'IEND',b'')
reports=[]
for index,(category,description) in enumerate([('DEFECT','DEMO: Die Straßenlaterne an der Haltestelle bleibt abends dunkel. Das Bild ist ein synthetisches Testmuster.'),('POLLUTION','DEMO: Glasscherben auf dem Gehweg am Berliner Platz. Bitte entfernen.')]):
    request_id=str(uuid.uuid4())
    payload=dict(clientRequestId=request_id,description=description,category=category,latitude=49.4774+index*.0005,longitude=8.4452)
    boundary='sep-'+uuid.uuid4().hex
    body=('--'+boundary+'\r\nContent-Disposition: form-data; name="report"\r\nContent-Type: application/json\r\n\r\n').encode()+json.dumps(payload).encode()+b'\r\n'
    if index==0:
        body+=('--'+boundary+'\r\nContent-Disposition: form-data; name="photo"; filename="synthetic.png"\r\nContent-Type: image/png\r\n\r\n').encode()+photo+b'\r\n'
    body+=('--'+boundary+'--\r\n').encode()
    # Save the retry payload before sending, so even an uncertain response has a record.
    reports.append(dict(request=payload))
    manifest.write_text(json.dumps(reports,ensure_ascii=False,indent=2)+'\n')
    request=urllib.request.Request('http://127.0.0.1:8080/api/reports',data=body,headers={'Content-Type':'multipart/form-data; boundary='+boundary})
    with urllib.request.urlopen(request,timeout=30) as response:
        reports[-1]['response']=json.load(response)
    manifest.write_text(json.dumps(reports,ensure_ascii=False,indent=2)+'\n')
    print('Created demo report',reports[-1]['response']['id'])
print('IDs retained in .run/demo-data.json. Remove only these reports through the staff UI after the demo.')
