# Ergänzung: Codeinspektion und Quelltextabgabe

Am 07.12.2026 wurde die bestehende Implementierung auf Wunsch des Projektverantwortlichen
nochmals durch Codex auf Lesbarkeit, Verantwortlichkeiten, Fehlerbehandlung,
Daten-/Dateilebenszyklus und Testqualität geprüft. Das ist eine KI-gestützte technische
Inspektion, kein nachträglich behauptetes unabhängiges Teamreview.

## Für Kapitel Architektur / Qualitätssicherung

Die grundsätzliche Client-Server-/Schichtenstruktur ist für den Kursumfang angemessen.
Die wesentliche Wartbarkeitsverbesserung war eine einheitliche lesbare Formatierung
und die Zerlegung des Android-Renderings in benannte Teilmethoden. Es kamen keine
zusätzlichen Frameworks oder fachlichen Funktionen hinzu. Der Syntaxbaumvergleich
bestätigte unveränderte Typ-/Methodeninhalte in 43 von 46 Java-Dateien; betroffen sind
bewusst die Activity und zwei UI-Tests, nicht die Backend-Fachlogik.

Zwei konkrete neue Fehler-/Retest-Beispiele: Eine unbegrenzt wartende Webanfrage wird
jetzt nach 25 Sekunden beendet; eine unlesbare Serverantwort führt zu einer verständlichen
Meldung statt zu einem Parserfehler. Ein Timeout beweist weiterhin keinen Rollback.
Vier zusätzliche Request-Tests prüfen Timeout, expliziten Abbruch, kaputte Antwort und
erhaltene Konfliktdetails. Damit gibt es aktuell **10 Web-Tests** statt der 6 beim
früheren Screenshot-Meilenstein; die früheren Ergebnisse bleiben historische Nachweise.

Frische Emulatorbedingungen deckten außerdem Annahmen der UI-Tests auf: Softwaretastatur
muss eingeschaltet sein, Fokus vor dem Schließen der Tastatur geprüft werden, und das
UI muss auf tatsächlich gelieferte Tastatur-Inset-Ereignisse warten. Das ist ein Beispiel
für nachvollziehbare Testvorbedingungen und robustere Synchronisation. Dialogaktionen
verwenden zudem ausdrücklich den Dialog als Suchwurzel. Alle 15 Gerätetests bestanden.

Vollständige Bewertung, Grenzen und Ergebnisse:
[Codeinspektion](../docs/code-review.md), [Testprotokoll](../docs/test-results.md).
Automatische Browserbilder überschreiben die historischen Abbildungen nicht mehr;
neue ausgewählte Bilder werden ausdrücklich übernommen.

## Für Werkzeuge / Quelltextabgabe

Die drei Python-Dateien gehören zu Entwicklungs-/Testwerkzeugen: Dienstestart,
Demodaten und Recovery-Orchestrierung. Ihr Anteil von 5,10 % bei GitHub war ein Anteil
an gezählten Quelldatei-Bytes, nicht an Laufzeitfunktionen. Die Android-/Backend-
Implementierung ist Java, die Webimplementierung JavaScript.

Der Projektverantwortliche entschied, die optionalen Python-Helfer aus der
Quelltext-ZIP auszuschließen. Die App benötigt sie nicht. STARTUP.md startet Docker,
Maven/Java, npm und Android direkt. Das JavaScript-Paketierungsskript prüft die ZIP auf
notwendige Quellen, Wrapper, Lockfiles/Migrationen und darauf, dass keine Python-Datei
oder erzeugte/private Verzeichnisse enthalten sind. Eine neue ZIP ist vor der finalen
Abgabe erneut aus dem finalen Commit zu erzeugen.

Der Code-Meilenstein 16f1b19 bestand alle drei GitHub-CI-Prüfungen. Aus seiner frisch
entpackten ZIP wurden Backend, Web und Android erfolgreich gebaut, ohne Python und
ohne kopierte Buildausgaben. Vorinstallierte Toolchains und Dependency-Caches waren
verfügbar; dies ist kein Nachweis einer Offline-Erstinstallation. Nachweis:
[Paketprüfung](../docs/evidence/2026-12-07-submission-check.json).

Anschließend präzisierte der Projektverantwortliche den Abgabeumfang: Die ZIP enthält
ausschließlich die drei Anwendungskomponenten samt Tests/Ressourcen/Builddateien,
Compose und eine kurze SOURCE-README.md. Berichtsmaterial, Screenshots, Nachweise
und Teamdokumente bleiben separat im Repository. Alle 120 Anwendungs-/Builddateien
stimmen bytegenau mit der bereits gebauten Fassung überein;
[Nachweis](../docs/evidence/2026-12-07-source-only-package.json). Die früheren breiteren
Archive werden durch city-reports-source-*.zip ersetzt.

[SUBMISSION.md](../SUBMISSION.md) enthält den reproduzierbaren Befehl und die Grenzen.
GitHub behält die optionalen Werkzeuge sichtbar; die Sprachstatistik wird nicht
manipuliert. Die tatsächlich verwendeten Entwicklungswerkzeuge im Bericht korrekt
benennen, auch wenn sie nicht für den Betrieb des abgegebenen Codes benötigt werden.
