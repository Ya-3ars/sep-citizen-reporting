# Approved rework — 2026-12-07

User-directed change after T01–T07; this document supersedes conflicting scope/UI
sections of the original implementation plan. Preserve data, historical HTML, stable
FR/UC/TC IDs, retry semantics and optimistic staff writes. Human UAT is still pending.

## Contract

- Four categories: DEFECT = Defekt, DAMAGE = Schaden, POLLUTION = Verunreinigung,
  PARKING = Parkverstoß. V2 migrates previously stored DEFECT to DAMAGE so the old
  visible meaning Schaden is preserved. All four are creatable/editable.
- One report ID in the database and both clients, displayed with six digits and
  leading zeroes. POST /api/report-reservations accepts {clientRequestId: UUID},
  returns {id: number}. Repeat/concurrent reservations for a UUID return the same ID.
  Reservations consume the existing identity sequence; abandoned IDs are never
  reused. They contain no description/location/photo and never appear in the list.
- Creation keeps its existing multipart contract. The UUID binds it to its reserved
  ID. Older callers without a prior reservation get one automatically. Insert report,
  photo and mark reservation submitted atomically, under a reservation row lock.
  Exact accepted retries return the report. A deleted accepted UUID cannot recreate
  that ID (409 REQUEST_ID_RETIRED). Blank/invalid fields are rejected before allocation.
- GET /api/report-status/{id} returns only {status: OPEN|IN_PROGRESS|RESOLVED}, no
  report metadata, with no-store. Unsubmitted/cancelled/deleted/missing IDs return404.
  New reservations stop safely after999999; six digits are finite. No cycling/reuse.
  Local loopback staff access remains unchanged; public staff authentication is deferred.

## Clients

Android home: Meldung erfassen / Meldung verfolgen. Reporting has five centered
screens: category single-choice square radio controls; required description with
hint; required framed map/GPS/coordinates; optional framed padded photo with inline
Aufnehmen/Auswählen and entfernen; reservation/confirmation/submit/cancel/success.
Shared centered masthead/rule, zurück/weiter, fixed-position five dots, required
asterisks. Invalid weiter is grey but explains the missing requirement on tap.
Fertig stays grey until acceptance, then returns home. Cancel confirms discarding;
uncertain submission explains possible prior receipt. Submitted snapshots stay locked.
Back from the first screen returns home retaining the draft. Home resumes it.

Normal portrait fits without scrolling. Small/landscape screens, keyboard and enlarged
text may scroll to keep controls reachable (user-approved exception). SavedStateHandle
retains screen, draft, reservation UUID/ID, immutable retry snapshot and success receipt.
Tracking is one screen with zurück, a framed centered status/explanation and six-digit
numeric input. At six digits, debounce and look up automatically; cancel obsolete
requests and ignore late responses. IME Done retries lookup without an extra button.

Web centers masthead/detail, enlarges status/category, frames map/photo with padding
sparingly. Table columns: Meldung (shared ID + description), Status, Eingang, Kategorie.
The ID is formatted consistently in table, detail and delete confirmation.

## Implementation and evidence

1. Backend migration/reservation/status/category tests, verify and record.
2. Android flow/state/tracking/layout and regression tests, emulator/visual inspection.
3. Web changes, component/browser checks, cross-client status and deletion exercise.
4. Update current requirements/UI/test/UAT/demo records, GitHub tasks and report evidence;
   coherent commits, CI and clean tree. This is actual user feedback leading to rework,
   not a fabricated volunteer session.

## Second feedback round — spacing and stable controls

Approved2026-12-07; detailed requests/clarifications and screenshots are in
[user-feedback.md](user-feedback.md), F2-01–12. This refines presentation without
changing API/schema. Ordinary Android pages share a top anchor and horizontal
centering; submission may stay vertically centered. Map/photo/tracking frames and
map/photo viewports match; photo cropping affects display only. GPS reserves message
space, tracking anchors Status: independently, and the slim footer reads © 2026
(hidden for the keyboard). Home has the requested left-aligned introduction. Only
fertig leaves a successful receipt, including system Back. Remove the ordinary
cancellation's reservation detail while preserving uncertain-outcome guidance.

Staff actions share one row below created/edit timestamps. Existing version and
updatedAt distinguish original from edited reports; retain accessible save feedback.
No new DB field or migration is required. The UI guideline carries exact placement.
Preserve prior screenshots; capture this round in evidence/feedback-round-2/.
