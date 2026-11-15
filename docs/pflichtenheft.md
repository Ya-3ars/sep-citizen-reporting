# Pflichtenheft — City Reports

Status: draft (WS 2026/27). Owner: Anna. Issue #14.

## 0. Nature of this document

There is **no external customer** in this project, so this is **not** a contractual
Lastenheft/Pflichtenheft. Instead:

- **Lastenheft** (the requirement *source*) = Prof. Melcher's assignment brief
  (`00-Organisatorisches.pdf`, slide 7). We treat the brief as the customer
  requirement.
- **Pflichtenheft** (this document) = our structured, prioritised requirements
  specification: *how* we will satisfy the brief. Each requirement is typed
  (functional / non-functional), prioritised, traced back to its source and forward
  to the use case that realises it.

Contractual elements (delivery terms, acceptance clauses, pricing) are deliberately
omitted — they have no meaning without a customer and are out of scope for this
module.

Scope is the **core** functionality the assignment asks for. Team-added ideas are
recorded in §4 as explicitly optional so the boundary is visible, but they are not
specified in depth (Melcher: do the asked-for scope well rather than adding
unrequested functionality).

## 1. Purpose & context

City Reports lets **citizens** report defects and pollution in public space, each
with a category, a free-text description, a map location and an optional photo, and
lets **city staff** view, edit and delete those reports. Citizens use a native
**Android app**; staff use a **web dashboard**; both share one **Spring Boot backend**
with a persistent **PostgreSQL (Supabase)** database. See `personas.md` for the two
intended users and `use-cases.md` for the behaviour.

## 2. Priorities & sources

- **Priority:** *Core* = required to satisfy the brief; *Optional* = valuable but
  explicitly not required.
- **Source:** *Brief* = stated in Melcher's assignment; *Implied* = necessary
  consequence of the brief; *Team* = our own addition.

## 3. Functional requirements (core)

Each maps to a use case (`use-cases.md`) and is covered by test cases
(`test-cases.md`).

| ID | Requirement | Actor | Priority | Source | Use case | Tests |
|----|-------------|-------|----------|--------|----------|-------|
| **FR-01** | A citizen can submit a report. | Citizen | Core | Brief | UC-1 | TC-1.1, TC-1.5 |
| **FR-02** | A report has a category (defect or pollution). | Citizen | Core | Brief | UC-1 | TC-1.1, TC-1.2 |
| **FR-03** | A report has a free-text description; it is mandatory. | Citizen | Core | Brief | UC-1 | TC-1.1, TC-1.4 |
| **FR-04** | A citizen can optionally attach a photo to a report. | Citizen | Core | Brief | UC-1 | TC-1.1, TC-1.2 |
| **FR-05** | A citizen sets the report location by selecting a point on a map; it is mandatory. | Citizen | Core | Brief | UC-1 | TC-1.1, TC-1.3 |
| **FR-06** | A staff member can view all submitted reports, including each report's detail, photo and location. | Staff | Core | Brief | UC-2 | TC-2.1, TC-2.2 |
| **FR-07** | A staff member can edit a report's details. | Staff | Core | Brief | UC-3 | TC-3.1, TC-3.2 |
| **FR-08** | A staff member can delete a report. | Staff | Core | Brief | UC-4 | TC-4.1, TC-4.2 |
| **FR-09** | Reports submitted by citizens are visible to staff — i.e. data is shared through one central store. | Both | Core | Implied | UC-1→UC-2 | TC-1.1 + TC-2.1 |

## 4. Functional requirements (optional)

Recorded for completeness and to mark the scope boundary; **not** specified as full
use cases and not planned for this iteration unless core work finishes early.

| ID | Requirement | Actor | Priority | Source |
|----|-------------|-------|----------|--------|
| FR-O1 | Parking-violation report category (3rd category). | Citizen | Optional | Brief (marked optional) |
| FR-O2 | GPS auto-fill of the map location on the device. | Citizen | Optional | Team |
| FR-O3 | Staff authentication / login. | Staff | Optional | Team |
| FR-O4 | Map overview of all report locations for staff. | Staff | Optional | Team |
| FR-O5 | Report status tracking (open → in progress → resolved). | Staff | Optional | Team |

## 5. Non-functional requirements

Unlike functional requirements, NFRs are cross-cutting (they constrain *all* use
cases), so most are **not** verified by a single `input → expected result` test case.
Each therefore carries a **verification method**: *Inspection* (static check of
code/config/stack — the Softwareinspektion half of V&V), *Integration test*, or
*UAT / Oberflächentest* (manual walkthrough against the personas). Two of them
(NFR-07, NFR-08) are the generalised rule behind functional test cases that already
exist, so they are verified by those TCs.

| ID | Requirement | Category | Priority | Verification method | Rationale / source |
|----|-------------|----------|----------|---------------------|--------------------|
| **NFR-01** | Data is held in a **persistent, real database** (PostgreSQL via Supabase), not an in-memory store. | Reliability / data | Core | Inspection (config) + integration test: write then read back via a separate connection | Explicit Melcher requirement; reports must survive restarts and be shared across clients. |
| **NFR-02** | Citizen and staff clients communicate with the backend over a documented **REST/HTTP API** returning JSON. | Interoperability | Core | Inspection (API docs) + system level: both clients consume the same API | Two heterogeneous clients (Android + web) share one backend. See Schnittstellen. |
| **NFR-03** | The citizen submit flow is **usable on a phone, outdoors, one-handed**, and requires no account. | Usability | Core | UAT / Oberflächentest against persona Markus | Persona Markus; Melcher stressed Bedienerfreundlichkeit + appealing UI. |
| **NFR-04** | The staff dashboard is a **wide-screen web UI** suited to processing many reports. | Usability | Core | UAT / Oberflächentest against persona Sabine | Persona Sabine; matches the hybrid architecture decision. |
| **NFR-05** | The system is implemented in **Java (backend + Android) and JavaScript/TypeScript (web)**; mobile client is **Android**. | Constraint | Core | Inspection (codebase / build files) | Mandatory language/platform constraint from the brief. |
| **NFR-06** | Map data and rendering use **OpenStreetMap** (Leaflet on web, OSMDroid on Android). | Constraint / tech | Core | Inspection (dependencies) + UAT: map renders and is interactive | Recommended by the brief; map is core functionality. |
| **NFR-07** | Every action gives the user clear **feedback** (success confirmation or a specific error message). | Usability | Core | Covered by functional test cases TC-1.1, TC-1.3–1.5, TC-3.1–3.2, TC-4.1 (+ UAT) | Generalises the use cases' feedback flows; Melcher wants feedback described. |
| **NFR-08** | Invalid input is **rejected with a specific message** and never silently stored. | Robustness | Core | Covered by functional test cases TC-1.3, TC-1.4, TC-3.2 | Generalises the UC-1/UC-3 exception flows. |

## 6. Traceability summary

```
Brief (Lastenheft)
   └── Pflichtenheft requirement (FR-xx / NFR-xx)   ← this document
          └── Use case (UC-x)                        ← use-cases.md
                 └── Test case (TC-x.y)              ← test-cases.md
                        └── Test level (unit/integration/system/UAT)
                                                      ← test-plan.md
```

Every core functional requirement (FR-01…FR-09) traces forward to exactly one use
case and at least two test cases, and back to the brief or a necessary implication of
it. The non-functional requirements are verified through a mix of the usability
(UAT) checklist and the integration tests against the real database.
