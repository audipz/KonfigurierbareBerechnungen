# Spezifikation – Konfigurierbare Berechnungsengine für Finanz- und Kostenberechnungen

## 1. Zielbild

Die Anwendung ersetzt Excel-basierte Finanz-, Fördermittel- und Kostenkalkulationen durch eine webbasierte, versionierbare und fachlich konfigurierbare Plattform.

### Zielsetzung
- Verwaltung von Berechnungsmodellen im Browser
- Fachlich konfigurierbare Formeln ohne Java-Code-Änderung
- Automatische Abhängigkeitsauflösung zwischen Berechnungen
- Validierung vor Speicherung und Ausführung
- Versionierung historischer Modellstände
- Szenariobetrachtungen pro Modellversion
- Mandantenfähigkeit

---

## 2. Zielarchitektur

### Frontend
- Angular 20 LTS
- Angular Material
- Responsive Layout
- Formularbasierte Modell- und Eingabeverwaltung
- Berechnungsausführung und Ergebnisanzeige
- Vorbereitung für visuellen Regel- / Formel-Editor

### Backend
- Spring Boot 3.4.x
- Java 21-kompatibel
- Spring Web + Spring Data JPA
- PostgreSQL als Ziel-DB, H2 für lokale Entwicklung/Test
- REST API
- OpenAPI/Swagger

### Datenbank
- Relationales Modell
- Historisierung über Modellversionen
- Persistente Berechnungsläufe und Ergebnisse

---

## 3. Komponentenübersicht

### Frontend-Komponenten
- Dashboard für Modelle
- Formular zum Anlegen eines Demo- oder Startmodells
- Modellliste
- Detailansicht mit Versionen, Szenarien, Eingaben und Ergebnissen
- Validierungsanzeige
- Berechnungslauf-Ausgabe

### Backend-Komponenten
- REST Controller
- Anwendungsservice für Modellverwaltung und Ausführung
- Eigene Formelengine mit Parser und Auswertung
- Abhängigkeitsanalyse / Topologieprüfung
- JPA-Entity- und Repository-Schicht
- Globale Fehlerbehandlung
- Beispieldaten-Loader

---

## 4. Datenmodell

### Entitäten

#### `calculation_model`
- `id`
- `code`
- `name`
- `description`
- `tenant_id`
- `created_at`
- `updated_at`

#### `model_version`
- `id`
- `model_id`
- `version_number`
- `status`
- `notes`
- `created_at`
- `updated_at`

#### `scenario_definition`
- `id`
- `model_version_id`
- `code`
- `name`
- `description`
- `active`

#### `model_variable`
- `id`
- `model_version_id`
- `code`
- `name`
- `kind` (`INPUT`, `DERIVED`, `OUTPUT`)
- `value_type`
- `required`
- `description`

#### `formula_definition`
- `id`
- `model_version_id`
- `scenario_code` (nullable für Default)
- `target_variable_code`
- `expression`
- `sort_order`
- `description`

#### `calculation_run`
- `id`
- `model_version_id`
- `scenario_code`
- `tenant_id`
- `input_values_json`
- `status`
- `started_at`
- `finished_at`
- `message`

#### `calculation_result`
- `id`
- `calculation_run_id`
- `variable_code`
- `numeric_value`
- `textual_value`

### Relationen
- Ein Modell hat viele Versionen
- Eine Version hat viele Szenarien, Variablen und Formeln
- Ein Berechnungslauf gehört zu genau einer Version
- Ein Berechnungslauf hat viele Ergebnisse

---

## 5. Klassendiagramm

```mermaid
classDiagram
    class CalculationModel {
      UUID id
      String code
      String name
      String description
      String tenantId
    }

    class ModelVersion {
      UUID id
      Integer versionNumber
      ModelStatus status
      String notes
    }

    class ScenarioDefinition {
      UUID id
      String code
      String name
      boolean active
    }

    class ModelVariable {
      UUID id
      String code
      String name
      VariableKind kind
      ValueType valueType
    }

    class FormulaDefinition {
      UUID id
      String scenarioCode
      String targetVariableCode
      String expression
      Integer sortOrder
    }

    class CalculationRun {
      UUID id
      String scenarioCode
      String tenantId
      RunStatus status
    }

    class CalculationResult {
      UUID id
      String variableCode
      BigDecimal numericValue
      String textualValue
    }

    CalculationModel "1" --> "many" ModelVersion
    ModelVersion "1" --> "many" ScenarioDefinition
    ModelVersion "1" --> "many" ModelVariable
    ModelVersion "1" --> "many" FormulaDefinition
    ModelVersion "1" --> "many" CalculationRun
    CalculationRun "1" --> "many" CalculationResult
```

---

## 6. REST API-Design

### Modelle
- `GET /api/models`
- `GET /api/models/{modelId}`
- `POST /api/models`
- `PUT /api/models/{modelId}`

### Versionierung
- `POST /api/models/{modelId}/versions`
- `POST /api/models/{modelId}/versions/{versionNumber}/validate`
- `POST /api/models/{modelId}/versions/{versionNumber}/execute`
- `GET /api/models/{modelId}/versions/{versionNumber}/runs`

### Ergebnisse
- `GET /api/runs/{runId}`

### Typische Request-Objekte
- `CalculationModelRequest`
- `CalculationModelUpdateRequest`
- `ModelVersionRequest`
- `CalculationExecutionRequest`

### Typische Response-Objekte
- `CalculationModelDetailResponse`
- `ModelVersionResponse`
- `ValidationResponse`
- `CalculationRunResponse`

---

## 7. Validierungsregeln

Die Plattform validiert vor Speicherung und Ausführung:
- ungültige Formeln
- fehlende Variablen
- doppelte Zielvariablen pro Szenario
- zyklische Abhängigkeiten
- Division durch Null
- unbekannte Funktionen
- Typfehler / fehlende Eingabewerte

---

## 8. Technischer Lösungsansatz

### Berechnungsgraph
- Jede Formel ist ein Knoten im gerichteten Graphen
- Kanten repräsentieren Abhängigkeiten zu anderen Zielvariablen
- Die Engine berechnet eine topologische Sortierung
- Zyklen werden beim Validieren erkannt und blockiert

### Versionierung
- Modellversionen bleiben unverändert erhalten
- Neue Versionen werden aus der vorherigen Version geklont oder explizit neu definiert
- Historische Berechnungsläufe bleiben auf der verwendeten Version referenziert

### Mandantenfähigkeit
- `tenantId` wird im Modell gespeichert
- API-Filter und Validierungen berücksichtigen den Mandanten
- Spätere Erweiterung um Rollen-/Rechtekonzept möglich

---

## 9. Formelengine-Empfehlung

### Bewertete Optionen

#### Apache Commons JEXL
**Vorteile**
- Reife, bewährte Expressionsprache
- Schneller Einstieg
- Erweiterbar

**Nachteile**
- Sandbox und Whitelisting müssen sehr sorgfältig konfiguriert werden
- Größere Angriffsfläche als eine enge Domain-spezifische Sprache

#### Spring Expression Language (SpEL)
**Vorteile**
- In Spring integriert
- Gut für interne Konfigurationen

**Nachteile**
- Zu mächtig für fachlich editierbare Formeln
- Erhöhtes Sicherheitsrisiko bei falscher Freigabe
- Für Business-User weniger klar

#### Eigene Formelengine
**Vorteile**
- Höchste Sicherheit
- Nur erlaubte Operatoren/Funktionen
- Leicht für Business-Formeln zu begrenzen
- Abhängigkeitsanalyse direkt integrierbar

**Nachteile**
- Höherer Implementierungsaufwand

### Empfehlung
**Eigene Formelengine** mit bewusst kleinem Ausdrucks-Set:
- Zahlen
- Variablen
- `+ - * / ^`
- Klammern
- optional wenige Whitelist-Funktionen (`abs`, `min`, `max`, `round`, `ceil`, `floor`, `pow`)

**Begründung:**
Für eine fachlich editierbare Berechnungsengine ist Sicherheit wichtiger als maximale Ausdrucksmächtigkeit. Die eigene Engine passt am besten zu Anforderungen wie Zyklenschutz, Abhängigkeitsgraph, Validierung und Mandantenfähigkeit.

---

## 10. Empfehlung für spätere Erweiterungen zum visuellen Regeleditor

### Phase 1 – Form-basierter Editor
- Formularfelder für Variablen und Formeln
- Gute Einstiegshürde
- Schnell umsetzbar

### Phase 2 – Blockly-ähnlicher Editor
- Fachanwender können Regeln visuell zusammensetzen
- Geeignet für einfache Formeln und Logikblöcke
- Gute Brücke zwischen Formular und Knoteneditor

### Phase 3 – Node-basierter Editor
- Ähnlich Rete.js / Scratch / Node-RED
- Visualisiert Abhängigkeiten direkt als Graph
- Ideal für komplexe Szenarien, Prioritäten und Verzweigungen

### Empfehlung
**Kurzfristig:** formularbasierter Editor mit Syntax-Highlighting

**Mittelfristig:** Blockly-ähnlicher Editor

**Langfristig:** Node-basierter Editor für komplexe Berechnungsgraphen

---

## 11. Erweiterungen für spätere Versionen
- Excel-Import
- Excel-Export
- Freigabe-Workflow
- Rollen- und Berechtigungskonzept
- Testfälle pro Formel / Version / Szenario
- Syntax-Highlighting und Autocomplete
- Audit-Log für Versionen und Berechnungsläufe
- Mehrmandantenfähigkeit mit Organisationsstruktur
- Regelworkflows und fachliche Freigaben

---

## 12. Beispiel-Szenario

### Eingaben
- Gesamtausgaben = 1000
- Fördermittel = 300
- Kofinanzierung = 100

### Ergebnisse
- Eigenmittel = 600
- Förderquote = 0,3
- Restfinanzierung = 100

---

## 13. Umsetzungsstand in diesem Repository

### Bereits umgesetzt
- Spring Boot Backend
- JPA-Datenmodell
- REST API
- Eigene Formelengine
- Validierung
- Beispielmodell
- Angular Frontend-Grundgerüst
- Material-basiertes Dashboard

### Nächste sinnvolle Ausbaustufen
- komplexer Modelleditor im Frontend
- persistente Bearbeitung der Formeln in der UI
- Szenario- und Versionseditor
- visuelle Graphansicht
- Excel-Import/Export

