# Restarbeiten und Abgabe

Stand 07.12.2026. T01–T07 und beide angeforderten UI-Runden sind technisch umgesetzt
und geprüft. Die offenen Tätigkeiten betreffen vor allem menschliche Erprobung und
den Studienabschluss. Dieses Materialpaket bereitet T09 vor; es ist keine fertige
Ausarbeitung oder Folien-PDF.

## 1. GitHub-Abgleich

Beim Abruf waren 13 Issues offen. Mit diesem Paket sind die Diagramme (#13) und
die Dokumentation der tatsächlich verwendeten Muster (#37) geliefert. Ihre
Übernahme in den finalen Bericht gehört weiterhin zu den Berichtskarten. Danach
bleiben **11 offene Issues**. Die JSON-Abzüge in [assets/evidence](assets/evidence/)
halten den Stand vor und nach dieser Aktualisierung auseinander.

| Issue | Was vorhanden ist | Was noch fehlt |
|---|---|---|
| [#8 Roadmap/Rollen](https://github.com/Ya-3ars/sep-citizen-reporting/issues/8) | Planungsrollen, Aufgaben und belegte Meilensteine | Tatsächliche Beiträge bestätigen, Abschlussplan und Zuständigkeiten vereinbaren |
| [#15 Android-Prototyp](https://github.com/Ya-3ars/sep-citizen-reporting/issues/15) | Vollständige App und zwei technische Reworks | Menschliche Rückmeldung zur letzten Fassung, freiwillige UAT und ggf. Korrektur/Retest; keine fehlende App-Implementierung |
| [#16 Web-Prototyp](https://github.com/Ya-3ars/sep-citizen-reporting/issues/16) | Vollständige Staff-Oberfläche und technische Regression | Entsprechende menschliche Erprobung der fertigen Oberfläche |
| [#19 Kanban](https://github.com/Ya-3ars/sep-citizen-reporting/issues/19) | Issues/Board und datierte Snapshots | Abschlussaufgaben laufend nachführen und Status anhand tatsächlicher Ergebnisse schließen |
| [#24 UAT](https://github.com/Ya-3ars/sep-citizen-reporting/issues/24) | Aufgaben, Moderatorleitfaden, Ergebnisvorlage | Geplante zwei Freiwilligensitzungen durchführen; echte Beobachtungen, Entscheidungen und Retests erfassen |
| [#28 Technik/Demo](https://github.com/Ya-3ars/sep-citizen-reporting/issues/28) | STARTUP.md, Architekturmaterial, Sechsminuten-Demoentwurf | Eigenständig starten, finale Demo zusammenstellen und gemeinsam proben |
| [#29 PM/Folien](https://github.com/Ya-3ars/sep-citizen-reporting/issues/29) | Kanban-/Verlaufstextgrundlage und 30-Minuten-Folienplan | PM-Text finalisieren, alle sechs Themen zu Folien ausarbeiten, Sprecher und Probe |
| [#30 Android-Bericht](https://github.com/Ya-3ars/sep-citizen-reporting/issues/30) | Funktion, Entwurf, Entscheidungen, Screenshots/Testbelege | Passende Abschnitte in den Gesamtbericht schreiben, Feedback/Beiträge ergänzen, redigieren |
| [#31 Web-Bericht](https://github.com/Ya-3ars/sep-citizen-reporting/issues/31) | Entsprechende Webgrundlage und aktuelle Bilder | Entsprechende Endfassung im Gesamtbericht |
| [#32 QA/Abgabe](https://github.com/Ya-3ars/sep-citizen-reporting/issues/32) | Theoriebezug, echte Testergebnisse, Fehler/Fix/Retest | Reale UAT ergänzen, QA-Text und Gesamtbericht finalisieren, Abgaben prüfen |
| [#36 Logistik](https://github.com/Ya-3ars/sep-citizen-reporting/issues/36) | Fristen/Kanäle, reproduzierbare Quelltextpaketierung ohne optionale Python-Werkzeuge; siehe SUBMISSION.md | Neue Hinweise prüfen, finale PDFs/ZIP erstellen, drucken, hochladen und Eingang kontrollieren |

Die benannten Owner bleiben Planungsrollen. Keine bereits erfolgte Mitarbeit aus
der Zuordnung ableiten. Reale Abschlüsse stehen über einer möglichst grünen Tafel.

## 2. Sinnvolle Reihenfolge

1. **Aktuelle Anwendung selbst prüfen und starten.** Letzte Layoutänderungen ansehen;
   [STARTUP.md](../STARTUP.md) auf dem Vorführlaptop nachvollziehen.
2. **UAT durchführen.** Zwei Freiwillige sind geplant, keine explizite Mindestzahl
   des Professors. [Vorlagen](08-menschliche-nachweise.md) verwenden, synthetische
   Meldungen anlegen. Wesentliche Befunde korrigieren und erneut prüfen.
3. **Aktuelle Hochschulvorgaben und Beiträge klären.** OpenOLAT/E-Mail auf Format-,
   Upload- und KI-Kennzeichnungshinweise prüfen. Tatsächliche Mitwirkung, Sprecher
   und Rückmeldungen erfassen. Es liegt kein bestätigtes neues Regelwerk vor.
4. **Bericht ausarbeiten.** Etwa 20 Textseiten, alle sechs Pflichtbereiche;
   [Gliederung](02-gliederung-und-schreibgrundlage.md) als Basis. UAT einarbeiten,
   Quellen und Abbildungen erklären, alle [ERGÄNZEN]-Stellen bearbeiten.
5. **Folien und gemeinsame Probe.** 30 Minuten einschließlich Demo/Fragen; alle
   Mitglieder beteiligen. Laufzeit messen, Übergaben und Reserveablauf prüfen.
6. **Abgabe verpacken und kontrollieren.** Dieselbe finale Codefassung in Demo,
   Screenshots und ZIP verwenden; Abgabe nicht mit einem GitHub-Push gleichsetzen.

Nach reinen Textänderungen ist keine neue Vollausführung aller Anwendungstests nötig.
Nach Produktänderungen betroffene Prüfungen und Nachweise aktualisieren. Vor dem
Abschluss einen Start-/Demo-Durchlauf aus dem abzugebenden Stand protokollieren.

## 3. Abgabecheckliste — 08.01.2027

- [ ] Neueste Formatvorlage und Uploadhinweise geprüft; Blocksatz, Zitierstil,
  Titeldaten und eventuelle Erklärungen entsprechend tatsächlicher Vorgabe.
- [ ] Bericht: sechs Themen, wichtige Produktbilder, Theorie an konkreten Beispielen,
  echte Test-/Feedbackergebnisse, korrekte Beiträge/Quellen, ungefähr 20 Textseiten.
- [ ] **Bis 12:00:** gedruckter Bericht im Schnellhefter abgegeben und Bericht-PDF
  in OpenOLAT hochgeladen; Namen, Lesbarkeit und vollständige Datei kontrolliert.
- [ ] **Bis 15:00:** finale Folien-PDF in OpenOLAT; alle sechs Themen und Demo eingeplant.
- [ ] **Bis 15:00:** Quelltext-ZIP in Seafile, inklusive Wrapper, Lockfiles, Migrationen,
  Compose und Start-/Testdokumentation. Keine lokalen DB-Dumps oder Zugangsdaten.
- [ ] ZIP in frischem Verzeichnis öffnen/starten; Voraussetzungen aus Dokumentation
  installieren, getrennte Testdaten verwenden. Nicht den bestehenden DB-Bestand löschen.
- [ ] Alle Mitglieder und Vorführgerät verfügbar; Uploadbestätigungen aufbewahrt.

Details und Papierempfänger: [01-vorgaben-und-quellen.md](01-vorgaben-und-quellen.md).
Angekündigte spätere Uploadanleitungen wurden nicht eingesehen.

## 4. Grenzen und optionale zusätzliche Absicherung

Physisches Android-Gerät, praktische Prüfung auf API 24 und eine vollständige
Screenreader-Prüfung sind bisher nicht belegt. Diese können zusätzliche Sicherheit
geben; die vereinbarte Vorführung nutzt Laptop und API-37-Emulator. Ein konkreter
UAT-Befund kann daraus eine notwendige Korrektur machen.

Staff-Login, öffentliches Hosting, HTTPS-Betrieb, Adresssuche, Benachrichtigungen und
Offline-Warteschlange sind keine offenen Kernimplementierungen. Sie bleiben
abgegrenzt oder Stoff für einen kurzen Produktionsausblick.

## 5. Bestandskontrolle dieser Sitzung

PostgreSQL, GET /api/reports und die aktualisierte Website zeigten dieselben
**fünf Reports: 22, 23, 49, 63, 64**. Der Sequenzstand war 64. Das Reservierungsregister
enthielt 35 Einträge: 27 als submitted markiert, davon 22 inzwischen ohne Report,
und 8 noch nie abgeschickte Reservierungen. Der frühere Testreport 62 wurde bei der
technischen Prüfung gezielt als eigenes Testdatum gelöscht.

IDs werden nicht wiederverwendet. Gelöschte Tests, verworfene Reservierungen und
Sequenzallokationen erklären Lücken; aus 64 minus 5 lassen sich **nicht 59 belegte
Löschungen** ableiten. Das Register entstand erst nach früheren Tests. Die Prüfung
und die neuen Webscreenshots dieser Sitzung haben keine Meldung geändert.
Die Website lädt bei „Aktualisieren“ neu; sie erhält keine automatischen Push-Updates.

Maschinenlesbarer Nachweis: [Bestandskontrolle](assets/evidence/database-audit.json).
