# UI design guideline

Selected by the user on 2026-12-06 for T04–T06; refined on 2026-12-07 by
the approved guided-flow rework (rework-plan.md). This replaces the earlier provisional
teal/Material visual direction. It changes presentation; requirements and API behavior
remain in implementation-plan.md. Inspect actual screens and refine through feedback.
The user approved the refined specimen on 2026-12-06. Implement against this
baseline and share early working-screen evidence without waiting for repeated
style approval. Real usability validation remains pending.

## Direction and reference use

Both clients use deliberate minimalism with an institutional, slightly old-web
character. The user's term is fake retro. Times-style serif text, white space, black
ink, a few thin rules, square controls, and restrained red supply the character.
Compose the page like a useful form or register. Its content and actions establish
the hierarchy. Use City Reports once in a modest text masthead; omit a repeating
subtitle or slogan. German UI copy and the working name remain unchanged.

Reference review on 2026-12-06:

- [Federal Reserve](https://www.federalreserve.gov/): rendered homepage and stylesheet
  inspected. Useful features are its serif masthead/headings, bounded content area,
  rectangular navigation/tabs, and explicit content hierarchy. Its actual heading stack
  starts with Georgia, its body uses Arial, and its palette is blue. Our all-serif,
  mostly monochrome treatment follows the user's choices.
  [Reference screenshot](evidence/2026-12-06-reference-federalreserve.png).
- [Congress.gov](https://www.congress.gov/): user-supplied inspiration. Requests returned
  HTTP 403 and the browser showed a security verification screen. Its actual layout
  could not be inspected in this session; no detailed design claims rely on it.

Use one visual language across Android and web, adapting layout and control sizes.
Avoid decorative gradients, shadows, rounded cards/pills, floating action buttons,
large promotional banners, fake paper textures, and novelty early-web effects.

## Minimalism and safeguards against generic template design

These are project-specific design rules. They describe habits that can make generated
interfaces feel generic; they are not a method of identifying who made a design.

**Start with the task.** The citizen flow has focused steps; the staff screen is a register
with a selected report. Build that structure before adding decorative containers.
Every visible element must convey data, enable an action, explain a necessary choice,
or communicate state. Remove it if none applies.

**Keep the page visually quiet.** Text can sit directly on the white background.
Group with alignment and spacing first. Add a rule or boundary when grouping or
interaction would otherwise be unclear. Square cards can be just as redundant as
rounded cards. A status is ordinarily a word, not a miniature framed component.

**Let space follow relationships.** Labels belong close to their controls; related
fields form groups; separate tasks have larger gaps. Use generous margins without
padding every item into an oversized tile. Content determines heights and proportions.
The functional overview/detail layout remains; equal-sized decorative grids do not.

**Let the retro quality come from restraint.** Use ordinary serif text, underlined
links, simple form controls, and a clear reading order. Keep the canvas white.
Invented seals, stamps, paper grain, sepia, scanlines, typewriter text, beveled chrome,
and nostalgic ornaments would add a different aesthetic.

| Default habit to prevent | Concrete rule for this project |
|---|---|
| Dashboard starter kit | No statistics cards, charts, welcome panel, avatar, notification bell, theme toggle, or settings/navigation placeholders without an approved task need |
| Card around every section | Forms and detail content sit on the page; use whitespace, headings, and only necessary rules |
| Badges for ordinary metadata | Render status, category, and date as plain text; a visible selector appears when editing |
| Icon beside every label | Text-only by default; use an icon where it clarifies a real control, such as map zoom/location. An icon does not replace an accessible label |
| Promotional page hierarchy | Begin with the task heading. Omit hero copy, benefit claims, oversized branding, eyebrow labels, and decorative section numbers |
| Automatic primary-action styling | Use modest controls. The Android confirmation uses equal-sized black submit/white cancel buttons per user request; web save stays outlined. No banner-like call to action |
| Symmetry imposed on content | Let the description take space and metadata remain compact. Do not force three cards, equal columns, or matching panel heights |
| Decorative background and accents | No gradients, glow, glass blur, background patterns, pastel section fills, accent strips, or ornamental line art |
| Stock empty-state treatment | Use useful text and an available action when applicable. No illustration, giant icon, confetti, or artificial example reports |
| Repeated explanatory copy | Omit subtitles that restate headings and hints that repeat labels. Keep instructions that explain actual constraints or uncertainty |
| Automatic animation package | No entrance animations, hovering lifts, number counters, or decorative transitions. Keep necessary pressed/focus/loading feedback; respect reduced motion |

Plain language is part of the appearance. Prefer Meldung erfassen, Änderungen
gespeichert, and Noch keine Meldungen vorhanden. Avoid marketing lines such as
Gemeinsam gestalten wir eine bessere Stadt and bureaucratic padding such as
Vorgang zur Erfassung einer Meldung. Use complete feedback when data is at risk or
an outcome is uncertain. Short labels do not justify hiding important information.

Minimalism never removes field labels, useful validation messages, focus indicators,
confirmation of deletion, adequate touch targets, loading feedback, or accessibility
semantics. Existing scope and interaction requirements take precedence over styling.

## Shared visual tokens

| Role | Value / rule |
|---|---|
| Page and surface | #FFFFFF |
| Primary ink | #171717 |
| Secondary text | #595959; maintain readable contrast |
| Form/control boundary | #767676, 1px on web / 1dp on Android |
| Decorative separator | #D6D6D6, 1px / 1dp; never the only cue identifying an input |
| Hover/selected surface | #F2F2F2; selection also has a black side rule and explicit state |
| Error/destructive accent | #9B1C1C, always accompanied by descriptive text |
| Corner radius | 0 for necessary app-owned panels, inputs, buttons, and dialogs; plain status text has no container |
| Elevation/shadow | 0 / none |
| Spacing scale | 4, 8, 16, 24, 32, 48 px/dp |
| Interactive height | At least 48dp Android and 44px web; allow growth with larger text |

Maps and uploaded photos retain their natural colours. The UI does not grayscale
images or recolour map tiles. Use a high-contrast location pin with a light outline.
Map attribution stays visible. Android category controls use square single-choice indicators with native radio
semantics; geographic pins and OS controls retain familiar shapes; square corners apply to the application's surfaces.

## Typography

Use serif for headings, paragraphs, field labels, buttons, tables, and app-owned
messages. Web stack: "Times New Roman", Times, "Liberation Serif", serif. Set form
controls to inherit their font. Android uses the built-in serif family / Typeface.SERIF
as the practical Times-style equivalent. An exact cross-platform font match is not
required. Do not copy a desktop Times New Roman font into the app as an asset.
System permission dialogs, camera/photo picker, and map-tile labels keep their own fonts.

| Role | Web | Android |
|---|---|---|
| App name in masthead | 18px, regular | 18sp, regular |
| Main page heading | 32px, bold, line-height 1.2 | 28sp, bold |
| Section heading | 24px, bold, line-height 1.25 | 22sp, bold |
| Body, inputs, labels, buttons | 18px, line-height 1.5 | 18sp, approximately 1.4 line spacing |
| Table body / secondary metadata | 16px, line-height 1.4 | 16sp |
| Small supporting text | 14px minimum | 14sp minimum |

Use ordinary sentence case and short descriptive labels. Center Android flow
content and the staff detail; retain left alignment in the staff table for scanning. Keep
paragraphs to roughly 60–75 characters per line. Avoid justified UI text, long italic
passages, or all-caps button labels. Respect browser zoom and Android font scaling;
control heights and text containers must expand rather than clip. The final paper's
justified-text requirement is separate from interface typography.

## Controls and feedback

- Primary action: web uses white surface, black 1px outline, bold serif label, clear
  internal padding. Keep one primary action per form, sized to its label and touch
  target. Android confirmation uses black/white submit and white/black cancel of
  equal size; success hides cancel and disables the Abgeschickt control.
  Show progress text while a write is pending. Full width is justified on a
  narrow screen when it improves access; it is not a default decorative treatment.
- Secondary action: plain underlined text, with a proper hit area and focus state.
  Use semantic buttons for actions and anchors for navigation. Navigation links are
  also black and underlined. Hover keeps the underline; buttons may use #F2F2F2.
- Destructive action: underlined red text button, separated from save. Its
  confirmation dialog identifies the report and uses an outlined red Meldung löschen
  button with a bold label. Preserve clear cancel and confirm choices.
- Inputs: persistent label above, white background, visible border, 12px/dp internal
  padding. Mark required Android step headings with *. Mark Foto (optional).
  Placeholders supplement persistent labels; the description hint disappears on focus.
  Category uses single-choice square radio controls, not a placeholder option.
- Keyboard focus: visible 3px black outline with a 2px offset on web. Keep Android's
  focus/pressed feedback, styled to this palette. Never remove feedback to achieve
  the flat appearance. Status values are plain text; words convey Offen,
  In Bearbeitung, and Erledigt without borders, pills, coloured dots, or icons.
- Validation: red field border plus a specific adjacent message. Bring the first
  invalid field into view. Overall failures appear in a clearly titled text region.
  Preserve input, expose screen-reader feedback, and offer the relevant retry action.
- Success: a plainly worded confirmation, e.g. Ihre Meldung wurde übermittelt.
  Place it near the action or at the start of the resulting view. Empty/loading
  states also contain useful text. Tracking uses the user-requested large framed
  status/explanation area. Do not turn ordinary metadata into miniature badges.
  Technical diagnostics stay out of product messages.

Keep functional behavior, version conflicts, and uncertain-submission retries exactly
as specified in implementation-plan.md. Appearance does not change those contracts.
Category labels are Defekt / Schaden / Verunreinigung / Parkverstoß for
DEFECT / DAMAGE / POLLUTION / PARKING. Status labels
are Offen / In Bearbeitung / Erledigt for OPEN / IN_PROGRESS / RESOLVED.

## Android citizen layout

Home has the user-requested large, left-aligned “Lassen Sie” / “uns loslegen” / bold
ellipsis, followed by Meldung erfassen / Meldung verfolgen. Reporting has five horizontally centered
steps: category, description, map/location, optional photo, confirmation. Center the
City Reports masthead above a thin rule on every screen. Under it use zurück, five
fixed-width dot cells and weiter; active dot grows inside its cell. Reserve hint
height below the dots so validation does not move navigation. Required-step weiter
is grey but tappable to explain “Diese Angabe\nist verpflichtend”. Fertig is unavailable
until acceptance, then returns home. Back preserves draft; cancel confirms discard.

Use24dp side margins and a common top anchor24dp below the reserved navigation
hint area. Center horizontally; only sparse confirmation/receipt remains vertically
centered. Tracking reserves the same navigation hint space. Ordinary
portrait must fit without page scrolling. Small/landscape screens, keyboard and
enlarged text may scroll for accessibility (explicit user approval). Long description
text scrolls within the bounded multiline input. Hide the keyboard when navigating.

Map and photo use a black1dp frame with16dp white internal padding and a wider
bottom area. Map coordinates alone are centered there, attribution outside the frame.
GPS stays a separate button; initial viewport is not a selected location. Map/photo
height adapts to available space, preserving a usable minimum on constrained screens.
Map, photo and tracking outer frames share dimensions at a given viewport/text size.
The map and photo viewports match too. Photo starts empty white; center-crop only
the displayed preview, preserving white padding and the complete prepared upload. Center entfernen in
bottom padding only when a photo exists. Aufnehmen/Auswählen share one equal-width
row matching the frame width. Optional photo may be skipped. Reserve GPS feedback height so progress/success
messages do not move the map or location action. Frames do not resize when the
keyboard opens; constrained content remains scrollable. Size tracking for the longest
status explanation at the current font size. Anchor “Status:” independently at the
top of its frame. A slim black footer contains white © 2026, incorporates the system
navigation inset, and hides while the keyboard is open.

Confirmation displays the reserved tracking ID before submission and the same ID
in the receipt afterward. Black submit and white cancel are equal-sized. Hide cancel
after success; keep Abgeschickt and enable fertig. Visible zurück is grey/inactive;
system Back also stays on the receipt. Only fertig leaves. Ordinary cancellation
says inputs will be discarded; reserve technical uncertainty copy for uncertain
submissions. Preserve uncertain retry snapshots.
Tracking has zurück without dots/next, a centered framed status/explanation, and one
six-digit numeric input (grey000000 hint). No lookup button; debounce complete input,
IME Done retries. Clear obsolete results immediately when input changes.

Retain AndroidX behavior and native semantics with serif square monochrome styling.
No decorative animations, generic cards or extra feature navigation.

## Staff web layout

Center the page in a maximum 1440px content width, with 32px desktop side padding
and 16px on narrow screens. Use a centered modest masthead, horizontal rule, and the heading
Meldungsübersicht. Avoid a large hero area or an unused navigation sidebar.

At viewport widths of 1280px or more, place a roomy report overview beside the detail,
with a 32px gap and a detail width around 360–440px. Separate them with a thin rule.
Use a semantic table with bold column headings, fine horizontal row rules, and rows
at least 56px high. Columns are Meldung (shared six-digit ID then description excerpt), Status,
Eingang, Kategorie. Location/photo belong in detail. Metadata can wrap within cells. Provide
an explicit keyboard-accessible link to open each report; row highlighting reinforces
selection. The selected row also has a black side rule.

Below that breakpoint, use the full width for the overview and open detail as a
separate view with Zurück zur Übersicht. At phone widths the overview may become a
stacked list preserving the same information. Avoid forcing a squeezed split view
or horizontal scrolling for the main workflow.

Center detail content and actions; category/status are24px plain text, date smaller.
Use the padded black frame sparingly for map/photo, with coordinates inside the map
frame bottom padding. Detail groups report ID/category/status/date, a persistent grey
“bearbeitet: original” (version0) or latest updatedAt, one action row, then description
or form, map and photo. Bearbeiten/Meldung löschen and Speichern/Abbrechen share
the same row immediately below date/edit time, keeping their positions stable when
the form expands. Editing offers category, description and status. Save success is
announced in an accessible live region; no transient visible success paragraph shifts
the layout. The saved edit time persists across report switching and reload. Display dates using German formatting and local time.
Keep natural-colour map/photo rectangles and preserve image aspect ratios.

A square confirmation dialog returns focus to its trigger when cancelled. If deletion
succeeds, return focus to the remaining overview or its empty-state heading. A stale
version explains the conflict and offers reload without overwriting another edit.

## Implementation and review evidence

Store web tokens centrally in CSS custom properties and Android values in shared
colour/dimension/text-appearance/theme resources. Reuse the values across screens.
The accompanying [style sheet](evidence/2026-12-06-ui-style-sheet.svg) illustrates
these tokens and controls; it is a design specimen, not a functioning application.
An inspected [PNG preview](evidence/2026-12-06-ui-style-sheet.png) is also available.

For T04–T06 inspect the first working screens before expanding them. Include a long
German description, empty state, validation failure, uncertain submission, selection,
and delete confirmation. Check browser keyboard use and 200% zoom, Android enlarged
text and rotation, visible focus, contrast, and touch targets. Target at least 4.5:1
contrast for ordinary text and 3:1 for control boundaries/focus indicators against
adjacent colours. Real usability remains to be established by QA-04/QA-09.

Before capturing each screen for review, perform a subtraction pass:

- Identify the user's current task and the next action. They must be obvious.
- Check every box, icon, rule, subtitle, and navigation item against an actual need.
- Remove duplicated labels/information and containers whose removal harms nothing.
- Check that emphasis has not spread to every item. One heading and one primary
  action usually establish enough hierarchy for a form.
- Let actual long descriptions, missing photos, and empty lists shape the layout.
  Do not add content to make a screenshot look fuller.
- Recheck touch, keyboard, validation, and focus behavior after simplification.

Build the smallest useful screen before applying this pass. Adding a generic dashboard
shell first and restyling it is likely to preserve unnecessary structure.

Record why the style was selected, user feedback, changes, and retests in
report-evidence.md/test-results.md. The retro appearance is an aesthetic decision;
readability and ease of use require observed evidence. Capture final-report screenshots
from the implemented application. HTML comparison pages remain untouched.
