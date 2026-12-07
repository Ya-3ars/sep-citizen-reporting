# Source code submission — City Reports

The submitted application is Java (Android/backend) and JavaScript (staff website).
Python is **not** a runtime or build dependency. The archive is strictly for source
inspection and local reproduction. Its only Markdown file is the standalone
[SOURCE-README.md](SOURCE-README.md), with prerequisites and build/start/test commands.
Report/presentation material and team documentation stay in the repository.

The verified 6a5e820 snapshot is available as a
[direct ZIP download](https://github.com/Ya-3ars/sep-citizen-reporting/releases/download/source-6a5e820/city-reports-source-6a5e82090f85.zip)
on the [GitHub release page](https://github.com/Ya-3ars/sep-citizen-reporting/releases/tag/source-6a5e820).
Choose the named city-reports-source ZIP asset; GitHub's automatic “Source code”
downloads contain the broader repository. Regenerate a snapshot after source changes.

## Create the ZIP from the Git repository

Commit the final reviewed state first. From the repository root:

~~~sh
node scripts/package-submission.mjs
~~~

Requires Git, Node 24+ and unzip (available on this Mac). The script refuses a dirty
working tree so recent edits cannot silently be omitted. It archives the exact HEAD
revision using an explicit list of allowed paths, verifies the ZIP and prints its
path and SHA-256. Outputs are .run/submission/city-reports-source-<revision>.zip.
The adjacent JSON manifest is for our verification and is not inside the ZIP.
This packaging command is for the Git
checkout; the extracted application does not need Git to build or run.

The ZIP contains a city-reports/ folder with exactly these top-level entries:

- android/: Java source/tests, XML/resources, Gradle wrapper and build configuration.
- backend/: Java source/tests, Maven wrapper, PostgreSQL/Flyway migrations/configuration.
- web/: JavaScript/JSX/CSS, tests, npm lockfile and Vite/Playwright/lint configuration.
- compose.yaml: local persistent PostgreSQL service.
- SOURCE-README.md: minimal standalone setup instructions without repository-only links.

App resources such as Android launcher icons and web/index.html are necessary
application files and remain included. Component template READMEs and .gitignore
files are excluded using .gitattributes.

Excluded entirely: docs/, report/, screenshots, diagrams, saved test results/logs,
historical HTML overviews, TEAM-HANDOVER.md, AGENTS.md, the repository README/startup/
packaging guides, .github/ and scripts/ (including all optional Python helpers).
These remain in GitHub for team work and preparation of the separate report/slides.

Exclusion removes no business logic, database migration, build input or Java/
JavaScript test suite. GitHub's language bar still counts repository
helper scripts; it is not an inventory of the submitted ZIP or of runtime features.
XML, SQL, Gradle Kotlin DSL, JSON/YAML and supplied shell/batch wrappers remain needed
configuration/schema/build files. There is no Kotlin application implementation.

## Before upload

- Use city-reports-source-*.zip. The earlier city-reports-*.zip archives included
  report/screenshots and are superseded; do not submit those older packages.
- Extract into a new folder and follow SOURCE-README.md. Initial dependency downloads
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
