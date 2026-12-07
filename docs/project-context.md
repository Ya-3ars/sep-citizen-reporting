# Project context

Updated 2026-12-07. Code-quality inspection and submission packaging now follow the
second author-feedback round. See code-review.md and ../SUBMISSION.md. Java/web
formatting is readable, Android rendering has focused methods, and web requests
have a 25-second deadline with clear uncertain-outcome errors. All 41 backend,
5 Android local, 15 device, 10 web and 2 browser checks passed during this review.
The three optional Python orchestration helpers stay in Git but are excluded from
the source ZIP. They are not application/build dependencies;
do not port them unless separately requested. ../STARTUP.md uses direct Java/npm/
Docker commands. node scripts/package-submission.mjs packages a clean committed
revision into .run/submission/ and verifies contents/integrity. The author clarified
that Quelltext means source only: android/, backend/, web/, compose.yaml and a
standalone SOURCE-README.md. Reports, screenshots/evidence, plans, team/AI documents
and scripts stay in Git and are excluded from the ZIP. Use the new
city-reports-source-*.zip filename; earlier broader archives are superseded. Historical HTML and
screenshots remain unchanged. Technical inspection is not independent human UAT.
Code milestone 16f1b19 is published with passing backend/Android/web CI. All three
components also built from a fresh extracted source ZIP with no Python files. See
evidence/2026-12-07-submission-check.json for exact scope. Regenerate the archive
after future changes; #36 remains In Progress until actual final submission.
The source-only ZIP at 6a5e820 is published as the named asset on GitHub release
source-6a5e820 (links in ../SUBMISSION.md). GitHub's automatic repository archives
are broader and are not the selected source submission. Later documentation-only
commits do not change this snapshot's application inputs.

The second author-feedback round is implemented: upper Android
content alignment, matching frames/display-only photo crop, stable GPS/status,
receipt Back lock and © 2026 footer; fixed staff actions and persistent edit time.
See user-feedback.md for both real feedback rounds and before/after screenshots.
Original flow/tracking milestones0f0d938/7603aa0 remain the backend/client baseline.
Refinement milestone f281f99 is published; Android and web CI passed.
Current technical verification is in test-results.md; human UAT(T08) and final
coursework(T09) remain separate pending activities.
The report preparation package is now in ../report/README.md: German chapter outline,
verified PDF/lecture references, four rendered diagrams, current/historical screenshots,
QA/feedback evidence, presentation plan and honest human-record templates. Read it
before writing the final coursework. ../STARTUP.md is the short Mac startup guide.
On 2026-12-07 a read-only check found five live reports (22,23,49,63,64), matching
PostgreSQL, API and refreshed web UI; sequence64 is an identifier, not a row count.
Start here, then read the relevant contract/task in implementation-plan.md.

**Current decisions**

- Hybrid architecture, selected 2026-10-23, uses Android Java/XML for citizens,
  React/JavaScript for staff, and Spring Boot/Java 17 for shared logic.
- Local PostgreSQL 16 is selected for development and the laptop/emulator demo.
  Melcher required persistent storage. Supabase was the user's suggestion.
- Assignment page 7 requires description and map location. A photo is optional on
  each report, and photo support belongs to the core application.
- Staff view/edit/delete is required. Category/description editing satisfies the
  edit behavior. The user selected OPEN/IN_PROGRESS/RESOLVED status tracking too.
- GPS prefill is selected with manual map selection and correction available.
  The staff detail includes a location map. A multi-report overview remains optional.
- Four categories are selected: DEFECT=Defekt, DAMAGE=Schaden, POLLUTION=Verunreinigung,
  PARKING=Parkverstoß. V2 migrates old DEFECT to DAMAGE to preserve its visible meaning.
- Citizen tracking uses the same report ID as staff, padded to six digits. The ID is
  reserved before confirmation using a stable UUID. Abandoned numbers leave gaps;
  deleted numbers are never reused. Capacity is999999 with controlled exhaustion.
  Tracking returns only status, never description/location/photo.
- Staff authentication, address search, notifications, and offline queues remain deferred.
- Agent-selected implementation defaults are German UI text, one photo per report,
  transactional photo bytes in PostgreSQL, creation retry IDs, optimistic write
  versions, and a same-origin web API proxy. Exact contracts are in the plan.
- OSMDroid compatibility is checked in an isolated probe. See map-compatibility.md
  for the result and the archived-library decision before map work.
- City Reports is a working name. HTML files remain historical overviews for the
  user. Markdown carries current requirements, contracts, and implementation notes.
- The user selected minimalism/fake retro for both clients: serif throughout,
  white space, thin rules, square flat controls, black/white, red for errors/deletion,
  and natural-colour maps/photos. The staff view uses a roomy overview beside detail
  on wide screens. Exact tokens, font fallback, and responsive rules are in
  ui-guidelines.md. Priorities are minimal chrome, plain status text, modest outlined
  actions, useful copy, and a subtraction pass against generic template habits.
  The earlier teal/Material default and framed status badges are superseded.
  The user approved the refined specimen on 2026-12-06. This is visual-direction
  approval, not acceptance testing of a working application.

**Read only what the task needs**

| Document | Role |
|---|---|
| ../TEAM-HANDOVER.md | Short German onboarding for teammates: first steps, GitHub issues/board, planned responsibilities and materials |
| implementation-plan.md | Decisions, schema/API, failures/retries, client details, T01–T09 dependencies and acceptance, final-report rationale |
| pflichtenheft.md | Core FR-01–09, selected FR-O2/FR-O5, deferred features, NFR-01–08 |
| use-cases.md | UC-1 submit, UC-2 view, UC-3 edit/status, UC-4 delete, UC-5 track status |
| test-cases.md | 31 functional cases with stable TC IDs, including guided flow/tracking |
| test-plan.md | Lecture test taxonomy, QA-01–10, tools, data, execution criteria |
| test-results.md | Actual executions and future result-record format |
| report-evidence.md | Required task wrap-up, report coverage, decision/contribution evidence and artifact index |
| user-feedback.md | Actual project-author feedback, approved responses, historical and current screenshots |
| code-review.md | University-level code inspection, maintainability fixes, language audit and verification limits |
| ui-guidelines.md | User-selected retro/serif style, visual tokens, client layouts, accessibility and early review |
| map-compatibility.md | Android dependency feasibility evidence and decision |
| tech-stack.md | Technology explanations for team understanding and the report |
| personas.md | Markus, outdoor citizen reporter, and Sabine, desktop municipal staff |
| ../backend/README.md | PostgreSQL and backend local setup |
| ../STARTUP.md | Short step-by-step startup/shutdown on the current Mac |
| ../SUBMISSION.md | Reproducible source ZIP with all build inputs and no optional Python helpers |
| ../SOURCE-README.md | Standalone setup/build/test instructions included in the source-only archive |
| ../report/README.md | Report/presentation writing package; requirements, outline, diagrams, figures, evidence and remaining human work |

**Source authority and theory**

The assignment is ../00-Organisatorisches.pdf. Pages 7–8 define functionality and
language/platform constraints. Pages 11–17 define assessed content and submission.
Java and/or JS/TS are allowed. Mobile must be Android. OSM/Leaflet are suggestions.

Dorrhauer's ../3Software Engineering ohne pw.pdf supplies process tailoring
(pp.22–39), requirements (65–81), interfaces/architecture (90–100), GUI and messages
(109–116), V&V/test methods (145–167), frameworks/REST/patterns (183–201).
The six Testprinzipien are on 154–156. Structural testing uses algorithm knowledge.

../2Modellierung_unlocked.pdf supplies model purpose/UML selection (6–54), personas
and use cases (58–92), proportionate class detail (112–115), interfaces/sequences/
components (150–176), and relational modelling (183–205).

Course PDFs are local and gitignored. The active GitHub issue bodies were aligned
with this plan. Historical HTML and older discussions retain superseded assumptions.
Code and actual test runs establish what has been implemented.

**Implementation snapshot**

T01–T07 were technically completed on2026-12-06 (7d243bb; three CI jobs passed).
The2026-12-07 rework adds five horizontally centered citizen steps, four category radios, framed
map/photo, pre-submit ID reservation, retained receipt and a separate tracking route.
Normal portrait fits; small/landscape/keyboard/enlarged text can scroll. Required-step
next is grey but explains invalid input. Fertig becomes available only after acceptance.
Ordinary pages now share upper content alignment; confirmation stays centered.
Map/photo/tracking share dimensions, preview cropping preserves the upload, and GPS
feedback/Status: labels stay anchored. A slim © 2026 footer hides for the keyboard.
Home/back preserve drafts; explicit cancellation confirms discard. Only fertig exits
a successful receipt; visible/system Back do nothing there. Legacy saved draft
categories/UUIDs and restored receipts are retained; restored tracking refreshes.

Java17/Spring Boot3.3.5 uses persistent PostgreSQL16, Flyway V1/V2 and Hibernate
schema validation. Input validation is explicit ReportRules/PhotoService code;
the DTOs do not use Bean Validation annotations. Maven uses wrapper3.9.9.
Reservation row locking serializes same-UUID submission. Report/photo/submitted flag
share one transaction; retained reservation prevents retry recreation after deletion.
Existing optimistic versions and immutable original fingerprints remain. Actual prior
reports22/23 and photo bytes were compared against the pre-V2 backup and preserved.
Only test-owned records are removed. Legacy unused columns/tables remain harmless.

Android minSdk24, compile/target37, AGP9.4.1, Gradle9.6, JDK25 (Java source11).
Runtime tested on Medium_Phone_API_37.0. API base http://127.0.0.1:8080 through adb
reverse. Reapply reverse after cold boot. OSMDroid is archived; API24 and physical
runtime remain unverified. React19/Vite8 uses relative /api proxy and responsive
register/detail, all four editable categories and padded shared IDs. Detail/masthead
are centered, map/photo framed; table columns Meldung/Status/Eingang/Kategorie. The staff action row stays below
date/edit time in both modes; version0 means bearbeitet: original, otherwise show
updatedAt. No second-round backend/schema change was necessary.

Current verification: 41 backend tests + SpotBugs; 5 Android local unit tests + 15 device
tests + lint; 10 web component/unit tests, 2 browser scenarios + format/lint/build. Device checks
cover gating/back/cancel, map lifecycle/GPS, photo/no-photo API submission, lost
responses, restored state and obsolete tracking callbacks. Actual camera/Chrome/
Android tracking walkthrough and screenshots are in dated evidence. Bounded
load/security/recovery checks were rerun on2026-12-07, now including the reservation
ledger and unfinished allocation after restart/restore. See dated JSON results.
Author feedback is recorded in user-feedback.md; it is not independent volunteer UAT.
Human UAT, physical-device testing and full assistive-technology evaluation remain pending.

../STARTUP.md, README.md and demo.md give direct startup/verification with no Python.
scripts/dev.py is an optional repository-only launcher, excluded from the submission
ZIP along with demo-data.py and qa-recovery.py. Java17 on this Mac is at
/Users/I750121/Library/Java/JavaVirtualMachines/temurin-17.0.21/Contents/Home.
SDK: ~/Library/Android/sdk. Docker uses Colima +standalone docker-compose; persistent
volume sep-cityreports_postgres-data. Test databases/schemas are separate. Local API/site
are http://127.0.0.1:8080 / http://127.0.0.1:5173. Keep private staff access local;
a short tracking number does not provide authorization to the staff routes.

**GitHub and process**

Repository https://github.com/Ya-3ars/sep-citizen-reporting contains source/issues.
Project https://github.com/users/Ya-3ars/projects/1 adds Status and custom Owner to
those issues. Existing gh login works with approved network access.

Implementation milestones are committed on main and published to GitHub. The task
board records verified delivery separately from human acceptance and final coursework.
T01–T07 are complete; rework is tracked on their corresponding cards. T08 materials are in uat.md; next human work is two volunteer
sessions, observation/feedback, fixes and retest. T09 final report/presentation remains
pending. Recheck current GitHub status and CI when resuming; use test-results.md and
report-evidence.md for substantiated claims. Keep recording report material with each
substantive change. Do not maintain historical HTML.
The report-preparation handoff closes diagram task #13 and pattern documentation
#37; #28–#32 have prepared writing material and remain In Progress. Eleven issues
remain open after this handoff. ../report/05-restarbeiten.md and the before/after
GitHub snapshots record what is prepared versus still awaiting actual completion.

Planned roles are Simon architecture/backend, Anna PM, Yoana Android, Charlene web,
and Louis QA/documentation. Kanban uses Todo/In Progress/Done, pull-based work,
course milestones, and a stated WIP limit of two cards per person. Record actual
practices and contribution evidence when reporting the process.

**Melcher's meeting guidance and deadlines**

Do the core well, including visual quality, usability, UI tests, and QA. Explain
selected tests in prose with real participant feedback and system responses. Use
screenshots of the implemented system. Mockups may contribute early user feedback.
A local running app supplies the requested screenshots.

The final report should use concise architecture/interface views or a sequence
through the layers, a representative UML use case, and traceability to tests.
Keep personas/BPMN proportionate. The report covers SE work rather than a user
manual. An outlook is optional. Justified text was requested and a template was
expected. On 2026-12-06 the user knew of no additional instructions. Check again
before final formatting.

Both report and presentation cover functionality, employed technology, architecture,
project management, QA, and tools. Explain frameworks/build tools in the technology
section and development tools under Werkzeugeinsatz as Melcher requested.

The interim dates are 2026-10-26, 2026-11-16, and 2026-12-07. On 2027-01-08 the
printed report in a Schnellhefter and report PDF are due at 12:00. Deliver print to
Melcher/Frau Liew/Frau Paul or by post, and upload PDF through OpenOLAT. Slides PDF
(OpenOLAT) and source ZIP (Seafile) are due at 15:00. The presentation lasts 30
minutes including demo/questions/hands-on use and involves all team members.
The report is approximately 20 A4 text pages, excluding front matter/bibliography.

Claude's old memory is readable at ~/.claude/projects/-Users-I750121-Desktop-
ClaudiusMuellhalde/memory/. It contains superseded decisions, including the erroneous
Supabase requirement. The user's free Mobbin account limited useful reference
access, so the visual direction now comes from their stated preferences and public
institutional sites. Federal Reserve was inspected; Congress.gov blocked automated
viewing. Use the current Markdown record for future work.
