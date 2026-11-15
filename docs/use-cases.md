# Use Cases — City Reports

Status: draft (WS 2026/27). Owner: Simon. Issue #12.

This document defines the system's behaviour as **use cases**, derived from the core
requirements in the Pflichtenheft and from Melcher's brief (the Lastenheft). The use
cases are the single source the **test cases** are derived from (see
`test-cases.md`), and one of the diagrams below is intended for the final report.

Scope here is the **core** functionality only (the features the assignment asks for).
Optional/team-idea features (parking category, staff login, GPS auto-fill, staff map
overview, status tracking) are listed in the Pflichtenheft but are intentionally not
specified as full use cases.

---

## Actors

| Actor | Description | Primary device |
|-------|-------------|----------------|
| **Citizen** (Markus, see personas) | Member of the public who reports a defect or pollution in public space. Unauthenticated. | Android app |
| **Staff** (Sabine, see personas) | Municipal employee who processes reports. | Web dashboard |

The **System** (Spring Boot backend + its two clients + the database) is the subject,
not an actor.

---

## Use-case diagram

Source below is Mermaid so it renders on GitHub/Pages; an equivalent will be drawn as
a proper UML use-case diagram for the report (one of these diagrams goes into the
final report, per Melcher).

```mermaid
flowchart LR
    citizen([Citizen])
    staff([Staff])

    subgraph System["City Reports"]
        UC1((UC-1<br/>Submit report))
        UC2((UC-2<br/>View all reports))
        UC3((UC-3<br/>Edit report))
        UC4((UC-4<br/>Delete report))
    end

    citizen --- UC1
    staff --- UC2
    staff --- UC3
    staff --- UC4
```

Relationships to note for the UML version:
- UC-3 and UC-4 operate on a report the staff member has located via UC-2, so both
  have an implicit *«include»* of "find/select a report" — in a formal diagram this
  can be left as a precondition rather than a separate bubble, to keep it readable.
- There is no actor overlap: citizens only submit, staff only manage. This clean
  split is deliberate (it mirrors the two clients and the two personas).

---

## Use-case template

Each use case uses the same structure so the test cases can map onto it field-by-field:

- **ID / Name**
- **Actor** — who initiates it
- **Precondition** — what must be true before it starts
- **Main flow** — the happy path, numbered
- **Alternate / exception flows** — deviations, keyed to a step
- **Postcondition** — what is true afterwards
- **Traceability** — the Pflichtenheft requirement IDs it realises

---

## UC-1 — Submit a report

| | |
|---|---|
| **ID / Name** | UC-1 · Submit a report |
| **Actor** | Citizen |
| **Precondition** | The citizen has the app open. No account or login is required. |
| **Traceability** | FR-01 (submit), FR-02 (category), FR-03 (description), FR-04 (photo, optional), FR-05 (map location) |

**Main flow**
1. The citizen chooses to create a new report.
2. The citizen selects a **category** (defect or pollution).
3. The citizen enters a **free-text description** of the problem.
4. The citizen sets the **location** by tapping a point on the map.
5. *(Optional)* the citizen attaches a **photo** from the camera or gallery.
6. The citizen submits the report.
7. The system validates the input, stores the report with its location, description,
   category, optional photo and a creation timestamp, and sets its initial state.
8. The system confirms to the citizen that the report was received.

**Alternate / exception flows**
- **4a — no location set:** if the citizen tries to submit without a location, the
  system rejects the submission and tells the citizen a location is required; the
  report is not stored.
- **3a — empty description:** if the description is empty, the system rejects the
  submission and asks for a description; the report is not stored.
- **5a — no photo:** the citizen submits without a photo. This is valid; the report
  is stored without an image. *(The photo is explicitly optional.)*
- **7a — submission fails (no connection / server error):** the system informs the
  citizen the report could not be sent. The form keeps the values the citizen already
  entered (in memory) so they can press submit again without re-typing; nothing is
  stored on the server. *(This is a simple "don't discard the input on error" — not an
  offline queue or automatic resend, and it does not survive the app being closed.)*

**Postcondition**
A new report exists in the system, visible to staff via UC-2, with category,
description, location, creation time, optional photo, and an initial state.

---

## UC-2 — View all reports

| | |
|---|---|
| **ID / Name** | UC-2 · View all submitted reports |
| **Actor** | Staff |
| **Precondition** | The staff dashboard is open (and, if staff login is enabled, the staff member is authenticated). |
| **Traceability** | FR-06 (view all reports) |

**Main flow**
1. The staff member opens the reports overview.
2. The system retrieves all reports.
3. The system displays them as a list, each showing at least category, description
   (or a summary), location and whether a photo is attached.
4. The staff member selects a report to see its full detail, including the photo and
   the location on a map.

**Alternate / exception flows**
- **3a — no reports yet:** the system shows an empty-state message instead of a list;
  this is not an error.
- **2a — retrieval fails (server/DB unavailable):** the system shows an error state
  telling the staff member the reports could not be loaded, rather than a blank page.

**Postcondition**
The staff member can see the current set of reports; system state is unchanged (read
only).

---

## UC-3 — Edit a report

| | |
|---|---|
| **ID / Name** | UC-3 · Edit report details |
| **Actor** | Staff |
| **Precondition** | At least one report exists and the staff member has opened it (via UC-2). |
| **Traceability** | FR-07 (edit report) |

**Main flow**
1. The staff member opens a report for editing.
2. The system shows the report's current values in an editable form.
3. The staff member changes one or more fields (e.g. corrects the category or edits
   the description).
4. The staff member saves the change.
5. The system validates the input and persists the updated report.
6. The system confirms the change and shows the updated values.

**Alternate / exception flows**
- **5a — invalid input** (e.g. description cleared): the system rejects the save,
  explains why, and keeps the previous stored values unchanged.
- **1a — report no longer exists** (deleted by someone else in the meantime): the
  system informs the staff member the report is gone and returns them to the list.
- **4a — save fails (server/DB error):** the system reports the failure; the stored
  report is left unchanged.

**Postcondition**
The report reflects the staff member's changes; all other reports are unaffected.

---

## UC-4 — Delete a report

| | |
|---|---|
| **ID / Name** | UC-4 · Delete a resolved report |
| **Actor** | Staff |
| **Precondition** | At least one report exists and the staff member has located it (via UC-2). |
| **Traceability** | FR-08 (delete report) |

**Main flow**
1. The staff member chooses to delete a specific report.
2. The system asks the staff member to confirm the deletion.
3. The staff member confirms.
4. The system removes the report and its attached photo from the store.
5. The system confirms the deletion and the report no longer appears in the list.

**Alternate / exception flows**
- **3a — staff cancels** at the confirmation step: nothing is deleted; the report
  stays in the list.
- **1a — report already deleted:** the system informs the staff member the report no
  longer exists and refreshes the list.
- **4a — deletion fails (server/DB error):** the system reports the failure; the
  report is still present.

**Postcondition**
The report and its photo no longer exist in the system; other reports are unaffected.
