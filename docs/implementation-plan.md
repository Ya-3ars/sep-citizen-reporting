# Implementation plan

The user-approved 2026-12-07 changes in [rework-plan.md](rework-plan.md) supersede
the original two-category, single-form and creation-ID-only design. Current contracts
(validation, transactional photos, retry fingerprints and optimistic versions) remain.

Prepared on 2026-12-06 from the user's scope decisions. This supplies technical decisions and
ordered work packages for implementation. Requirements and IDs live in
[pflichtenheft.md](pflichtenheft.md), behavior in [use-cases.md](use-cases.md), and
verification in [test-plan.md](test-plan.md) and [test-cases.md](test-cases.md).
Read the relevant task and contract sections for each change.

**Decision record**

| Decision | Reason and source |
|---|---|
| Android Java/XML, React JavaScript, Spring Boot Java 17 | Existing selected architecture. The brief permits Java and/or JS/TS and requires Android for mobile |
| Local PostgreSQL 16 for development, demo, and database integration tests | Melcher requires persistent storage. User selected PostgreSQL and a laptop/emulator demo |
| Required description, category, and map position. Optional single photo | Assignment page 7. A separate title would add another input without a requested purpose |
| Retain OPEN, IN_PROGRESS, RESOLVED | User-selected extension. Staff also edit description/category to fulfill the brief's editing behavior |
| Include one-time GPS prefill with manual map control | User-selected convenience. Android foreground location APIs support it |
| Staff detail includes a map. An all-report map remains optional | Existing view use case needs the individual location. The brief does not prescribe an overview map |
| OSMDroid 6.1.20 for the small Android map screen, subject to the recorded runtime probe | Existing Java Views design. Archived dependency risk is recorded in map-compatibility.md |
| Leaflet 1.9.4 and OSM tiles for web detail | Simple location display, shared map data, brief recommendation |
| One multipart create operation, with photo bytes in PostgreSQL | A single database transaction covers report and image. Database deletion/backup also covers the image |
| Retry key on creation and optimistic version on staff writes | Handle duplicate requests, lost responses, and concurrent staff changes consistently |
| Local loopback backend, Vite API proxy, adb reverse | Fits the selected demo environment. Staff authentication remains deferred |
| German UI text, English code identifiers, City Reports working name | Implementation defaults for the German municipal context. Branding can be changed during UI review |
| Minimalism/fake retro on both clients, serif throughout, black/white with red errors/deletion | User-selected on 2026-12-06. Plain status text, modest outlined actions, and anti-template rules in ui-guidelines.md |

Scope additions retain IDs FR-O1 (parking), FR-O2 (GPS), FR-O5 (staff status),
and FR-O6 (citizen tracking). Their optional source remains visible. Staff accounts/login, overview map,
address search, notifications, and offline queues are deferred.

**Architecture and responsibilities**

```mermaid
flowchart LR
    A[Android citizen app] -->|HTTP through adb reverse| C[Spring MVC controllers]
    W[React staff dashboard] -->|Same-origin /api proxy| C
    C --> S[Report service and transaction boundary]
    S --> R[JPA repositories]
    R --> D[(PostgreSQL reports and photos)]
    A -->|HTTPS tiles| O[OpenStreetMap]
    W -->|HTTPS tiles| O
```

Controllers parse HTTP and map responses. `ReportService` owns report rules,
transactions, retry handling, and DTO mapping. Repositories own database queries.
Keep photo validation in a small `PhotoService` because decoding and file limits
have a distinct responsibility. Read image dimensions before allocating a decoded
image. Spring constructs collaborators through constructor injection.

Use explicit request/response DTOs. JPA entities remain internal to persistence.
The selected API has no user entity, login operation, or last-editor association.
T01 retires those unused scaffold classes/routes and the required-title field.
Existing `ReportStatus` and repository/entity structures should be reused where
they fit this contract.

**Data and validation contract**

| Report field | Storage and rule |
|---|---|
| id | BIGINT identity sequence, reserved before confirmation; displayed with six digits; no reuse |
| description | TEXT, required, trimmed with Java strip(), 1–2000 UTF-16 code units after trimming |
| category | VARCHAR(20), DEFECT / DAMAGE / POLLUTION / PARKING accepted on creation and edit |
| status | VARCHAR(20), OPEN / IN_PROGRESS / RESOLVED, initial OPEN |
| latitude | NUMERIC(9,6), required, inclusive range −90 to 90 |
| longitude | NUMERIC(9,6), required, inclusive range −180 to 180 |
| created_at | TIMESTAMPTZ, immutable UTC creation instant |
| updated_at | TIMESTAMPTZ, creation instant initially, updated on successful staff modification |
| version | BIGINT, JPA @Version, initial 0 |
| client_request_id | UUID, required, unique, generated by Android for each new report |
| submission_hash | CHAR(64), SHA-256 of normalized original fields and original image bytes |

Validate coordinate ranges before rounding to six decimals with HALF_UP. Zero
coordinates are valid. The client tracks whether a position was explicitly
selected or obtained from GPS. It must never use 0/0 as an unset marker.

`photo` has `id`, a unique non-null `report_id` foreign key with ON DELETE CASCADE,
`mime_type`, and `bytes BYTEA`. There is at most one photo per report. Map the bytes
as a byte array with PostgreSQL bytea-compatible JDBC mapping. Avoid Hibernate
large-object/OID mapping for this column. Fetch photo bytes only on the photo route.
List/detail queries return metadata without loading image bodies.
Use non-null constraints for required columns, enum/range checks, the request-ID
and photo/report uniqueness constraints, and an index on (created_at DESC, id DESC).
Service validation owns the UTF-16 description length rule.
Reject NUL and unpaired UTF-16 surrogates in descriptions with a field error; they
cannot reliably round-trip through PostgreSQL UTF-8 text storage.

Accept JPEG and PNG, up to 5 MiB (5,242,880 bytes), positive dimensions, maximum
4096 pixels on either side and maximum 12 million pixels total. Verify the actual
decoded format and dimensions. Require an image/jpeg or image/png part type that
matches the decoded format, rejecting a mismatch with 415. A zero
length attached file is invalid. Missing photo is valid. Set request multipart
limits to 5 MiB per file and 6 MiB total. Android prepares a JPEG with longest side
at most 1600 pixels, correct orientation, and quality 85, then checks the byte limit.

T01 introduces Flyway and `ddl-auto=validate`. New databases receive a versioned
schema with the constraints above. If the current Hibernate scaffold has already
created tables, inspect them first. Preserve existing rows using an additive
migration, fill missing descriptions from legacy titles, generate missing request
IDs, and relax obsolete title constraints. V2 supports all four categories and
migrates old DEFECT rows to DAMAGE, preserving their former visible label Schaden.
It adds report_reservation (UUID primary key, unique report_id, submitted flag,
reserved_at). Submitted reservations are backfilled and retained after report deletion.
Document any legacy image-path conversion if actual image records exist. At this
planning point no working report persistence endpoint has been demonstrated. The
setup run created report/photo/app_user tables and verified all three are empty.
T01 must handle both a clean database and this known empty scaffold schema. Inspect
again before migrating. Apply legacy-data handling only if actual rows exist.
Database reset is unnecessary for ordinary upgrades.

**HTTP contract**

Backend base `http://127.0.0.1:8080`. All routes start with `/api`. Web uses relative
URLs routed by Vite's `/api` proxy to the backend. Android uses its existing
localhost base through adb reverse. JSON properties use camelCase.

| Method and route | Input | Success |
|---|---|---|
| POST /api/report-reservations | JSON clientRequestId UUID | 200 with {id}; idempotent allocation, no-store |
| GET /api/report-status/{id} | ID in 1–999999 | 200 with only {status}, no-store; missing/unsubmitted/deleted404 |
| POST /api/reports | multipart part `report` containing JSON, optional part `photo` | 201 and ReportDto, Location header. Exact retry returns 200 and the same report ID |
| GET /api/reports | none | 200 and ReportDto[], newest createdAt first, then ID descending |
| GET /api/reports/{id} | positive ID | 200 and ReportDto |
| PUT /api/reports/{id} | JSON description, category, status, version, all required | 200 and updated ReportDto |
| DELETE /api/reports/{id}?version=N | current version from the displayed record | 204 |
| GET /api/reports/{id}/photo | positive ID | 200 image bytes with the verified image Content-Type |

The multipart JSON part has Content-Type application/json. It contains
`clientRequestId`, `description`, `category`, `latitude`, and `longitude`.
Server-controlled fields are rejected as unknown create fields.

```json
{
  "clientRequestId": "23e2cd4a-f9f8-4f08-a5a8-762a19c92661",
  "description": "Defekte Straßenbeleuchtung",
  "category": "DEFECT",
  "latitude": 49.4774,
  "longitude": 8.4452
}
```

`ReportDto` contains `id`, `description`, `category`, `status`, `latitude`,
`longitude`, `createdAt`, `updatedAt`, `version`, and `photoUrl`. Timestamps are ISO
8601 UTC strings. `photoUrl` is null or `/api/reports/{id}/photo`. The same DTO serves
create, list, detail, and update. Lists are arrays as expected by the existing web
client. Pagination and filters can be added later if user needs justify them.

PUT replaces the editable fields description/category/status. All four categories
are selectable. Location and image
remain part of the original report. All three status values can be selected,
including reopening a resolved report. Delete is available after confirmation for
every status. The acceptance demonstration resolves a report before deleting it,
following the assignment's normal handling sequence.

Errors have the shape below. `fieldErrors` is an object and is empty for errors
unrelated to fields. Messages are concise German UI text. Log technical details
server-side. Map known errors centrally in `@RestControllerAdvice`.

```json
{
  "code": "VALIDATION_ERROR",
  "message": "Bitte prüfen Sie Ihre Angaben.",
  "fieldErrors": {"description": "Bitte geben Sie eine Beschreibung ein."}
}
```

| HTTP | code | Condition |
|---|---|---|
| 400 | VALIDATION_ERROR | Missing/invalid fields, malformed JSON, invalid ID/version, unreadable image |
| 404 | REPORT_NOT_FOUND / PHOTO_NOT_FOUND | Requested object absent |
| 409 | VERSION_CONFLICT | Staff used an outdated version |
| 409 | REQUEST_ID_RETIRED | Submitted report was deleted; the UUID/number cannot recreate it |
| 503 | NUMBER_RANGE_EXHAUSTED | New reservation would exceed999999; no wraparound |
| 409 | REQUEST_ID_CONFLICT | A creation key already belongs to different normalized submission content |
| 413 | PHOTO_TOO_LARGE | File/request size exceeds configured limit |
| 415 | UNSUPPORTED_MEDIA_TYPE | Request or photo format unsupported |
| 503 | DATABASE_UNAVAILABLE | Recognized database connection failure |
| 500 | INTERNAL_ERROR | Unexpected server failure, generic user message |

**Atomicity, retries, and concurrency**

Validate before persisting. Reserve the identity-sequence ID durably for the draft
UUID. Repeated/concurrent reservations return the same ID. Abandonment leaves a gap.
Creation locks that reservation row, inserts report at the reserved ID and image,
and marks submitted in one transaction. Older clients auto-reserve during create.
A failed transaction stores neither. Compute the submission fingerprint from a
fixed-order JSON array of stripped description, category, six-decimal coordinate
strings, and SHA-256 of the image or null, encoded as UTF-8. Persist that original
hash independently of later staff edits.

For the same request UUID and fingerprint, return the existing report with HTTP
200. A different fingerprint with an existing UUID returns 409. Concurrent creates
must be protected by the database unique constraint. Catch duplicate-key failure
outside the failed transaction and re-read in a fresh transaction. A
`TransactionTemplate` around the create operation is one direct implementation.
Other integrity errors must retain their actual classification.

Android retains the UUID, prepared photo bytes, and submitted values for retries.
A fresh report gets a fresh UUID. A timeout can occur after commit, so its message
states that receipt could not be confirmed and offers retry. An identical retry
resolves that uncertainty without creating another live report. A changed payload
with the same accepted UUID gets the conflict message. Successful response clears
the draft while retaining a success receipt until fertig. A retained submitted
reservation prevents deleted reports from being recreated by an old retry.

Keep the submitted snapshot immutable while a request is pending or its outcome
is unknown. Retry sends that snapshot. A definitive rejection permits editing and
correction under the same reserved UUID. Starting a new report after an unknown outcome requires a
clear confirmation that the earlier report may already have been received. Store
retry state across rotation with the form state; never silently replace the UUID.

Updates compare the submitted version and rely on JPA optimistic locking through
flush/commit. Conflicts preserve the other writer's data and ask staff to reload.
Delete also checks version in the transaction, flushes, and cascades the photo row.
If an operation loses its response, the client reloads or retries and reconciles
the current server state. A transport error alone cannot establish rollback.

**Client implementation details**

Android uses home, five reporting steps, and one tracking screen as specified in
rework-plan.md. Save draftStep, screen, reservation UUID/ID, immutable retry snapshot,
and confirmed receipt. Ordinary portrait fits without page scrolling; small/landscape,
keyboard and accessibility text may scroll. Tracking debounces complete six-digit
input and ignores stale requests. It receives no description/location/photo. Store editable form state and the photo cache URI
in a ViewModel/SavedStateHandle so rotation does not discard entered data. Persist
only values/URIs in instance state. Keep image bytes outside Bundles. Use Retrofit
2.11.0 with Gson for asynchronous requests and cancel UI callbacks appropriately.
Use the Activity Result APIs for the system photo picker and camera capture, with
FileProvider-backed cache files. A photo cancellation keeps the form usable.

GPS uses AndroidX `LocationManagerCompat.getCurrentLocation` with a
CancellationSignal and a ten-second timeout. Request foreground COARSE/FINE
permission only when the location feature is used. Accept approximate location,
show the selected pin, and allow correction. Try an enabled network provider then
GPS if available. A result older than two minutes is discarded. GPS fills an unset
pin once. It never replaces a point the user has already chosen while waiting.
Permission denial, disabled providers, or timeout leaves manual selection ready.
Offer a visible current-location action for a deliberate later retry.

Both map views show OSM attribution. OSMDroid uses the app package as User-Agent,
app-private tile cache, MapView lifecycle callbacks, and ordinary interactive
tile access. Follow the OSM tile policy and avoid bulk prefetch. The citizen map
starts at Ludwigshafen (49.4774, 8.4452) as a viewport default with no selected pin.
Staff detail centers on the stored position. Tile failure shows a clear message.
Submission remains possible when a valid point was already selected.

Web uses the existing fetch helper, React state, and a master/detail arrangement.
Each list row shows shared padded ID, description excerpt, status, date and category. Detail shows the full report, map, and photo. The edit form provides
category, description, and status, with save/cancel. A delete dialog names the
report and offers confirm/cancel. Preserve unsaved values on failure. Refresh
list/detail after successful mutations and handle records deleted elsewhere.

Use German labels, readable typography, visible focus, labelled fields, adequate
contrast, touch-sized controls, and explicit loading/empty/error states. Theme
Material Components in Android to the selected serif, square, monochrome style
in ui-guidelines.md. Keep the web layout responsive to a laptop
screen. Validate business constraints again on the server.

**Ordered implementation tasks**

Each task finishes with its relevant tests and a small update to the execution
record. A task may begin when its dependencies are complete. Work on one task at
a time unless the user explicitly requests parallel work.

| Task | Depends on | Files and deliverable | Acceptance evidence |
|---|---|---|---|
| T01 Database/domain foundation | Current plan | backend entities/repositories/resources/pom, Compose, Maven wrapper. PostgreSQL connection, Flyway migration, bytea photo storage, retry/version columns. Retire superseded title/auth/photo-path scaffolds | Schema inspection, real PostgreSQL repository round-trip, FK/photo cascade, startup on clean and existing scaffold schema, wrapper build |
| T02 Create/read API | T01 | DTOs, ReportController, ReportService, PhotoService, exception handler. Atomic multipart create, input/image validation, list/detail/photo, creation retries | Backend portions of TC-1.1–1.10 and TC-2.1–2.3, API assertions, simultaneous identical request IDs |
| T03 Staff writes | T02 | Update DTO/service/controller and concurrency handling. Description/category/status edits and versioned delete | TC-3.1–3.7, TC-4.1–4.5, rollback/concurrent writer checks |
| T04 Android map/GPS | Map probe | Android map dependency, map view/lifecycle, ViewModel position state, foreground permission and GPS helper | Map/GPS portions of TC-1.3 and TC-1.6–1.8, rotate/background/restore, map screenshots. Submission follows in T05 |
| T05 Android complete submission | T02, T04 | Android report form, Activity Results/FileProvider, image preparation, Retrofit requests/retry state, German feedback | TC-1.1–1.10 on emulator, request visible through GET API, photo/no-photo cases |
| T06 Staff dashboard | T02, T03 | web API proxy/fetch helper, list/detail/edit/delete components, Leaflet detail map, German UI | TC-2.*, TC-3.*, TC-4.*, Vitest, build/lint, actual browser/API flow |
| T07 Integrated QA | T05, T06 | Cross-client runs, automated suites, inspection checklist, bounded load/stress/fuzz/recovery/security exercises | QA-01–03, QA-05–08, QA-10, actual results with commit/date/environment, fixes and regression rerun |
| T08 User validation and polish | T05, T06 | Internal alpha walkthrough, small external beta/usability sessions, fixes, production-system screenshots | QA-04, QA-09, feedback and retest records, final UAT pass |
| T09 Report and demo | T07, T08 | Concise architecture and sequence views, representative UML use case, six assessed topics, slides, reproducible source ZIP and demo script | Submission checklist, accurate claims/contributions, rehearsed 30-minute slot |

Existing task links remain useful. #23 owns backend implementation T01–T03, #22
its tests, #33 owns T04, #20 T05, #21/#34 T06, #25–#27/#35 T07, #15/#16/#24 T08,
and #13/#28–#32/#36/#37 T09. #11 tracks the QA plan and tooling, #14 requirements
review, #8/#19 coordination. Early UI prototypes can be part of T04–T06 and
validated before the final polish pass.

**Definition of done for an implemented task**

- Its normal user/API entry point works against the selected environment.
- Relevant requirement-derived tests cover valid, invalid, and failure cases.
- The corresponding static review has been recorded.
- A result record states what ran and what remains pending.
- Changed contracts are reflected in the relevant Markdown and GitHub task.
- Report material is captured in [report-evidence.md](report-evidence.md), including
  significant decisions, SE concepts, actual contributions, and evidence links.
- Current progress and the next concrete task are refreshed in project-context.md.
- Completion claims reflect observed results.

**Development workflow**

At the start of implementation, checkpoint the reviewed preparation changes in
Git before editing T01, preserving any unrelated user work. Keep each task's code,
tests, and documentation together in small reviewable changes.

Introduce reproducible checks as each component gains implementation: T01 adds
the Maven wrapper and backend CI; T04 adds Android build/lint checks using the
verified toolchain; T06 adds web test/lint/build checks with npm ci. CI runs the
same relevant commands as local development. Database integration checks use
disposable PostgreSQL. Emulator/browser/UAT results remain explicit records when
they are run separately. A green build alone does not establish feature completion.

For T04–T06 follow [ui-guidelines.md](ui-guidelines.md), inspect the first working
screens, and share evidence for early feedback. The user approved the refined
visual direction; further style approval is not a prerequisite for continuation.
Incorporate feedback if supplied. During T07/T09 keep a
small reproducible demo-data fixture and verify startup from the documented steps.
Use test-owned data; preserve any other local reports. The demo needs uncached OSM
tiles from the internet. Record that dependency and rehearse on the demo setup.

**Whole-app run contract**

Applies when the user requests implementation of the complete application.

1. Inspect the current tree and running services. Ensure the reviewed preparation
   is checkpointed in Git before feature edits. Preserve unrelated user changes
   and existing database rows.
2. Implement T01–T07 in dependency order. For each task, build, run its relevant
   tests, fix failures, inspect the result, record evidence, and checkpoint the change.
   Continue automatically to the next task. Routine implementation choices follow
   the written contracts. Ask only about material unresolved choices or actual blockers.
3. Inspect rendered Android/browser screens and apply the UI subtraction pass.
   Exercise real client flows, including report creation with/without a photo, staff
   editing/status/deletion, GPS fallback, and failure/conflict handling. Mocks alone
   cannot establish this integrated result. Record the environment and actual outcomes.
4. Keep test-results.md, report-evidence.md, current progress, and affected issue/board
   status accurate as work lands. Commit task-sized code/test/documentation changes
   together. Preserve report-worthy screenshots and significant fix/retest evidence.
5. Complete feasible technical polish and prepare T08 participant tasks/record sheets.
   Actual volunteer sessions and user feedback remain pending until they happen.
   Continue other technical work if those inputs are unavailable. T09 may consume
   accumulated evidence, but the final coursework package has separate acceptance.

The technical handoff includes functioning PostgreSQL/backend/Android/web flows,
repeatable startup and verification commands, a reproducible demo fixture, observed
test results, representative working-app screenshots, and an honest limitations list.
Do not equate a build, an isolated component, or an unchecked claim with completion.
If interrupted, persist the precise next action and observed blocker in project-context.md.

The remaining human work is an actual visual/usability review, volunteer QA-04/QA-09
sessions, and final report/presentation review. These do not block starting T01.

**Report rationale to reuse**

The selected hybrid architecture gives citizens a native Android interaction and
staff a desktop-oriented browser interface. Both share one backend and persistent
database. A responsive browser application was also technically viable, including
permission-based location and supported mobile photo capture. The team accepted
two clients for the chosen experience and practical Android/Java learning.

PostgreSQL satisfies the persistent database requirement. Local hosting supports
the selected demonstration and removes the database's network dependency. OSM
tiles still need internet access for uncached areas. Supabase remains a possible
future hosting choice.

Status is a selected team extension. The brief's editing requirement is also
demonstrated by correcting description/category. GPS is a convenience whose
failure leaves the mandatory map selection flow usable.

Explain DI/IoC, repositories, transaction boundaries, and layers with actual code
examples when completed. Spring singleton scope has its specific container
meaning. UML diagrams should emphasize component interfaces and one submit
sequence through Android → HTTP → service → repository → PostgreSQL → web.

Kanban is justified by visible work, limited work in progress, flexible ordering,
and course milestones. Record the practices and contributions that actually
occurred. The report covers all six assessed topics and describes tests and real
feedback. Further formatting instructions remain a later course-input item.
