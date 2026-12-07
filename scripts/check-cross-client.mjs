// Run after Android creates reports starting with 'QA cross-client:'.
// Only explicitly supplied IDs with that prefix are edited/deleted.
import { formatId } from '../web/src/report.js';
import { chromium } from '../web/node_modules/playwright/index.mjs';
import { strict as assert } from 'node:assert';
import { writeFileSync } from 'node:fs';
const ids=process.argv.slice(2).map(Number);
assert(ids.length && ids.every(id=>Number.isSafeInteger(id)&&id>0),'Supply Android-created QA report IDs.');
const browser=await chromium.launch({executablePath:process.env.PLAYWRIGHT_CHROMIUM_EXECUTABLE_PATH || (process.platform==='darwin'?'/Applications/Google Chrome.app/Contents/MacOS/Google Chrome':undefined)});
const context=await browser.newContext({baseURL:'http://127.0.0.1:5173',viewport:{width:1440,height:1100}});
const page=await context.newPage(), results=[];
try {
 for(const id of ids) {
  const path='/api/reports/'+id, original=await (await context.request.get(path)).json();
  assert(original.description.startsWith('QA cross-client:'),'Refusing to modify non-QA report');
  await page.goto('/'); await page.getByRole('link',{name:new RegExp('Meldung '+formatId(id)+':')}).click();
  await page.getByRole('heading',{name:'Meldung '+formatId(id),exact:true}).waitFor();
  if(original.photoUrl) { await page.getByAltText('Foto zur Meldung').waitFor(); assert((await context.request.get(original.photoUrl)).ok()); }
  await page.screenshot({path:'docs/evidence/2026-12-07-cross-client-'+id+'.png',fullPage:true});
  await page.getByRole('button',{name:'Bearbeiten',exact:true}).click();
  await page.getByLabel('Beschreibung',{exact:true}).fill('QA cross-client: Beschreibung durch Sachbearbeitung korrigiert.');
  await page.getByLabel('Kategorie',{exact:true}).selectOption('POLLUTION');
  await page.getByLabel('Status',{exact:true}).selectOption('IN_PROGRESS');
  await page.getByRole('button',{name:'Speichern',exact:true}).click();
  await page.getByRole('status').filter({hasText:'Änderungen gespeichert.'}).waitFor();
  await page.getByRole('button',{name:'Bearbeiten',exact:true}).click();
  await page.getByLabel('Status',{exact:true}).selectOption('RESOLVED');
  await page.getByRole('button',{name:'Speichern',exact:true}).click();
  await page.getByRole('status').filter({hasText:'Änderungen gespeichert.'}).waitFor();
  const edited=await (await context.request.get(path)).json(); assert.equal(edited.status,'RESOLVED'); assert.equal(edited.category,'POLLUTION');
  await page.getByRole('button',{name:'Meldung löschen',exact:true}).click();
  await page.getByRole('dialog').getByRole('button',{name:'Abbrechen'}).click(); assert((await context.request.get(path)).ok());
  await page.getByRole('button',{name:'Meldung löschen',exact:true}).click();
  await page.getByRole('dialog').getByRole('button',{name:'Meldung löschen',exact:true}).click();
  await page.getByText('Die Meldung ist nicht mehr in der Übersicht vorhanden.').waitFor(); assert.equal((await context.request.get(path)).status(),404);
  if(original.photoUrl) assert.equal((await context.request.get(original.photoUrl)).status(),404);
  results.push({id,photo:!!original.photoUrl,source:'Android UI submission',webReadEditResolveCancelDelete:true,reportAndPhotoGone:true});
 }
 writeFileSync('docs/evidence/2026-12-07-cross-client-'+ids.join('-')+'.json',JSON.stringify({date:new Date().toISOString(),results},null,2)+'\n');
 console.log(results);
} finally { await browser.close(); }
