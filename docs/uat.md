# Human acceptance and usability session kit

Status: prepared; no volunteer sessions claimed. The project author’s actual
working-app feedback and resulting two refinement rounds are in user-feedback.md. QA-04/QA-09 and T08
remain pending. Run after the technical checks in test-results.md. Recruit two
volunteers, ideally one citizen role and one staff role; swap roles if possible.
Use participant codes P01/P02 and synthetic report content. Ask before recording
comments or screenshots; no personal details are needed in the report.

## Moderator opening

“We are testing the application, not you. Please attempt each task without help and
say what you expect to happen. You can stop at any time. We will record completion,
difficulties and comments so we can improve the app.” Do not explain the controls
before the unaided attempt. If help is needed, record exactly what was supplied.

## Tasks

| Role | Task prompt | Observe |
|---|---|---|
| Citizen | Report a broken streetlight at a place you choose, with a photo | Category/description/map discoverability, photo flow, success comprehension |
| Citizen | Start another report without a photo; first try without selecting a place | Optional-photo understanding, location validation and recovery |
| Citizen | Decline location permission and still report the place | Manual fallback, feedback, confidence in selected point |
| Citizen | Rotate while drafting, then complete the report | State retention, readable centered screens, keyboard; scrolling only when needed on constrained screens |
| Citizen | Note the number on confirmation; submit, finish and track that number from home | Shared ID comprehension, receipt exit via fertig only, six-digit input and automatic status lookup |
| Citizen | Track again after staff changes status; try an unknown number | Status meaning, useful feedback, absence of private report details |
| Citizen | Go back between steps, then cancel a draft at confirmation | Required-step feedback, retained fields, cancellation confidence |
| Staff | Find the citizen’s report and explain its location/photo | Overview scanning, detail navigation, map interpretation |
| Staff | Correct category and description, mark In Bearbeitung, then Erledigt | Editing clarity, stationary action row, persistent bearbeitet timestamp, status understanding |
| Staff | Start deletion, cancel it, then delete deliberately | Confirmation understanding, cancellation confidence, outcome visibility |
| Staff | With the moderator’s second tab changing the same report, try saving yours | Conflict comprehension, draft preservation, reload choice |

Optional controlled network interruption: show the unconfirmed-submission message
and ask what the participant believes happened and what they would do next. Explain
and restore the service afterward. Do not treat a participant’s guess as a system fact.

## Session record (copy per participant)

- Date/time, participant code/role, moderator, commit:
- Device/browser, text size, language, prior experience:
- Consent to notes/screenshots:

| Task | Start/end or elapsed | Unaided / assisted / failed | Observed actions/errors | Exact participant words | System feedback | Issue/change |
|---|---|---|---|---|---|---|
| | | | | | | |

Ask: What was unclear? Could you read and operate everything comfortably? Did you
know whether an action succeeded? What one change would help most? Keep quotes
separate from moderator interpretations. Record declined/unfinished tasks too.

## Findings and retest

| Finding ID | Evidence/task | Severity/reason | Change and commit | Retest participant/date/result |
|---|---|---|---|---|
| | | | | |

Do the internal alpha walkthrough first; record who actually performed it. Use the
external sessions as the small beta-style validation appropriate to this coursework.
Fix important issues and repeat affected tasks. Close UAT GitHub tasks only after
real results exist. The final report should narrate selected tasks, actual feedback,
changes and retests, while acknowledging the small convenience sample.
