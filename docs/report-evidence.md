# Report evidence

Keep report material as implementation proceeds. This is a concise evidence index
and development record, not the final paper or a second specification. The final
paper follows [assignment pages 11–17](../00-Organisatorisches.pdf#page=11) and the
meeting guidance in [project-context.md](project-context.md). On 2026-12-06 the
user knew of no newer course instructions. Check again before final formatting.

## Capture during every implementation task

Before calling a meaningful task complete, add or update one short entry below.
Record it in the same change as the implementation, while the reasoning is known.
For a trivial follow-up, update its existing entry. Do not narrate every edit.

- State the problem, implemented result, and relevant T/FR/UC/issue IDs.
- Record significant decisions, the alternative considered, why it was rejected,
  and the consequence or limitation. Link the current contract rather than copying it.
- Connect the result to a specific SE concept and its actual code/test example.
  Use the lecture page references below when helpful. Avoid unsupported pattern claims.
- Link observed tests, important defects/fixes/retests, and useful screenshots.
  Distinguish chosen, implemented, and verified behavior.
- Identify the actual human/AI implementer and reviewer, date, and commit or
  working-tree state. Planned issue ownership is recorded separately.

If work stops mid-task, record what works, what failed, and the next concrete action
in project-context.md. Save significant reasoning even when the task is incomplete.

## Where information belongs

| Material | Canonical location |
|---|---|
| Current requirements, contract, task order | pflichtenheft.md and implementation-plan.md |
| Current progress, environment, next task/blocker | project-context.md |
| Exact execution, expected/actual outcomes, retest | test-results.md |
| Decision rationale, SE connection, report evidence index | This file |
| Selected screenshots, short measurement summaries, participant notes | evidence/ with links from the relevant entry |
| Source/work tracking | Commit/PR and existing GitHub issues/board |

Keep evidence needed for the report in the repository; temporary /tmp paths do
not serve as durable references. Name artifacts YYYY-MM-DD-task-topic.ext and
record revision/environment in the entry. Retain a few useful images and concise
results rather than build directories or raw logs. Screenshots must identify
whether they show a prototype/probe or the actual application. Use synthetic
report data, participant codes, and excerpts without credentials.

## Coverage of the six assessed topics

The page allocation is a drafting aid for approximately 20 text pages. The brief
does not prescribe a per-topic split. Front matter and bibliography are additional.

| Topic | Text pages | Material to gather as work lands |
|---|---|---|
| Introduction/context | 1 | Brief, local-demo scope, source of requirements |
| Funktionalität | 3 | FR → UC → TC example, core/selected scope, real citizen/staff screenshots, concise results |
| Eingesetzte Technik | 3 | Platform choice and viable alternatives, DB/photo choice, actual versions and framework/build-tool roles |
| Softwarearchitektur | 4 | Component/interface view, one submit sequence, schema excerpt, DTO/service/repository boundaries and actual patterns |
| Projektmanagement | 2 | Why Kanban fits, actual work flow/WIP practice, a few dated board snapshots, scope changes and actual contributions |
| Qualitätssicherung | 5 | Representative cases/results, inspection findings, test levels/methods, failures and regression fixes, participant feedback and changes |
| Werkzeugeinsatz | 2 | Tools actually used, what they did, concrete examples and limits, including AI assistance and human review |

Use a representative UML use-case diagram and explain the engineering decisions.
The functionality section is not a step-by-step user guide. Include the important
working-app screenshots; probe images do not satisfy that final requirement.

Useful theory anchors in 3Software Engineering ohne pw.pdf are process tailoring
(22–39), requirements (65–81), architecture/interfaces (90–100), GUI/messages
(109–116), verification/validation (145–167), and frameworks/patterns (183–201).
2Modellierung_unlocked.pdf supports use cases (58–92), selective class detail
(112–115), and interfaces/sequences/components (150–176). Record the page actually
used when making a specific theoretical claim. Add external source title/URL and
access date when it informs a substantive decision; avoid retrospective invented citations.

## Entry template

Keep most entries around 80–150 words, with links carrying the detail.

```text
E-NNN | date | Txx / issue / requirement | chosen / implemented / verified
Change and reason: problem → decision → alternative/trade-off.
SE/report connection: concept, lecture/source, assessed topic.
Evidence: code/commit, test-result entry, screenshot or defect/retest link.
Limits/next: unverified behavior or consequence that matters.
Contribution: actual implementer/reviewer and nature of AI assistance.
```

## Recorded material

### E-001 — Preparation baseline, 2026-12-06

Scope and contracts are chosen; product functionality remains scaffolded. The user
selected PostgreSQL, GPS fallback, and statuses. Codex prepared the contracts and
test mapping, corrected the platform rationale, and updated 33 GitHub issue bodies.
Android/web share a backend; a responsive web-only solution was also viable. Photo
BYTEA storage and one transaction simplify consistency, with larger DB backups as
a trade-off. Retry IDs/version checks address uncertain writes/concurrent edits.
These are architecture and QA topics, recorded in implementation-plan.md.

Observed setup evidence is in [test-results.md](test-results.md) and
[map-compatibility.md](map-compatibility.md): backend build/startup, PostgreSQL
restart persistence, and Android map probe passed. OSMDroid is archived; product
flows and API 24 runtime remain unverified. Evidence artifacts are linked there.
State is an uncommitted preparation tree based on 0a3ad82. Codex performed the
recorded preparation checks; no independent human test session is claimed.

### E-002 — Institutional visual direction, 2026-12-06

Chosen for T04–T06; implementation and usability validation remain pending. The
user proposed public institutional sites and confirmed five choices: a shared
Android/web style, serif throughout, monochrome with restrained red, roomy
overview/detail on wide screens, and composed flat controls. This supersedes the
generic teal/Material appearance. Codex inspected the Federal Reserve homepage
and CSS; Congress.gov presented an access check. Source URLs, observations, and
specific tokens are in [ui-guidelines.md](ui-guidelines.md). The linked style sheet
is a design specimen. Both fonts and controls preserve readable sizes and feedback.

Report connection: GUI/messages (SE pp.109–116), usability and validation (QA-04/09),
and the consequences of design choices. The visual preference is user input; it
does not establish usability. Codex authored the guideline/specimen and the user
selected the direction. No working-screen review or participant test is claimed.
Codex also rendered and visually inspected the specimen. Calculated contrast on
white is 17.93:1 for primary text, 7.00:1 for secondary text, 8.15:1 for error text,
and 4.54:1 for input borders. These verify the chosen palette pairs, not complete
application accessibility. The PNG and source-reference screenshot are linked
from the guideline and retained under evidence/.
The [initial specimen](evidence/2026-12-06-ui-style-sheet-initial.png) is retained
to distinguish this first direction from the subsequent refinement.

### E-003 — Minimalism refinement, 2026-12-06

The user clarified the target as minimalism/fake retro and requested explicit
rules against generic generated-design habits. Codex reviewed its own draft,
replaced framed status badges and heavy filled primary actions, and added rules
against decorative cards, invented dashboard elements, repeated copy, and nostalgic
ornaments. A subtraction pass now checks that every element serves information,
action, or state. The guide and specimen carry the updated baseline for T04–T06.

This is user-directed design refinement, relevant to GUI design and iteration in
the report. It is not a validated method of identifying AI-generated interfaces.
The user supplied the intent; Codex translated it into concrete rules. Actual app
usability and user acceptance remain pending, with accessibility requirements intact.
Codex rendered and visually inspected the [refined specimen](evidence/2026-12-06-ui-style-sheet.png);
no clipping or overlap was observed. The palette and its verified contrast are unchanged.
The user subsequently said they liked the result. This records approval of the
refined visual direction; it is not a working-app UAT result.

### E-004 — T01 database foundation, 2026-12-06

Codex implemented versioned Flyway migrations and JPA validation, replacing runtime
schema generation. PostgreSQL integration tests exercise real constraints and BYTEA
storage in isolated test schemas. Existing report data is backfilled without deleting
rows; legacy image paths stop migration until an explicit import preserves bytes.
The unused auth scaffold was retired while old DB columns/tables may remain unmapped.

Six tests and startup on the existing database passed. A CHAR/VARCHAR mismatch
caught by schema validation was corrected and retested. See test-results.md and
backend/src/test for evidence. This supports persistence design, interface consistency,
verification and regression testing (Dorrhauer pp.145–167). T01 is verified; API and
client flows remain pending. Codex implemented and inspected the change; planned
issue ownership remains distinct from actual work.

### E-005 — T02 atomic submission and reads, 2026-12-06

Codex implemented DTO-based multipart creation, image validation, metadata reads,
and centralized German errors. An immutable submission fingerprint and unique UUID
make uncertain retries safe; collision recovery runs outside the failed transaction.
Photos share the report transaction and are loaded separately from list metadata.
These demonstrate interface contracts, separation of responsibilities, transactional
consistency, equivalence classes/boundaries and structural failure-path testing.
All 29 backend tests passed, including concurrent requests and injected rollback;
see test-results.md. Actual client flows remain pending. Codex implemented and
reviewed this milestone; no independent human acceptance is claimed.

### E-006 — T03 concurrent staff writes, 2026-12-06

Codex implemented full editable-field replacement and versioned deletion. Explicit
version comparison provides clear stale-client feedback; JPA optimistic locking at
flush also protects overlapping transactions. Cascading photo removal shares the
transaction, as verified with an injected failure. The original creation fingerprint
survives staff changes so lost-response retries still reconcile correctly. All 33
backend tests passed (test-results.md). This supplies concrete concurrency, CRUD,
rollback and regression evidence for architecture/QA. Browser interaction remains
pending T06; Codex performed implementation and inspection.

### E-007 — T04 citizen map and location, 2026-12-06

Codex implemented lifecycle-aware OSMDroid and foreground location lookup with a
single ten-second deadline, bounded network-provider fallback, manual selection,
and SavedStateHandle coordinates. Cancellation prevents late GPS overwriting a
manual choice. Map viewport and selected position are distinct; zero is valid.
The actual API37 app rendered tiles and passed map/recreation, GPS and fallback
checks (test-results.md). Early screen review corrected inherited Material styling.
This links GUI design, resource lifetime, failure paths and test-driven defect
correction to concrete code. OSMDroid's archived status remains a limitation.
Codex implemented/reviewed; volunteer usability remains pending.

### E-008 — T05 retained citizen submissions, 2026-12-06

Codex implemented the required form, camera/picker hooks, EXIF-aware bounded JPEG
preparation, Retrofit submission and immutable retry state. Values/paths stay in
SavedStateHandle; image bytes stay outside Bundles. Network uncertainty keeps the
submitted snapshot locked, while definitive rejection permits correction. Confirmed
success clears the form. This makes resource lifetime and transaction boundaries
visible in the citizen interaction. Device tests verified real photo/no-photo API
flows and lost-response retry; test-results.md records fixes and remaining system-UI
checks. Actual application data was preserved; synthetic test IDs were cleaned up.
Codex implemented and reviewed. Volunteer acceptance remains pending.

### E-009 — T06 staff register, 2026-12-06

Codex implemented the German serif register/detail UI with Leaflet, photo display,
editable fields, version conflicts, confirmation dialogs and retained drafts.
A relative /api proxy avoids cross-origin deployment assumptions in the local demo.
Component tests verify validation/cancel/conflicts; actual Chrome/API tests verify
the lifecycle and safe text rendering. Visual/keyboard inspection corrected link
hit areas, post-delete focus and enlarged-layout behavior. The resulting container
queries respond to usable content width. This supplies GUI iteration, component/
system testing and regression evidence (test-results.md). Screenshots show the real
application with synthetic test data. Codex implemented/reviewed; UAT remains pending.

### E-010 — T07 integrated QA and recovery, 2026-12-06

Codex added structural GPS/EXIF tests, rollback and connection-classification tests,
static analysis/coverage, browser failure scenarios and isolated HTTP/recovery scripts.
Real DB outage testing exposed a masked connection error; exception-chain inspection
fixed 503 feedback and the complete backup/recovery exercise passed. Defensive copies
resolved mutable-representation findings. Boundary, random, structural, concurrency,
recovery, bounded load/stress and focused security checks provide distinct evidence
for Dorrhauer's verification methods (SE pp.145–167). Backend coverage is 93.1% lines /
86.3% branches; it is not exhaustive path coverage. Actual results, limitations and
significant defect/retest records are in [test-results.md](test-results.md), with
[measurement](evidence/2026-12-06-qa-http.json),
[recovery](evidence/2026-12-06-qa-recovery.json) and
[suite](evidence/2026-12-06-verification.json) summaries. Codex implemented, inspected
and ran these checks; planned issue owners did not thereby become actual reviewers.

### E-011 — Working-client polish and handoff, 2026-12-06

Codex exercised Android camera/picker cancellation, permission denial/approximate
location and enlarged text. Two Android-created reports traversed real staff editing,
status changes and deletion. Screenshots of the [citizen form](evidence/2026-12-06-android-form.png),
[photo preview](evidence/2026-12-06-android-photo.png),
[large text](evidence/2026-12-06-android-large-text.png) and
[staff view of the captured photo](evidence/2026-12-06-cross-client-24.png) show the
implemented application with synthetic content. Inspection prompted clearing stale
success feedback when a new draft begins; regression passed. Empty messages and
unnecessary UI decoration were removed in the subtraction pass. This is internal
GUI verification, not volunteer acceptance. [Startup/demo instructions](demo.md),
seeded examples and [UAT materials](uat.md) are ready. Actual volunteers, final paper,
presentation and independent human review remain T08/T09. Codex performed this work.

Final handoff: code commit 7d243bb passed backend/Android/web CI. The
[dated Kanban snapshot](evidence/2026-12-06-kanban-handoff.json) records completed technical cards and pending human/report work. Final system-picker selection/removal and startup restart checks are recorded in test-results.md.

### E-012 — Shared report ID, status lookup and migration, 2026-12-07

The user requested a five-step flow and anonymous status lookup after discussing
tracking with Melcher. The approved design uses the existing report ID on both
clients, padded to six digits. Reserving the ID before confirmation avoids displaying
one number and submitting another. A durable UUID reservation and row lock reconcile
concurrent/retried requests; abandoned numbers remain gaps and submitted reservations
survive deletion. Allocation stops after999999. The status endpoint returns exactly
one status property, with no-store, within the existing local-demo access model.
Four categories distinguish Defekt/Schaden and enable the selected parking extension.
V2 preserves the old visible Schaden meaning by migrating DEFECT to DAMAGE.

Codex implemented/inspected this change; the user supplied and approved the behavior.
All41 backend tests and SpotBugs passed, including schema upgrade/photo preservation,
reservation concurrency, status-only responses, reserved rollback retry, deleted UUID
retirement and the numeric limit. The actual application DB also migrated successfully;
[backup comparison](evidence/2026-12-07-migration-preservation.json) confirms every
pre-existing report field and photo bytes, apart from the approved category code
change. This is requirements evolution, transactional design, interface minimization,
boundary testing and regression evidence. It does not establish public deployment
security or volunteer acceptance. See rework-plan.md and test-results.md.

### E-013 — Guided clients and feedback-driven rework, 2026-12-07

The user supplied detailed changes to the working app: centered five-step reporting,
square category radios, mandatory-step guidance, padded map/photo frames, matching
confirmation/receipt IDs, a numeric status lookup, and revised staff information
hierarchy. Codex implemented the flow as small retained state values in the existing
ViewModel and adapted the React register/detail without changing the chosen stack.
Numeric lookup is debounced and obsolete callbacks cannot replace the current result.
Old draft semantics and pending UUIDs survive upgrade; process-restored tracking
refreshes and confirmed receipts remain until fertig. Documentation now traces
FR-O1/FR-O6 through UC-5 and TC-1.11/12, TC-5.1–4.

Device and browser regression, actual camera capture and a cross-client walkthrough
verify behavior. Inspection found and corrected a grey focus highlight after numeric
keyboard Done and fixed-width navigation text wrapping at enlarged font size. Tests
and screenshot inspection supply the fix/retest evidence in test-results.md. Selected
artifacts: [photo frame](evidence/2026-12-07-android-photo.png),
[confirmation](evidence/2026-12-07-android-confirmation.png),
[tracking](evidence/2026-12-07-android-tracking-in_progress.png), and
[staff detail](evidence/2026-12-07-cross-client.png). These are synthetic test reports.
The user is the source of real design feedback; Codex did implementation and technical
inspection. No volunteer session, independent human review or fabricated group
contribution is implied. Updated uat.md remains ready for actual participants.

Recovery verification was extended to the new reservation ledger. Restart and backup
restoration preserve unfinished IDs as well as485 synthetic reports/photo hashes;
bounded HTTP/random/security/load checks also passed again. Dated artifacts are in
test-results.md. The production demo's original data remained intact. This supplies
regression evidence for the new durable state rather than relying on the prior run.

Publication: backend0f0d938 and client/QA7603aa0 are pushed; all three CI workflows
passed for7603aa0 (links in test-results.md). The
[rework Kanban snapshot](evidence/2026-12-07-kanban-handoff.json) records delivery and
pending human coursework. Historical HTML remains untouched. Future sessions should
start from project-context.md and rework-plan.md.


### E-014 — Second author-feedback round, 2026-12-07

The project author clarified that centering meant horizontal alignment and identified
moving GPS/status content, inconsistent media sizes, duplicate receipt navigation,
moving staff actions and temporary save feedback. [user-feedback.md](user-feedback.md)
records both rounds, exact agreed behavior and immutable historical screenshot links.
Codex implemented/inspected/tested this round; the author supplied the feedback and
clarifications. Independent volunteer acceptance remains pending.

Shared Android frame measurements and top anchors keep ordinary pages consistent;
image cropping affects only display. Reserved GPS space and a separate status heading
prevent movement. Keyboard insets hide the © 2026 footer without resizing media.
After successful submission only fertig leaves the receipt. Staff actions share a
fixed row; existing updatedAt/version provide persistent edit feedback with no schema
change. Accessible live save announcements remain available.

This supplies requirements clarification, iterative GUI design (Dorrhauer SE109–116),
component/integration/system regression and validation evidence (SE145–167). Browser
testing found immediate submission when React reused the read-mode button as a submit
button; separate keyed controls fixed it and both browser scenarios passed. Selected
before/after pairs and actual verification are in user-feedback.md/test-results.md.
A screenshot is evidence of implementation; improved usability still requires the
user’s next review or volunteer observations. Historical HTML/screenshots are retained.


Refinement code/evidence is published as f281f99 with passing Android/web CI; links
are in test-results.md. The [dated board snapshot](evidence/feedback-round-2/kanban.json)
records completed technical cards and the separate pending volunteer activity.

### E-015 — Report preparation and read-only data audit, 2026-12-07

The user requested the current database count, remaining GitHub work, a short startup
guide, and an evidence-based report/presentation package. Codex checked the assignment
PDF, relevant Dorrhauer lecture pages, Melcher meeting notes, implemented code, actual
test results and live GitHub issues. [STARTUP.md](../STARTUP.md) describes existing
Mac services/emulator setup without resetting data. Commands were checked against
scripts/dev.py and this environment; services were not restarted for a docs-only task.

[report/README.md](../report/README.md) indexes the German writing foundation for
roughly 20 text pages, all six assessed areas, exact deadlines, four rendered UML/
architecture models, captioned current/historical screenshots, QA and feedback,
30-minute presentation/demo plan, remaining work and unfilled human evidence.
Source diagrams were checked against code and visually inspected; copied artifacts
retain SHA-256 provenance. Fresh Chrome screenshots only opened existing report22.
The course PDFs remain local and historical HTML remains untouched.

Read-only SQL, API and refreshed website agree on five reports:22,23,49,63,64,
sequence64. The reservation ledger contains35 rows:27 submitted (22 since deleted),
8 unsubmitted. Older sequence gaps predate the ledger; not every missing ID proves
a deletion. Existing record versions also remained unchanged. See the
[audit](../report/assets/evidence/database-audit.json). No application data changed.

The writing package corrects old planning claims: validation is explicit service
code, Maven is the wrapper, Spring singleton scope is container-local, and actual
test databases/instrumentation must not be called Testcontainers/Robolectric runs.
This is traceability, model selection and retrospective inspection evidence. It
does not invent UAT results, group contributions, rehearsals or final submission.
Diagram/pattern preparation is delivered; final writing, voluntary UAT and submission
remain tracked separately. Application suites were not rerun for documentation.
GitHub #13/#37 are now complete; #28–#32 remain In Progress with links to the
delivered material and explicit remaining work. Before/after issue and board
snapshots are preserved in report/assets/evidence; eleven issues remain open.
Documentation verification checked138 local links, all copied/new artifact hashes,
34 unchanged source copies, JSON parsing, PNG/SVG integrity and final board/issue
agreement. HTML and application source files are unchanged.

### E-016 — Code inspection, error handling and language-compliant source package, 2026-12-07

The project author requested a proportionate source inspection and asked why GitHub
showed about 5% Python. Codex reviewed the application and helpers, improved dense
formatting, split Android rendering into named responsibilities, and corrected two
web transport-error behaviors with failing-before/passing-after tests.
[code-review.md](code-review.md) records the findings, strengths, remaining debt and
verification limits. [Report supplement 09](../report/09-codequalitaet-und-abgabe.md)
provides material for architecture, QA and development-tool sections.

This is static inspection plus component/integration/system regression evidence
(Dorrhauer SE 145–160). Fresh-emulator failures also demonstrate why test fixtures
and synchronization matter: corrected focus/inset/dialog assumptions pass all 15
device tests. Backend 41, Android local 5, web 10 and two browser scenarios passed;
full results and preservation checks are in test-results.md. Browser screenshots
now use generated output paths, protecting historical report evidence.

Python's 5.10% was 11,367 counted bytes in three optional launch/demo/recovery tools.
No application feature or build depends on them. The author's explicit decision
was to retain those tools in Git and omit them from the source ZIP. .gitattributes
and scripts/package-submission.mjs implement that choice without changing GitHub's
language classification. STARTUP.md uses Java/npm/Docker directly; SUBMISSION.md
explains the package, prerequisites and exclusions. Necessary SQL/XML/build
configuration remains included.

Existing application data, emulator state, HTML and historical screenshots were
preserved. The author selected the scope; Codex performed the code/doc changes and
technical checks. No human peer review, UAT, rehearsal or final submission is implied.

Milestone 16f1b19 passed all three application CI workflows. The Python-free archive
also built all three components from a fresh extraction using installed toolchains/
caches. The dated submission-check.json records the tested source revision and
commands; subsequent documentation-only changes are included by regenerating the
final archive. GitHub #28/#32 record this evidence; #36 tracks package preparation
as In Progress while actual coursework upload/printing remains open.

### E-017 — Teammate onboarding, 2026-12-07

At the author's request, Codex added [TEAM-HANDOVER.md](../TEAM-HANDOVER.md), a short
German entry point for teammates. Live GitHub issues/board confirmed eleven open
cards. The guide maps their planned owners to concrete remaining work, links the
startup/report/UAT/submission material, and explains how to record results and
close tasks. It adds no claim of human work already performed. README and the
report index link it prominently. Local links and diff checks verify this docs-only
change; application suites need no rerun. Historical HTML and running services remain unchanged.

### E-018 — Source ZIP scope clarification, 2026-12-07

The author clarified the assignment's „Quelltext (als ZIP-Archiv)“: package the
application for source inspection/local reproduction, and leave report material,
screenshots, evidence, planning and onboarding documents outside it. Codex corrected
the packager to use an explicit allowed-path list and added SOURCE-README.md as the
sole minimal setup document. All other material remains in the repository.

The 121-file source package contains all 120 previously verified application/build/
test/resource files unchanged, plus the standalone README. A full archive comparison
and integrity/scope checks passed; details are in test-results.md and the dated
source-only-package.json. This verifies packaging without claiming another execution
of the unchanged application suites. Old broader archives are explicitly superseded.

At the author's request, the 6a5e820 source ZIP was also published as an asset on
[GitHub release source-6a5e820](https://github.com/Ya-3ars/sep-citizen-reporting/releases/tag/source-6a5e820).
GitHub confirms an uploaded 224620-byte ZIP with SHA-256
ea702329ea34f2f1b7192775b5edd1008b9934066077d311b020eb77ba0694f1, matching the verified
local file. The release is a project snapshot, not the university submission.
README/SUBMISSION distinguish the named asset from GitHub's broader automatic archives.
