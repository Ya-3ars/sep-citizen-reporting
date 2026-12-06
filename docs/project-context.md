# Project context

Updated 2026-12-06. Start here, then read the current task in implementation-plan.md.
This compact record supersedes the earlier onboarding review. The user wants a
prepared implementation plan that cheaper models can follow with limited further
project-level planning.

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
- Parking reports, staff authentication, address search, notifications, and offline
  queues remain deferred.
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
| implementation-plan.md | Decisions, schema/API, failures/retries, client details, T01–T09 dependencies and acceptance, final-report rationale |
| pflichtenheft.md | Core FR-01–09, selected FR-O2/FR-O5, deferred features, NFR-01–08 |
| use-cases.md | UC-1 submit, UC-2 view, UC-3 edit/status, UC-4 delete |
| test-cases.md | 25 functional cases with stable TC IDs |
| test-plan.md | Lecture test taxonomy, QA-01–10, tools, data, execution criteria |
| test-results.md | Actual executions and future result-record format |
| report-evidence.md | Required task wrap-up, report coverage, decision/contribution evidence and artifact index |
| ui-guidelines.md | User-selected retro/serif style, visual tokens, client layouts, accessibility and early review |
| map-compatibility.md | Android dependency feasibility evidence and decision |
| tech-stack.md | Technology explanations for team understanding and the report |
| personas.md | Markus, outdoor citizen reporter, and Sabine, desktop municipal staff |
| ../backend/README.md | PostgreSQL and backend local setup |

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

Base revision was 0a3ad829e9344652544a3ab04a11d6dcd68b73f6 on local/GitHub main,
committed 2026-11-15. GitHub returned only main and no pull requests during review.

T01 is implemented and verified. Backend uses Spring Boot 3.3.5 / Java 17,
Maven wrapper 3.9.9, Flyway 10.10.0, JPA schema validation, and PostgreSQL 16.
Report/Photo mappings include BYTEA, retry identity/hash, and optimistic version.
Unused authentication classes/routes and Spring Security dependencies are removed.
Legacy columns/account tables remain unmapped to preserve data. The V1 migration
handles clean/empty scaffold databases, backfills report rows, and refuses legacy
photo paths requiring explicit import. Six PostgreSQL tests passed, including
migration preservation and repository round-trip/cascade/version/uniqueness.
The application database was backed up to /private/tmp/sep-before-implementation.sql
and successfully migrated at startup. Its report/photo/app_user tables are empty.
T02 create/list/detail/photo routes are implemented; 29 backend tests pass.
T03 versioned edits/deletion are implemented; all 33 backend tests pass.

Android has minSdk 24, compile/target SDK 37, AGP 9.4.1, Gradle 9.6.0, JDK 25 for
Gradle, Java source compatibility 11, and a working map/GPS Activity with SavedStateHandle selection. Its base is
http://127.0.0.1:8080. Re-run adb reverse tcp:8080 tcp:8080 after emulator cold boot.
SDK location is ~/Library/Android/sdk. The installed AVD is Medium_Phone_API_37.0.
The map probe app was removed. The emulator is running for product verification.

Web has React 19.3.1, Vite 8.3.5 in the lockfile, oxlint, a fetch helper and initial
loading/error/empty/table states. CRUD/detail/map screens are implemented with German feedback and conflict handling.
Web lint/build and six component/unit tests pass; the Chrome/API lifecycle test passes.

Maven is available through IntelliJ at /Applications/IntelliJ IDEA.app/Contents/
plugins/maven/lib/maven3/bin/mvn, while the shell PATH lacks mvn. T01 adds a wrapper.
Java 17, 21, and 25 are installed. Docker CLI and standalone docker-compose use
Colima. Colima and the PostgreSQL 16.16 container are running after preparation.
The named volume is sep-cityreports_postgres-data. Committed text/BYTEA survived
a container restart. The temporary probe schema and backend process were cleaned
up. Product persistence/backup tests remain in QA-05. See test-results.md.

**GitHub and process**

Repository https://github.com/Ya-3ars/sep-citizen-reporting contains source/issues.
Project https://github.com/users/Ya-3ars/projects/1 adds Status and custom Owner to
those issues. Existing gh login works with approved network access.

At onboarding there were 37 items, with 12 Done, 2 In Progress, and 23 Todo.
Closed design/scaffold cards represent delivered planning/setup. Requirements #14
and QA #11 had documents but pending review/tooling/execution. The implementation
plan maps T01–T09 to existing issues. Refresh live state when acting on a task.
Preparation updated and verified 33 issue bodies and three titles. Issue/board
statuses were left unchanged. Preparation and T01 are published. T01–T03 are verified; T04 map/GPS is verified on the API 37 emulator; T05 submission is implemented and verified; T06 staff dashboard is verified; next task is T07 integrated QA.
Ensure preparation is checkpointed before feature edits. Each meaningful
task includes report evidence, test results, and a current-state update. Add the
component's repeatable local/CI checks as specified in implementation-plan.md.
For a whole-app implementation request, continue through T01–T07 automatically
with verified task checkpoints and feasible UI polish. The run contract defines
the expected technical handoff. Prepare volunteer UAT materials; real sessions
and final coursework review remain separate human activities. T01–T06 are complete; T07 is next. The backend/test GitHub cards are In Progress.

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
