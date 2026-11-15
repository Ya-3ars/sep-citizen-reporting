# Test Cases — City Reports

Status: draft (WS 2026/27). Owner: Louis (QA), derived by Simon from the use cases.
Issues #11 (test plan), #12 (use cases).

These are the formal test cases that `test-plan.md` §3 points to. **Every case is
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
| TC-1.1 | App open, backend reachable | Category = defect, description = "Broken paving slab", location tapped on map, photo attached | Submit the report | Report is stored with category, description, location, photo, timestamp and initial state. **Citizen sees a confirmation that the report was received.** |
| TC-1.2 | App open, backend reachable | Category = pollution, description = "Overflowing bin", location tapped, **no photo** | Submit the report | Report is stored **without** a photo (photo is optional). Citizen sees the same success confirmation. |
| TC-1.3 | App open | Description + category set, **no location** | Attempt to submit | Submission is rejected; **citizen sees a message that a location is required.** Nothing is stored. |
| TC-1.4 | App open | Category + location set, **empty description** | Attempt to submit | Submission is rejected; **citizen sees a prompt to enter a description.** Nothing is stored. |
| TC-1.5 | App open, **backend unreachable** (no connection) | Otherwise valid report | Submit the report | **Citizen sees a message that the report could not be sent.** The form still holds the entered values (in memory) so the citizen can press submit again without re-typing. Nothing is stored on the server. |

## UC-2 — View all reports

| ID | Vorbedingung | Eingabedaten | Aktion | Erwartetes Ergebnis (incl. feedback) |
|----|--------------|--------------|--------|--------------------------------------|
| TC-2.1 | ≥ 1 report exists | — | Open the reports overview | All reports are listed, each showing category, description/summary, location and photo indicator. Selecting one **shows its full detail with the photo and the location on a map.** |
| TC-2.2 | **No reports exist** | — | Open the reports overview | **Staff sees an empty-state message** ("no reports yet"), not an error and not a blank page. |
| TC-2.3 | Backend/DB **unavailable** | — | Open the reports overview | **Staff sees an error state** saying reports could not be loaded, with no blank/broken page. |

## UC-3 — Edit a report

| ID | Vorbedingung | Eingabedaten | Aktion | Erwartetes Ergebnis (incl. feedback) |
|----|--------------|--------------|--------|--------------------------------------|
| TC-3.1 | A report is open for editing | Change category from defect → pollution; edit description | Save the change | Updated values are persisted. **Staff sees a save confirmation** and the updated values displayed. |
| TC-3.2 | A report is open for editing | **Cleared (empty) description** | Save the change | Save is rejected; **staff sees a validation message**; the previously stored values remain unchanged. |
| TC-3.3 | A report is open for editing; it was **deleted elsewhere** meanwhile | Any change | Save the change | **Staff is told the report no longer exists** and is returned to the list. |
| TC-3.4 | A report is open for editing; backend/DB **error** on save | Valid change | Save the change | **Staff sees a failure message**; the stored report is left unchanged. |

## UC-4 — Delete a report

| ID | Vorbedingung | Eingabedaten | Aktion | Erwartetes Ergebnis (incl. feedback) |
|----|--------------|--------------|--------|--------------------------------------|
| TC-4.1 | ≥ 1 report exists and is located | That report's identity | Delete it and confirm when asked | Report and its photo are removed. **Staff sees a deletion confirmation** and the report is gone from the list. |
| TC-4.2 | ≥ 1 report exists and is located | That report's identity | Start deletion, then **cancel** at the confirmation | Nothing is deleted; **the report stays in the list.** |
| TC-4.3 | The report was **already deleted** | That report's identity | Confirm deletion | **Staff is told the report no longer exists**; the list refreshes. |
| TC-4.4 | ≥ 1 report exists; backend/DB **error** on delete | That report's identity | Delete and confirm | **Staff sees a failure message**; the report is still present. |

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

Note the integration row deliberately runs against a **real database** (Supabase/
Postgres), not an in-memory one — per Melcher's requirement that persistence be tested
against a real DB.
