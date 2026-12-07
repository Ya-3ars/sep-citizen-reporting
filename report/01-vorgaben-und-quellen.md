# Vorgaben, Gesprächshinweise und Quellen

Direkt geprüft am 07.12.2026 anhand der drei lokalen PDFs und der übermittelten
Gesprächsnotizen. Seitenangaben beziehen sich auf die PDF-Seiten; die genannten
Foliennummern stimmen an den hier verwendeten Stellen damit überein.

## 1. Aufgabenstellung: Melcher, 00-Organisatorisches, WS 2026/27

| Stelle | Verbindlicher Inhalt | Umsetzung im Bericht |
|---|---|---|
| S. 6 | Praktische Anwendung der SE-Theorie; Softwareentwicklung im Team | Theorie an konkreten Entscheidungen und Ergebnissen zeigen; tatsächliche Beiträge dokumentieren |
| S. 7 | Bürger melden Defekte/Schäden, Verunreinigungen und optional Parkverstöße „mit Ortsangabe (auf Karte), textueller Beschreibung und ggf. einem Foto“ | Beschreibung und Kartenort verpflichtend; Foto pro Meldung optional; Foto-Unterstützung gehört zur Anwendung |
| S. 7 | Beschäftigte können Meldungen „einsehen“, „ggf. bearbeiten“ und „nach Erledigung wieder löschen“ | Anzeige, echte Kategorie-/Beschreibungskorrektur, Löschbestätigung und Datenlöschung erklären |
| S. 8 | Desktop, Web, mobil oder Mischung frei; Java und/oder JavaScript, ggf. TypeScript; mobil muss Android sein | Gewählte Kombination und eine ernsthafte Alternative begründen |
| S. 8 | OSM und Leaflet werden empfohlen | Kartenquelle und Bibliotheken als konkrete Auswahl begründen |
| S. 10 | Zwischenbesprechungen 26.10., 16.11., 07.12.2026; Abschluss 08.01.2027 | Zeitverlauf und vorbereitete Abschlussdemo |
| S. 11 | Präsentation: Funktionalität, Technik, Architektur, PM, QA, Werkzeuge; lauffähige Demo; Fragen/ggf. Ausprobieren | Alle sechs Themen müssen auch in den Folien vorkommen |
| S. 11 | 30 Minuten insgesamt einschließlich Demo/Fragen/Ausprobieren; alle Teammitglieder präsentieren gemeinsam | Gemeinsame Probe und realistische Zeitplanung |
| S. 12 | Ausarbeitung mit denselben sechs Themen und Screenshots der wichtigsten Funktionen | Keine reine Funktionsanleitung; ausgewählte Produktabbildungen einbetten |
| S. 12 | Ca. 20 DIN-A4-Seiten reiner Text; Titelseite, Inhaltsverzeichnis, ggf. Literaturverzeichnis usw. zählen nicht | Seitenbudget ist nur ein Vorschlag; finale Vorlage und Behandlung der Abbildungen nochmals prüfen |
| S. 13–17 | Bericht gedruckt und als PDF, Folien als PDF, Quelltext als ZIP | Vier abzugebende Dateien/Versionen, drei Artefaktarten |

**Abgabe am Freitag, 08.01.2027:**

| Artefakt | Frist | Kanal |
|---|---|---|
| Gedruckter Bericht | **12:00 Uhr** | Im Schnellhefter; Melcher persönlich bevorzugt, alternativ Frau Liew/Frau Paul oder Post |
| Bericht als PDF | **12:00 Uhr** | OpenOLAT, Baustein Teilnehmer-Ordner |
| Präsentationsfolien als PDF | **15:00 Uhr** | OpenOLAT, Teilnehmer-Ordner |
| Quelltext als ZIP | **15:00 Uhr** | Seafile |

Postanschrift laut S. 15: Prof. Dr. Joachim Melcher, Hochschule für Wirtschaft und
Gesellschaft Ludwigshafen, Ernst-Boehe-Straße 4–6, 67059 Ludwigshafen.
Die PDF kündigt nähere Upload-Anleitungen an. **[ERGÄNZEN: aktuelle Hinweise aus
OpenOLAT/Hochschul-E-Mail prüfen; Zugang oder spätere Änderungen wurden hier nicht geprüft.]**

## 2. Gespräch mit Melcher: übermittelte Notizen, kein wörtliches Protokoll

Das Gesprächsdatum ist nicht überliefert. Die Punkte sind aus der Nutzernachricht
sinngemäß wiedergegeben und müssen als Gesprächshinweise, nicht als PDF-Zitate,
behandelt werden.

- Eine echte persistente Datenbank verwenden. PostgreSQL erfüllt die gewählte
  lokale Betriebsform; Supabase war lediglich eine frühe Idee des Projektverantwortlichen.
- Kernanforderungen gut umsetzen; insbesondere Oberfläche, Qualitätssicherung,
  Bedienbarkeit und ansprechende Gestaltung. Zusätzliche Funktionen nicht zum Selbstzweck.
- Tests im Text beschreiben, einschließlich Rückmeldungen des Systems und realer
  Benutzerrückmeldungen. Bei UAT Beobachtung → Änderung → Retest festhalten.
- Einige Screenshots des laufenden Produkts als Erinnerung für die Bewertung.
  Mockups sind als Prozessartefakte zulässig; gezeigte Mockups können frühes Feedback liefern.
- Wegen des Umfangs Architektur-/Schnittstellenübersicht oder einen Schnitt durch
  die Schichten bevorzugen. Ein repräsentatives Use-Case-Diagramm und davon abgeleitete
  Testfälle sind zweckmäßig; kein vollständiger Klassenkatalog.
- Personas/BPMN dem Requirements Engineering zuordnen und kurz halten, weil die
  Grundanforderungen bereits vorgegeben sind.
- **Keinen User-Guide als Abschlussbericht schreiben.** Start-/Bedienhinweise sind
  deshalb außerhalb des vorgeschlagenen Berichtshaupttexts.
- Vorgehensweise frei, solange begründbar; hier Kanban. Beiträge kurz und zutreffend darstellen.
- Blocksatz wurde angesprochen; eine Vorlage/weitere Formatvorgaben sollten folgen.
  **[ERGÄNZEN: neueste Vorlage prüfen; Schrift, Ränder und Zitierstil nicht erfinden.]**
- Ein kurzer Ausblick auf einen tatsächlichen Produktivbetrieb ist sinnvoll, aber
  nicht Anlass, vor Abgabe einen Produktivbetrieb oder neue Funktionen aufzubauen.

## 3. Projektentscheidungen mit eigener Herkunft

Laptop-/Emulator-Demo, lokales PostgreSQL, vier getrennte Kategorien, GPS-Vorbelegung,
Statuswerte und anonyme Statusabfrage per gemeinsamer sechsstelliger ID sind bestätigte
Projektentscheidungen. Status ergänzt die Bearbeitung; Beschreibung/Kategorie sind
weiterhin bearbeitbar. Staff-Login, Sammelkarte, Geocoding, Benachrichtigungen und
Offline-Warteschlange sind zurückgestellt. Diese Abgrenzung in Funktionalität und
Fazit beibehalten. Die ästhetische Richtung und die zwei späteren Feedbackrunden
stammen vom Projektverantwortlichen; sie sind keine unabhängige Usability-Studie.

## 4. Präzise Theorieanker für konkrete Aussagen

| Konzept | Vorlesungsquelle | Anwendung/Beleg |
|---|---|---|
| Tailoring/Vorgehensmodell | Software Engineering S. 22–23; Iterationen S. 29; agil S. 38–39 | Kleines Projekt mit Kanban und ausführbaren Zwischenständen; kein nachträglich behaupteter Scrum-Prozess |
| Anforderungen/Spezifikation | Software Engineering S. 65–81 | Pflichtenheft und Herkunft Core/Selected/Deferred |
| Architektur als Teil des Entwurfs | Software Engineering S. 90–100 | Schichten, HTTP-Schnittstelle, Datenmodell, Diagramme |
| GUI und Rückmeldungen | Software Engineering S. 109–116 | Pflichtfeldhinweise, fehlgeschlagene Übermittlung, stationäre Aktionen, Feedbackrunden |
| Verifikation vs. Validierung | Software Engineering S. 145 | Technische Prüfungen und echte Autor-/Freiwilligenrückmeldungen unterscheiden |
| Use Case → Test Case | Software Engineering S. 147–150 | FR-05 → UC-1 → TC-1.3, Eingabe/Aktion/Soll/Ist/Rückmeldung |
| Inspektion | Software Engineering S. 151 | Daten-, Kontroll-, Ein-/Ausgabe-, Schnittstellen-, Ressourcen- und Ausnahmefehler |
| Black-/White-Box | Software Engineering S. 153 | Grenzwerte aus Vertrag vs. interne Callback-/Rollback-Pfade |
| Sechs Testprinzipien | Software Engineering S. 154–156 | Anforderungs-, Klassen-, strukturell, Pfadüberdeckung, Zufallswerte, CRUD |
| Nichtfunktionale Tests | Software Engineering S. 157 | Begrenzte Last-/Stress-, Wiederherstellungs-, Security- und geplante Usability-Prüfungen |
| Teststufen | Software Engineering S. 158–161 | Unit, Integration/System, Regression, UAT |
| Alpha/Beta/Releasebegriffe | Software Engineering S. 162–163 | Kleine interne/externe Erprobung im Kursmaßstab, keine behauptete Markteinführung |
| Werkzeuge/statische Analyse | Software Engineering S. 165–167 | GitHub-Fehlerverfolgung, Messskripte, SpotBugs/Android lint/oxlint |
| Frameworks/IoC/Hibernate | Software Engineering S. 183, 188–191 | Spring-Callbacks, Konstruktorinjektion, ORM; MVC korrekt einordnen |
| REST | Software Engineering S. 196 | Ressourcen und GET/POST/PUT/DELETE zwischen zwei Clients und einem Backend |
| Muster erklären | Software Engineering S. 199–201 | Name, Problem/Domäne, Lösung, Konsequenzen; keine bloße Liste von Pattern-Namen |
| Systemgrenze/Personas/Use Cases | Modellierung S. 60, 65–72 | Zwei Rollen, bestehende Personas nur knapp verwenden |
| UML Use-Case-Diagramme | Modellierung S. 82–92 | Akteure, Systemgrenze, fünf Anwendungsfälle; keine unnötigen include/extend-Pfeile |
| Proportionaler Modellumfang | Modellierung S. 115 | Relevante Architektur statt alle Klassen |
| Sequenzdarstellung | Modellierung S. 166–169 | Reservierung, Übermittlung, Transaktion, Anzeige in zweitem Client |
| Komponenten/Deployment | Modellierung S. 175–176 | Client-/Backend-Grenzen und tatsächlicher lokaler Betrieb |
| Relationales Modell | Modellierung S. 183–205 | Report–Photo-Beziehung und getrenntes Reservierungsregister |

Die Vorlesung führt Entwurfsmuster konzeptionell ein; sie ist keine konkrete
Spring-Implementierungsanleitung. Framework-spezifische Behauptungen deshalb mit
Quellcode und bei Bedarf offizieller Dokumentation ergänzen.

## 5. Quellenverzeichnis als Arbeitsentwurf

- **[M]** Melcher, Joachim: *Software Engineering-Projekt — 00-Organisatorisches*,
  HWG Ludwigshafen, WS 2026/27, bereitgestellte Folien, 17 Seiten.
  Lokale Datei: [00-Organisatorisches.pdf](../00-Organisatorisches.pdf).
- **[SE]** Dorrhauer, Carsten: *Software Engineering, 2. Semester Wirtschaftsinformatik*,
  bereitgestelltes Vorlesungsskript, o. J., 220 PDF-Seiten.
  [Lokale Datei](../3Software%20Engineering%20ohne%20pw.pdf).
- **[MOD]** Dorrhauer, Carsten: *Modellierung, 2. Semester*, bereitgestelltes
  Vorlesungsskript, o. J. [Lokale Datei](../2Modellierung_unlocked.pdf).
- **[G]** Projektverantwortlicher: Gesprächsnotizen zu Melcher, Datum des Gesprächs
  nicht festgehalten; im Projektchat übermittelt. Datum/Teilnehmer ggf. ergänzen.
- **[R]** City Reports: Quellcode, Commit f281f99, Repository
  <https://github.com/Ya-3ars/sep-citizen-reporting>; zugehörige datierte Testartefakte.
- **[F]** Projektverantwortlicher/Codex: Zwei Feedbackrunden und technische Retests,
  06.–07.12.2026, [Originalrecord](../docs/user-feedback.md).

Offizielle Ergänzungsquellen für die finale Recherche: Spring Boot 3.3-Dokumentation,
Spring Framework Bean Scopes/Transactions, PostgreSQL 16 Sequenzen/Transaktionen,
Android ViewModel/SavedState/Permissions, React-Dokumentation, Leaflet 1.9.4 und
[OSM Tile Usage Policy](https://operations.osmfoundation.org/policies/tiles/).
Die Repository-Quellen belegen den tatsächlichen Einsatz. **Abrufdatum und konkrete
Abschnitts-URLs erst nach eigenem Aufruf für das finale Literaturverzeichnis eintragen.**
Die Kursquellen wurden in dieser Zusammenstellung lokal gelesen; externe Links sind
hier Recherchehinweise, keine nachträglich erfundenen Recherchebelege.
