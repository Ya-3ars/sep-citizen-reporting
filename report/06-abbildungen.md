# Abbildungen auswählen und beschriften

Die PNG-Dateien zeigen die laufende Anwendung. Es wurden keine UI-Mockups als
Produktfotos ausgegeben. Die Diagramme dokumentieren den vorhandenen Code nachträglich.
Herkunft und SHA-256 der übernommenen Dateien stehen im [Manifest](assets/manifest.json).

## 1. Kleine Auswahl für den Haupttext

Nicht alle Bilder übernehmen. Folgende Auswahl deckt Funktion, Architektur und
Verbesserung ab; die endgültige Nummerierung hängt von der Reihenfolge im Text ab.

| Vorschlag / Abschnitt | Datei | Verwendbare Bildunterschrift |
|---|---|---|
| 1 / Funktion | [Android-Ablauf](assets/screenshots/contact-sheet-android-flow.png) | „Geführte Meldungserfassung in fünf Schritten. Kategorie, Beschreibung und Kartenort sind verpflichtend; ein Foto ist optional. Zusammenstellung unveränderter Bildschirmaufnahmen der Implementierung f281f99, 07.12.2026.“ |
| 2 / Funktion | [Web mit Detail](assets/screenshots/current-web-register-detail.png) | „Sachbearbeitungsoberfläche mit Meldungsregister, fester Aktionszeile, Bearbeitungszeit und Karte/Foto. Aufnahme der laufenden Anwendung am 07.12.2026; der geöffnete Datensatz 000022 enthält synthetische Demoinhalte.“ |
| 3 / Anforderungen | [Use Cases](diagrams/anwendungsfaelle.svg) | „Systemgrenze und Anwendungsfälle von City Reports. UC-1 verbindet die Pflichtangaben mit optionaler Fotoaufnahme; UC-5 ist die ausgewählte Statusabfrage. Eigene Darstellung nach dem implementierten Stand.“ |
| 4 / Architektur | [Komponenten](diagrams/architektur.svg) | „Lokale Client-Server-Architektur. Beide Clients nutzen denselben HTTP-Dienst und PostgreSQL; Kartenkacheln stammen vom externen OSM-Dienst. Die Reservierung verwendet explizites JDBC-SQL neben den JPA-Repositories.“ |
| 5 / Entwurf | [Sequenz](diagrams/meldung-sequenz.svg) | „Reservierung und Übermittlung einer Meldung mit anschließender Anzeige im Web. Report, optionales Foto und submitted-Markierung werden gemeinsam gespeichert; die zuvor reservierte Nummer bleibt unabhängig davon bestehen.“ |
| 6 / QA-Feedback | [Frühes Formular](assets/screenshots/historical-android-single-form.png) und z.B. [neue Ortsseite](assets/screenshots/after-android-location-success.png) | „Entwicklung vom zusammenhängenden Formular zum geführten Ablauf anhand realen Autorfeedbacks. Links: 06.12.2026, rechts: 07.12.2026. Die Bilder belegen die Änderung, keine gemessene Verbesserung der Bearbeitungszeit.“ |

Für den Bericht sind zwei oder drei einzeln ausreichend groß gesetzte Androidbilder
oft lesbarer als fünf schmale Telefone. Das Kontaktblatt ist eine Übersicht und
eignet sich auch für Folien. Alle Originale liegen in voller Auflösung daneben.
Das Webbild zeigt eine vollständige Seite, nicht einen einzelnen Bildschirm ohne
Scrollen; bei Bedarf Register und Detail sinnvoll auf zwei Abbildungen aufteilen.
Die Sequenz ist detailliert: auf eigener Seite/in den Anhang setzen oder im Vortrag
nur den fachlich entscheidenden Ausschnitt mit Kontext zeigen.

## 2. Weitere aktuelle Produktbilder (f281f99)

| Inhalt | Dateien / Zweck |
|---|---|
| Start und Pflichtschritte | [Start](assets/screenshots/after-android-home.png), [Kategorie](assets/screenshots/after-android-category.png), [Beschreibung](assets/screenshots/after-android-description.png) |
| Karte/GPS mit stabilem Feedbackplatz | [Vor Auswahl](assets/screenshots/after-android-location.png), [Suche](assets/screenshots/after-android-location-gps.png), [übernommen](assets/screenshots/after-android-location-success.png) |
| Foto und Abschluss | [Leerer Rahmen](assets/screenshots/after-android-photo-empty.png), [Foto](assets/screenshots/after-android-photo.png), [Bestätigung](assets/screenshots/after-android-confirmation.png), [Beleg](assets/screenshots/after-android-receipt.png) |
| Anonyme Statusabfrage | [Leer](assets/screenshots/after-android-tracking-empty.png), [Offen](assets/screenshots/after-android-tracking-open.png), [In Bearbeitung](assets/screenshots/after-android-tracking-progress.png), [gelöscht/nicht gefunden](assets/screenshots/after-android-tracking-deleted.png) |
| Kleine/große Darstellung | [Querformat](assets/screenshots/after-android-tracking-landscape.png), [große Schrift](assets/screenshots/after-android-tracking-large.png), [Web schmal](assets/screenshots/after-web-narrow.png), [Web 200 %](assets/screenshots/after-web-200percent.png) |
| Staff bearbeiten | [Detail](assets/screenshots/after-web-detail.png), [Bearbeiten](assets/screenshots/after-web-edit.png), [gespeichert](assets/screenshots/after-web-saved.png), [Löschbestätigung](assets/screenshots/after-web-delete.png) |
| Clientübergreifender Fotobeleg | [Android-Kamerabild im Web](assets/screenshots/after-web-camera-report.png) |
| Tatsächlicher heutiger Bestand | [Register ohne Auswahl](assets/screenshots/current-web-register.png), [mit bestehendem Demo-Detail](assets/screenshots/current-web-register-detail.png) |
| Persistenz/Architektur vertiefen | [Datenmodell](diagrams/datenmodell.svg); PNG-Alternativen und editierbare PlantUML-Quellen in [diagrams](diagrams/) |

Bildunterschrift Tracking: „Abfrage anhand der gemeinsamen sechsstelligen Kennung.
Die Bürgeransicht zeigt ausschließlich den Bearbeitungsstatus und eine Erläuterung.“

Bildunterschrift Staff-Edit: „Kategorie, Status und Beschreibung lassen sich
bearbeiten. Die Aktionszeile bleibt an derselben Position; der gespeicherte
Bearbeitungszeitpunkt ersetzt eine nur vorübergehende Erfolgsmeldung.“

Die after-Bilder stammen aus der tatsächlichen technischen Prüfung der zweiten
Feedbackrunde. Einzelne Test-IDs, insbesondere 000062, wurden anschließend als eigene
Testdaten gelöscht. Sie sind kein Beleg, dass diese Meldungen heute noch existieren.
Das Kontaktblatt kombiniert ausgewählte Zustände; es ist kein Video oder lückenloser
Beleg eines einzigen Benutzervorgangs. Der Beschreibungsscreen zeigt den Platzhalter
vor der Texteingabe. Kartenattribution ist in den Originalen sichtbar.

## 3. Historische Vergleichsbilder

| Bild | Herkunft / richtige Einordnung |
|---|---|
| historical-android-single-form.png | 06.12.2026, zuerst eingecheckt in 0c03e0a; erstes umgesetztes Formular vor beiden späteren Reworks |
| historical-web-register.png | 06.12.2026, 0c03e0a; frühe Registerstruktur mit anderer Informationsanordnung |
| historical-first-flow-photo.png | 07.12.2026, 181420d; erster Fünfschrittablauf vor Angleichung der Rahmen/oberen Anker |
| historical-first-flow-tracking.png | 07.12.2026, 181420d; Tracking vor der zweiten Layoutpräzisierung |
| before-android-home.png | Vorzustand der zweiten Feedbackrunde; Artefakt in f281f99 abgelegt, **nicht** die darin ausgelieferte neue Startansicht |

Ein Commit, der ein Screenshotartefakt enthält, bezeichnet nicht immer den
Aufnahmezeitpunkt oder den exakten Produktstand. Die ursprüngliche Dokumentation
[user-feedback.md](../docs/user-feedback.md) erhält diese Unterscheidung.
Für den Vorher-/Nachher-Vergleich nur die passende Änderung beschreiben und
realen Autorwunsch, Implementierung und technische Prüfung zusammen erläutern.

## 4. Einfügen, Herkunft und Lesbarkeit

- SVG für Diagramme bevorzugen, PNG bei Kompatibilitätsproblemen. Quellen sind
  editierbar; Rasterbilder der Oberfläche nicht durch nachgezeichnete UI ersetzen.
- Keine Karte ohne die sichtbare OpenStreetMap-Attribution ausschneiden. Bei
  Verkleinerung diese in der Bildunterschrift zusätzlich lesbar nennen.
- Fotos zeigen synthetische Testmuster oder die virtuelle Emulatorkamera. Sie sind
  keine behaupteten realen Vorfälle oder Aufnahmen von Testteilnehmern.
- Neue Webaufnahmen wurden nur lesend erstellt; bestehende Beschreibungen und
  Daten wurden für die Bilder nicht umgeschrieben.
- Details bei endgültiger Druckgröße prüfen. Lieber weniger, größere Bilder mit
  konkreter Aussage als eine Galerie unlesbarer Miniaturen.
- Quellenangabe z.B. „Eigene Bildschirmaufnahme der Anwendung, Code f281f99,
  07.12.2026; Kartendaten © OpenStreetMap-Mitwirkende.“ Tatsächliche Erstellung
  mit Codex/automatisierten Werkzeugen im Werkzeug-/Beitragsnachweis erläutern.

## Übersicht der fünf Schritte

![Zusammenstellung von fünf tatsächlichen Android-Bildschirmaufnahmen](assets/screenshots/contact-sheet-android-flow.png)
