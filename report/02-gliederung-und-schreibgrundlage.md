# Vorgeschlagene Gliederung und Schreibgrundlage

Arbeitstitel: **City Reports — Entwicklung und Qualitätssicherung eines kommunalen
Meldesystems mit Android-App und Weboberfläche**.

Die folgenden Abschnitte liefern Stoff und Textansätze, die zu einer zusammenhängenden
Ausarbeitung ausgearbeitet werden sollen. Quellen [M], [SE], [MOD], [G], [R] und [F]
sind in [01](01-vorgaben-und-quellen.md) definiert. Kein fertiger Abgabetext und keine
Behauptung, offene menschliche Aktivitäten seien bereits erfolgt.

## Umfang und Reihenfolge

| Kapitel | Textseiten ungefähr | Bewertungsbezug |
|---|---:|---|
| 1. Einleitung und Zielsetzung | 1 | Kontext und SE-Anwendung |
| 2. Anforderungen und realisierte Funktionalität | 2 | Funktionalität |
| 3. Plattformentscheidung und eingesetzte Technik | 3 | Eingesetzte Technik |
| 4. Softwarearchitektur und zentrale Entwurfsentscheidungen | 4 | Softwarearchitektur |
| 5. Projektmanagement und Entwicklungsverlauf | 2 | Projektmanagement |
| 6. Qualitätssicherung und nutzerbezogene Verbesserung | 5 | Qualitätssicherung |
| 7. Werkzeugeinsatz und KI-Unterstützung | 2 | Werkzeugeinsatz |
| 8. Fazit, Grenzen und Ausblick | 1 | Einordnung |
| **Summe** | **20** | Alle sechs Pflichtbereiche |

Titelseite, Verzeichnisse und Literatur separat. Screenshots und Diagramme passend
zur Argumentation einfügen; die neueste Formatvorlage bestimmt das finale Layout.
Eine halbe Seite aus Kapitel 3 oder 4 kann bei Bedarf zur Usability-Auswertung wechseln.

## 1. Einleitung und Zielsetzung

**Kernaussage:** Eine durchgängige, lokal vorführbare Lösung setzt die vorgegebene
kommunale Meldeaufgabe mit nachvollziehbaren SE-Entscheidungen um.

Textansatz: „City Reports unterstützt die Meldung von Problemen im öffentlichen Raum
und deren Bearbeitung durch kommunale Beschäftigte. Die Umsetzung verbindet eine
Android-Anwendung für Bürger mit einer browserbasierten Arbeitsoberfläche. Beide
Clients greifen auf einen gemeinsamen Dienst und eine persistente relationale
Datenbank zu. Ziel des Projekts ist neben der Funktionsfähigkeit die nachvollziehbare
Anwendung von Entwurf, Projektorganisation sowie Verifikation und Validierung.“

Rahmen: Modul bei Prof. Dr. Joachim Melcher, HWG Ludwigshafen, WS 2026/27. Dorrhauers
Vorlesungen liefern die theoretische Grundlage. Lokale Demo auf Laptop/Emulator;
ein öffentlich betriebener Verwaltungsdienst ist nicht der gelieferte Betriebsumfang.
[M S. 6–8; G; R]

## 2. Anforderungen und realisierte Funktionalität

### 2.1 Herkunft, Umfang, zwei Rollen

Die Aufgabenstellung fungiert als Anforderungsquelle. Das vorhandene Pflichtenheft
strukturiert diese fachlich; es ist kein ausgehandelter Kundenvertrag. Bürger erfassen,
Beschäftigte sehen ein, korrigieren und löschen. Personas Markus/Sabine erklären
kurz mobile Nutzung bzw. Bearbeitung am Bildschirm; keine erfundenen Feldinterviews.

| Herkunft | Realisierte Funktion |
|---|---|
| Kern nach [M S. 7] | Defekte/Schäden/Verunreinigungen; Pflichtbeschreibung und Kartenort; optionales Foto; Einsehen, Bearbeiten, Löschen |
| Explizit optionale Vorgabe, ausgewählt | Parkverstoß; jetzt vier getrennte Kategorieoptionen |
| Bestätigte Ergänzungen | GPS-Vorbelegung mit manueller Korrektur, Status Offen/In Bearbeitung/Erledigt, anonyme Statusabfrage |
| Technische Konkretisierung | Ein Foto je Meldung, gemeinsame reservierte sechsstellige ID, Datenvalidierung, Wiederholungs- und Versionsschutz |
| Zurückgestellt | Anmeldung, Sammelkarte, Adresssuche, Benachrichtigungen, Offline-Warteschlange |

Der Reportstatus ergänzt das fachliche Bearbeiten. Dass Beschäftigte auch Beschreibung
und Kategorie ändern können, erfüllt die Bearbeitungsanforderung unabhängig von der
Interpretation eines Statuswechsels. Löschen ist technisch nach Bestätigung bei jedem
Status möglich; die reguläre Demo zeigt Erledigen → Löschen entsprechend [M S. 7].

### 2.2 Ergebnis statt Bedienungsanleitung

Android: Startseite mit Erfassen/Verfolgen; fünf Schritte Kategorie, Beschreibung,
Ort, optionales Foto, Bestätigung. Pflichtangaben steuern den Fortschritt. Reservierung
vor Bestätigung liefert dieselbe Nummer vor und nach Übermittlung. Der Beleg bleibt
bis „fertig“ erhalten. Sechsstellige numerische Eingabe löst die Statusabfrage aus;
die Antwort enthält keine Beschreibung, Koordinaten oder Fotodaten.

Web: Register mit Meldungsnummer/Beschreibung, Status, Eingang und Kategorie;
Detailansicht mit Ort und Foto. Kategorie/Beschreibung/Status sind editierbar. Die
Aktionen bleiben beim Wechsel in den Bearbeitungsmodus an derselben Stelle.
„bearbeitet: original“ bzw. gespeicherter Bearbeitungszeitpunkt bleibt nachvollziehbar.
Löschen verlangt eine Bestätigung; Konflikte erhalten den lokalen Entwurf.

**Abbildungen:** gemeinsames Kontaktblatt Android-Schritte, aktuelle Webübersicht
und ausgewählte Detailansicht. Nicht jeden Klick beschreiben.

### 2.3 Nachvollziehbarkeit

Das Diagramm [Anwendungsfälle](diagrams/anwendungsfaelle.svg) enthält die bestehende
Systemgrenze und UC-1 bis UC-5. Beispielkette:

**[M S. 7] Kartenort → FR-05 → UC-1 → TC-1.3 → Pflichtfeld-/Map-Prüfung.**

Weitere kurze Kette: FR-07 → UC-3 → TC-3.1/3.2/3.6 → erfolgreiche Korrektur,
Validierungsfehler und Versionskonflikt. Damit verbindet der Text Anforderungen und
Tests, statt ein vollständiges Pflichtenheft abzudrucken. [SE S. 148; MOD S. 82–92]

## 3. Plattformentscheidung und eingesetzte Technik

### 3.1 Begründung der Hybridlösung

Eine responsive reine Webanwendung wäre ebenfalls möglich gewesen: moderne Browser
können je nach Plattform/Berechtigung Standort und Fotoaufnahme unterstützen. Die
Hybridwahl begründet sich mit der gewünschten nativen Bürgerinteraktion, Java/Android
als Lerngegenstand und einer browserbasierten Sachbearbeitung. Der Preis sind zwei
UI-Codebasen, zwei Toolchains und zusätzliche Integrationstests. Ein gemeinsames
Backend hält fachliche Regeln und Datenhaltung zusammen. [M S. 8; R]

Eine Desktop-only-Lösung passt weniger zur mobilen Meldung vor Ort. Native Clients
für beide Rollen wären möglich, verlangten aber zusätzlich Installation/Verteilung
bei Beschäftigten. Nicht pauschal behaupten, GPS oder Kamera seien im Web unmöglich.

### 3.2 Tatsächlicher Stack und klare Begriffe

| Ebene | Konkret | Aufgabe/Abwägung |
|---|---|---|
| Android | Java, XML Views, AndroidX, ViewModel/SavedStateHandle | Oberfläche und Zustandsbindung; eigene App-Quellen Java, Gradle-Konfiguration Kotlin-DSL ist Build-Konfiguration |
| Android Kommunikation/Bilder | Retrofit 2.11.0/Gson; Activity Result APIs, FileProvider, EXIF-Unterstützung | Asynchrones HTTP, Kamera/Dateiauswahl, vorbereitete Bilddateien außerhalb des Bundles |
| Web | React 19.3.1, JavaScript/JSX; Leaflet 1.9.4 | Zustandsorientierte Komponenten und Kartenanzeige; keine TypeScript-Anwendung |
| Server | Java 17, Spring Boot 3.3.5/Spring MVC | HTTP-API, Dependency Injection, Transaktionen |
| Persistenz | Spring Data JPA/Hibernate plus JdbcTemplate für Reservierungen | Abstraktion der üblichen Zugriffe, explizites SQL für Sequenz/Lock/Upsert |
| Datenbank | PostgreSQL 16, persistentes Compose-Volume | Daten und Fotobytes dauerhaft, gemeinsame Transaktion und Sicherung |
| Migration | Flyway V1/V2, Hibernate schema validate | Versionierte, nachvollziehbare Schemaänderung unter Datenerhalt |
| Kartendarstellung | OSMDroid 6.1.20 auf Android, Leaflet auf Web, OSM-Kacheln | Kein API-Schlüssel; sichtbare Attribution und externe Verfügbarkeit beachten |
| Build | Maven Wrapper 3.9.9; Gradle Wrapper 9.6/AGP 9.4.1/JDK 25; Vite 8.3.5 mit npm-Lockfile | Reproduzierbare Builds, getrennte Java-Versionen bewusst erklären |

Versionswerte stammen aus Build-Dateien/Lockfile und vorliegenden Builds. Android:
minSdk 24, compile/target 37; tatsächlich getestet wurde API 37. minSdk ist kein
Nachweis, dass jede unterstützte Android-Version praktisch geprüft wurde.

**Wichtige Korrektur älterer Notizen:** Das Backend validiert die DTO-Inhalte explizit
in ReportRules/PhotoService; der Validation-Starter ist zwar vorhanden, aber die
aktuellen DTOs verwenden keine Bean-Validation-Annotationen und Controller kein
@Valid. Eine automatisierte Jakarta-Annotationen-Validierung wäre daher eine falsche
Implementierungsbeschreibung. Maven läuft über den eingecheckten Wrapper.

### 3.3 Speicher- und Betriebsentscheidungen

PostgreSQL erfüllt die im Gespräch verlangte Persistenz; Supabase war keine
Professorenvorgabe. Lokales Hosting passt zur Demo und vermeidet einen externen
DB-Dienst. Fotos in BYTEA vereinfachen atomisches Speichern/Löschen und Backup;
Nachteile sind Datenbankwachstum und größere Sicherungen. Ein Objektspeicher wäre
bei größerem Betrieb eine Alternative, erforderte aber zusätzliche Konsistenzregeln.

OSMDroid ist archiviert. Ein separater Build-/Laufzeitversuch und spätere echte
Map-/Lifecycle-Tests begrenzten das kurzfristige Integrationsrisiko. Wartbarkeit
und künftige Android-Kompatibilität bleiben als technische Grenze bestehen.

## 4. Softwarearchitektur und zentrale Entwurfsentscheidungen

Die vollständigen Detailnoten und Quellcodeverweise stehen in
[07-architektur-und-muster.md](07-architektur-und-muster.md).

### 4.1 Komponenten und Schnittstellen

[Architekturübersicht](diagrams/architektur.svg) in den Text aufnehmen. Android
kommuniziert über adb reverse mit dem lokal gebundenen API-Port 8080. Der Browser
ruft relative /api-Routen auf; Vite leitet sie an dasselbe Backend weiter. Es gibt
keinen direkten Datenbankzugriff aus den Clients. OSM-Kacheln und Standort-/Kamera-
APIs sind zusätzliche Schnittstellen; Kartenverfügbarkeit ist nicht DB-Persistenz.

Controller behandeln HTTP/DTOs, Services Regeln und Transaktionen, Repositories
Persistenzabfragen. ReservationService verwendet explizites JdbcTemplate-SQL.
Diese konkrete Ausnahme in der Übersicht zeigen; das System ist nicht ausschließlich
JPA und kein System aus unabhängig betriebenen Microservices. [SE S. 90–100, 196]

### 4.2 Ein durchgängiger Ablauf

[Sequenz](diagrams/meldung-sequenz.svg): UUID im Client → Nummer reservieren →
Bestätigung → multipart-Übermittlung mit optionalem Foto → Validierung → Reservierung
sperren → Report/Foto/submitted-Flag atomar speichern → Bestätigung → spätere Anzeige
im Web. Reservation kann bereits dauerhaft existieren, wenn die eigentliche Meldung
verworfen oder die Meldungstransaktion zurückgerollt wird.

Zwei ausgewählte Fehlerfälle im Text erklären:

1. Server speichert, Antwort geht verloren: identische Wiederholung mit UUID und
   unverändertem Inhalt liefert dieselbe Meldung. Der Client meldet zunächst einen
   unbestätigten Ausgang statt sicher zu behaupten, es sei nichts gespeichert.
2. Zwei Mitarbeiter bearbeiten dieselbe Version: expliziter Versionsvergleich und
   JPA @Version/Flush weisen den veralteten Schreibversuch zurück. HTTP 409 und
   Reload-Angebot verhindern stilles Überschreiben; der lokale Entwurf bleibt erhalten.

### 4.3 Datenmodell und ID-Bedeutung

[Datenmodell](diagrams/datenmodell.svg) optional klein im Text oder im Anhang.
Report enthält fachliche Werte, Zeitpunkte, Version, UUID und unveränderlichen
Original-Fingerprint. Photo ist optional und eindeutig einem Report zugeordnet;
Löschen kaskadiert. Report_reservation hält UUID/Nummer/submitted auch nach Löschung.
Diese Tabelle hat absichtlich keinen löschenden Fremdschlüssel auf Report.

Die sichtbare Nummer ist eine stabile Kennung, kein Zähler vorhandener Zeilen.
Sequenzen sind nicht lückenlos: Reservierungen, gelöschte Reports und konkurrierende/
abgebrochene Allokationen können Lücken hinterlassen. Bereich 1–999999, kontrollierte
Erschöpfung statt Wiedervergabe. Ein sechsstelliger Wert ist kein Zugangsschutz.

### 4.4 Muster mit Konsequenzen

Drei konkrete Beispiele reichen: DI/IoC, Repository, Trennung von Darstellung und
Zustand/Verarbeitung. Für jedes Problem → Lösung im Code → Nutzen → Grenze nennen.
Spring-Singleton bedeutet eine Instanz pro Bean-Definition/Container; es ist kein
selbst implementiertes globales GoF-Singleton. Spring MVC ist die HTTP-Infrastruktur;
React ist nicht automatisch ein klassisches MVC-Framework. [SE S. 188–201]

## 5. Projektmanagement und Entwicklungsverlauf

### 5.1 Warum Kanban?

Flexibel geordnete Aufgaben, sichtbare Zustände und geringe organisatorische Last
passen zum kleinen Projekt mit vorgegebenen Meilensteinen und wiederholtem Feedback.
Repository-Issues beschreiben Aufgaben, GitHub Project fügt Status und geplanten Owner
hinzu. Todo/In Progress/Done und ein geplantes WIP-Limit von zwei Aufgaben pro Person
sind dokumentiert. Die tatsächliche Einhaltung des WIP-Limits ist mit den verfügbaren
Snapshots nicht lückenlos belegt; keine erfundenen Zykluszeitmetriken verwenden.

### 5.2 Belegbarer Verlauf

| Zeitraum | Beobachtbares Ergebnis/Commit |
|---|---|
| 24.–25.10.2026 | Plattformseite, Backend/Android/Web-Gerüste, erster Test-/Technikentwurf |
| 15.11.2026 | Pflichtenheft, Personas, Use Cases, Testfälle; 87b2701/0a3ad82 |
| 06.12.2026 | Implementierungsvertrag und Design; b722832; danach DB, API, Clients und QA in überprüften Meilensteinen |
| 06.12.2026 | Integrierte technische Basis und CI; 7d243bb/0c03e0a |
| 07.12.2026 | Gemeinsame reservierte ID, Statusabfrage, fünf Schritte; 0f0d938/7603aa0 |
| 07.12.2026 | Zweite Feedbackrunde zu Platzierung, Stabilität und edit time; f281f99 |
| Jetzt | UAT mit Freiwilligen, finale Ausarbeitung/Folien/Abgabe und gemeinsame Probe offen |

Commits belegen eingecheckte Ergebnisse, keine Personentage oder Teilnahme an einer
Besprechung. Ältere Karten erwähnen „Sprint“; der aktuelle Ablauf wurde als Kanban
geführt. Kanban nicht nachträglich mit behaupteten Scrum-Rollen/Zeremonien ausstatten.

### 5.3 Rollen und Änderungen

Geplante Zuordnung: Simon Architektur/Backend, Anna PM, Yoana Android, Charlene Web,
Louis QA/Dokumentation. **[ERGÄNZEN: tatsächliche Umsetzung, Reviews, UAT-Moderation,
Textarbeit und Präsentation pro Person bestätigen.]** Sichtbare Owner-Zuordnung ist
kein Nachweis ausgeführter Arbeit. Vorhandene KI-Unterstützung offen und präzise
beschreiben, siehe Kapitel 7 und [08](08-menschliche-nachweise.md).

Gutes Änderungsbeispiel: „zentriert“ wurde zunächst horizontal und vertikal verstanden;
Autorfeedback präzisierte die Anforderung. Gemeinsame obere Anker und eine Layout-
Regression setzen die neue Vorgabe um. So lässt sich Änderungsmanagement konkret
zeigen, ohne lange Chatverläufe in den Bericht zu übernehmen.

## 6. Qualitätssicherung und nutzerbezogene Verbesserung

### 6.1 Strategie und Theorie

Verifikation fragt nach Erfüllung der Anforderungen, Validierung nach Eignung für
die Nutzer [SE S. 145]. Tabelle aus [03](03-tests-und-feedback.md) kürzen und die
sechs Testprinzipien, Teststufen, Inspektion und nichtfunktionale Prüfungen jeweils
mit mindestens einem echten Beispiel verbinden. Ein Testframework allein belegt
keine Testmethode; eine hohe Quote beweist keine Fehlerfreiheit.

### 6.2 Aktueller technischer Nachweis

41 Backend-Tests und SpotBugs; 5 Android-Unit- und 15 Emulator-Tests plus lint/build;
10 Web-Unit-/Komponententests und 2 Chrome-Szenarien plus Formatprüfung/lint/build.
Nach der Codeinspektion wurden diese Prüfungen erneut erfolgreich ausgeführt; vier
Web-Tests für Fehlerbehandlung kamen hinzu. Siehe [09](09-codequalitaet-und-abgabe.md).
Nicht behaupten, jede Suite sei nach jeder reinen Dokumentationsänderung neu gelaufen.
Linux-CI und lokale Geräte-/Browserläufe sind getrennte Nachweise.

### 6.3 Im Text erzählte Testfälle

Auswahl: Pflichtort ohne GPS, identische Wiederholung nach Antwortverlust, konkurrierende
Bearbeitung, Bild-/Report-Transaktion, persistente Daten nach Wiederherstellung.
Jeweils Vorbedingung/Eingabe/Aktion/Soll/Ist und sichtbare Systemreaktion beschreiben.
Nicht alle 31 fachlichen Testfälle vollständig abdrucken.

### 6.4 Fehler, Korrektur und Retest

Geeignete Beispiele sind der zunächst verdeckte Datenbankausfall, die Enum-Constraint
bei der Migration und die Browser-Wiederverwendung des Bearbeiten-/Speichern-Buttons.
Das letzte Beispiel wurde durch den echten Browserlauf entdeckt, obwohl Komponenten-
Tests bereits bestanden. Nach separaten keyed Controls liefen beide Browser-Szenarien
wieder erfolgreich. Dadurch wird die Ergänzung unterschiedlicher Teststufen sichtbar.

### 6.5 Nutzerfeedback und noch fehlende UAT

Zwei echte Runden des Projektverantwortlichen sind in [F] aufgezeichnet. Runde 1
führte vom langen Formular zum geführten Ablauf/Tracking, Runde 2 präzisierte
Ausrichtung, Frame-Größen, stabile Rückmeldungen und Bearbeitungsanzeige. Ausgewählte
Vorher-/Nachher-Bilder mit technischer Regression verbinden. Zustimmung zur Optik
und Feedback des Projektverantwortlichen als solche benennen.

**[ERGÄNZEN: zwei geplante Freiwilligensitzungen, tatsächliche Aufgaben, Zeiten,
Fehler/Kommentare, Änderungen und Retests.]** Die Anzahl zwei ist eine Projektplanung,
keine explizite Teilnehmerzahl aus Melchers PDF. Keine Ergebnisse, Zitate oder
Usability-Verbesserungen ohne Beobachtung behaupten. Der kleine Gelegenheits-Sample
bleibt eine Grenze der Aussagekraft.

## 7. Werkzeugeinsatz und KI-Unterstützung

Melchers Trennung beachten: Laufzeittechnik/Frameworks und Buildtools werden im
Technikkapitel erklärt. Hier zeigen, wie Arbeitsmittel die Entwicklung unterstützt
haben: Git/Commits, GitHub Issues/Project/Actions, Emulator/adb, Chrome/Playwright,
Analysewerkzeuge, SQL-/Backup-Werkzeuge und KI-Assistenten. IDEs nur mit tatsächlich
belegtem Einsatz aufführen; vorhandene Projektdateien beweisen keine Nutzungsdauer.

| Werkzeuggruppe | Konkreter Beitrag und Grenze |
|---|---|
| Git, GitHub | Meilensteine, Rückverfolgbarkeit, Aufgabenstatus, automatisierte Prüfungen; Owner und Commit-Autor nicht mit tatsächlicher Mitwirkung gleichsetzen |
| Android Emulator/adb | Installieren, Porttunnel, GPS-Simulation, Kamera-/Rotation-/UI-Prüfung; ersetzt kein physisches Gerät |
| Chrome/Playwright | Echter Browserablauf mit API/DB, Konflikte, Tastatur/Zoom, Screenshots; ergänzt Komponenten-Tests |
| SpotBugs, Android lint, oxlint | Statische Befunde; begrenzte automatisierte Regeln, keine vollständige Verifikation |
| JaCoCo und Messskripte | Coverage und begrenzte Laufzeitmessungen; keine Vollpfad- oder Produktivkapazitätsgarantie |
| Docker/Colima, psql, pg_dump | Lokale DB-Bereitstellung, Bestandsprüfung und Sicherungs-/Wiederherstellungsexperiment |
| Claude/Codex | Frühere Planung/Gerüste und spätere Implementierung, Tests, Dokumentation; menschliche Scope-/Designentscheidungen und ausstehende fachliche Endprüfung getrennt darstellen |
| PlantUML/Graphviz | In dieser Berichtsvorbereitung erstellte und gegen den Code geprüfte Diagramme; nachträgliche Dokumentation des Ist-Systems |

Textansatz: „KI-Unterstützung wurde für Strukturierung, Implementierung und
Prüfautomatisierung eingesetzt. Erzeugte Änderungen wurden durch Builds, statische
Analyse, automatisierte Tests und Anwendungsszenarien überprüft. Die Projektleitung
präzisierte Anforderungen und gab Rückmeldung zur laufenden Anwendung. Der Umfang
der menschlichen Beiträge wird getrennt von der geplanten Rollenverteilung erfasst.“
**[ERGÄNZEN: geltende Hochschulvorgaben zur KI-Kennzeichnung und tatsächliche Beiträge.]**

## 8. Fazit, Grenzen und Ausblick

Belegt ist eine funktionierende lokale Verarbeitungskette von Android über PostgreSQL
bis zur Sachbearbeitung und zurück zur Statusabfrage. Zuverlässigkeit wurde durch
Validierung, atomare Speicherung, Wiederholungsschutz, Versionsprüfung und Tests
gezielt behandelt. Die Oberfläche entwickelte sich durch konkrete Rückmeldungen.

Offene menschliche UAT im Entwurf noch als offen kennzeichnen; vor Abgabe durch
reale Ergebnisse ersetzen. Für einen Produktivbetrieb wären unter anderem Authentisierung/
Autorisierung, HTTPS, Datenschutz-/Aufbewahrungskonzept, dauerhafter Betrieb/Monitoring,
angemessene Kartendienste, Skalierung und Pflege der Kartenbibliothek zu betrachten.
Das ist ein priorisierter Ausblick, keine Liste zusätzlicher Pflichtfeatures vor Abgabe.

## Endredaktion

- Alle [ERGÄNZEN]-Stellen bearbeiten oder ausdrücklich als Grenze formulieren.
- Jede wesentliche Architektur-/QA-Aussage mit Code, Quelle oder datiertem Ergebnis belegen.
- Geplante Verfahren und echte Ausführung getrennt lassen; letzte Teststände nennen.
- Abbildungen nummerieren, im Text erklären, ausreichend groß und mit Herkunft einfügen.
- Begriffe/Kategorien/Status über Text, Diagramme, Folien und Demo konsistent halten.
- Literaturangaben, Formatvorlage, Beitragstabelle und KI-Nachweis final prüfen.
