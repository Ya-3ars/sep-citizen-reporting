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

## T07 — Integrated verification and polish, 2026-12-06

Codex implemented and inspected these changes and ran the checks; no independent
human review or volunteer results are claimed. Evidence belongs to the T07 commit
following e49fab2. Environment: macOS, Java17, PostgreSQL16.16/Colima, Node26.5.0,
Chrome, JDK25/Gradle9.6, Android17/API37 emulator. Commands are in demo.md.

**Automated checks.** Maven clean verify: 37 tests, zero failures/skips; SpotBugs
at Medium threshold: zero findings after narrow documented exclusions for Spring
DI collaborators/JPA identity. JaCoCo: 189/203 lines (93.1%), 113/131 branches
(86.3%). These measurements do not establish exhaustive path coverage. Android:
five unit tests and nine device tests passed; lint has zero errors. The 26 lint
warnings concern pinned dependency versions/catalog use, German string construction,
and map touch accessibility. Web: six unit/component cases, lint/build and both
Chrome/API scenarios passed. Failure-path browser checks exercise network load
failure, cancelled edit, failed save/delete, stale delete and deleted-elsewhere
feedback. Summaries: [verification JSON](evidence/2026-12-06-verification.json).

**Recovery and security.** The first real DB outage exposed a rollback exception
masking a disconnected JDBC connection, producing 500. A cause/SQL-state classifier
now returns 503 for connection loss; three unit tests protect classification and
cycle handling. Full rerun passed. In disposable databases, all 484 report records
and both photo hashes matched after backend restart, PostgreSQL restart, and dump/
restore into a separate database. A proxy deliberately discarded a committed POST
response; exact retry returned 200 and changed content 409. Injected failing update,
photo insert and photo delete transactions preserved consistency. Only owned QA
DBs/schemas were dropped; application data and its named volume remained intact.
See [recovery results](evidence/2026-12-06-qa-recovery.json).

Seed42 generated 100 mixed requests: 50 valid/50 invalid, exact row counts. Real HTTP
checks rejected oversized upload413, MIME mismatch415, corrupt image400, unknown
fields400 and invalid IDs400. SQL/XSS strings stayed literal; path-like filenames
did not influence storage. Browser rendering of script-looking text was inert.
This is a bounded local security exercise, not a comprehensive penetration audit.

| Concurrent clients | Duration | Requests | Errors | p50 / p95 (ms) | Successful creates |
|---|---|---|---|---|---|
| 5 | 30s | 885 | 0 | 18.3 / 30.2 | 68 |
| 10 | 30s | 1750 | 0 | 20.5 / 33.3 | 164 |
| 20 | 30s | 3683 | 0 | 11.2 / 23.8 | 200 |

All counts matched; service remained responsive afterward. Read/write mix was
approximately 90/10 until the 200-create stage cap, with 150ms pacing. No saturation
was demonstrated. Across 90 process samples, maximum OS-reported average CPU was
84.5%, resident memory 309920KiB. These local measurements establish no production
SLA. [HTTP QA summary](evidence/2026-12-06-qa-http.json); scripts/qa-recovery.py and
qa-http.mjs reproduce the exercises without targeting map tile services.

**Android and cross-client walkthrough.** Real camera capture produced an attached
preview, and cancelling camera/picker preserved the draft. Description/category and
selected point survived camera/picker transitions. Actual permission denial showed
manual-location guidance; a manual tap still selected a point. Choosing approximate
permission returned a fresh coarse point with correction available. Earlier precise
GPS and provider-disabled fallback also passed. Injected source tests cover overall
deadline, network-to-GPS fallback, stale callbacks and cancellation; these are not
claimed as physical GPS tests. EXIF 90-degree rotation and reflection preserve pixel
orientation; an 1800×900 input is resized to 1600×800. API37 recreation retains form
and retry state. Font scale 1.5 remained operable; restored to 1.0 afterward.

Android-created IDs 24 (real emulator camera scene) and 25 (without photo, at 150%
font scale) were viewed in Chrome, edited in description/category, moved through
In Bearbeitung and Erledigt, and deleted after cancellation was exercised. ID24's
browser helper initially expected different confirmation wording and timed out after
deletion; its actual operations had completed. The helper now checks the implemented
feedback. ID25 passed the complete helper. Artifacts: cross-client-24.png,
cross-client-25.png/json, android-form.png, android-photo.png and
android-large-text.png, all prefixed2026-12-06 under evidence/. Screenshots show the
working application with synthetic data, not human UAT.

**Defects and retests.** SpotBugs identified exposed mutable arrays/error maps;
defensive copies fixed these. Android tests raced animated/recreated layouts;
visible-bounds map tapping and immediate synchronized submission scrolling now pass
in the full suite. Inspection found an old success message remaining when a new
report began; draft changes now clear it, with a regression assertion. Corrected
field errors clear when the description becomes valid. Empty feedback is hidden,
errors use the approved red, dialogs are square, and camera source files are removed
after preparation/cancellation. The final Android suite passed again after this fix.
A Play Store ANR and overlapping UIAutomator commands disrupted an early manual
walkthrough; sequential inspection resumed successfully. No product crash was found.

**Inspection checklist (QA-10).** Data: validation, immutable DTO maps/image arrays,
coordinate/text/image boundaries and timestamp precision reviewed. Control: stable
UUID retries, optimistic versions, fresh/late GPS and draft lock/reset reviewed.
I/O: image decoding/EXIF, safe text, visible errors and retained drafts reviewed.
Interfaces: multipart names, schema/DTO/routes and same-origin proxy agree. Resources:
stream closing, bitmap recycling, camera cache cleanup, request cancellation and
map lifecycle reviewed. Exceptions: injected transaction failures and real DB outage
retained safe behavior. Codex performed this inspection; it is not a separate-person
PR review. No material unresolved defect was identified in the exercised scope.

**Traceability and limits.** TC-1.1/2 and TC-2.1/3.1/3.5/4.1/4.2 have cross-client
UI evidence. TC-1.3/4/9 and TC-3.2 have boundary/service/component checks and observed
validation feedback. TC-1.5/10 have transport/lost-response and actual-HTTP retry
checks. TC-1.6–8 have the location/lifecycle checks above; all permutations of tile
outage, OS process death and GPS state are not exhaustively combined. TC-2.2/2.3,
TC-3.3/3.4/3.6/3.7 and TC-4.3–5 are covered across component/browser/API/transaction
checks. QA-01–03/05–08/10 are executed. QA-04 and external QA-09 remain pending in
uat.md. API24/physical-device runtime, full assistive-technology testing and real
volunteer usability remain unverified. Uncached maps require internet.

**Startup.** scripts/dev.py successfully started persistent Compose PostgreSQL,
built the backend, installed locked web dependencies and served API/site. SIGINT
(the Ctrl+C path) stopped only its API/site; ports 8080/5173 were released and the DB
was retained. The fixture script created only its two marked DEMO reports and
recorded IDs in .run/demo-data.json. Human UAT and the final paper remain separate.

Final handoff verification: implementation commit 7d243bb passed all Linux CI jobs:
[Backend](https://github.com/Ya-3ars/sep-citizen-reporting/actions/runs/47702932648),
[Android](https://github.com/Ya-3ars/sep-citizen-reporting/actions/runs/47702932667),
[Web](https://github.com/Ya-3ars/sep-citizen-reporting/actions/runs/47702932485).
Android CI builds/lints/runs local unit tests; the nine emulator tests were run
locally. Web CI runs lint/unit/build; both browser scenarios were run locally.
The final clean npm install, six web tests, build/lint and both browser regressions
also passed against services launched by scripts/dev.py. Restart with --no-build
passed and preserved the two intended DEMO records (IDs 22/23). Report 24 and its photo
both returned 404 when independently checked after the helper wording correction.

On the final Android build, selecting a synthetic PNG through the actual system
photo picker and pressing Done produced a preview; Foto entfernen removed it.
This additionally verifies a content-provider URI, beyond the camera/file fixtures.
The form was left empty and system font scale restored to 1.0. No tracked HTML file
changed from the original 0a3ad82 baseline. GitHub implementation/technical QA cards
are Done; #15/#16/#24 remain open for actual user feedback and #28 for final demo/
report preparation. The application, demo database and emulator are available locally.

The [final Kanban snapshot](evidence/2026-12-06-kanban-handoff.json) retains dated task states and planned owners for the report.

## 2026-12-07 — Approved flow/tracking rework

**Backend.** Java17 Maven clean verify passed41 tests (17 application integration,
13 validation,5 migration,3 image,3 DB-error classification); SpotBugs0 findings.
New coverage: stable/concurrent reservations; exact ID on submission; status-only
response and no-store; all four categories; missing/unsubmitted/deleted tracking;
retired UUID rejection;999999 allocation followed by controlled503; reserved photo
insertion rollback followed by successful retry. Clean and legacy migrations preserve
existing IDs/photos. The old Hibernate enum constraint required explicitly dropping
both category constraints before permitting DAMAGE; migration regression passes.

The local API restarted against the original Compose volume. A pre-change pg_dump
was compared with every existing report column and each photo byte digest. IDs22/23,
timestamps, description, coordinates, status, version, original UUID/hash and photo
remain unchanged; old DEFECT becomes DAMAGE, retaining the visible label Schaden.
[Preservation evidence](evidence/2026-12-07-migration-preservation.json). No HTML edits.

**Clients.** Android unit/lint/device checks passed:5 local unit tests and14 API37
device tests. Tests cover required-step gating, exclusive category choice, back and
confirmed cancellation, optional photo, map/GPS lifecycle, EXIF, retained retry
snapshots, reservation response loss, same-ID photo/no-photo real submissions,
restored legacy drafts/receipts, complete/incomplete tracking input, missing/network
failure, retry and obsolete responses. New test setup initially resolved its mock
hostname on Android's main thread; moving that setup off the UI thread fixed the
harness. Web6 component/unit tests, lint/build and2 real Chrome lifecycle/failure
scenarios passed, including all four editing options, six-digit labels, conflicts,
safe literal text, keyboard dialog focus, narrow layout and200% zoom. One new DOM
assertion was adjusted for whitespace normalization in accessible link names.
[Suite summary](evidence/2026-12-07-verification.json). Backend JaCoCo:220/240 lines
(91.7%) and114/137 branches (83.2%); not exhaustive paths.

**Actual UI and cross-client exercise.** A marked synthetic Android report used the
real camera and showed the same ID000045 on confirmation, receipt and staff detail.
Chrome edited category/description and set In Bearbeitung then Erledigt; Android
looked up the same ID after each save and showed only status/explanation. Cancelling
deletion retained the report; confirmed deletion removed report/photo and made
tracking return404 with visible not-found feedback. The test report was cleaned up.
[Walkthrough result](evidence/2026-12-07-cross-client.json). The earlier run on000041
also passed. Photo/no-photo submission has additional device integration evidence.

Normal portrait screens were inspected for stationary layout, visible padding and
fixed dot positions. Camera and numeric keyboard transitions worked. Android's focus
highlight tinted the entire content after IME Done; disabling that highlight on the
non-interactive focus container restored white. Enlarged text exposed wrapping in
fixed-width zurück; equal flexible side spaces with a fixed central dot strip correct
it without shifting dots. Relevant UI regressions were rerun after these fixes.

Enlarged font1.5 now keeps zurück on one line with fixed dot centers. In landscape
at that scale, scrolling reached and selected Parkverstoß. Tracking and the numeric
keyboard remained usable. See [enlarged category](evidence/2026-12-07-android-large-category.png),
[landscape](evidence/2026-12-07-android-landscape.png), and
[tracking text](evidence/2026-12-07-android-large-text.png). Normal settings are restored
for handoff. Physical/API24 runtime and full assistive-technology testing remain unverified.

**Rework recovery and bounded QA.** The disposable-database script now compares the
whole reservation ledger as well as reports/photos. Backend restart, PostgreSQL
restart and pg_dump restoration preserved485 synthetic reports, photo hashes and
all reservation rows. Re-reserving an unfinished UUID after restart/restore returned
the original number; DB outage returned503 DATABASE_UNAVAILABLE. Owned QA databases
were removed, the application database retained. The unchanged application rows were
also checked against the pre-migration backup. New result files are dated, preserving
previous evidence: [recovery](evidence/2026-12-07-qa-recovery.json),
[HTTP checks](evidence/2026-12-07-qa-http.json).

Seed42 again passed100 mixed valid/invalid inputs (50/50), literal SQL/HTML, image
format/size, unknown-field and lost-response checks. Parking is now valid, so the
invalid-category generator uses UNKNOWN. Thirty-second stages at5/10/20 concurrent
clients completed890/1748/3679 requests with0 errors and correct counts; p95 was
38.8/40.3/30.7ms. These are bounded local measurements, not a saturation or production
capacity claim. Resource samples and precise timings are in the JSON artifact.

User-requested rework is documented as real design feedback. QA-04/external QA-09
remain pending human sessions in uat.md; technical checks do not substitute for them.

**Published verification.** Code milestone7603aa0 passed all three Linux CI jobs:
[Backend](https://github.com/Ya-3ars/sep-citizen-reporting/actions/runs/47718469983),
[Android](https://github.com/Ya-3ars/sep-citizen-reporting/actions/runs/47718469908),
[Web](https://github.com/Ya-3ars/sep-citizen-reporting/actions/runs/47718469840).
CI runs backend verification, Android unit/lint/build, and web unit/lint/build.
The14 emulator and2 browser scenarios were verified locally. Original data remains
preserved, the final app is installed on the emulator at home with normal text size,
and the API/site are running through scripts/dev.py --no-build. No tracked HTML
changed relative to the prior0c03e0a handoff. The dated
[Kanban snapshot](evidence/2026-12-07-kanban-handoff.json) records technical completion
separately from pending human UAT/final-report work.


## 2026-12-07 — Second author-feedback refinement

**Affected checks passed.** Android five local unit tests, fifteen API37 device
tests, lint and debug build; web six component/unit tests, lint, production build
and two real Chrome browser scenarios. [Machine-readable summary](evidence/feedback-round-2/verification.json).
No backend/schema changes were necessary; prior41-test/SpotBugs/recovery evidence
is retained and was not rerun for this presentation-only change.

LayoutStabilityTest checks common upper anchors, equal map/photo/tracking frames,
equal media viewports, no normal-portrait scrolling, unchanged map/action positions
after GPS feedback, stable Status: heading through all results, footer hiding for
the IME and constant frame size. SubmissionIntegrationTest verifies both photo and
no-photo receipts ignore visible/system Back and fertig returns home; prepared
landscape images remain1600×800 rather than being cropped for upload. Existing
navigation/state/retry/GPS/image tests remain green.

The browser regression compares Bearbeiten/Speichern bounding boxes and verifies
bearbeitet: original versus persisted updatedAt after editing, switching reports
and reloading. The first browser run caught unintended immediate submission: React
reused the clicked read-mode button as the form's submit control before the browser
completed its default action. Separate keyed controls with explicit types fixed it;
the full lifecycle/failure scenarios passed on retest. Accessible save announcements
remain in a visually hidden live region. Screenshot paths now preserve prior evidence.

**Actual device/browser walkthrough.** Synthetic report000062 used the emulator's
real camera, matching map/photo viewports and visible white padding. Actual GPS
success preserved map/location-action bounds. Confirmation and receipt shared000062;
system Back stayed on the receipt. Chrome displayed the captured image, saved
In Bearbeitung and showed permanent edit metadata; Android tracked Offen then
In Bearbeitung with unchanged Status: bounds. Deletion removed only this fixture;
report/photo/status then returned404. Original application records22/23/49 and their
versions4/3/6 were retained. Historical HTML and earlier screenshots were untouched.

The updated home, normal portrait steps, receipt, tracking and staff read/edit/save
screens were visually inspected. Font1.5 portrait retained the full status explanation;
landscape scrolling reached the numeric input. Default portrait/font1.0 were restored.
Screenshots are indexed in [user-feedback.md](user-feedback.md), with extra enlarged/
landscape captures in evidence/feedback-round-2/. Physical/API24 runtime, comprehensive
screen-reader evaluation and independent volunteer UAT remain unverified. This is
technical regression plus real author feedback, not a fabricated participant session.


Published milestone[f281f99](https://github.com/Ya-3ars/sep-citizen-reporting/commit/f281f99)
passed [Android CI](https://github.com/Ya-3ars/sep-citizen-reporting/actions/runs/47725193847)
and [web CI](https://github.com/Ya-3ars/sep-citizen-reporting/actions/runs/47725193891).
Device/browser tests ran locally; these CI jobs run the local-unit/lint/build checks.
The [second-round Kanban snapshot](evidence/feedback-round-2/kanban.json) records
technical completion and pending human UAT. API/site remain running, emulator home
is restored, and the working tree is committed. Original HTML and screenshots remain
unchanged relative to181420d.

## 2026-12-07 — Code-quality inspection and submission-language audit

Starting revision b8ce917. See [code-review.md](code-review.md) for inspection scope,
findings and limits. Java formatting and focused Android rendering methods preserve
the application contract; a syntax-tree comparison found 43 of 46 Java files
unchanged apart from comments/imports. Intentional changes are MainActivity and two
instrumentation tests. No migration, database contract or backend behavior changed.

**Passing verification:** backend clean verify (41 tests, SpotBugs 0 findings);
Android 5 local unit tests, lint, app/instrumentation builds and 15 API-37 device
tests; web format check, lint, 10 unit/component tests, production build and 2
Chrome scenarios. Android lint has 0 errors and 25 warnings, mainly version advice
plus existing resource/accessibility warnings; these were not suppressed.

Four web request tests cover a 25-second timeout, caller cancellation, unreadable
successful JSON and preserved conflict details. Running them before the fix showed
two failures: the stalled request never settled, and a SyntaxError escaped. They
pass after the fix; timeout/invalid response correctly leave the write outcome
unconfirmed. The browser suite now writes screenshots into generated test output,
so it cannot overwrite the dated report figures.

Fresh-device runs exposed test assumptions: hint assertions after keyboard dismissal,
IME visibility before inset delivery, and an ambiguous dialog/root match. The test
fixture enables the soft keyboard; assertions check focus at the correct moment,
wait a bounded time for insets, and target dialog roots explicitly. First 13/15,
then 14/15, and finally **15/15 passed**. No production UI change was needed for
these test corrections.

Runtime tests used a disposable PostgreSQL database, API 8081/site 5174, and a
separate temporary emulator (5556). The original emulator (5554) was untouched.
Before/after fingerprints agree for all live report/photo/reservation rows and the
ID sequence. This later snapshot contains 7 reports (22, 23, 49, 63, 64, 65, 66),
unchanged by this run; the earlier five-report snapshot remains historical.
[Runtime/data comparison](evidence/2026-12-07-code-quality-runtime.json),
[device log](evidence/code-quality/android-device.log),
[browser log](evidence/code-quality/browser.log). Owned test services/DB/emulator
were stopped/removed afterward. Load/recovery and human UAT were not rerun here.

The source-package language audit found only three optional Python helpers. They
are excluded with export-ignore; direct startup instructions and the JavaScript
archive verifier are in [SUBMISSION.md](../SUBMISSION.md). Package extraction/build
verification is recorded separately after creating the committed archive.

**Publication and source-package verification.** Code milestone 16f1b19 passed
[backend CI](https://github.com/Ya-3ars/sep-citizen-reporting/actions/runs/47845517491),
[Android CI](https://github.com/Ya-3ars/sep-citizen-reporting/actions/runs/47845517180)
and [web CI](https://github.com/Ya-3ars/sep-citizen-reporting/actions/runs/47845517330).
The archive contained zero Python files and passed ZIP integrity/source checks. A
fresh extraction (no .git, node_modules, build outputs or Android local.properties)
built successfully with Maven/JDK17 package, npm ci + build, and Gradle assembleDebug
using the installed SDK/JDK25. Existing dependency caches were available; this is
not a claim of an offline first build or a new-machine installation trial. These
were packaging builds, not a duplicate execution of all tests.
[Package/build record](evidence/2026-12-07-submission-check.json). Only documentation/
evidence changes follow this code revision; the delivered ZIP is regenerated from
the final committed state. No live database or emulator was needed for these builds.

## 2026-12-07 — Source-only submission scope

The author clarified that the source ZIP must exclude report/presentation material,
screenshots/evidence and project/team documentation. Packaging at 5d7f549 now allows
only android/, backend/, web/, compose.yaml and SOURCE-README.md. The latter is the
only Markdown file inside the archive; it has standalone build/start/test commands.

ZIP integrity/scope checks passed: 121 files, zero Python, approximately 225 kB.
All 120 application/build/test/resource files match the previously built 16f1b19
archive byte for byte and as a complete file set, after excluding only component
READMEs and .gitignore files. No source, test, migration, wrapper, lockfile or required
resource was removed or changed. The existing clean-extraction build evidence thus
remains applicable; application suites were not rerun for this packaging-only change.
[Content-comparison record](evidence/2026-12-07-source-only-package.json).
The final archive is regenerated after recording this evidence; its application
contents remain the same. Earlier broad city-reports-*.zip files are superseded
by city-reports-source-*.zip. Repository report material and HTML remain available.
