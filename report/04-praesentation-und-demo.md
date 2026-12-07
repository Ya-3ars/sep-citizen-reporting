# Präsentations- und Demoentwurf

Vorgabe [M S.11]: **30 Minuten insgesamt**, einschließlich lauffähiger Demo, Fragen
und ggf. eigenem Ausprobieren. Alle Teammitglieder präsentieren gemeinsam.
Dies ist ein Ablauf-/Folienentwurf; endgültige Folien-PDF und tatsächliche Probe fehlen.

## Ablauf mit Zeitbudget

| Minute | Folie/Thema | Konkrete Aussage/Material |
|---|---|---|
| 0–1 | 1. Ziel und Rahmen | Kommunales Melden/Bearbeiten; lokale Android/Web-Demo |
| 1–3 | 2. Funktionsumfang | Kern vs. ausgewählte Ergänzungen, ein Use-Case-Diagramm |
| 3–5 | 3. Plattform und Technik | Android + React + gemeinsamer Spring/PostgreSQL-Dienst; Web-only war technisch möglich |
| 5–8 | 4–5. Architektur und Zuverlässigkeit | Komponentenübersicht; eine Sequenz mit Transaktion/Retry oder Version-Konflikt |
| 8–10 | 6. Projektmanagement | Kanban, zwei echte Änderungen, belegte Meilensteine/Beiträge |
| 10–14 | 7–8. QA und Feedback | Teststufen/-prinzipien, ein Fehler/Fix/Retest, Vorher/Nachher plus reale UAT-Ergebnisse ergänzen |
| 14–16 | 9. Werkzeuge und KI | Konkreter Arbeitsnutzen; Frameworks/Buildtools von Arbeitsmitteln trennen |
| 16–18 | 10. Ergebnis und Grenzen | Erfüllter lokaler Umfang, Wartung/Betrieb, kurze Abschlussaussage |
| 18–24 | 11. Live-Demo | Kompakte komplette Verarbeitungskette, siehe unten |
| 24–30 | 12. Fragen/Ausprobieren | Einfache vorbereitete Aufgabe, Reserve für Rückfragen |

Lieber eine Folie weniger als die Fragenzeit verbrauchen. Diagramme als SVG oder
hochauflösendes PNG einfügen; Text mit Blick auf einen Beamer deutlich größer setzen.
Keine Terminal-/Code-Wand und keine Folie pro Bibliothek.

**Sprecherplanung [ERGÄNZEN]:** Namen, Abschnitt und Übergabe gemeinsam bestätigen.
Die vorhandenen Planungsrollen können die Zuteilung unterstützen, ersetzen aber
keine abgesprochene Präsentation. Rollenwahl und tatsächliche Beiträge getrennt halten.

## Sechsminütige Demo

Vorher [STARTUP.md](../STARTUP.md) durchführen; Internet für OSM, adb reverse,
API/Web und Emulator prüfen. Normale Schriftgröße, passende Fenstergröße, gut
sichtbares Android-Fenster. Ein vorbereiteter synthetischer Report als Reserve.

1. **0:00–1:40 Bürger:** Meldung erfassen, Kategorie, kurze Beschreibung, Punkt auf
   Karte; GPS optional kurz zeigen. Ein Foto aufnehmen/auswählen oder zur Zeitersparnis
   vorbereitetes synthetisches Bild nutzen. Erklären: Foto optional, Ort/Text Pflicht.
2. **1:40–2:10 Absenden:** Gemeinsame Nummer vor und nach Absenden zeigen. „fertig“
   beendet den Beleg; danach Tracking dieser Nummer → Offen.
3. **2:10–3:40 Sachbearbeitung:** Aktualisieren, genau diese Nummer öffnen, Ort/Foto
   ansehen, Beschreibung/Kategorie korrigieren und In Bearbeitung speichern. Gleiche
   Aktionsposition und dauerhafter Bearbeitungszeitpunkt kurz benennen.
4. **3:40–4:20 Bürger:** Status erneut abfragen (Tastatur Done). Nur Status/Erklärung
   sichtbar; keine Beschreibung oder Fotodaten in der Tracking-Antwort.
5. **4:20–5:20 Erledigen/Löschen:** Staff setzt Erledigt, startet Löschen, bricht einmal
   ab und bestätigt danach. Report/Foto verschwinden; Tracking meldet nicht gefunden.
6. **5:20–6:00 Ein gezielter Fehlerfall:** z.B. fehlender Kartenpunkt und klare
   Rückmeldung. Falls Fragen vorher viel Zeit verbrauchten, diesen Teil weglassen.

Neue, klar als Demo erkennbare Meldung anlegen und nur eigene Testdaten löschen.
Die aktuell vorhandenen fünf Reports sind kein vorgeschriebenes Demo-Set. ID-Lücken
sind normal. Nummer merken statt eine bestimmte fortlaufende ID im Vortrag zu erwarten.

## Vorführprobe und Ersatzmaterial

- Ganze 30-Minuten-Fassung mit allen Vortragenden messen; besonders Übergaben üben.
- Notebook-Strom, Bildschirmfreigabe/Auflösung, Browser und Emulator testen.
- Kamera/GPS-Berechtigung vorher kennen; GPS-Ausfall über manuelle Karte abfangen.
- Bei Karten-Netzausfall bereits gewählte Koordinaten erklären; keine vollständige
  Offline-Kartenfähigkeit versprechen.
- PNG/SVG-Diagramme und aktuelle Screenshots lokal bereithalten. Screenshots helfen
  bei einer Störung, ersetzen aber nicht die geforderte lauffähige Demo.
- Kein Datenbank-Neustart-/Lasttest während der Live-Präsentation. Recovery anhand
  des protokollierten Experiments erklären.
- Letzten Commit, Teststand und Demo-Zustand dokumentieren. [ERGÄNZEN: Probedatum,
  gemessene Dauer, Beteiligte, erkannte Probleme und Änderungen.]

## Erwartbare Fragen und sachliche Antwortpunkte

| Frage | Antwortkern |
|---|---|
| Warum Android statt nur Web? | Native Erfahrung/Lernziel und Staff-Browserwahl; Web wäre mit GPS/Kamera ebenfalls möglich; zwei Clients kosten mehr Testaufwand. |
| Warum so große ID bei wenigen Meldungen? | Sequenznummer ist Identität; Reservierungen/gelöschte Testdaten/Allokationslücken bleiben. Keine Anzeigezählung. |
| Was geschieht bei Antwortverlust? | UUID und Original-Snapshot wiederholen, denselben Datensatz erhalten; unbestätigter Ausgang wird ehrlich angezeigt. |
| Wie verhindert ihr Überschreiben? | Version im DTO plus JPA @Version;409 und Entwurf bleibt erhalten. |
| Ist Tracking privat? | Route liefert nur Status; kurze Nummer ist kein Geheimnis. Staff-API ist in der Demo über Loopback begrenzt, kein öffentlich autorisiertes System. |
| Wo sind Bilder? | PostgreSQL BYTEA, optional1:1, atomarer Lebenszyklus; alternative Objektspeicherung bei größerem Umfang. |
| Ist alles getestet? | Umfangreiche technische Tests, begrenzte Coverage/Last; UAT-Ergebnisse nach tatsächlicher Durchführung ergänzen; API24/physisches Gerät nicht verifiziert. |
| Ist das ein Singleton/GoF-Muster? | Spring-Bean-Scope pro Container präzise erklären; kein selbst implementiertes globales Singleton. |
| Was hat die KI getan? | Nachgewiesene Planung/Implementierung/Tests/Dokumentation; menschliche Entscheidungen, Beiträge und Prüfungen konkret benennen. |
| Nächster Schritt für Produktivbetrieb? | Zugangsschutz, HTTPS, Datenschutz/Betrieb, Karten-/Bibliothekspflege und angemessene Skalierung; kein zusätzlicher Kursumfang. |
