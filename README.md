# City Reports

University coursework: Android citizen reporting, a staff website, Spring Boot,
and persistent PostgreSQL. Local laptop/emulator demonstration.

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

    # Docker/Colima running; JDK17, Node24+, Python3 installed
    python3 scripts/dev.py

Open http://127.0.0.1:5173. Android setup and all repeatable checks are in
[docs/demo.md](docs/demo.md). Ctrl+C stops the API/site and retains the database.
The local demo has no staff login and listens only on loopback. It is not a public
production deployment. Human acceptance sessions remain to be conducted.
Historical HTML comparison pages are not maintained as implementation records.
