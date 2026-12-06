# Verification and validation plan

Updated 2026-12-06. Owner Louis. Issues #11, #22, #24, #27, #35.
Product-test execution follows implementation of the corresponding features.
Record observed results in [test-results.md](test-results.md).

Dorrhauer defines verification as meeting requirements and validation as satisfying
users in their working context. Software inspection and executable tests provide
complementary evidence. Cases contain preconditions, inputs, actions, and expected
results. Execution adds date, tester, environment, actual result, and follow-up.
[SE lecture, pages 145–151](../3Software%20Engineering%20ohne%20pw.pdf#page=145)

**Test methods from the lecture**

| Method | Concrete application | Evidence |
|---|---|---|
| Requirements-based | FR/NFR → UC → TC, including GPS/status | TC execution and QA-01 |
| Equivalence classes | Valid/blank/long text, valid/missing/out-of-range coordinates, valid/absent/invalid photo/status | Parameterized cases, QA-02 |
| Structural | Use implementation knowledge of normalization, image checks, retry lookup, transaction errors, and GPS fallback to select internal boundaries | Named code branches and assertions, QA-02 |
| Path coverage | Success/rejection/retry/conflict/rollback and GPS success/denial/timeout paths | Branch report and documented covered paths, QA-02 |
| Random values | Fixed-seed generation of 100 mixed valid/invalid requests | Seed, failures, minimized regression cases, QA-03 |
| CRUD lifecycle | Android submission → web read/edit/resolve/delete, including image cleanup | Cross-client system record, QA-01 |

Input-contract boundary tests establish black-box coverage. Structural cases
additionally use knowledge of the implementation, matching page 155. Document the
paths actually covered. Loops, network behavior, and concurrency make exhaustive
execution-path coverage impractical.
[SE lecture, pages 153–156](../3Software%20Engineering%20ohne%20pw.pdf#page=153)

**Levels and tools**

| Level/activity | Implementation | Evidence |
|---|---|---|
| Unit | JUnit 5/Mockito for backend, JUnit 4 for pure Java Android helpers, Vitest/Testing Library for web state/form logic | Business assertions with valid/error/boundary cases |
| Android component/lifecycle | Robolectric where lifecycle/state needs a local test, Espresso on emulator for controls/permissions/maps | Rotation, retained form state, location fallback, UI interactions |
| Integration | Spring Boot Test/MockMvc and PostgreSQL 16, preferably Testcontainers | HTTP mapping, schema/constraints, rollback, concurrency, photo bytes |
| System | Running backend/DB/Android/web, Playwright for staff browser flow and emulator walkthrough | Actual clients exchanging shared data |
| Regression | Affected suites and core CRUD smoke after changes, a regression case for meaningful bugs | Previously working behavior remains covered |
| Acceptance/UAT | Volunteers perform citizen/staff tasks through screens without code access | Completion, errors, comments, fixes, retest |
| Inspection | Spec/design/code review, oxlint, Android lint, backend SpotBugs when configured | Reviewer, checklist, findings, resolution |

Use a disposable PostgreSQL test database. A shared Testcontainers instance per
suite keeps runs small. A separate local test database is also suitable. Reset
only test-owned data. PostgreSQL-specific bytea, constraints, and transactions are
part of the integration target.

**Bounded QA exercises**

The user requested the different test kinds taught in the lecture. Include each
exercise below in the local coursework system.

| ID | Exercise | Procedure and expected evidence |
|---|---|---|
| QA-01 | Functional/system | Run all TC cases and a cross-client CRUD flow with/without a photo. Record actual results and screenshots |
| QA-02 | Classes/boundaries/structure/paths | Apply the data matrix below, inspect implemented branches, and record tested paths and remaining gaps |
| QA-03 | Random/fuzz | Generate 100 field combinations with seed 42. Valid input persists, invalid input receives defined 4xx errors, row counts remain correct. Retain failing seeds |
| QA-04 | Usability | Two volunteers attempt the guided submission, track by ID, find a report, edit category/text/status, and cancel/confirm deletion. Observe unaided completion, time, mistakes, readability, feedback comprehension. Record actual comments, fixes, retest |
| QA-05 | Recovery/persistence | Save reports/photos, restart app, restart DB, compare IDs/fields/image hashes. Dump test DB, restore into a separate empty test DB, compare again. Interrupt a write and verify rollback or committed-result retry |
| QA-06 | Load | Five concurrent clients for 30 seconds, about 90% reads/10% creates. Record throughput, errors, p50/p95 latency, CPU/memory, row counts |
| QA-07 | Stress | Ten then twenty concurrent clients, 30 seconds per stage. Observe saturation/errors and recovery after load stops. Verify committed data integrity |
| QA-08 | Focused penetration/security | Against loopback test endpoints, try SQL/XSS strings, invalid IDs/enums, oversized/mislabeled images, path-like filenames, unknown server fields, repeated request IDs. Verify safe rendering, controlled errors, image validation, integrity. Record local unauthenticated scope |
| QA-09 | Alpha/beta-style | Internal walkthrough, then small external-user trial through the local demo. Record testers/tasks/findings/fixes/retest. This applies the COTS alpha/beta concepts at coursework scale |
| QA-10 | Static inspection | Inspect requirement/API/schema agreement, use the checklist below, run static tools, record findings |

Load/stress numbers specify the experiment. The brief supplies no response-time
SLA. Record measured performance and implications. The focused security exercise
provides evidence for its tested cases. The tests use synthetic data and the local
system under the team's control.

Implement load/stress with a small Node script using built-in HTTP/fetch. Make
concurrency, duration, seed, and summary reproducible. Cap creation at 200 synthetic
reports per load stage (600 maximum over all three stages). Collect results after each stage. Record CPU/memory observations
as dynamic-analysis evidence. Generated load targets the app API, leaving external
tile services outside the experiment.

The lecture's release candidate, release to manufacturing, and general availability
are release milestones. The coursework's deliverable is the verified submission
version. [SE lecture, pages 157–167](../3Software%20Engineering%20ohne%20pw.pdf#page=157)

**Equivalence and boundary inputs**

| Input | Values |
|---|---|
| Description | absent/null/empty/whitespace, 1/2000/2001 UTF-16 units after strip, umlauts, emoji, line breaks, literal HTML, rejected NUL/unpaired surrogates |
| Category | DEFECT/DAMAGE/POLLUTION/PARKING on create/edit, null/unknown; old DEFECT migrates to DAMAGE |
| Coordinates | absent/null, 0/0, inclusive ±90/±180, just outside limits, six-decimal rounding boundaries |
| Photo | absent, valid JPEG/PNG, zero bytes, MIME mismatch, corrupt bytes, 5 MiB and one byte over, dimension/pixel limits and one over |
| Status | each value, unknown/null, each permitted transition, reopening |
| Identity/version | existing/missing/invalid ID, current/stale/negative/missing version, identical/different content with same request UUID |
| Runtime | precise/approximate/denied/off/timeout GPS, late GPS after manual pin, tile failure, rotation, DB error, lost response after commit |

**Inspection checklist from page 151**

- Data errors — initialization/nulls, text/coordinate/image ranges, enums/timestamps.
- Control errors — transitions, retry termination, complete error paths, stale writes.
- Input/output errors — real image validation, feedback, safe text, retained forms.
- Interface errors — routes/part names, DTOs, status codes, units, schema, transactions.
- Resource management — streams, image buffers, Activity references, map lifecycle,
  cancelled location/network work.
- Exception handling — rollback, accurate error classification, user-safe messages,
  developer logs.

**Execution and completion**

T01–T06 introduce and run tests with each feature. T07 runs QA-01–QA-03 and
QA-05–QA-08/QA-10. T08 runs QA-04/QA-09 and retests changes. Capture screenshots
from working application flows.

Before the final demo, core and selected-feature cases need recorded outcomes.
Fix material failures before calling the corresponding task complete. The report
narrates selected tests, system responses, participant feedback, and resulting
changes. Record any remaining limitations accurately.

Select test-library versions compatible with the current build as suites are
introduced, then lock them. This plan fixes test behavior and coverage goals.

Rework additions (2026-12-07): TC-1.11/12 and TC-5.1–4 add navigation/state and
status-only endpoint checks. Partition numeric input by incomplete/complete/invalid;
test six-digit allocation boundary, concurrent reservation and lost response;
structurally exercise obsolete callbacks and rollback under a reserved ID. Rerun
affected local unit/integration/device/browser/static checks. Earlier bounded load,
recovery and security results remain dated baseline evidence, not new measurements.
