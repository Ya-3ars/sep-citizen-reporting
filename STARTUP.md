# Start City Reports on this Mac

Checked against this laptop on 7 December 2026. Nothing here resets your reports.
If <http://127.0.0.1:5173> opens **and loads the report list without an error**,
the database, backend and website are already running. Skip straight to Android.

## 1. Database, backend and website — Terminal 1

Open Terminal and paste:

~~~sh
cd /Users/I750121/Desktop/ClaudiusMuellhalde
colima start
python3 scripts/dev.py --no-build
~~~

Leave this terminal open. The script starts **PostgreSQL**, the **Spring Boot API**
and the **React website** together. It reuses the persistent database and existing
build. If Colima says it is already running, continue.

After source changes, or if the backend build/web dependencies are missing, use
**python3 scripts/dev.py** instead of the last command. That rebuilds the backend
and installs the locked web dependencies. It still preserves the database.

Open **<http://127.0.0.1:5173>** in your browser. There is no login for the local demo.
The API can be checked at <http://127.0.0.1:8080/api/reports>.

Java 17 is detected automatically on this Mac. If detection fails:

~~~sh
export JAVA17_HOME=/Users/I750121/Library/Java/JavaVirtualMachines/temurin-17.0.21/Contents/Home
python3 scripts/dev.py --no-build
~~~

## 2. Start the Android emulator

**Easiest:** open Android Studio → Device Manager → press ▶ beside
**Medium_Phone_API_37.0**. Wait for Android's home screen. Skip this step if it is
already running; do not launch a second instance of the same emulator.

Alternatively, in Terminal 2:

~~~sh
/Users/I750121/Library/Android/sdk/emulator/emulator -avd Medium_Phone_API_37.0
~~~

## 3. Connect and open the app — another terminal

~~~sh
cd /Users/I750121/Desktop/ClaudiusMuellhalde
/Users/I750121/Library/Android/sdk/platform-tools/adb devices
/Users/I750121/Library/Android/sdk/platform-tools/adb -s emulator-5554 reverse tcp:8080 tcp:8080
/Users/I750121/Library/Android/sdk/platform-tools/adb -s emulator-5554 shell am start -n de.hwg.sep.cityreports/.MainActivity
~~~

**adb devices** should list **emulator-5554 device**. If it lists a different emulator
number, use that number in the following commands. Wait if it says offline.
Repeat **adb reverse after every emulator cold start**; it connects the app's
localhost:8080 to the laptop's backend.

If the app is missing, or after Android code changes, install/update it first:

~~~sh
cd /Users/I750121/Desktop/ClaudiusMuellhalde/android
./gradlew installDebug
/Users/I750121/Library/Android/sdk/platform-tools/adb -s emulator-5554 shell am start -n de.hwg.sep.cityreports/.MainActivity
~~~

Gradle uses JDK 25 through the committed daemon configuration. This is separate
from the backend's JDK 17. With multiple devices, choose the intended emulator in
Android Studio rather than installing on a personal phone by accident.

For the emulator's GPS, Extended Controls → Location → choose/send a point, or:

~~~sh
/Users/I750121/Library/Android/sdk/platform-tools/adb -s emulator-5554 emu geo fix 8.4452 49.4774
~~~

This is longitude first, latitude second. Map tiles require internet. You can always
choose the report position manually instead of granting GPS permission.

## 4. Stop safely

- Terminal 1: **Ctrl+C** stops its backend and website. PostgreSQL keeps running.
- Close the emulator window when finished.
- Optionally stop PostgreSQL, preserving its data:

~~~sh
cd /Users/I750121/Desktop/ClaudiusMuellhalde
docker-compose stop postgres
~~~

- Optionally run **colima stop** afterward. Next time, follow step 1 again.

Do **not** run docker-compose down -v, remove the database volume, clear app data,
or seed example data just to start the application. Those are unnecessary.

## Common problems

| Symptom | What to do |
|---|---|
| Port 8080 or 5173 already in use | Try the website/API first: they may already be running. Use the terminal that started them to stop them with Ctrl+C before restarting. The helper intentionally does not kill other processes. |
| App cannot send or track | Check API URL, then repeat adb reverse. Check the emulator ID. |
| PostgreSQL/Docker connection fails | Run colima start, then retry step 1. This Mac uses standalone docker-compose; Docker Desktop is not required. |
| Missing JAR or Vite dependencies | Run python3 scripts/dev.py without --no-build. |
| App disappeared after automated device tests | Reinstall with ./gradlew installDebug, then open it. |
| New report is absent from an already open website | Click Aktualisieren. The list does not use real-time push updates. |
| IDs are much larger than the visible report count | IDs are never reused; deleted tests and abandoned reservations leave gaps. The website lists existing submitted reports only. |

Logs: .run/backend.log and .run/web.log in the project folder.
For the longer demo, testing and backup instructions: [docs/demo.md](docs/demo.md).
For report/presentation preparation: [report/README.md](report/README.md).
