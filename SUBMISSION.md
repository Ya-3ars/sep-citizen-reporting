# Source code submission — City Reports

The submitted application is Java (Android/backend) and JavaScript (staff website).
Python is **not** a runtime or build dependency. Use [STARTUP.md](STARTUP.md) to run
it directly with Java, npm and Docker/Compose.

## Create the ZIP from the Git repository

Commit the final reviewed state first. From the repository root:

~~~sh
node scripts/package-submission.mjs
~~~

Requires Git, Node 24+ and unzip (available on this Mac). The script refuses a dirty
working tree so recent edits cannot silently be omitted. It archives the exact HEAD
revision, verifies the ZIP and prints the resulting path and SHA-256. Outputs go to
.run/submission/, which is excluded from Git. This packaging command is for the Git
checkout; the extracted application does not need Git to build or run.

The ZIP contains a city-reports/ folder with:

- Android Java source, XML layouts/resources, Gradle wrapper and build configuration.
- Backend Java source, Maven wrapper, PostgreSQL/Flyway migrations and tests.
- Web JavaScript/JSX/CSS, npm lockfile, Vite configuration and tests.
- Compose configuration, direct startup instructions, source documentation and
  the report preparation material. That material is not the final report PDF.

Only these three optional tools are excluded through .gitattributes export-ignore:

| Repository-only helper | Purpose | Replacement for the submitted application |
|---|---|---|
| scripts/dev.py | Convenience service launcher | Direct Docker, Maven/Java and npm commands in STARTUP.md |
| scripts/demo-data.py | Add synthetic examples | Create reports through Android; no seed script needed |
| scripts/qa-recovery.py | Orchestrate the recorded recovery/load experiment | Not needed for running/building the app; historical results and scripts/qa-http.mjs remain documented |

Their exclusion does not remove business logic, a database migration, build inputs
or the Java/JavaScript test suites. GitHub's language bar still counts repository
helper scripts; it is not an inventory of the submitted ZIP or of runtime features.
XML, SQL, Gradle Kotlin DSL, JSON/YAML and supplied shell/batch wrappers remain needed
configuration/schema/build files. There is no Kotlin application implementation.

## Before upload

- Extract into a new folder and follow STARTUP.md. Initial dependency downloads
  require internet. Install JDK17, JDK25, Android SDK, Node 24+ and Docker/Compose.
- The archive contains no database dump, personal Android local.properties,
  node_modules, build outputs or Git history. Reports are created at runtime.
- To verify against a separate database without touching existing reports, use DB_URL
  for the backend and API_PROXY_TARGET for Vite. PLAYWRIGHT_BASE_URL selects a
  separate browser-test site. Defaults remain ports 8080/5173 on loopback.
- Keep the ZIP's revision aligned with the final demo/report. Current ZIP preparation
  does not constitute upload or acceptance by the professor.
- Per the supplied assignment, source ZIP is due **08.01.2027 at 15:00 via Seafile**.
  Confirm later upload instructions. Report print/PDF is due at 12:00; slides at 15:00.

Full requirements and checklist: [report/01](report/01-vorgaben-und-quellen.md) and
[report/05](report/05-restarbeiten.md). Human UAT, final writing and rehearsal remain
separate activities.
