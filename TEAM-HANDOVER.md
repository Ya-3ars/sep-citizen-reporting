# City Reports — Einstieg und Übergabe fürs Team

Stand: **07.12.2026**, mit den offenen GitHub-Aufgaben abgeglichen.

City Reports ist unser Software-Engineering-Projekt bei Prof. Melcher. Bürger melden
Kategorie, Beschreibung und Kartenposition in der Android-App; ein Foto ist optional.
Die kommunale Weboberfläche zeigt, bearbeitet und löscht Meldungen. Eine gemeinsame
sechsstellige Nummer erlaubt Bürgern die Abfrage des Bearbeitungsstatus.
Android (Java/XML), Web (React/JavaScript), Backend (Java/Spring Boot) und PostgreSQL
sind implementiert und technisch geprüft. Als Nächstes stehen echte Nutzertests,
Bericht, Folien, gemeinsame Probe und Abgabe an.

## Hier anfangen

1. **Aufgaben ansehen:** [Kanban-Board](https://github.com/users/Ya-3ars/projects/1)
   öffnen, eine Karte anklicken und besonders die jüngsten Fortschrittsnotizen lesen.
   Die [offenen Issues](https://github.com/Ya-3ars/sep-citizen-reporting/issues?q=is%3Aissue%20state%3Aopen)
   zeigen dieselben Aufgaben als Liste.
2. **Eine konkrete Arbeit übernehmen:** Zuständigkeit im Team bestätigen, Owner/Status
   im Board aktualisieren und ein Ergebnis vereinbaren, z. B. ein ausgefülltes
   UAT-Protokoll oder einen redigierten Berichtsabschnitt.
3. **Material öffnen:** Die Tabelle unten führt zum Einstieg. Dokumente lassen sich
   direkt auf GitHub lesen. Zum Ausprobieren der App folgt ihr [STARTUP.md](STARTUP.md).

Das [Repository](https://github.com/Ya-3ars/sep-citizen-reporting) enthält Code,
Dokumente und Issues. Das Board ordnet diese Issues nach Status und Owner; es ist
keine zweite Aufgabenliste. Maßgeblich ist der aktuelle Karteninhalt. Die Namen
bezeichnen geplante Zuständigkeiten; tatsächliche Beiträge mit Datum/Ergebnis festhalten.

## Was noch offen ist und wo ihr loslegt

Beim Abgleich waren **11 Issues offen**. Die Zuordnung ist die bisherige Planung
und kann im Team angepasst werden.

| Geplante Zuständigkeit | Nächste Arbeit / GitHub-Karten | Einstieg und Material |
|---|---|---|
| Anna | Abschlussplan/Board pflegen (#8, #19); freiwillige UAT organisieren (#24); PM-Text/Folien koordinieren (#29) | [Restarbeiten](report/05-restarbeiten.md), [UAT-Leitfaden](docs/uat.md), [Folienentwurf](report/04-praesentation-und-demo.md) |
| Yoana | Android mit Nutzern prüfen, Befunde nachverfolgen (#15); Android-Bericht schreiben (#30) | [UAT-/Beitragsvorlagen](report/08-menschliche-nachweise.md), [Schreibgrundlage](report/02-gliederung-und-schreibgrundlage.md) |
| Charlene | Weboberfläche entsprechend prüfen (#16); Web-Bericht schreiben (#31) | [UAT-/Beitragsvorlagen](report/08-menschliche-nachweise.md), [Schreibgrundlage](report/02-gliederung-und-schreibgrundlage.md) |
| Simon | Technik-/Architekturerklärung finalisieren, App selbst starten und Demo proben (#28) | [Startanleitung](STARTUP.md), [Architektur](report/07-architektur-und-muster.md), [Demoablauf](report/04-praesentation-und-demo.md) |
| Louis | QA-Text mit tatsächlichen UAT-Ergebnissen vervollständigen (#32); Druck/PDFs/ZIP/Uploads koordinieren (#36) | [Tests und Feedback](report/03-tests-und-feedback.md), [Codeinspektion](report/09-codequalitaet-und-abgabe.md), [ZIP-Anleitung](SUBMISSION.md) |

Die Titel „Android/Web UI prototype“ (#15/#16) sind historisch. Die Clients sind
implementiert; offen sind menschliche Erprobung und daraus folgende Korrekturen.
Zwei Freiwilligensitzungen sind unsere Planung. Vorhandenes Autorfeedback und
automatisierte Tests ersetzen diese Sitzungen nicht.

## Ergebnisse ablegen und abschließen

- **Bericht/Folien:** [report/README.md](report/README.md) ist das Inhaltsverzeichnis
  für Gliederung, Quellen, Diagramme und Screenshots. Die Unterlagen sind eine
  Schreibgrundlage; alle `[ERGÄNZEN]`-Stellen brauchen tatsächliche Angaben.
- **Feedback/UAT:** [Vorlage 08](report/08-menschliche-nachweise.md) kopieren und mit
  Beobachtungen, Entscheidung sowie gegebenenfalls Korrektur/Retest ausfüllen.
- **Fehler:** Schritte, Erwartung, Ergebnis, Gerät/Browser und gegebenenfalls Bild im
  passenden Issue festhalten. Für Codeänderungen zuerst [AGENTS.md](AGENTS.md) und
  [Projektkontext](docs/project-context.md) lesen; betroffene Tests/Nachweise aktualisieren.
- **Abschluss:** Ergebnisdatei bzw. Commit im Issue verlinken; erst bei erfülltem
  Kartenumfang Issue schließen und Board auf Done setzen.

Die Startanleitung enthält Pfade des Vorführ-Macs. Auf anderen Rechnern eigene
Pfade und die genannten Werkzeuge verwenden. Die Kurs-PDFs sind nicht in GitHub;
nutzt die Unterlagen aus OpenOLAT. Aktuelle Format-/Abgabehinweise vor der Endredaktion
prüfen. Historische HTML-Übersichten werden nicht gepflegt. Bestehende Daten erhalten;
für Tests eigene Beispiele nutzen.

**Abgabe am 08.01.2027:** Berichtdruck im Schnellhefter und Bericht-PDF in OpenOLAT
bis **12:00 Uhr**; Folien-PDF in OpenOLAT und Quelltext-ZIP in Seafile bis
**15:00 Uhr**. Präsentation: **30 Minuten inklusive Demo und Fragen**, alle Mitglieder
beteiligen. Details: [Vorgaben](report/01-vorgaben-und-quellen.md). Die ZIP vor der
Abgabe neu aus dem endgültigen Commit erzeugen; optionale Python-Helfer bleiben
ausgeschlossen, siehe [SUBMISSION.md](SUBMISSION.md).
