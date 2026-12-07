# Diagramme verwenden und aktualisieren

Am 07.12.2026 aus dem tatsächlichen Stand f281f99 abgeleitet und mit Controllern,
Services, SQL-Migrationen und Use Cases abgeglichen. PlantUML-Quellen sind editierbar;
SVG ist für Word/LibreOffice/Slides vorzuziehen, PNG dient als Alternative.

- **architektur:** Komponenten und tatsächliche Kommunikationswege. Die JDBC-
  Reservierungslogik ist explizit neben den JPA-Repositories eingezeichnet.
- **anwendungsfaelle:** UML-Akteure, Systemgrenze und bestehende UC-1–5. Foto/GPS
  sind Details von UC-1; keine künstlichen include/extend-Abhängigkeiten.
- **meldung-sequenz:** Repräsentativer Normalfall durch die Schichten, inklusive
  separat dauerhafter Reservierung. Commit ist abstrahiert dargestellt; die
  Ausführung übernimmt Spring TransactionTemplate/JDBC. Retry als Randnotiz.
- **datenmodell:** Aktives Domänenmodell, keine vollständige Legacy-Schemaabbildung.
  Reservation–Report ist eine logische Verbindung ohne FK; nur Photo kaskadiert.

Rendern vom Repository-Stamm (PlantUML/Graphviz sind auf diesem Mac vorhanden):

~~~sh
plantuml -tsvg report/diagrams/*.puml
plantuml -tpng report/diagrams/*.puml
~~~

PlantUML 1.2026.10, Graphviz 16.1.1 bei Erstellung. Nach Änderungen beide Formate
neu erzeugen und visuell auf Pfeile, abgeschnittenen Text und Schriftgröße prüfen.
Diese Bilder sind Modelldarstellungen. Die Produkt-Screenshots liegen separat.
