# Architektur, Schnittstellen und Muster — Ist-Stand

Die Diagramme wurden am 07.12.2026 für das Schreiben aus dem existierenden Code
abgeleitet. Sie sind keine Behauptung, exakt diese Modelle hätten vor jeder
Implementierung bereits vorgelegen. Haupttext auf einen Architekturüberblick und
eine repräsentative Sequenz begrenzen; Detailmodelle je nach Platz in den Anhang.

## Komponenten und Zuständigkeiten

| Baustein | Tatsächliche Verantwortung | Quellcode |
|---|---|---|
| Android MainActivity | XML-Ansichten, Navigation, Map-Lifecycle, Berechtigungen, Kamera/Pickerauswahl, Rendering | [MainActivity.java](../android/app/src/main/java/de/hwg/sep/cityreports/MainActivity.java) |
| Android ReportViewModel | Entwurf/Screen/UUID/ID/Retry-Snapshot/Beleg, asynchrone API-Vorgänge, Tracking-Debounce und veraltete Antworten | [ReportViewModel.java](../android/app/src/main/java/de/hwg/sep/cityreports/ReportViewModel.java) |
| PhotoPreparer/LocationLookup | Bildorientierung/Komprimierung; begrenzte Standortabfrage und manuelle Rückfallebene | [Android-Quellen](../android/app/src/main/java/de/hwg/sep/cityreports/) |
| React App/ReportDetail | Register/Detailauswahl, Formularzustand, Safe-Rendering, Konflikte und Bestätigung | [App.jsx](../web/src/App.jsx), [ReportDetail.jsx](../web/src/ReportDetail.jsx) |
| ReportController/TrackingController | HTTP-Mapping und DTO-Antworten; Bildroute und Status-only-Antwort | [Controller](../backend/src/main/java/de/hwg/sep/cityreports/controller/) |
| ReportService | Normalisierung, Fingerprint/Retry, Transaktion, CRUD und Version | [ReportService.java](../backend/src/main/java/de/hwg/sep/cityreports/service/ReportService.java) |
| ReservationService | Durable UUID→ID, Sequenz, Upsert, FOR UPDATE, submitted-Flag | [ReservationService.java](../backend/src/main/java/de/hwg/sep/cityreports/service/ReservationService.java) |
| ReportRules/PhotoService | Explizite fachliche Feld-/Bildprüfung; tatsächlichen Inhalt/Format prüfen | [Services](../backend/src/main/java/de/hwg/sep/cityreports/service/) |
| JPA-Repositories/Entitys | Report-/Photo-Abfragen und Mapping, Optimistic Locking | [Repositories](../backend/src/main/java/de/hwg/sep/cityreports/repository/), [Entitys](../backend/src/main/java/de/hwg/sep/cityreports/entity/) |
| ApiErrorHandler/DatabaseFailures | Einheitliche fachliche Fehlerantworten; DB-Verbindungsfehler erkennen | [API-Fehlerbehandlung](../backend/src/main/java/de/hwg/sep/cityreports/api/) |
| PostgreSQL/Flyway | Constraints, BYTEA, persistentes Volume, versionierte Migration | [Migrationen](../backend/src/main/resources/db/migration/), [Compose](../compose.yaml) |

**Grenzen der Trennung:** Eine MainActivity beherbergt mehrere Views; die fünf
Benutzerschritte sind keine fünf Android-Activities. Services sind keine eigenständigen
Netzwerk-Microservices. Der Reservierungsdienst benutzt direkt JdbcTemplate statt
JPA-Repository, weil Sequenzzugriff/Upsert/Lock explizit benötigt werden.

## Kompakter Schnittstellenvertrag

| HTTP | Route | Wesentlicher Vertrag |
|---|---|---|
| POST | /api/report-reservations | UUID hinein; dieselbe reservierte ID zurück; wiederholbar |
| POST | /api/reports | multipart-JSON report plus optional photo; 201 neu, 200 identischer Retry |
| GET | /api/reports | Alle vorhandenen eingereichten Reports als Metadatenliste, neueste zuerst |
| GET | /api/reports/{id} | Ein Report mit photoUrl statt eingebetteten Fotobytes |
| PUT | /api/reports/{id} | description/category/status/version vollständig; 200 oder z. B. 409 |
| DELETE | /api/reports/{id}?version=N | Versionsgeschützte Löschung mit Foto-Kaskade; 204 |
| GET | /api/reports/{id}/photo | Separater Bildkörper, no-store und nosniff |
| GET | /api/report-status/{id} | Nur status, no-store; 404 für fehlend/unabgeschickt/gelöscht |

Für den Haupttext ein oder zwei DTO-Beispiele genügen. Die vollständigen Grenzwerte/
Fehlercodes stehen im [Implementierungsvertrag](../docs/implementation-plan.md).
Insbesondere: Beschreibung nach strip 1–2000 UTF-16-Einheiten, Ort in zulässigen
geografischen Grenzen, JPEG/PNG bis 5 MiB und definierte Pixelgrenzen. Android erzeugt
orientierungskorrigiertes JPEG bis 1600 Pixel längste Seite/Qualität 85. Center-Crop
betrifft nur die sichtbare Vorschau. Clientprüfung ergänzt serverseitige Prüfung.

## Transaktionen und Datenmodell

- Reservieren ist ein dauerhafter kleiner Vorgang vor dem eigentlichen Absenden;
  die Bestätigungsnummer bleibt auch bei Abbruch verbraucht.
- Die Meldungstransaktion sperrt die Reservierung dieser UUID, fügt Report und
  optional Photo ein und markiert submitted. Ein Fehler rollt diese Änderungen zurück.
- Der SHA-256-Fingerprint beschreibt den ursprünglichen normalisierten Inhalt und
  Bildbytes. Er bleibt trotz späterer Staff-Änderungen gleich, damit die Wiederholung
  des ursprünglichen Create-Vorgangs eindeutig bleibt.
- UUID-Unique-Constraint und Reservierungs-Lock schützen konkurrierende Requests.
  Fehlgeschlagene Unique-Kollisionen werden außerhalb der abgebrochenen Transaktion
  in einer neuen Transaktion aufgelöst.
- Bei Staff-Writes bewachen explizite Version und JPA @Version auch das Flush/Commit.
  Datum updatedAt und version sind bereits vorhanden; Runde 2 benötigte keine Migration.
- Photo hat einen eindeutigen FK auf Report mit ON DELETE CASCADE. Reservation
  besitzt keinen solchen FK und bleibt als Identitäts-/Retry-Nachweis erhalten.
- V2 migriert den alten Code DEFECT nach DAMAGE, um die frühere Anzeige „Schaden“
  zu erhalten. Neue Defekt/Schaden sind getrennte Kategorien.

Alte, nicht mehr gemappte Scaffold-Spalten/Tabellen können im lokalen Bestand noch
existieren. Das Diagramm zeigt das aktive Domänenmodell, nicht jedes Legacy-Objekt.

## Muster nach Problem → Lösung → Konsequenz [SE S. 199–201]

| Konzept | Problem und konkrete Lösung | Nutzen und Grenze |
|---|---|---|
| DI/IoC | Controller/Services brauchen zusammenpassende Kollaboratoren. Spring erzeugt sie und injiziert sie über Konstruktoren; HTTP-Callbacks rufen Anwendungscode auf. | Sichtbare Abhängigkeiten, austauschbare Testkollaboratoren; Container-/Konfigurationsabhängigkeit bleibt. IoC ist in der Vorlesung S.189 konkret erläutert. |
| Repository | Fachliche Verarbeitung soll nicht bei jedem Zugriff SQL/Objektabbildung wiederholen. ReportRepository/PhotoRepository bündeln Zugriffe über Spring Data/JPA. | Weniger Mapping-Duplikation; Datenbankregeln und native Spezialqueries verschwinden nicht. ReservationService ist eine bewusste JDBC-Ausnahme. |
| Darstellung/Zustand trennen | Rotation/HTTP-Antworten dürfen Entwurf und Beleg nicht verlieren. ViewModel/SavedStateHandle hält Werte; Activity rendert und bedient Plattform-APIs. | Retention und testbare Zustandsübergänge; keine Offline-Queue und keine unbegrenzte Persistenz aller App-Zustände. |
| Geschichtete Verarbeitung/DTOs | Beide Clients brauchen einen stabilen Vertrag ohne direkte JPA-Abhängigkeit. DTOs und Controller/Service/Repository trennen HTTP, Fachregeln und Persistenz. | Gemeinsame Regeln und prüfbare Schnittstellen; Änderungen am Vertrag betreffen beide Clients. |
| Optimistic Locking/Idempotenz als Entwurfsmechanismen | Veraltete Staff-Änderungen bzw. unsichere Wiederholung dürfen Daten nicht überschreiben/verdoppeln. Version bzw. UUID+Fingerprint sichern die Vorgänge. | Definierte Konflikte und Wiederholung; UI muss diese Zustände ausdrücklich behandeln. Nicht als GoF-Pattern ausgeben. |

**Singleton präzise:** Spring verwendet standardmäßig Container-Singleton-Scope
für diese Beans. Es gibt keinen selbst geschriebenen privaten Singleton-Konstruktor
mit globalem getInstance. Scope ist pro Bean-Definition und Container, nicht „ein
Objekt im gesamten verteilten System“. Zustandslose Services plus Transaktionsdaten
sind passend; der Scope selbst macht beliebigen veränderlichen Zustand nicht thread-safe.

**MVC präzise:** Spring MVC übernimmt HTTP-Infrastruktur. React stellt die
Webansichten im Client dar; der Server rendert keine JSP-Views. Das Gesamtsystem
als Client-Server mit geschichtetem Backend beschreiben, nicht allein wegen
Annotationen als vollständig klassisches MVC-Modell etikettieren.

## Prüfbare Abwägungen für Bericht/Präsentation

1. Warum zwei Clients? Gewählte Nutzung/Lernziele, erkauft durch Integrationsaufwand.
2. Warum Datenbankbilder? Einfacher atomarer Lebenszyklus/Backup, größere DB als Kosten.
3. Warum Nummern reservieren? Dieselbe ID vor und nach Absenden; Lücken als bewusste Folge.
4. Warum nur Status öffentlich? Weniger Daten im Tracking-Vertrag; keine Autorisierung
   der separaten Staff-Endpunkte. Lokale Netzgrenze bleibt Teil des Betriebsmodells.
5. Warum keine Authentisierung? Zurückgestellter Umfang der lokalen Demo, notwendige
   zusätzliche Arbeit vor öffentlichem Betrieb.
6. Warum archivierte Kartenbibliothek? Vorhandener Java/Views-Ansatz mit bestandenen
   Proben; begrenzter Kursumfang akzeptiert Wartungsrisiko, langfristig neu bewerten.
