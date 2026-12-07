// Archive committed application source; optional Python tools have export-ignore attributes.
import assert from 'node:assert/strict';
import { execFileSync } from 'node:child_process';
import { createHash } from 'node:crypto';
import { mkdirSync, readFileSync, writeFileSync } from 'node:fs';
import { dirname, join, resolve } from 'node:path';
import { fileURLToPath } from 'node:url';

const root = resolve(dirname(fileURLToPath(import.meta.url)), '..');
const run = (command, args) => execFileSync(command, args, { cwd: root, encoding: 'utf8' }).trim();
assert.equal(run('git', ['status', '--porcelain']), '', 'Commit the intended source state before packaging.');
const revision = run('git', ['rev-parse', 'HEAD']);
const directory = join(root, '.run', 'submission');
mkdirSync(directory, { recursive: true });
const archive = join(directory, 'city-reports-' + revision.slice(0, 12) + '.zip');
run('git', ['archive', '--format=zip', '--prefix=city-reports/', '--output=' + archive, revision]);
run('unzip', ['-tq', archive]);
const entries = run('unzip', ['-Z1', archive]).split('\n');
assert(!entries.some((entry) => /\.py[cw]?$/.test(entry)), 'Unexpected Python file in submission.');
assert(!entries.some((entry) => /\/(node_modules|\.git|\.run|build|target)\//.test(entry)), 'Unexpected generated/private content in submission.');
const required = [
  'STARTUP.md', 'SUBMISSION.md', 'compose.yaml',
  'backend/mvnw', 'backend/pom.xml', 'backend/.mvn/wrapper/maven-wrapper.properties',
  'backend/src/main/java/de/hwg/sep/cityreports/CityReportsApplication.java',
  'backend/src/main/resources/db/migration/V1__report_contract.sql',
  'backend/src/main/resources/db/migration/V2__reservations_and_categories.sql',
  'android/gradlew', 'android/gradle/wrapper/gradle-wrapper.jar',
  'android/gradle/wrapper/gradle-wrapper.properties', 'android/app/build.gradle.kts',
  'android/app/src/main/java/de/hwg/sep/cityreports/MainActivity.java',
  'android/app/src/main/res/layout/activity_main.xml',
  'web/package.json', 'web/package-lock.json', 'web/src/App.jsx', 'web/vite.config.js',
];
for (const path of required) assert(entries.includes('city-reports/' + path), 'Missing required source: ' + path);
const sha256 = createHash('sha256').update(readFileSync(archive)).digest('hex');
const manifest = {
  revision, archive, sha256, entries: entries.length, pythonFiles: 0,
  excludedHelpers: ['scripts/dev.py', 'scripts/demo-data.py', 'scripts/qa-recovery.py'],
  checked: 'ZIP integrity, required build/source files, no Python or generated/private directories',
};
writeFileSync(archive + '.json', JSON.stringify(manifest, null, 2) + '\n');
console.log(JSON.stringify(manifest, null, 2));
