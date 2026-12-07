# City Reports

University coursework: Android citizen reporting, a staff website, Spring Boot,
and persistent PostgreSQL. Local laptop/emulator demonstration.

**New to the team? Start with [TEAM-HANDOVER.md](TEAM-HANDOVER.md)**
(German): current state, open tasks, planned responsibilities and where to find materials.

- Citizens use a five-step Android flow to submit category, description and map location, with an optional photo.
- Both clients show the same six-digit ID; citizens can look up only the current status. Four categories are supported.
- Staff view reports, edit description/category/status and delete with confirmation.
- Creation retries use stable request IDs; staff writes use optimistic versions.

Start here: [short startup guide for this Mac](STARTUP.md),
[full demo and verification commands](docs/demo.md), [verification](docs/test-results.md),
[UAT materials](docs/uat.md), [architecture/contracts](docs/implementation-plan.md).
The [report and presentation package](report/README.md) contains a German outline,
source requirements, test/feedback evidence, diagrams, screenshots and remaining work.
For future implementation sessions, read [AGENTS.md](AGENTS.md) and
[project-context.md](docs/project-context.md).

Follow [STARTUP.md](STARTUP.md) to start Docker/PostgreSQL, Java and npm directly;
Python is not required. Open http://127.0.0.1:5173. Android setup and repeatable
checks are in [docs/demo.md](docs/demo.md). Stop Java/npm with Ctrl+C; retain the DB volume.
Create the source ZIP with node scripts/package-submission.mjs from a clean, committed
checkout. It includes only application source/tests, build/database configuration and
[SOURCE-README.md](SOURCE-README.md). [SUBMISSION.md](SUBMISSION.md) explains packaging;
report material, screenshots and team documents stay outside the source ZIP.
The verified source snapshot is also available as a
[direct GitHub ZIP download](https://github.com/Ya-3ars/sep-citizen-reporting/releases/download/source-6a5e820/city-reports-source-6a5e82090f85.zip).
The [code-quality inspection](docs/code-review.md) records the review, cleanup,
verified fixes and why the optional Python tools are absent from the ZIP.
The local demo has no staff login and listens only on loopback. It is not a public
production deployment. Human acceptance sessions remain to be conducted.
Historical HTML comparison pages are not maintained as implementation records.
