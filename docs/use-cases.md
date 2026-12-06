# Use Cases — City Reports

Status — implementation baseline updated 2026-12-07. Owner Simon. Issue #12.

This document defines the system's behaviour as **use cases**, derived from the core
requirements in the Pflichtenheft and from Melcher's brief (the Lastenheft). The use
cases are the single source the **test cases** are derived from (see
`test-cases.md`), and one of the diagrams below is intended for the final report.

Scope includes the assignment core and selected parking/GPS/status features and citizen status lookup.
GPS extends UC-1 and status editing extends UC-3. The local demonstration has an
anonymous citizen flow and a staff dashboard without login.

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

Source below is Mermaid for the GitHub document. An equivalent will be drawn as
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
        UC5((UC-5<br/>Track status))
    end

    citizen --- UC1
    citizen --- UC5
    staff --- UC2
    staff --- UC3
    staff --- UC4
```

UC-3 and UC-4 have report selection as a precondition. UML include relationships
describe reused behavior. The report diagram can retain these five actor goals.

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
| **Traceability** | FR-01 (submit), FR-02 (category), FR-03 (description), FR-04 (photo, optional), FR-05 (map location), FR-O2 (GPS), FR-O5 (initial status) |

**Main flow**
1. The citizen chooses to create a new report.
2. The citizen selects a **category** (Defekt, Schaden, Verunreinigung or Parkverstoß).
3. The citizen enters a **free-text description** of the problem.
4. The map shows the GPS-prefilled position when permission and a fresh location
   are available. The citizen checks or corrects it by tapping the map. Manual
   selection is available throughout.
5. *(Optional)* the citizen attaches a **photo** from the camera or gallery.
6. The citizen submits the report.
7. The system validates the input, stores the report with its location, description,
   category, optional photo and a creation timestamp in one transaction, with status
   OPEN. A repeated accepted submission is recognized by its request ID.
8. The system confirms to the citizen that the report was received.

**Alternate / exception flows**
- **4a — no location set:** if the citizen tries to submit without a location, the
  system rejects the submission and tells the citizen a location is required; the
  report is not stored.
- **3a — empty description:** if the description is empty, the system rejects the
  submission and asks for a description; the report is not stored.
- **5a — no photo:** the citizen submits without a photo. This is valid; the report
  is stored without an image. *(The photo is explicitly optional.)*
- **4b — GPS denied, unavailable, or timed out:** the citizen selects manually.
  A delayed GPS result preserves a point already chosen by the citizen.
- **5b — invalid photo:** explain the supported types/limits and retain the form
  for correction. Rejected input creates no report.
- **7a — connection or server error:** retain values and photo. If the outcome is
  unknown, state that receipt could not be confirmed. Retry reuses the submission
  ID and content to retrieve the accepted result or create it once. A definite
  transaction failure rolls back both report and photo.
- **7b — submission ID already used with different content:** explain the
  conflict, preserve the accepted report, and avoid a second insertion.
- **4c — map tiles unavailable:** display a failure indication. A previously
  selected position stays usable. Submission still requires a valid position.

**Postcondition**
A new report exists in the system, visible to staff via UC-2, with category,
description, location, creation time, optional photo, and status OPEN. An accepted
retry returns the existing report.

---

## UC-2 — View all reports

| | |
|---|---|
| **ID / Name** | UC-2 · View all submitted reports |
| **Actor** | Staff |
| **Precondition** | The local staff dashboard is open. |
| **Traceability** | FR-06 (view all reports), FR-O5 (display status), FR-09 (shared data) |

**Main flow**
1. The staff member opens the reports overview.
2. The system retrieves all reports.
3. The system displays them as a list, each showing at least category, description
   (or a summary), status, location and whether a photo is attached.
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
| **Traceability** | FR-07 (edit report), FR-O5 (status tracking) |

**Main flow**
1. The staff member opens a report for editing.
2. The system shows the report's current values in an editable form.
3. The staff member edits description, category, or status. Status choices are
   OPEN, IN_PROGRESS, and RESOLVED. Reopening a report is supported.
4. The staff member saves the change.
5. The system validates input and record version, persists the updated report,
   and increments its version.
6. The system confirms the change and shows the updated values.

**Alternate / exception flows**
- **5a — invalid input** (e.g. description cleared): the system rejects the save,
  explains why, and keeps the previous stored values unchanged.
- **1a — report no longer exists** (deleted by someone else in the meantime): the
  system informs the staff member the report is gone and returns them to the list.
- **4a — definite save failure:** roll back and retain edited form values. A lost
  response triggers reload to establish the actual stored values.
- **5b — stale version:** report a conflict and offer reload, preserving the newer
  stored values.
- **4b — cancel editing:** retain the previously stored report.

**Postcondition**
The report reflects the staff member's changes; all other reports are unaffected.

---

## UC-4 — Delete a report

| | |
|---|---|
| **ID / Name** | UC-4 · Delete a report |
| **Actor** | Staff |
| **Precondition** | At least one report exists and the staff member has located it (via UC-2). |
| **Traceability** | FR-08 (delete report) |

The ordinary demonstration deletes a report after resolution, matching the brief.
Deletion is also available for other statuses after explicit confirmation.

**Main flow**
1. The staff member chooses to delete a specific report.
2. The system asks the staff member to confirm the deletion.
3. The staff member confirms.
4. The system verifies the record version and removes the report and its attached
   photo bytes in one database transaction.
5. The system confirms the deletion and the report no longer appears in the list.

**Alternate / exception flows**
- **3a — staff cancels** at the confirmation step: nothing is deleted; the report
  stays in the list.
- **1a — report already deleted:** the system informs the staff member the report no
  longer exists and refreshes the list.
- **4a — definite deletion failure:** roll back, retaining report and photo. A lost
  response triggers refresh to establish whether deletion succeeded.
- **4b — stale version:** report a conflict and ask staff to reload the updated
  report before deciding whether to delete it.

**Postcondition**
The report and its photo no longer exist in the system; other reports are unaffected.

## UC-5 — Track report status

Actor: citizen; precondition: app open, a six-digit report ID is known. Traceability:
FR-O6, TC-5.1–5.4. From home choose Meldung verfolgen, enter the ID using the numeric
keyboard. On the sixth digit the system automatically looks up the status. Show only
Offen/In Bearbeitung/Erledigt and its explanatory text. No other report data is returned.
Incomplete input triggers no lookup. Missing/unsubmitted/deleted IDs show not-found
feedback. Network failure gives retry guidance; IME Done or re-entry retries. Changing
input cancels/invalidates the previous request. Zurück returns home. There is no write.

UC-1 flow refinement (2026-12-07): category/description/location each require valid
input before weiter; photo is skippable. Entering confirmation reserves the shared
six-digit ID. Show that same ID before and after acceptance. Cancellation confirms
discarding; the unused ID remains a gap. Fertig returns home only after acceptance.
Back navigation and recreation retain the draft and reservation. See rework-plan.md.
