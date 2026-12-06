# Pflichtenheft — City Reports

Status — implementation baseline updated 2026-12-07. Owner Anna. Issue #14.
Technical contract and tasks are in [implementation-plan.md](implementation-plan.md).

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

Scope includes the assignment core plus the user-selected GPS prefill and report
status features. Their team origin remains recorded in §4.

The exact wording on assignment page 7 is “mit Ortsangabe (auf Karte), textueller
Beschreibung und ggf. einem Foto” and “diese Meldungen einsehen, ggf. bearbeiten
und nach Erledigung wieder löschen.” Description and map location are required.
Attaching a photo to a particular report is optional. Staff editing includes
category/description changes. Status tracking is a selected extension.

## 1. Purpose & context

City Reports lets **citizens** report defects and pollution in public space, each
with a category, a free-text description, a map location and an optional photo, and
lets **city staff** view, edit and delete those reports. Citizens use a native
**Android app**; staff use a **web dashboard**; both share one **Spring Boot backend**
with a persistent **local PostgreSQL** database. See `personas.md` for the two
intended users and `use-cases.md` for the behaviour.

## 2. Priorities & sources

- **Priority** — Core covers the brief, Selected covers approved team additions,
  and Deferred covers optional functionality outside this iteration.
- **Source:** *Brief* = stated in Melcher's assignment; *Implied* = necessary
  consequence of the brief; *Team* = our own addition.

## 3. Functional requirements (core)

Each maps to a use case (`use-cases.md`) and is covered by test cases
(`test-cases.md`).

| ID | Requirement | Actor | Priority | Source | Use case | Tests |
|----|-------------|-------|----------|--------|----------|-------|
| **FR-01** | A citizen can submit a report. | Citizen | Core | Brief | UC-1 | TC-1.1, TC-1.5 |
| **FR-02** | A report has a category: Defekt, Schaden, Verunreinigung or Parkverstoß (FR-O1 selected). | Citizen | Core | Brief | UC-1 | TC-1.1, TC-1.2 |
| **FR-03** | A report has a free-text description; it is mandatory. | Citizen | Core | Brief | UC-1 | TC-1.1, TC-1.4 |
| **FR-04** | A citizen can optionally attach a photo to a report. | Citizen | Core | Brief | UC-1 | TC-1.1, TC-1.2 |
| **FR-05** | A report has a required location shown on a map, set by manual selection or GPS prefill with correction available. | Citizen | Core | Brief | UC-1 | TC-1.1, TC-1.3 |
| **FR-06** | A staff member can view all submitted reports, including each report's detail, photo and location. | Staff | Core | Brief | UC-2 | TC-2.1, TC-2.2 |
| **FR-07** | A staff member can edit a report's details. | Staff | Core | Brief | UC-3 | TC-3.1, TC-3.2 |
| **FR-08** | A staff member can delete a report. | Staff | Core | Brief | UC-4 | TC-4.1, TC-4.2 |
| **FR-09** | Reports submitted by citizens are visible to staff — i.e. data is shared through one central store. | Both | Core | Implied | UC-1→UC-2 | TC-1.1 + TC-2.1 |

## 4. Team extensions and deferred requirements

Original IDs are preserved. The user selected FR-O2/FR-O5 on 2026-12-06 and FR-O1/FR-O6 on 2026-12-07.

| ID | Requirement | Actor | Priority | Source | Use case and tests |
|----|-------------|-------|----------|--------|--------------------|
| FR-O1 | Parking-violation report category | Citizen | Selected | Brief, explicitly optional; user approval | UC-1, TC-1.11 |
| FR-O2 | GPS prefill, with manual map selection on denial/failure and user correction | Citizen | Selected | User decision | UC-1, TC-1.6–1.8 |
| FR-O3 | Staff authentication/login | Staff | Deferred | Team | Local demonstration uses loopback access |
| FR-O4 | Map overview of all reports | Staff | Deferred | Team | UC-2 includes a map for an individual report |
| FR-O5 | Report status OPEN / IN_PROGRESS / RESOLVED, editable by staff | Staff | Selected | User decision | UC-1/UC-2/UC-3, TC-3.5 |
| FR-O6 | Citizen views only current status by shared six-digit report ID, reserved before submission | Citizen | Selected | User decision, 2026-12-07 | UC-5, TC-5.1–5.4, TC-1.12 |

## 5. Non-functional requirements

Non-functional requirements describe qualities and constraints. Each has an
observable verification method. Inspections, executable tests, and user sessions
contribute complementary evidence. Record results through the test plan.

| ID | Requirement | Category | Priority | Verification method | Rationale / source |
|----|-------------|----------|----------|---------------------|--------------------|
| **NFR-01** | Reports and photos are held in **persistent local PostgreSQL**. | Reliability / data | Core | Inspection + PostgreSQL integration tests + application/DB restart + backup/restore, QA-05 | Explicit Melcher requirement; reports must survive restarts and be shared across clients. |
| **NFR-02** | Citizen and staff clients communicate with the backend over the documented **REST/HTTP API**, using JSON metadata and multipart/image transfer for photos. | Interoperability | Core | Inspection (API docs) + system level: both clients consume the same API | Two heterogeneous clients (Android + web) share one backend. See Schnittstellen. |
| **NFR-03** | The citizen submit flow is **usable on a phone, outdoors, one-handed**, and requires no account. | Usability | Core | Observed submit tasks and volunteer feedback, QA-04/QA-09 | Persona Markus; Melcher stressed Bedienerfreundlichkeit + appealing UI. |
| **NFR-04** | The staff dashboard is a **wide-screen web UI** suited to processing many reports. | Usability | Core | Observed staff tasks and volunteer feedback, QA-04/QA-09 | Persona Sabine; matches the hybrid architecture decision. |
| **NFR-05** | The system is implemented in **Java (backend + Android) and JavaScript/TypeScript (web)**; mobile client is **Android**. | Constraint | Core | Inspection (codebase / build files) | Brief permits Java and/or JS/TS and requires Android for mobile. The chosen language split is a team decision. |
| **NFR-06** | Map data and rendering use **OpenStreetMap** (Leaflet on web, OSMDroid on Android). | Constraint / tech | Core | Inspection (dependencies) + UAT: map renders and is interactive | OSM/Leaflet are brief recommendations. Library selections are team decisions. Map location is core functionality. |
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

Each core requirement traces to its source, use cases, and tests. FR-09 spans
submission and viewing. Selected GPS/status features retain their FR-O identifiers
and join the same traceability chain. NFR verification methods are recorded above
and in the QA plan.
