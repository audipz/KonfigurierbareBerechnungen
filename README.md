# Finanzkostenabschluss

Webanwendung zur konfigurierbaren Berechnung von Finanz-, Kosten- und Fördermittelmodellen.

## Enthaltene Komponenten
- Spring Boot 3.4 Backend in Java 21-kompatibler Konfiguration
- Angular 20 Frontend mit Angular Material
- Eigene Formelengine mit Validierung, Abhängigkeitsgraph und Versionierung
- H2 für lokale Entwicklung, PostgreSQL-Konfiguration für Produktion

## Backend starten

```bash
./gradlew bootRun
```

Standardmäßig läuft das Backend auf `http://localhost:8081`.

Swagger/OpenAPI:
- `http://localhost:8081/swagger-ui.html`

H2-Konsole:
- `http://localhost:8081/h2-console`

## Frontend starten

```bash
cd frontend
npm install
npm start
```

Das Frontend erwartet das Backend unter `http://localhost:8081/api`.

## Frontend-Komponenten (aufgeteilt)
- `frontend/src/app/components/model-create-panel.component.ts`: Modell anlegen
- `frontend/src/app/components/model-list-panel.component.ts`: Modellauswahl
- `frontend/src/app/pages/configuration-page.component.ts`: Szenario-Liste und Auswahl
- `frontend/src/app/pages/scenario-editor-page.component.ts`: Datentypen-Tab und Formeln-Tab
- `frontend/src/app/pages/calculation-page.component.ts`: Logik-/Szenarioauswahl und Eingabewerte
- `frontend/src/app/model-workbench.service.ts`: gemeinsamer UI-Status und API-Orchestrierung

## Frontend-Routen
- `/config`: Konfiguration und Szenarioauswahl
- `/editor`: Datentypen/Formeln fuer das ausgewaehlte Szenario bearbeiten
- `/calculate`: Berechnungslogik waehlen und Werte eingeben

## Formeln zur Laufzeit im UI aendern
1. In `/config` ein Modell und Szenario auswaehlen
2. In `/editor` Datentypen/Formeln in den Tabs pflegen
3. Als neue Version speichern
4. In `/calculate` Logik/Szenario waehlen und Eingabewerte berechnen

Hinweis: Aenderungen werden bewusst als neue Version gespeichert (historisierbar).

## Tests ausführen

```bash
./gradlew test
```

## Beispielmodell
Beim Start wird ein Demo-Modell angelegt:
- Modellcode: `foerdermittel-demo`
- Mandant: `default`
- Szenario: `DEFAULT`

## Architekturhinweis
Die eigentliche Berechnungslogik liegt nicht im Java-Code als fest verdrahtete Fachlogik, sondern wird modell- und formelbasiert in der Datenbank verwaltet.

# KonfigurierbareBerechnungen
