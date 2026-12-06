# Personas — City Reports

Status: draft (WS 2026/27). Owner: Louis.

Two personas anchor the requirements: one **citizen** who files reports from the
street on a phone, and one **city staff member** who processes them at a desk.
They are deliberately kept short — personas belong to requirements engineering and
are a means to an end here (they give the use cases and the acceptance tests a
concrete user to reason about), not a deliverable in their own right. Where a use
case or UAT checklist says "the citizen" or "the staff member", it means the person
below.

---

## Persona 1 — Markus Berger (Citizen reporter)

**42, lives in the city, commutes by bike and on foot.** Not technical beyond the
apps on his phone. Uses his Android phone for almost everything.

**Context of use:** outdoors, on the move, one hand on the phone. Often reporting
something he just walked or cycled past — a broken paving slab, an overflowing bin,
a pile of fly-tipping. He has maybe a minute of attention before he moves on.

**Goals**
- Report a problem in the moment, with as little friction as possible.
- Show *where* it is without typing an address — the spot is often between
  buildings or has no obvious street number.
- Add a photo to support a short written description of the problem.

**Frustrations**
- Forms that demand an account, a login, or lots of fields before he can submit.
- Having to figure out an exact address for a spot he's standing at.
- No sense of whether the report actually went through.

**What this means for the product**
- The submit flow must be fast and must work on a phone, outdoors.
- Location is set by tapping the map (pre-filled from GPS when available), never by
  typing an address.
- A photo is attachable from the system camera or photo picker.
- After submitting he gets a clear confirmation that the report was received.

---

## Persona 2 — Sabine Krause (City staff member)

**38, works in the municipal Ordnungsamt / maintenance office.** Comfortable with
office software; spends her day at a desktop with a large screen.

**Context of use:** indoors, at a desk, triaging incoming reports as part of her job.
She works through many reports in a session and needs an overview, not a one-at-a-time
phone view.

**Goals**
- See all incoming citizen reports in one place.
- Open a report, read the description, see the photo and the location on a map, and
  judge what needs to happen.
- Correct or annotate a report (e.g. fix a mis-categorised entry) and remove reports
  that have been dealt with so the list stays meaningful.

**Frustrations**
- Reports arriving by phone, e-mail and paper with no single list.
- Not being able to tell where a report actually is.
- A cluttered list full of already-resolved items without a clear status.

**What this means for the product**
- Staff get a wide-screen **web dashboard**, not the phone app.
- The dashboard lists every report and lets her view, edit and delete each one.
- Each report shows its location, description and photo together.
