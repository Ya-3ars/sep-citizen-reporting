# City Reports — Quelltext lokal bauen und starten

Enthalten sind Android-App (Java/XML), Weboberfläche (React/JavaScript), Backend
(Java/Spring Boot), Tests, Builddateien und PostgreSQL-Migrationen. Alle Befehle
beziehen sich auf den entpackten Ordner city-reports. Git und Python sind nicht nötig.

## Voraussetzungen

- Docker mit Compose; Docker Desktop oder unter macOS alternativ Colima starten.
- JDK 17 für das Backend, JDK 25 für Android/Gradle; JAVA_HOME passend setzen.
- Node.js 24 oder neuer und npm.
- Android Studio/SDK: Plattform API 37 (android-37.0), Build Tools 36.0.0,
  Platform Tools und ein API-37-Emulator. SDK-Pfad in Android Studio konfigurieren
  oder ANDROID_HOME setzen; adb aus den Platform Tools muss im PATH sein.
- Internet für den ersten Download der Abhängigkeiten und für Kartenkacheln.

Die Befehle unten verwenden eine Unix-Shell. Unter Windows entsprechen ihnen
mvnw.cmd bzw. gradlew.bat; Umgebungsvariablen über die jeweilige Shell einstellen.
Bei älterer Compose-Installation docker-compose statt docker compose verwenden.

## Starten

**1. Datenbank**, aus dem entpackten Hauptordner:

~~~sh
docker compose up -d --wait postgres
~~~

Standard: PostgreSQL 16 auf 127.0.0.1:5432, Datenbank/Benutzer cityreports,
lokales Passwort cityreports-local. Ein benanntes Volume erhält die Daten.
Das Backend legt das Schema per Flyway automatisch an. Der erste Start enthält
noch keine Meldungen; diese werden über die Android-App angelegt.

**2. Backend**, eigenes Terminal, JAVA_HOME auf JDK 17 setzen:

~~~sh
cd backend
./mvnw -DskipTests package
java -jar target/cityreports-backend-0.0.1-SNAPSHOT.jar
~~~

Auch java im PATH muss JDK 17 verwenden (java -version prüfen).
http://127.0.0.1:8080/api/reports liefert die Meldungen als JSON.

**3. Website**, neues Terminal im entpackten Hauptordner:

~~~sh
cd web
npm ci
npm run dev -- --host 127.0.0.1 --port 5173 --strictPort
~~~

http://127.0.0.1:5173 öffnen. Vite leitet /api an das Backend auf Port 8080 weiter.
Die lokale Vorführung hat keinen Mitarbeiter-Login.

**4. Android:** android/ in Android Studio öffnen, JDK 25/SDK auswählen und einen
API-37-Emulator starten. Alternativ zum Run-Button, aus android/ mit JDK 25:

~~~sh
./gradlew assembleDebug
adb devices
adb -s emulator-5554 reverse tcp:8080 tcp:8080
adb -s emulator-5554 install -r app/build/outputs/apk/debug/app-debug.apk
adb -s emulator-5554 shell am start -n de.hwg.sep.cityreports/.MainActivity
~~~

Den Gerätenamen aus adb devices verwenden, falls er abweicht. adb reverse nach
jedem Emulator-Neustart wiederholen. Die App erreicht dadurch das lokale Backend.
GPS kann über die Location-Funktion des Emulators simuliert werden; ein Kartenpunkt
lässt sich auch manuell wählen. Die Gradle-Daemon-Konfiguration verlangt JDK 25.

## Code prüfen und beenden

- backend/src enthält Java, Tests und unter main/resources/db/migration das Schema.
  Für Integrationstests einmal aus dem Hauptordner eine getrennte DB anlegen:
  docker compose exec postgres createdb -U cityreports cityreports_test.
  Anschließend aus backend/ mit JDK 17: ./mvnw clean verify (inklusive SpotBugs).
- web/src und web/e2e enthalten UI/Tests. Aus web/: npm test, npm run lint,
  npm run format:check und npm run build. Browserprüfungen verwenden Playwright
  und benötigen einen Browser sowie eine laufende API/Web-Testumgebung.
- android/app/src enthält Java, XML-Ressourcen und Tests. Aus android/ mit JDK 25:
  ./gradlew testDebugUnitTest lintDebug assembleDebug. Gerätetests benötigen
  zusätzlich einen Emulator und eine laufende API mit separaten Testdaten.

Backend und Website mit Ctrl+C beenden; die Datenbank aus dem Hauptordner mit
docker compose stop postgres stoppen. Das Volume bleibt erhalten. Bereits belegte
Ports 5432/8080/5173 vor einem zweiten Start prüfen; keine vorhandene Datenbank löschen.
Eine alternative Backend-Datenbank kann über DB_URL, DB_USER und DB_PASSWORD
gesetzt werden; TEST_DB_URL/TEST_DB_USER/TEST_DB_PASSWORD gelten für Backendtests.
