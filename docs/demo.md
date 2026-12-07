# Reproducible local startup and demonstration

Environment verified during implementation: macOS, JDK17 backend, JDK25 Gradle,
PostgreSQL16 through Colima/Compose, Node24+, Android17/API37 emulator, Chrome.
Use the committed Maven/Gradle wrappers and package-lock.json. GitHub CI builds
backend/Android/web on Linux. No database reset is needed for startup or upgrades.

## Prerequisites and startup

1. Install JDK17, JDK25, Node24+, Android SDK and Docker Desktop or Colima.
2. Follow [STARTUP.md](../STARTUP.md): start Compose PostgreSQL, build/run the Java
   backend, then install/run the npm website in a separate terminal. These direct
   instructions also work in the source ZIP and require no Python.
3. Open http://127.0.0.1:5173. API: http://127.0.0.1:8080/api/reports.
   Ctrl+C in each service terminal stops it; PostgreSQL continues running.

Optional convenience in the Git checkout only: with Python3 installed, the existing
helper combines these commands. It is deliberately excluded from the submission ZIP.

    python3 scripts/dev.py

Ports8080/5173 must be free. The optional script refuses to kill existing processes. Backend
and web bind loopback. Standard local DB settings are in backend/README.md; overrides
use DB_URL/DB_USER/DB_PASSWORD. Keep DB credentials consistent with Compose.

## Android

Install Android Studio/SDK, platform platforms;android-37.0, build tools36.0.0,
and an emulator. Set ANDROID_HOME or local android/local.properties sdk.dir.
Use JDK25 for Gradle; its committed daemon criteria also specify25.

On the verified Mac:

    ~/Library/Android/sdk/emulator/emulator -avd Medium_Phone_API_37.0

In another terminal, with the emulator fully booted:

    ~/Library/Android/sdk/platform-tools/adb reverse tcp:8080 tcp:8080
    cd android
    ./gradlew installDebug
    ~/Library/Android/sdk/platform-tools/adb shell am start -n de.hwg.sep.cityreports/.MainActivity

On other systems use adb/emulator from ANDROID_HOME. With multiple devices, supply
adb -s DEVICE_ID. Reapply adb reverse after a cold boot. The app deliberately
uses http://127.0.0.1:8080 through this tunnel. No public backend is required.
The emulator GPS can be set via Extended Controls → Location or the command below
(longitude first). Real map tiles need internet; an existing pin survives tile errors.

    adb emu geo fix 8.4452 49.4774

## Demo sequence (about five minutes within the presentation)

Use clearly synthetic reports; do not photograph identifiable people.
For two repeatable starting examples (one with a synthetic image, one without),
the Git checkout optionally offers `python3 scripts/demo-data.py`. This helper is
excluded from the source ZIP; the Android flow itself creates reports without it.
It records the new IDs in `.run/demo-data.json`,
refuses to seed twice, and never modifies existing reports. Remove the recorded
examples through the staff UI after use. The interactive sequence below also
demonstrates citizen creation rather than relying solely on preloaded examples.

1. Citizen: Meldung erfassen → Defekt → weiter → description → weiter → map tap.
   Optionally use Standort verwenden and correct the point. Weiter → take/select a
   photo (or skip) → weiter. Note the reserved six-digit ID, submit and show the same
   ID in the receipt. Both back controls stay on the receipt; only fertig leaves.
   Fertig → Meldung verfolgen → enter all six digits to show Offen.
2. Staff: Aktualisieren, open that report, inspect description/map/photo.
3. Bearbeiten: correct category/description, choose In Bearbeitung, save. Then mark
   Erledigt. The action row stays in place while editing; bearbeitet changes from
   original to the saved time and survives reopening. Look up the same ID on Android after each change (keyboard Done retries).
   Android shows only the status and explanation; staff sees the report content.
4. Start deletion and cancel once; the report stays. Confirm deletion; it disappears.
   Tracking now reports no matching report. Never reuse the deleted ID.
5. Submit a second report without a photo to demonstrate optionality. Delete only
   your own demo reports when finished. Existing data belongs to the user.

For a failure demonstration, reach confirmation first so the ID is reserved, then
stop only the backend and attempt a citizen submission.
The form retains the snapshot and says receipt is unconfirmed. Restart the API and
retry. Repeated accepted UUIDs return the existing report. Never claim a timeout proves
rollback. For a staff conflict, open the same report in two tabs and save both.

## Repeatable verification

Create the separate integration database once (skip if it already exists):

    docker-compose exec postgres createdb -U cityreports cityreports_test

Then use Java17 in backend/:

    ./mvnw -B clean verify

This runs JUnit/PostgreSQL, JaCoCo and SpotBugs. Suites own random schemas in a
name ending _test; they do not clear application tables. Reports: backend/target/.

In web/:

    npm ci
    npm run format:check
    npm run lint
    npm test
    npm run build
    # With the API/site running:
    npm run test:e2e

On macOS tests use installed Chrome. Else install Playwright Chromium with
npx playwright install chromium or set PLAYWRIGHT_CHROMIUM_EXECUTABLE_PATH.
Browser tests create and remove only their own synthetic reports. All automatic
screenshots/traces go to web/test-results; they never overwrite dated report figures.
Copy selected evidence into a new dated docs/evidence location deliberately.
For isolation, API_PROXY_TARGET changes Vite's backend and PLAYWRIGHT_BASE_URL
selects the test site. Keep their defaults for the ordinary laptop demonstration.

In android/:

    ./gradlew testDebugUnitTest lintDebug assembleDebug
    # With emulator, backend and adb reverse running:
    ./gradlew connectedDebugAndroidTest

Device tests include real API submissions and clean their own IDs. The runner may
uninstall the app afterward; reinstall with installDebug before a demo. Use the
emulator; avoid a phone containing valuable unsaved drafts.
Keyboard tests require the software keyboard to be enabled for the test emulator:
adb -s DEVICE_ID shell settings put secure show_ime_with_hard_keyboard 1.
Use a separate test device/database if existing drafts and the ID sequence must stay unchanged.

Optional repository-only recovery orchestration (requires Python3, not included in
the source ZIP). From the root, with a built backend and Java17:

    JAVA17_HOME=/path/to/jdk17 python3 scripts/qa-recovery.py

This creates uniquely named QA databases, runs 100 seed42 requests and three bounded
30-second load stages, restarts its API, briefly restarts PostgreSQL, and checks a
backup restored into a different database. It drops only the databases it created.
Application data and the named volume are retained. Run when no demo interaction is
in progress. JSON summaries are written under docs/evidence; temporary diagnostics
are retained at the printed path. The Node workload caps each stage at200 new reports.

## Data and stopping

The named Compose volume persists reports and photo bytes. docker-compose stop
retains it. Do not use down -v or delete the volume. To back up the application:

    docker-compose exec -T postgres pg_dump -U cityreports -d cityreports --no-owner > cityreports-backup.sql

Treat that dump as user data and keep it out of Git. Restore into a separate empty
database first and verify it. The automated recovery exercise demonstrates this flow
with disposable synthetic data. Schema upgrades use Flyway and validate existing data.

To repeat the cross-client check, submit synthetic reports in Android whose
descriptions start with QA cross-client:, note their report numbers, then run:

    node scripts/check-cross-client.mjs ID_WITH_PHOTO ID_WITHOUT_PHOTO

It exercises the real staff UI, edits and deletes only those explicitly named QA
reports, and retains screenshots/results. The automated browser suites use their
own fixtures and can be run independently. All scripts assume execution from the
repository root unless a component directory is explicitly stated.
