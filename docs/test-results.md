# Test execution record

This file records observed executions. Product cases await implementation.
Definitions and planned outcomes are in test-plan.md and test-cases.md.

| Date | Revision/environment | Check | Actual result | Follow-up |
|---|---|---|---|---|
| 2026-12-06 | 0a3ad82, local web dependencies | npm run build | Passed, Vite 8.3.5 | Repeat after web implementation |
| 2026-12-06 | 0a3ad82, local web dependencies | npm run lint | Exit 0, one react(set-state-in-effect) warning at App.jsx:11 | Resolve during dashboard implementation |
| 2026-12-06 | Isolated Android copy, AGP 9.4.1, SDK 37 | OSMDroid 6.1.20 compile/runtime | Build, rendering, tap/pan, background/resume, and rotation checks passed | API 24/physical phone and product GPS/form tests pending |
| 2026-12-06 | Preparation working tree, Temurin 17.0.21, IntelliJ Maven | Maven verify | Compilation and packaging passed. No backend product tests exist yet | T01–T03 introduce and run those tests |
| 2026-12-06 | Preparation Compose configuration, Colima | docker-compose config --quiet and up -d --wait postgres | Configuration valid, named volume created, PostgreSQL 16.16 healthy on loopback | Volume retained for implementation |
| 2026-12-06 | PostgreSQL 16.16, isolated temporary probe schema | Commit text/BYTEA, restart container, read back | Values matched exactly after restart. Only probe-owned table/schema removed | Setup persistence evidence. QA-05 product restart/backup/restore still pending |
| 2026-12-06 | Preparation backend JAR, default PostgreSQL configuration | Start backend and GET /api/reports | Database connection/startup passed. HTTP 501 as expected from scaffold. report/photo/app_user tables created and confirmed empty | Test backend stopped. T01 migrates this empty scaffold schema |
| 2026-12-06 | Design tokens and initial/refined SVG specimens, headless Chrome | Palette contrast calculation and rendered specimen inspection | Text contrast on white is 17.93:1 primary, 7.00:1 secondary, 8.15:1 error; control border 4.54:1. Both specimens rendered without observed clipping/overlap | Actual client accessibility and user testing remain pending. See ui-guidelines.md and report evidence E-002/E-003 |

The database/runtime probe used /private/tmp/sep-postgres-runtime-check.py and
logged backend startup to /private/tmp/sep-postgres-backend-check.log. These are
temporary local evidence files. This record preserves the observed outcomes.
Map screenshots are retained through [map-compatibility.md](map-compatibility.md).
Follow [report-evidence.md](report-evidence.md) for evidence capture in each task.

For a product run append TC/QA IDs, timestamp, tester, commit, OS/device/browser/DB,
inputs, actions, expected outcome, actual outcome, and pass/fail. Link relevant
screenshots/logs and defect issues. Add the retest revision/result when fixed.

For volunteer sessions record participant codes, role/tasks, observed mistakes,
time, comments, resulting changes, and retest. Participant feedback comes from the
actual session. Capture system messages separately from participant comments.

## T01 — Database/domain foundation, 2026-12-06

Codex ran Java 17.0.21 / Maven wrapper 3.9.9 against PostgreSQL 16.16.
Command: backend/ ./mvnw -B clean verify. Six tests passed, none skipped.
MigrationTest covers clean/repeated startup, the empty scaffold, preservation and
backfill of a legacy report, and transactional refusal of legacy photo rows.
ApplicationIntegrationTest covers report/image bytes round-trip, optimistic version
increment, photo cascade deletion, and the request UUID uniqueness constraint.
Each test owns a generated schema in cityreports_test; application data is untouched.

The initial run exposed obsolete compiled auth classes, resolved by clean builds.
Schema validation then caught CHAR versus VARCHAR mapping of submission_hash;
explicit JDBC CHAR mapping fixed it and all six tests passed on rerun.
The app started against the backed-up existing database and migrated it successfully;
GET /api/reports returned the expected scaffold 501. Product API tests follow T02.
Static review checked migration transaction safety, legacy-data preservation, DB
constraints, bytea mapping and test-database isolation. Backend CI now runs this suite.

## T02 — Create/read API, 2026-12-06

Codex ran ./mvnw -B clean verify on Java 17/PostgreSQL 16.16: 29 tests
passed, none skipped. TC-1/TC-2 backend portions cover required text/category/
coordinates, UTF-16 boundaries, malformed JSON, optional/invalid images, MIME/byte/
dimension limits, list order, detail/photo absence, exact retries and conflicts.
Four simultaneous equal request IDs produced one report. A failing photo-insert
trigger rolled back the report too. Test schemas are isolated from application data.
Inspection added explicit rejection of NUL/unpaired surrogates before PostgreSQL
storage; regression passed. Client and real HTTP upload-limit tests remain pending.

## T03 — Staff writes, 2026-12-06

Codex ran ./mvnw -B clean verify: 33 tests passed on Java 17/PostgreSQL 16.16.
TC-3/TC-4 API checks cover category/text/status edits, reopening, immutable creation
metadata, original submission retry after editing, stale update/delete conflicts,
missing/negative versions and fields, legacy PARKING retention/conversion, cascade
removal and repeated-delete 404. Two simultaneous staff writes returned 200/409
with one version increment. An injected photo-delete failure retained both rows.
Inspection checked transaction boundaries, flush-time conflicts, and no-op updates
(which still advance version/time). Published T01 backend CI also passed.

## T04 — Product map/GPS, 2026-12-06

Codex ran Gradle unit/lint/build and connected tests on Medium_Phone_API_37.0.
Three unit tests (two location boundary tests, one scaffold) and two device tests
(one map tap/recreation test, one scaffold) passed. Manual product walkthrough
confirmed real tiles, tap/pan, background/resume, GPS at synthetic emulator position
49.4774/8.4452 and disabled-provider manual fallback. The landscape shell assertion
could not see the offscreen coordinate label; the lifecycle test directly verified
retained latitude/longitude after recreation. No data-loss finding resulted.

Initial lint caught API27/29-only theme attributes; compatibility handling fixed
both. Initial Espresso 3.5.1 injection failed on Android17; 3.7.0 and test-ext1.3.0
passed on rerun. Remaining lint warnings concern pinned library versions, resource
localization/catalog use and the map touch interceptor; T05/T07 continue inspection.
Visual review replaced Material's black button and default green hand pin with
outlined controls and a monochrome marker. Screenshot: evidence/2026-12-06-android-map.png
(before final pin replacement). Permission-denial/timeout/approximate and full form
checks continue in T05/T07. API24/physical-device runtime remains unverified.

T03 CI portability follow-up: Linux supplies nanosecond Instant values while
PostgreSQL stores microseconds. CI detected a creation timestamp changing precision
between POST and GET/PUT. Entity timestamps now normalize to microseconds before
persistence, keeping returned metadata stable across operating systems. Local and
CI reruns verify the existing immutability assertion.

## T05 — Citizen submission, 2026-12-06

Codex ran unit/lint/build (five unit tests passed) and API37 device checks. Real
Retrofit submissions with/without photo reached PostgreSQL; GET matched description
and photo presence. The 1800×900 image became 1600×800 JPEG; form fields cleared
only after success. Tests removed only their returned IDs; GET then returned [].
Saved-state reconstruction retained the immutable snapshot and zero coordinates.
A MockWebServer disconnect after receiving POST produced uncertainty; retry sent
the same UUID/content and cleared the form on success. Four non-map device tests
passed. The separate final map pointer/recreation regression passed too.

Defects/fixes: stale Android view-state restoration could overwrite ViewModel data;
form controls now use SavedStateHandle as their sole restoration source. Old and
mismatched test libraries were aligned; MockWebServer URL resolution moved off main.
Espresso map clicks were unreliable after scrolling, while manual taps worked;
the map regression now injects a real 100ms pointer gesture. Submit uses Espresso.
The final map regression passed in ten seconds. Camera/picker system-UI cancellation,
EXIF orientation and expanded runtime/visual checks continue in T07.
Android CI setup initially requested the removed SDK 'tools' package; it now requests
platform-tools explicitly. Backend CI passed the timestamp precision fix at 8647075.

## T06 — Staff website, 2026-12-06

Codex ran npm lint (no warnings), six Vitest/Testing Library cases and production
build, then Playwright against actual Chrome/Vite/backend/PostgreSQL. Browser flow
passed list/detail/map/photo, validation, text/category/status save, stale-writer
feedback with retained draft, explicit reload, cancel/confirm delete, image removal,
focus restoration, literal XSS text, 390px layout and 200% CSS zoom layout. Selected
screenshots are in evidence/2026-12-06-web-*.png. CSS zoom is a rendering exercise;
it is not claimed as native browser zoom or human acceptance. The image fixture is
a synthetic one-pixel PNG, not a real municipal photograph.

Browser tests found wrapped inline links had unreliable hit targets: block links
now provide >=44px targets. Deletion focus restoration moved after dialog cleanup.
Visual review found squeezed columns at 200%; container queries now select layout
from actual available width. Retest passed. Two synthetic IDs from the first timed
out browser run were explicitly cleaned up; later tests clean their own IDs.
No historical HTML source was edited. Framework-generated ignored build HTML is
not maintained as project documentation.
