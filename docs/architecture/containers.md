# Arquitectura — Componentes (C4 nivel 2)

```mermaid
flowchart TB
    xml["JUnit XML"] --> p["JUnitXmlParser<br/>(anti-XXE)"]
    p --> m["MetricsCalculator"]
    p --> t["TraceabilityMatrix"]
    csv["config/requirements.csv"] --> rl["RequirementsLoader"] --> t
    m --> r["MarkdownReport"]
    t --> r
    t --> b["XrayPayloadBuilder"]
    b --> i{{"XrayClient (interfaz)"}}
    i --> s["SimulatedXrayClient<br/>escribe el payload"]
    i --> c["XrayCloudClient<br/>HTTP a Jira/Xray"]
    t --> g["Gate: ¿requisito sin cobertura?"]
    style t fill:#1a3a5c,color:#fff
    style i fill:#2e6da4,color:#fff
    style s fill:#1e7a4f,color:#fff
    style c fill:#b8860b,color:#fff
```

## Componentes

| Componente | Responsabilidad |
|---|---|
| `JUnitXmlParser` | Normaliza cualquier reporte JUnit XML. Endurecido contra XXE (entrada no confiable). |
| `MetricsCalculator` | Tasa de éxito **sobre ejecutadas**, duraciones, pruebas más lentas. |
| `RequirementsLoader` | Lee el mapeo requisito→patrón de prueba, versionado. |
| `TraceabilityMatrix` | Clasifica cada requisito en uno de los cuatro estados. |
| `XrayPayloadBuilder` | Traduce la matriz al contrato público de Xray. |
| `XrayClient` | La interfaz. Dos implementaciones intercambiables por entorno. |
| `MarkdownReport` | El tablero, legible en un PR. |
| `ControlTowerCli` | Orquesta y **aplica el gate**. |

## El punto clave del diseño

Toda la lógica valiosa (traducción a Xray) vive en `XrayPayloadBuilder`, **no** en el cliente HTTP.
Por eso puede probarse por completo sin credenciales: `SimulatedXrayClient` escribe el **payload real**
que se enviaría, y los tests lo verifican campo por campo.
