# Working-application user feedback

Recorded 2026-12-07. Source: the project author's hands-on review and written chat
feedback. This is qualitative feedback used to improve the implemented application.
The author also directs the project; independent volunteer UAT remains a separate
pending activity in [uat.md](uat.md). No participant timings or volunteer results
are inferred. Codex documents, implements and technically verifies the changes.

## Round 1 — Single form to guided reporting

Reviewed baseline: [0c03e0a](https://github.com/Ya-3ars/sep-citizen-reporting/tree/0c03e0a),
technical implementation 7d243bb. Feedback is retained in this conversation; the
following is a faithful summary, not a verbatim interview transcript.

| Feedback | Agreed response | Evidence/result |
|---|---|---|
| Replace the long Android form with home and five focused screens | Category, description, location, optional photo, confirmation; back/next and fixed-position progress dots | Implemented in 7603aa0; guided navigation, retained draft and required-step tests |
| Use four real categories and square radio choices | Defekt, Schaden, Verunreinigung, Parkverstoß; no placeholder category | V2 preserves old Schaden meaning; creation/edit tests |
| Frame map/photo, retain white photo padding and place coordinates/remove below | Padded frames and inline camera/picker actions | Actual emulator screenshots; later refined in round 2 |
| Track a report without accounts, revealing only its status | Shared six-digit report ID, reserved before confirmation; status-only endpoint | Backend 0f0d938, client 7603aa0; cross-client status/deletion and retry tests |
| Same ID for citizen and staff; fertig only after success | Shared padded ID and retained receipt; cancelled reservations leave gaps | Confirmation/receipt and DB persistence evidence |
| Center the masthead/detail and revise staff table | Larger category/status, separate category column, ID above description | Browser regression and screenshots |

The implementation interpreted “centered” as both horizontal and vertical. Round 2
clarifies that horizontal alignment was intended. This records the reason for the
next change rather than claiming the first interpretation fulfilled that preference.

Original screenshots are already committed and available on GitHub:

- [Original Android form](https://github.com/Ya-3ars/sep-citizen-reporting/blob/0c03e0a/docs/evidence/2026-12-06-android-form.png)
- [Original Android photo](https://github.com/Ya-3ars/sep-citizen-reporting/blob/0c03e0a/docs/evidence/2026-12-06-android-photo.png)
- [Original staff register/detail](https://github.com/Ya-3ars/sep-citizen-reporting/blob/0c03e0a/docs/evidence/2026-12-06-web-register.png)
- [First rework photo](https://github.com/Ya-3ars/sep-citizen-reporting/blob/181420d/docs/evidence/2026-12-07-android-photo.png)
- [First rework tracking](https://github.com/Ya-3ars/sep-citizen-reporting/blob/181420d/docs/evidence/2026-12-07-android-tracking-open.png)
- [First rework staff detail](https://github.com/Ya-3ars/sep-citizen-reporting/blob/181420d/docs/evidence/2026-12-07-cross-client.png)

These are contemporaneous captures of running software with synthetic test data,
not reconstructed mockups. See E-012/E-013 in report-evidence.md and dated test-results.md.

## Round 2 — Spacing, stable layout and persistent edit feedback

Reviewed baseline: [181420d](https://github.com/Ya-3ars/sep-citizen-reporting/tree/181420d),
application code 7603aa0. The user says they are happy with the rework and identifies
the following refinements. Implemented and technically verified in [f281f99](https://github.com/Ya-3ars/sep-citizen-reporting/commit/f281f99); Android/web CI passed. The project
author’s subsequent review of these changes and independent volunteer sessions
remain pending; technical verification is not reported as human acceptance.

| ID | User observation/request | Agreed implementation |
|---|---|---|
| F2-01 | “Centered” meant horizontally; too much space below navigation | Common top spacing on ordinary pages, retain a lower placement for sparse submission |
| F2-02 | zurück duplicates fertig after success | Grey/inactive back control; system Back also stays on receipt, as explicitly confirmed |
| F2-03 | Home needs large left-aligned introduction | “Lassen Sie” / “uns loslegen” / bold ellipsis |
| F2-04 | Map, photo and tracking frames should be the same size | Shared frame dimensions for the same device/text settings |
| F2-05 | Differently shaped photo previews look inconsistent | Center-crop display to map viewport size; preserve the prepared uploaded image |
| F2-06 | GPS progress/success messages move the layout | Reserve message space; top anchor content |
| F2-07 | Reservation non-reuse explanation is irrelevant in cancellation | Remove it from ordinary cancellation; retain useful uncertain-submission warning |
| F2-08 | “Status:” moves when a result arrives | Separate fixed label from changing status/explanation in the shared frame |
| F2-09 | A black footer could improve appearance | User chose only “© 2026”; slim black/white footer, hidden while keyboard is open |
| F2-10 | Staff actions move from below media to above media when editing | User chose one action row immediately below date/edit time, before the expanding form |
| F2-11 | Temporary save confirmation disappears on switching reports | Permanent grey “bearbeitet: original” or latest saved date/time; existing updatedAt/version fields suffice |
| F2-12 | Preserve user feedback and screenshots for the report | This record, immutable historical references, before/after captures and actual test evidence |

New unchanged-baseline capture: [Android home](evidence/feedback-round-2/before-android-home.png).
After captures from the running application, using synthetic reports:

- [Home](evidence/feedback-round-2/after-android-home.png) and [category](evidence/feedback-round-2/after-android-category.png): introduction, upper content placement and footer.
- [Map/GPS success](evidence/feedback-round-2/after-android-location-success.png) and [camera preview](evidence/feedback-round-2/after-android-photo.png): matching viewport/frame dimensions and white padding.
- [Receipt](evidence/feedback-round-2/after-android-receipt.png): inactive zurück, retained number, fertig exit.
- [Tracking before lookup](evidence/feedback-round-2/after-android-tracking-empty.png) and [Offen](evidence/feedback-round-2/after-android-tracking-open.png): fixed Status: heading.
- Staff [reading](evidence/feedback-round-2/after-web-detail.png), [editing](evidence/feedback-round-2/after-web-edit.png) and [saved](evidence/feedback-round-2/after-web-saved.png): same action row and permanent edit metadata.
- [Staff view of the Android camera report](evidence/feedback-round-2/after-web-camera-report.png): real client integration.

Verification: five Android unit tests, fifteen emulator tests and lint/build;
six web tests, lint/build and two real Chrome scenarios passed. The layout test
asserts equal frames/viewports, shared top anchors, stationary controls after GPS
feedback, stable status heading and footer/keyboard behavior. Submission integration
checks receipt Back behavior for photo/no-photo submissions. Browser checks compare
button bounds and reopen/reload edited reports. A browser-only immediate-save bug
caused by reuse of the edit/save button was found, fixed and retested. Full outcomes
and limits are in test-results.md. Historical screenshots/HTML remain untouched.

## Use in the final report

Explain the loop: review of working software → concrete observation → agreed change
→ technical regression/visual checks → subsequent user review. Link a few clear
before/after pairs and describe what changed. Distinguish requested changes, agent
inspection findings, verified behavior and the user's actual assessment. This connects
Dorrhauer's GUI/feedback guidance (SE pp.109–116), requirements evolution and
validation/regression testing (pp.145–167) with real project evidence. Volunteer
usability findings can later be added with their own participants and observations.
