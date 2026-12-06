# Test execution record

This file records observed executions. Product cases await implementation.
Definitions and planned outcomes are in test-plan.md and test-cases.md.

| Date | Revision/environment | Check | Actual result | Follow-up |
|---|---|---|---|---|
| 2026-12-06 | 0a3ad82, local web dependencies | npm run build | Passed, Vite 8.3.5 | Repeat after web implementation |
| 2026-12-06 | 0a3ad82, local web dependencies | npm run lint | Exit 0, one react(set-state-in-effect) warning at App.jsx:11 | Resolve during dashboard implementation |
| 2026-12-06 | Isolated Android copy, AGP 9.4.1, SDK 37 | OSMDroid 6.1.20 compile/runtime | Build, rendering, tap/pan, background/resume, and rotation checks passed | API 24/physical phone and product GPS/form tests pending |
| 2026-12-06 | Preparation working tree, Temurin 17.0.21, IntelliJ Maven | Maven verify | Compilation and packaging passed. No backend product tests exist yet | T01–T03 introduce and run those tests |
| 2026-12-06 | Preparation Compose configuration, Colima | docker-compose config --quiet and up -d --wait postgres | Configuration valid, named volume created, PostgreSQL 16.16 healthy on loopback | Volume retained for implementation |
| 2026-12-06 | PostgreSQL 16.16, isolated temporary probe schema | Commit text/BYTEA, restart container, read back | Values matched exactly after restart. Only probe-owned table/schema removed | Setup persistence evidence. QA-05 product restart/backup/restore still pending |
| 2026-12-06 | Preparation backend JAR, default PostgreSQL configuration | Start backend and GET /api/reports | Database connection/startup passed. HTTP 501 as expected from scaffold. report/photo/app_user tables created and confirmed empty | Test backend stopped. T01 migrates this empty scaffold schema |
| 2026-12-06 | Design tokens and initial/refined SVG specimens, headless Chrome | Palette contrast calculation and rendered specimen inspection | Text contrast on white is 17.93:1 primary, 7.00:1 secondary, 8.15:1 error; control border 4.54:1. Both specimens rendered without observed clipping/overlap | Actual client accessibility and user testing remain pending. See ui-guidelines.md and report evidence E-002/E-003 |

The database/runtime probe used /private/tmp/sep-postgres-runtime-check.py and
logged backend startup to /private/tmp/sep-postgres-backend-check.log. These are
temporary local evidence files. This record preserves the observed outcomes.
Map screenshots are retained through [map-compatibility.md](map-compatibility.md).
Follow [report-evidence.md](report-evidence.md) for evidence capture in each task.

For a product run append TC/QA IDs, timestamp, tester, commit, OS/device/browser/DB,
inputs, actions, expected outcome, actual outcome, and pass/fail. Link relevant
screenshots/logs and defect issues. Add the retest revision/result when fixed.

For volunteer sessions record participant codes, role/tasks, observed mistakes,
time, comments, resulting changes, and retest. Participant feedback comes from the
actual session. Capture system messages separately from participant comments.
