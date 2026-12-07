# Start City Reports on this Mac — no Python required

These commands start the application directly on the existing Mac. The source
submission includes a separate [SOURCE-README.md](SOURCE-README.md) with portable
paths and no dependency on the repository's report/team documents.

If <http://127.0.0.1:5173> already opens **and loads reports without an error**, skip
the first three steps and go straight to Android. No database reset is needed.

## 1. Start the database

~~~sh
cd /Users/I750121/Desktop/ClaudiusMuellhalde
colima start
docker-compose up -d --wait postgres
~~~

PostgreSQL runs in the background and reuses its existing data volume. Docker
Desktop can replace Colima; systems with the Compose plugin use docker compose
instead of docker-compose. Existing reports remain intact.

## 2. Backend — leave this terminal open

~~~sh
cd /Users/I750121/Desktop/ClaudiusMuellhalde/backend
export JAVA_HOME="$(/usr/libexec/java_home -v 17)"
./mvnw -DskipTests package
"$JAVA_HOME/bin/java" -jar target/cityreports-backend-0.0.1-SNAPSHOT.jar
~~~

The first command selects the installed JDK 17. On this Mac it is also available
at /Users/I750121/Library/Java/JavaVirtualMachines/temurin-17.0.21/Contents/Home.
After a successful build, subsequent starts can skip the Maven command unless
backend source changed. Maven downloads dependencies on the first build.

Check <http://127.0.0.1:8080/api/reports>. An empty JSON list is normal on a fresh DB.
The server applies its migrations automatically and validates the schema.

## 3. Website — open another terminal and leave it open

~~~sh
cd /Users/I750121/Desktop/ClaudiusMuellhalde/web
npm ci
npm run dev -- --host 127.0.0.1 --port 5173 --strictPort
~~~

Open **<http://127.0.0.1:5173>**. There is no login for the local demo.
Node 24+ is required. After initial setup, npm ci can be skipped unless the lockfile
changed or dependencies are missing. The website forwards API calls to port 8080.

## 4. Start and connect Android

Open Android Studio → Device Manager → ▶ beside **Medium_Phone_API_37.0**.
Wait for Android's home screen. Skip this if the emulator is already running.
Alternatively launch it from a separate terminal:

~~~sh
/Users/I750121/Library/Android/sdk/emulator/emulator -avd Medium_Phone_API_37.0
~~~

Then connect and open the installed app:

~~~sh
/Users/I750121/Library/Android/sdk/platform-tools/adb devices
/Users/I750121/Library/Android/sdk/platform-tools/adb -s emulator-5554 reverse tcp:8080 tcp:8080
/Users/I750121/Library/Android/sdk/platform-tools/adb -s emulator-5554 shell am start -n de.hwg.sep.cityreports/.MainActivity
~~~

Use the device ID shown by adb devices if it differs from emulator-5554. Wait if
it says offline. **Repeat adb reverse after each emulator cold start.**

If the app is missing or Android source changed, install it first. With multiple
devices, select the intended emulator in Android Studio; otherwise:

~~~sh
cd /Users/I750121/Desktop/ClaudiusMuellhalde/android
./gradlew installDebug
~~~

Then repeat the app-launch command above. Android needs the installed SDK (API37,
build-tools36.0.0) and JDK25; the committed Gradle daemon configuration selects JDK25.
This is separate from the backend's JDK17. A fresh ZIP has no personal local.properties:
open android/ in Android Studio to select the SDK, or set ANDROID_HOME to its location.

Optional emulator GPS: Extended Controls → Location → send a point, or:

~~~sh
/Users/I750121/Library/Android/sdk/platform-tools/adb -s emulator-5554 emu geo fix 8.4452 49.4774
~~~

Longitude comes first. Map tiles need internet; manual point selection remains
available without GPS permission. Create demonstration reports through the app.

## 5. Stop safely and troubleshoot

- Ctrl+C in the backend and website terminals stops those services.
- Close the emulator window when finished.
- Optionally run docker-compose stop postgres from the project root, then colima stop.
  The database volume and reports remain. Do not run down -v or delete the volume.
- If ports 8080/5173 are occupied, try the existing website/API first. Stop the old
  services in their original terminals before starting replacements.
- If Android cannot connect, check the API and repeat adb reverse for the correct device.
- Use Aktualisieren on the website to fetch later changes; there are no push updates.
- IDs keep increasing after unused reservations/deleted test reports. They are not a row count.

The optional scripts/dev.py helper remains available in the Git repository, but
**is not included in the submission ZIP and is not needed by these instructions**.
Longer demo/test instructions: [docs/demo.md](docs/demo.md).
Source ZIP preparation and contents: [SUBMISSION.md](SUBMISSION.md).
