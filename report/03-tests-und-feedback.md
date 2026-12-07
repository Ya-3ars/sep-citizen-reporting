# Nachweise zu Qualitätssicherung und Feedback

Die folgende Tabelle bewahrt den Nachweisstand des Bildmeilensteins f281f99.
Die spätere Codeinspektion führte Backend/Android/Web-Prüfungen erneut erfolgreich
aus und ergänzte vier Web-Tests (jetzt 10). Dazu gehören isolierte Browser-/Geräteläufe
und ein Datenvergleich; siehe [09](09-codequalitaet-und-abgabe.md). Die vollständige
Historie einschließlich Fix/Retest liegt in [test-results.md](../docs/test-results.md).

## 1. Tatsächlicher Stand der Prüfungen

| Bereich | Letzter einschlägiger Nachweis | Resultat | Grenze |
|---|---|---|---|
| Backend/PostgreSQL | 07.12., Flow-/Tracking-Rework, Backend 0f0d938 und CI 7603aa0 | 41 Tests, 0 Fehler; SpotBugs 0 Befunde | UI-Runde 2 änderte kein Backend; nicht erneut als neue Backend-Ausführung zählen |
| Android lokal | f281f99 | 5 Unit-Tests, lint und Build bestanden | Einzelne triviale Template-Tests sind in der Rohzahl enthalten; Anzahl ist kein Qualitätsmaß |
| Android Gerät | f281f99, API-37-Emulator | 15 Gerätetests bestanden | Kein physisches Gerät und keine praktische API-24-Prüfung |
| Web lokal | f281f99 | 6 Unit-/Komponententests, lint/build bestanden | Echter Browser bleibt eine eigene Teststufe |
| Web Browser | f281f99, Chrome, laufende API/DB | 2 umfangreiche Szenarien bestanden | Zwei Szenarien enthalten viele Assertions; nicht mit zwei einzelnen Fachfällen verwechseln |
| Clientübergreifend | 07.12., synthetische IDs 45 und später 62 | Android-Kamera → API/DB → Web ändern → Android-Status → Löschen | Nur eigene Testdaten wurden entfernt |
| Coverage Backend | 07.12., vor UI-Runde 2 | 220/240 Zeilen = 91,7 %; 114/137 Zweige = 83,2 % | JaCoCo-Zweige sind keine vollständige Ausführungspfadabdeckung |
| Usability/UAT | Autorfeedback und technische Inspektion vorhanden | Zwei reale Autor-Feedbackrunden dokumentiert | Geplante zwei unabhängige Freiwilligensitzungen noch offen |

Lokale Artefakte: [Backend/Flow-Suiten](assets/evidence/verification-flow.json),
[UI-Runde 2](assets/evidence/verification-feedback-2.json),
[Recovery](assets/evidence/recovery.json), [HTTP-Messung](assets/evidence/http-checks.json).

CI-Nachweise:

- Backend: <https://github.com/Ya-3ars/sep-citizen-reporting/actions/runs/47718469983>
- Android f281f99: <https://github.com/Ya-3ars/sep-citizen-reporting/actions/runs/47725193847>
- Web f281f99: <https://github.com/Ya-3ars/sep-citizen-reporting/actions/runs/47725193891>

Die Client-CI führt Unit/lint/build aus; Emulator-/Chrome-Szenarien wurden lokal
gegen laufende Dienste ausgeführt. Nicht pauschal „alle Tests laufen in CI“ schreiben.

## 2. Dorrhauers sechs Testprinzipien und konkrete Umsetzung

| Prinzip [SE S. 154–156] | Tatsächliches Beispiel | Nachweis/Einordnung |
|---|---|---|
| Anforderungsbasiert | Pflichtbeschreibung/-ort, optionale Fotoanlage, Staff CRUD | FR → UC → TC in Pflichtenheft/Testfällen; GuidedFlow-/Submission-/Browserprüfungen |
| Klassenbasiert | Leere/gültige/zu lange Beschreibung; Foto fehlt/gültig/korrupt; gültige/ungültige Kategorie | Validierungs- und Bildtests, Parameter-/Grenzwertklassen |
| Strukturell | GPS-Fallback/Abbruch/späte Antworten; immutable Retry-Snapshot; Datenbankfehler in Exception-Kette | Auswahl mit Wissen über konkrete interne Verzweigungen; LocationLookup-/Retry-/DatabaseFailures-Tests |
| Pfadüberdeckung | Erfolg, Ablehnung, Retry, Versionskonflikt, Rollback | Ausgewählte Kontrollpfade und Coverage-Bericht; keine Behauptung vollständiger Pfadüberdeckung |
| Zufallswerte | Seed 42, 100 gemischte Requests, davon 50 gültig/50 ungültig | Reproduzierbares begrenztes Zufallsexperiment, korrekte Bestandszahlen |
| CRUD | Android erzeugt, Web liest/ändert/erledigt/löscht; Bild wird entfernt | Echter Client-/API-/DB-Durchlauf und Browser-Szenarien |

Black-Box-Grenzwerte folgen dem Vertrag (z.B. Beschreibung 1/2000/2001 UTF-16-Einheiten,
Koordinaten ±90/±180, Bildgrößenlimit); strukturelle Tests nutzen zusätzlich interne
Logik. [SE S. 153–155] Die Vorlesungsbegriffe nicht auf jede Prüfung gleichzeitig kleben.

## 3. Teststufen, Inspektion und nichtfunktionale Prüfungen

- **Unit/Komponenten:** kleine Normalisierungs-/Bild-/Zustandsfunktionen und Webformulare.
- **Integration:** MockMvc/Services gegen echte PostgreSQL-Testdatenbank; Constraints,
  Migration, konkurrierende Reservierung, Transaktionen und Kaskade.
- **System:** laufende Clients, Server und Datenbank im gemeinsamen Ablauf.
- **Regression:** betroffene Prüfungen nach Änderung; neue Layout-Prüfung und Browser-
  Lifecycle nach den beobachteten UI-Problemen. [SE S. 158–160]
- **Inspektion:** Spezifikation/Code/Fehlerpfade und statische Werkzeuge; dokumentiert
  als Codex-Inspektion, nicht als unabhängiges Peer-Review. Checkliste S. 151.
- **UAT:** Aufgaben ohne Quellcodezugriff, Beobachtung und tatsächliche Rückmeldung;
  extern noch offen. Alpha-/Beta-Begriffe lediglich als angepasste interne/externe
  Erprobung im Kursmaßstab verwenden. [SE S. 161–163]

Geplante Alternativen wie Testcontainers und Robolectric erscheinen in älteren
Plantexten. Tatsächlich verwendet wurden separate PostgreSQL-Testdatenbanken/
Schemas und Emulator-Instrumentierung; keine Ausführung dieser Alternativen behaupten.

### Messwerte der begrenzten Last-/Stresstests

07.12.2026 lokale Zeit; das HTTP-JSON verwendet UTC und trägt deshalb noch
2026-12-06T23:45:16Z. Test-API auf Port 8081, isolierte Daten, keine Belastung der OSM-
Kachelserver. Pro Stufe 30 Sekunden, begrenzte Zahl neu angelegter Reports.

| Gleichzeitige Clients | Requests | Fehler | Requests/s | p95 ms |
|---:|---:|---:|---:|---:|
| 5 | 890 | 0 | 29,57 | 38,81 |
| 10 | 1748 | 0 | 57,98 | 40,34 |
| 20 | 3679 | 0 | 121,97 | 30,68 |

Die 20er-Stufe erreichte den Create-Cap von 200; dadurch ist die reale Lastmischung
nicht identisch und die niedrigere p95 kein Beweis besserer Skalierung. Es wurde
keine Sättigungsgrenze nachgewiesen. CPU-/Speicherwerte stammen aus 90 ps-Samples:
max. 65,5 % prozessbezogener OS-CPU-Wert und 318624 KiB RSS; kein präzises Profiling.

### Wiederherstellung und fokussierte Security-Prüfung

Backend-/DB-Neustart und Dump-Restore in eine getrennte Datenbank bewahrten 485
synthetische Reports, Fotohashes und die Reservierungsdaten. Eine offene UUID erhielt
nach Neustart/Restore dieselbe Nummer. DB-Ausfall lieferte 503. Das Experiment lief
auf wegwerfbaren QA-Datenbanken, nicht auf den fünf jetzt sichtbaren Anwendungsreports.

SQL-/HTML-Zeichenketten wurden als Text behandelt; unbekannte Felder/ungültige IDs
zurückgewiesen; falscher MIME-Typ 415, kaputtes Bild 400, Übergröße 413. Das sind begrenzte
Sicherheitsprüfungen im lokalen Betrieb, kein umfassender Penetrationstest oder
Nachweis öffentlicher Betriebssicherheit. Authentisierung ist nicht implementiert.

## 4. Beispiele für die verlangte Testbeschreibung im Fließtext

**Pflichtort (TC-1.3/TC-1.11).** Bei gültiger Kategorie und Beschreibung, aber ohne
gewählten Punkt, bleibt der geführte Ablauf auf der Ortsseite. Der initial sichtbare
Kartenausschnitt gilt nicht als Eingabe. Die graue Weiter-Aktion erklärt bei Betätigung
„Diese Angabe / ist verpflichtend“. Nach manueller Auswahl kann der Ablauf fortgesetzt
werden. Die Geräteprüfungen decken diese Schritte ab; fehlendes GPS blockiert die
manuelle Auswahl nicht.

**Ungewisser Sendeausgang (TC-1.10/TC-1.12).** Eine nach Speicherung verlorene Antwort
lässt den Client zunächst im unbestätigten Zustand. UUID und Snapshot bleiben erhalten.
Ein identischer Retry liefert 200 und denselben Datensatz statt einer zweiten Meldung.
Nach einer späteren Löschung kann dieselbe UUID den Report nicht wiederherstellen
(409 REQUEST_ID_RETIRED). Diese Aussagen wurden durch Transport-/Backendtests geprüft;
Timeout ist keine Aussage über erfolgten Rollback.

**Konkurrierende Bearbeitung (TC-3.6).** Zwei Ansichten beginnen mit derselben Version.
Nach dem ersten Save wird der zweite mit 409 abgewiesen. Die Oberfläche erklärt, dass
die Meldung inzwischen geändert wurde, erhält die Eingaben und bietet bewusstes
Neuladen an. Der erste gespeicherte Stand wird nicht still überschrieben. Der echte
Browserlauf umfasst diesen Fall.

**Datenpersistenz (QA-05).** Vor Restart/Restore wurden Felder/IDs/Fotohashes erfasst.
Nach Wiederherstellung in einer getrennten DB stimmten sie einschließlich des
Reservierungsregisters überein. Das Ergebnis 485 beschreibt das Experiment, nicht
den aktuellen Livebestand. Testumgebung und Grenzen unmittelbar dazuschreiben.

## 5. Tatsächliche Fehler und Retests

| Beobachteter Fehler | Änderung | Nachweis nach Änderung |
|---|---|---|
| Schema erwartete anderen CHAR/VARCHAR-Typ | Mapping/Migration korrigiert | DB-Schema-Validierung/Integration bestanden |
| DB-Ausfall zunächst durch Exception-Verpackung falsch klassifiziert | Exception-Kette auf Verbindungsfehler geprüft | Recovery-Test liefert 503 DATABASE_UNAVAILABLE |
| V2 kollidierte mit zusätzlichem alten Hibernate-Enum-Constraint | Beide alten Kategorie-Constraints abgelöst | Legacy-Migration und Erhalt vorhandener Daten/Fotos bestanden |
| Numerische Tastatur hinterließ grauen Fokus auf gesamtem Content | Fokusmarkierung am nichtinteraktiven Fokuscontainer korrigiert | Tatsächlicher Emulatorlauf und erneute UI-Prüfung |
| Edit-Button wurde im Browser vor Abschluss des Klicks zum Submit-Button | Getrennte keyed Buttons mit expliziten Typen | Beide Chrome-Szenarien bestanden; Version erhöht sich erst nach bewusstem Save |
| Autor beobachtete springende Elemente/ungleiche Medien | Gemeinsame Anker/Maße, reservierter Feedbackraum, feste Aktionszeile | LayoutStabilityTest, Bounding-Box-Prüfung im Browser und Screenshots |

## 6. Reales Feedback und offene Validierung

Quelle: [Originalfeedback](../docs/user-feedback.md), Gespräch im Projektchat.

| Runde | Reale Beobachtung/Wunsch | Umgesetzte Reaktion | Was damit noch nicht belegt ist |
|---|---|---|---|
| 1 | Langes Formular soll in fünf Schritte zerlegt werden; Status per ID | Guided Flow, gemeinsamer ID-Vertrag, Status-only-Route, vier Kategorien | Kürzere Bearbeitungszeiten oder unabhängige Akzeptanz |
| 2 | „Zentriert“ horizontal gemeint, zu viel Leerraum; UI springt | Obere Anker, gleiche Rahmen, festes Statuslabel/GPS-Feedback, feste Staff-Aktionen | Empirisch bessere Bedienbarkeit in einer repräsentativen Stichprobe |
| 2 | Temporäre Speichermeldung verschwindet | Persistentes updatedAt/Version-Metadatum und zugängliche Live-Ankündigung | Bereits absolvierter Freiwilligen-Retest |

Technische Retests sind abgeschlossen. **[ERGÄNZEN: unabhängige Nutzeraufgaben,
Beobachtungen/Zitate und menschlicher Retest.]** Dazu die Vorlage in
[08](08-menschliche-nachweise.md) verwenden; Zeiten/Teilnehmer nicht rückwirkend erfinden.
