# Test Plan — City Reports

Status: draft (WS 2026/27). Owner: Louis.
This document defines **how** the City Reports system will be tested. It is written
before implementation so the test cases describe intended behaviour and act as the
target the implementation is built toward. Test execution happens in the
integration/QA phase once the code exists.

This plan is the *Softwaretest* (dynamic) half of Verification & Validation.
- **Verification** — does the product meet the requirements?
- **Validation** — are the users (see personas) satisfied in their work environment?

---

## 1. Scope & strategy

- **In scope:** all functional requirements from the Pflichtenheft, tested across the
  four levels below (unit → integration → system → acceptance). The citizen submit
  flow and the staff view/edit/delete flow are the priority paths.
- **Out of scope — non-functional test types.** Dorrhauer's script names four
  non-functional test types; we state explicitly which we do *not* carry out and why,
  so the boundary is deliberate rather than an omission:
  - **Lasttest / Stresstest** (large numbers of simultaneous users) — out of scope;
    this is an academic project with no load/performance requirement.
  - **Usability-Test** (formal test with recruited external users) — a *formal*
    usability study is out of scope. We may, however, do a lightweight usability check
    with a small number of real external users; any such feedback feeds the
    *Validierung* side. Our structured UI checking happens as UAT/Oberflächentests
    against the personas (see §2).
  - **Recovery-Test** (recovery after a system failure, esp. data integrity after
    restore) — out of scope as a dedicated discipline. Basic persistence across a
    restart is nonetheless given by using a real database (NFR-01), not an in-memory
    store.
  - **Penetrationstest** (simulating attackers) — out of scope; no security hardening
    requirement for this project.
- **Also out of scope:** cross-browser matrix testing beyond one modern browser.

## 2. Test levels

| Level | What it checks | Tool | Component |
|-------|----------------|------|-----------|
| Unit | a single class/method/function in isolation | JUnit 5 (backend); Robolectric (Android); Vitest (web) | backend + clients |
| Integration | layers working together (Controller → Service → Repository → DB) | Spring Boot Test + MockMvc | backend |
| System | the running app end-to-end via its HTTP API and its UIs | manual + Postman/curl | backend + clients |
| Acceptance (UAT) | does the app satisfy the personas in their work environment, incl. the UI (Oberflächentests) | manual checklist | Android + Web |

Regression: whenever a bug is fixed, the test that would have caught it is added so
it cannot silently return.

**Where the logic sits vs. where the UI is tested.** Almost all business logic
(validation, persistence, the category rules) lives in the **backend**, so that is
where unit and integration testing are concentrated. The two clients are deliberately
thin — they collect input, call the REST API and render the response — so they have
only a little unit-testable logic: **client-side input validation** (e.g. "a location
is required before submit", "description must not be empty"). Those few cases are
unit-tested on each client (Robolectric on Android, Vitest on web).

The **user interface itself** is not unit-tested; it is verified at the **System** and
**Acceptance (UAT)** levels, where the running app is exercised through its screens.
This is where the **Oberflächentests** and *Bedienerfreundlichkeit* checks that the
project explicitly expects are carried out, thoroughly and against both clients —
following the user-visible feedback described in each test case (e.g. "citizen sees a
message that a location is required"). Report screenshots are taken from these runs of
the real system.

## 3. Test cases (derived from use-cases)

The formal test cases live in **[`test-cases.md`](test-cases.md)**. Each is derived
directly from a use case (`use-cases.md`) and uses the format
**ID · Vorbedingung (precondition) · Eingabedaten (input) · Aktion (action) ·
erwartetes Ergebnis (expected result)**, with the expected result describing the
system's user-visible feedback (per Melcher: tests described in text incl.
*Rückmeldungen*).

There is at least one case per use case, covering the main (happy) path and the key
error/edge cases, and a mapping of each behaviour onto the four test levels below.

### 3a. Verifying non-functional requirements

The test cases in §3 cover the **functional** requirements, because those come from
use cases and reduce cleanly to *input → action → expected result*. The
**non-functional** requirements (NFR-01…NFR-08 in the Pflichtenheft) are
cross-cutting — they constrain every use case rather than belonging to one — so they
are generally *not* expressed as individual test cases. Instead each NFR is verified
by the method recorded against it in the Pflichtenheft, which falls into one of three
kinds and deliberately uses **both halves of V&V**:

- **Inspection** (static / *Softwareinspektion*) — e.g. the language & platform
  constraint (NFR-05) and the OpenStreetMap choice (NFR-06) are confirmed by reading
  the code and build files; the real-database rule (NFR-01) and the REST API (NFR-02)
  are confirmed by inspecting config and the API docs.
- **Test** (dynamic) — some NFRs are partly checked by the dynamic levels: NFR-01 by
  an integration test that writes and reads back across a separate connection; NFR-07
  and NFR-08 (clear feedback / reject invalid input) are the general rule behind
  functional cases that already exist (TC-1.3, TC-1.4, TC-3.2, …).
- **UAT / Oberflächentest** — the usability NFRs (NFR-03 phone-friendly submit, NFR-04
  wide-screen dashboard) are judged in the manual UI walkthrough against the personas,
  not asserted by a pass/fail test.

This split is the reason the QA story is framed as **Verification & Validation** and
not merely "testing": functional behaviour is tested, constraints are inspected, and
user satisfaction is validated through UAT.

### 3b. Test principles (Testprinzipien nach Dorrhauer)

Dorrhauer's script lists six *Testprinzipien* (p. 153–155). We state which our test
cases apply and which we consciously leave out, so the choice is deliberate:

| # | Prinzip (Dorrhauer) | Applied? | How / why |
|---|---------------------|----------|-----------|
| 1 | **Anforderungsbasiert** — test cases derived from the use cases | **Yes** | This is the backbone of our approach: every TC in `test-cases.md` is derived from a use case (UC-1…UC-4). |
| 2 | **Klassenbasiert** — classify inputs into equivalence classes | **Yes** | Inputs are tested per class: valid vs. empty description (TC-1.1 / TC-1.4), location set vs. missing (TC-1.1 / TC-1.3), photo present vs. absent (TC-1.1 / TC-1.2). |
| 3 | **Strukturell** — cover edge/boundary values | **Yes (light)** | Boundary data is in the test data set (§4): coordinate boundaries, overly long description. |
| 4 | **Pfadüberdeckung** — cover all execution paths (white-box) | **No** | Out of scope: we cover every use-case *flow* (main + alternate), not every code path. Full path coverage isn't warranted at this project's scale. |
| 5 | **Testen auf Zufallswerte** — random/fuzz inputs | **No** | Out of scope; not needed for the small, well-specified input space. |
| 6 | **CRUD** — an object runs the full Create-Read-Update-Delete lifecycle | **Yes** | Our four use cases *are* the lifecycle of a Report: UC-1 Create, UC-2 Read, UC-3 Update, UC-4 Delete — so the system-level flow exercises CRUD end to end. |

So our testing is primarily **anforderungsbasiert** (principle 1), reinforced by
**equivalence classes** (2), **boundary values** (3) and a full **CRUD** lifecycle (6);
principles 4 and 5 are deliberately excluded.

## 4. Test data

- A set of valid sample reports (one per category: defect, pollution, parking).
- Edge cases: report with no photo; report at coordinate boundaries; overly long
  title/description; missing required fields.
- A seeded staff user for the staff-only endpoints.

## 5. Tooling (Werkzeugeinsatz)

- **JUnit 5** — backend unit tests (already available via spring-boot-starter-test).
- **Spring Boot Test + MockMvc** — backend integration tests against the web layer.
- **Robolectric** — Android client-side unit tests (input validation logic).
- **Vitest** — web client-side unit tests (input validation logic).
- **Postman / curl** — manual system-level API checks.
- Manual **UI walkthroughs (Oberflächentests)** on Android + web against the UAT
  checklist, which also produce the report screenshots.
- Code changes are reviewed informally via GitHub pull requests before merge.
