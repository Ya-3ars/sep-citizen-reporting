# Code-quality inspection and source-package language audit

Inspected 7 December 2026, starting from b8ce917. Reviewer/changes: Codex, at the
project author's request. This is a source inspection plus technical verification,
not an independent human peer review or acceptance session.

## Assessment for this university project

The application has a suitable small-project structure. Controllers, services,
repositories and DTOs have distinguishable responsibilities; client state and API
calls do not contain SQL. The web UI separates the overview, detail, map and modal.
Android keeps draft/network state in its ViewModel and has dedicated location and
photo helpers. The code is traceable through a report's creation/edit/delete flow.
An enterprise architecture or a rewrite is not warranted.

The main maintainability weakness was compressed formatting and Android's single
large rendering method. The cleanup uses normal readable formatting and named
rendering methods for screen, navigation, form, photo, feedback, submission and
tracking. One Activity remains reasonable for this bounded flow. It also retains
platform/lifecycle wiring and media sizing; if the scope grows, map handling and
tracking state would be sensible future extraction points.

## Scope and evidence-based findings

Read all production Java/JavaScript modules, schema migrations, configuration,
request/error paths, platform lifecycle/photo/location code, core tests, CI and the
three Python helpers. Reviewed representative test implementation in depth rather
than using test counts as a quality measure.

| Finding | Change / disposition |
|---|---|
| Dense Java/JS/CSS and a long combined Android renderer made review difficult | Google Java Format 1.24.0 in AOSP/4-space style; Prettier 3.6.2 for web source/tests; renderer split into focused private methods. Web formatting check added to CI. |
| Web fetch could remain pending indefinitely | 25-second deadline includes response reading; cancellation releases the UI and preserves uncertainty about committed writes. No automatic write replay. |
| Malformed successful JSON exposed raw parser errors | ApiError with INVALID_RESPONSE and a readable unconfirmed-outcome message. |
| Repeated browser checks overwrote dated report screenshots | Every automatic browser screenshot now uses Playwright testInfo.outputPath; selected historical evidence stays unchanged. |
| Fresh emulator checks depended on prior IME setup/focus behavior | Explicit software-keyboard prerequisite; hint checked on focus before keyboard dismissal; layout test waits for IME insets with a bounded wait; dialog buttons use an explicit dialog root. |
| Python looked like part of the submitted application | Verified three optional orchestration helpers only; excluded from source archive, direct non-Python startup documented, archive checks added. |
| Shared development DB could accumulate test IDs | Browser/API target overrides allow isolated runs; this review uses an owned disposable DB and separate temporary emulator. |

## Positive checks and limits

- Database schema constraints, parameterized queries, immutable creation fingerprint,
  reservation locking and optimistic versions protect the relevant data transitions.
- Report/photo creation and deletion use actual transactions. Tests cover rollback,
  duplicate/repeated creation and conflicting staff writes; list reads avoid loading
  every image body or performing a query per report.
- Uploaded photos are decoded/checked, not trusted solely by filename; Android
  bounds and orients its preview/upload data and avoids large Bundle payloads.
- Tracking returns status only. Its generation counter prevents old callbacks from
  replacing a newer result. GPS has a bounded deadline, cancellation and manual fallback.
- Web content is rendered as text, and deletion has a real modal confirmation.
  Error messages preserve drafts and distinguish uncertain transport from confirmed results.
- Cleanup is proportional: no new state framework, microservice split, generic
  repository layer or dependency upgrade campaign was introduced.

Remaining modest debt: Android uses string keys in SavedStateHandle and some German
messages in Java rather than resources. Two scaffold smoke tests remain and should
not be counted as substantive business coverage. A validation starter is present
but validation is implemented explicitly in ReportRules/PhotoService. These do not
make the small application spaghetti code; they should be reconsidered if scope grows.

Android lint passes with no errors and 25 warnings: mostly dependency/version/catalog
advice, two unused dimensions, two map-touch accessibility warnings and two label/hint
warnings. These are recorded, not globally suppressed. Full assistive-technology,
physical-device and minimum-API validation remain outside the performed checks.
OSMDroid's archived status and local-only unauthenticated operation remain the
previously documented limitations; neither is treated as evidence of public readiness.

## Verification

- Java syntax-tree comparison: 43 of 46 files have identical type/member trees after
  cleanup, ignoring comments and import ordering. The three intentional changes are
  MainActivity, GuidedFlowTest and LayoutStabilityTest.
- Backend: 41 tests and SpotBugs (0 findings), clean verify passed.
- Android: 5 local unit tests, lint, app and instrumentation builds passed.
- Web: 10 tests, lint, formatting check and production build passed. Before the fix,
  new tests demonstrated the pending request and raw parser-error behavior.
- Real Chrome: 2 complete scenarios passed against a separate API/database; screenshots
  were written into generated test output, preserving historical report figures.
- Android: all 15 device tests passed on a separate API-37 emulator. Data preservation is recorded in
  [evidence/2026-12-07-code-quality-runtime.json](evidence/2026-12-07-code-quality-runtime.json).
- Source ZIP: package-submission.mjs verifies ZIP integrity, required source/build
  files, absence of Python, and absence of generated/private directories. Backend,
  web and Android built successfully from a clean extraction of 16f1b19 using the
  installed toolchains and dependency caches; see the
  [package record](evidence/2026-12-07-submission-check.json). This does not replace human UAT.

## Why GitHub showed Python

GitHub's language API at the inspection baseline returned 222765 counted bytes:
Java 158699, JavaScript 43571, Python 11367, CSS 5118, PLpgSQL 3691, HTML 319.
Python was therefore 5.10%, based on source bytes across the repository, including
utilities. It was not 5% of application functionality.

| File | Bytes at inspection | Role |
|---|---:|---|
| scripts/dev.py | 3094 | Starts Docker/Java/Vite processes; no business logic |
| scripts/demo-data.py | 2448 | Optional creation of two synthetic demo reports |
| scripts/qa-recovery.py | 5825 | Disposable test DB/process/backup orchestration |

Python was chosen for convenient standard-library process, filesystem and HTTP
support. JavaScript could implement all three without changing the application.
The author instead selected exclusion from the submission ZIP because none is needed
to build/run it. The helpers remain transparently in Git, and can still appear in
GitHub's language chart. export-ignore affects archives, not language classification.

Assignment p8 says “Java und/oder JavaScript (ggf. TypeScript)” for the application.
It does not explicitly discuss utility scripts. The submitted application source
uses Java/JavaScript and does not require a Python interpreter. XML/SQL/configuration
and supplied build wrappers are necessary non-application-language artifacts.
See [SUBMISSION.md](../SUBMISSION.md) for exact packaging/startup rules.
