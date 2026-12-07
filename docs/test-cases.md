# Test Cases — City Reports

Status — specification updated 2026-12-07. Planned owner Louis. Technical execution
is recorded in test-results.md; human UAT is pending.
There are 31 functional cases. QA-01–QA-10 in test-plan.md cover the wider methods.
Issues #11 (test plan), #12 (use cases).

These formal test cases implement the functional coverage in `test-plan.md`. **Every case is
derived from a use case** (`use-cases.md`) and carries its UC ID, so the chain
*requirement → use case → test case* is traceable — this is the traceability Melcher
asked to make visible in the report.

Format per the test plan: **ID · Vorbedingung (precondition) · Eingabedaten (input) ·
Aktion (action) · erwartetes Ergebnis (expected result).** Following Melcher's steer
that tests are described in text **including the system's feedback (Rückmeldung)**,
the "expected result" column states not just the stored/technical outcome but **what
the user actually sees** — the confirmation or error message. The report will narrate
the key cases in prose; the tables here are the backing detail.

Coverage target (from the test plan): at least one case per use case, covering the
main/happy path and the key error/edge cases. Each table below groups the cases for
one use case: the first row is the happy path, the rest are the alternate/exception
flows from that use case.

---

## UC-1 — Submit a report

| ID | Vorbedingung | Eingabedaten | Aktion | Erwartetes Ergebnis (incl. feedback) |
|----|--------------|--------------|--------|--------------------------------------|
| TC-1.1 | App open, backend reachable | Category = defect, description = "Broken paving slab", location tapped on map, photo attached | Submit the report | Report and photo are stored atomically with category, description, location, timestamp and status OPEN. **Citizen sees a confirmation that the report was received.** |
| TC-1.2 | App open, backend reachable | Category = pollution, description = "Overflowing bin", location tapped, **no photo** | Submit the report | Report is stored **without** a photo (photo is optional). Citizen sees the same success confirmation. |
| TC-1.3 | App open | Description + category set, **no location** | Attempt to submit | Submission is rejected; **citizen sees a message that a location is required.** Nothing is stored. |
| TC-1.4 | App open | Category + location set, **empty description** | Attempt to submit | Submission is rejected; **citizen sees a prompt to enter a description.** Nothing is stored. |
| TC-1.5 | App open, **backend unreachable** (no connection) | Otherwise valid report | Submit the report | **Citizen sees a message that the report could not be sent.** The form retains values and photo for retry. This case simulates failure before the request reaches the server, so nothing is stored. TC-1.10 covers an uncertain outcome after commit. |
| TC-1.6 | Location permission granted, provider returns a fresh position | Precise and approximate location variants | Start a report and obtain location, then correct the pin | Map displays the obtained point and permits correction. Submission uses the visible selected position. |
| TC-1.7 | Location denied, provider off, or lookup exceeds ten seconds | Valid category/description | Select a location manually and submit | Helpful location feedback is shown. Manual selection and submission work in each variant. |
| TC-1.8 | Form open, GPS lookup outstanding | User-selected pin and entered fields | Choose a pin before GPS returns, rotate/background the app, simulate tile failure | Late GPS preserves the manual pin. Form state survives rotation. Tile failure is visible. An existing selected position remains usable. |
| TC-1.9 | Form with otherwise valid data | Wrong/corrupt/oversized image and pixel-limit variants | Attach and submit | Specific validation feedback. No report/photo persists for rejected input. User can correct/remove the image and submit. |
| TC-1.10 | Valid report committed but response lost | Same request UUID and identical fields/photo | Retry, including two simultaneous identical requests. Then send changed content with that UUID | Identical retry returns the same report ID with no duplicate live report/photo. Changed content returns 409. Form is cleared only after confirmed acceptance. |

## UC-2 — View all reports

| ID | Vorbedingung | Eingabedaten | Aktion | Erwartetes Ergebnis (incl. feedback) |
|----|--------------|--------------|--------|--------------------------------------|
| TC-2.1 | ≥ 1 report exists | — | Open the reports overview | All reports are listed, each showing the shared six-digit ID, description/summary, status, date and category. Selecting one **shows its full detail with the photo and the location on a map.** |
| TC-2.2 | **No reports exist** | — | Open the reports overview | **Staff sees an empty-state message** ("no reports yet"), not an error and not a blank page. |
| TC-2.3 | Backend/DB **unavailable** | — | Open the reports overview | **Staff sees an error state** saying reports could not be loaded, with no blank/broken page. |

## UC-3 — Edit a report

| ID | Vorbedingung | Eingabedaten | Aktion | Erwartetes Ergebnis (incl. feedback) |
|----|--------------|--------------|--------|--------------------------------------|
| TC-3.1 | A report is open for editing | Change category from defect → pollution; edit description | Save the change | Updated values are persisted. **Staff sees a save confirmation** and the updated values displayed. |
| TC-3.2 | A report is open for editing | **Cleared (empty) description** | Save the change | Save is rejected; **staff sees a validation message**; the previously stored values remain unchanged. |
| TC-3.3 | A report is open for editing; it was **deleted elsewhere** meanwhile | Any change | Save the change | **Staff is told the report no longer exists** and is returned to the list. |
| TC-3.4 | A report is open for editing; definite backend/DB **transaction failure** on save | Valid change | Save the change | **Staff sees a failure message**; the stored report is left unchanged. |
| TC-3.5 | Report exists with status OPEN | IN_PROGRESS, RESOLVED, and reopening to OPEN | Save each change, reload detail/list | Selected status persists and is visible in both views. Editing category/description still works independently. |
| TC-3.6 | Two staff views loaded the same version | Different valid edits | Save in view A, then save stale view B | A succeeds. B gets 409 and clear reload feedback. A's data is preserved. |
| TC-3.7 | Report open for editing | Unsaved category/description/status changes | Cancel editing | Original stored values remain. The detail returns to the stored report. |

## UC-4 — Delete a report

| ID | Vorbedingung | Eingabedaten | Aktion | Erwartetes Ergebnis (incl. feedback) |
|----|--------------|--------------|--------|--------------------------------------|
| TC-4.1 | ≥ 1 report exists and is located | That report's identity | Delete it and confirm when asked | Report and its photo bytes are removed atomically. **Staff sees a deletion confirmation** and the report is gone from the list. |
| TC-4.2 | ≥ 1 report exists and is located | That report's identity | Start deletion, then **cancel** at the confirmation | Nothing is deleted; **the report stays in the list.** |
| TC-4.3 | The report was **already deleted** | That report's identity | Confirm deletion | **Staff is told the report no longer exists**; the list refreshes. |
| TC-4.4 | ≥ 1 report exists; definite backend/DB **transaction failure** on delete | That report's identity | Delete and confirm | **Staff sees a failure message**; the report is still present. |
| TC-4.5 | Report changed since staff opened the delete dialog | Stale version | Confirm deletion | 409 with reload feedback. The updated report and its photo remain present. |

---

## Mapping to test levels

These cases are written at the **system / acceptance** level (what the user sees).
They are realised across the four test levels from the test plan as follows, so the
same behaviour is checked at the right granularity:

| Behaviour | Unit | Integration | System / UAT |
|-----------|------|-------------|--------------|
| Input validation (TC-1.3, TC-1.4, TC-3.2) | validation logic in the service | Controller → Service rejects bad input with the right error | citizen/staff sees the message |
| Persistence (TC-1.1, TC-1.2, TC-3.1, TC-4.1) | service maps the entity correctly | Controller → Service → Repository → **real DB** round-trip | data visible in the other client |
| Error/edge feedback (TC-1.5, TC-2.3, TC-3.3, TC-4.3) | — | simulated failure returns the right status | user sees the correct error/empty state |

Integration tests use PostgreSQL, including actual constraints, image bytes, and
transaction behavior. QA-05 also verifies restart persistence and backup/restore.
QA-08 covers safe handling of hostile input. See implementation-plan.md for exact
field limits, HTTP errors, retry behavior, and version semantics.

For save/delete responses lost after commit, reload and reconcile actual server
state. A missing response alone does not prove rollback. Exercise this alongside
TC-3.4/TC-4.4 and QA-05. Expected behavior is accurate feedback and consistent data.

## Rework regression cases — 2026-12-07

| ID | Setup/input | Action | Expected behavior |
|---|---|---|---|
| TC-1.11 | Empty Android draft; all four categories | Navigate required steps, switch radio choice, back/recreate, skip photo, cancel | One category only; required gating and grey hint; retained draft; optional photo; confirmed discard; ordinary portrait fits; common top anchors and matching map/photo/tracking frames; GPS feedback does not move controls |
| TC-1.12 | Stable draft UUID; reservation retry/concurrency; sequence boundary | Reserve, lose response/retry, submit, delete/retry | Same six-digit ID before/after submit and on staff UI; no duplicate; gaps never reused; submitted deletion retires UUID;999999 accepted, next allocation503 |
| TC-5.1 | Existing report | Enter six digits; staff sets each status and look up again | Automatic lookup; only status/explanation shown, endpoint returns exactly status and no-store |
| TC-5.2 | Missing, reserved-only, or deleted ID | Look up | Not-found feedback, no private report content |
| TC-5.3 | Slow lookup followed by changed/incomplete input or back | Change input and allow old response to arrive | Incomplete input sends no request; obsolete result cannot replace current status |
| TC-5.4 | Network fails during lookup | Retry via numeric keyboard Done | Clear failure, no stale status; successful retry shows current status |

TC-1.3/1.4 now trigger at weiter on the location/description screen. TC-1.5 also
covers failed reservation with preserved draft/UUID. TC-1.10 retains the success
receipt until fertig; the new reservation ledger prevents recreation after deletion.

Second feedback-round regression: TC-1.11 also checks equal media viewports, preview
crop without upload mutation, and keyboard/footer transitions. TC-1.12 verifies
visible/system Back cannot leave an accepted receipt and fertig can. TC-5.1 checks
that Status: remains anchored through results. TC-3.1/3.2 include the stationary
read/edit action row and original/latest edit timestamp after switching/reloading.
See LayoutStabilityTest, SubmissionIntegrationTest and web/e2e/reports.spec.js.
