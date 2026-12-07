# Project guidance

Read docs/project-context.md first. For implementation read the assigned task and
relevant contract sections in docs/implementation-plan.md, then its requirement
and test cases. These Markdown files are the current working record. HTML files
are historical user overviews and should be excluded from routine maintenance.

The project is Software Engineering Projekt for Prof. Dr. Joachim Melcher at HWG
Ludwigshafen, WS 2026/27. Dorrhauer's lectures supply SE theory. City Reports is the
working name. The local demonstration uses the laptop and Android emulator.

Selected architecture is Java/XML Android, React JavaScript, Spring Boot Java 17,
and persistent local PostgreSQL 16. Citizen reports require category, description,
and a map position, with an optional photo. Staff view, edit, and delete reports.
The user also selected GPS prefill with manual fallback and status tracking.
Staff description/category editing remains part of the core. The 2026-12-07 user
rework adds four categories, a five-screen citizen flow, shared reserved report IDs
and status-only tracking. Read docs/rework-plan.md for the superseding contract.
The overview map, staff login, geocoding, and offline queues remain deferred.

Use the precise DTO/schema/retry/version contract and T01–T09 order in the plan.
Preserve existing FR/NFR/UC/TC IDs. Reuse appropriate existing code. Record real
verification results in docs/test-results.md and update relevant task status only
when its acceptance evidence exists. Plans and scaffolds have distinct completion
states from working features.

The user wants implementation tasks concrete enough for cheaper models. Work in
small reviewable steps. Ask about material ambiguities only after checking current
decisions. Ordinary reversible implementation details can follow the written plan.
Persist substantive decisions in the appropriate Markdown document.
The submission ZIP is source only: android/, backend/, web/, compose.yaml and
SOURCE-README.md. Use scripts/package-submission.mjs; exclude all report/evidence/
planning/onboarding material and repository helpers. Keep that material in Git.

When the user requests the whole application, continue through T01–T07 with
build/test/fix/documentation checkpoints. Task boundaries are not requests for
permission. Follow the whole-app run contract in implementation-plan.md. The
refined visual direction is approved. Human UAT remains a distinct pending activity;
prepare its materials and continue independent technical work without inventing results.

Documentation is part of completing each meaningful implementation task. Follow
docs/report-evidence.md: capture why the change was made, its SE connection, actual
contributors, and evidence links while working. Record test outcomes and important
fix/retest evidence in docs/test-results.md. Keep selected artifacts under
docs/evidence/ and refresh the current state/next task in docs/project-context.md.
Avoid duplicating contracts or narrating trivial edits. Apply docs/ui-guidelines.md
for client work and inspect the first working screens before expanding them.
The selected UI is minimalism/fake retro on both clients: serif, white space,
square controls, black/white, restrained red. Follow the anti-template rules and
subtraction pass in ui-guidelines.md. Use plain status text and modest outlined
actions. Omit decorative cards, dashboard metrics, badges, icons, and redundant copy.

Repository Ya-3ars/sep-citizen-reporting stores source and issues. User project
Ya-3ars/projects/1 tracks those issues with Status and Owner fields. The named owners
are planning responsibilities. Record actual contributions, reviews, and user
feedback accurately.

Quality assurance covers Dorrhauer's inspections, test levels, methods, and bounded
non-functional exercises as specified in docs/test-plan.md. Tests are required for
the corresponding coursework features. Run the affected checks as work lands.

The report covers functionality, technology, architecture, project management, QA,
and development tools. Use concise diagrams, traceable tests, real user feedback,
and implemented-app screenshots. Final submission is 2027-01-08, report at 12:00
and slides/code at 15:00. Check for newer course instructions when preparing it.
