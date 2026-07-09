# Arquitectura — Flujos

## Una ejecución de la torre

```mermaid
sequenceDiagram
    participant CLI as ControlTowerCli
    participant P as JUnitXmlParser
    participant T as TraceabilityMatrix
    participant B as XrayPayloadBuilder
    participant X as XrayClient

    CLI->>P: parsea los reportes JUnit XML
    P-->>CLI: List<TestCaseResult>
    CLI->>T: cruza con requirements.csv
    T-->>CLI: estado de cada requisito
    CLI->>CLI: escribe el tablero Markdown
    CLI->>B: construye el payload
    B-->>CLI: XrayPayload
    CLI->>X: importExecution(payload)
    X-->>CLI: clave de la ejecución
    CLI->>CLI: gate → exit 0 / exit 1
```

## El gate

```mermaid
flowchart TD
    m["Matriz de trazabilidad"] --> q{"¿algún requisito<br/>NOT_COVERED?"}
    q -->|"sí"| f["❌ exit 1<br/>se nombra el requisito"]
    q -->|"no"| o["✅ exit 0"]
    style f fill:#c0392b,color:#fff
    style o fill:#1e7a4f,color:#fff
```

Sólo `NOT_COVERED` rompe el gate. Un requisito con una prueba en rojo ya lo detecta la suite que
falla; un requisito **que nadie prueba** no lo detecta nadie más.

## Selección del cliente

```mermaid
flowchart LR
    e["XRAY_MODE"] --> d{"= cloud<br/>y hay credenciales?"}
    d -->|"no (default)"| s["SimulatedXrayClient<br/>✅ ejecutable en CI"]
    d -->|"sí"| c["XrayCloudClient<br/>🔴 requiere cuenta Jira"]
    style s fill:#1e7a4f,color:#fff
    style c fill:#b8860b,color:#fff
```
