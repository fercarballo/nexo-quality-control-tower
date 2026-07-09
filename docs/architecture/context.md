# Arquitectura — Contexto (C4 nivel 1)

```mermaid
flowchart TB
    rm["Release manager / QA lead"]
    subgraph repos["Repositorios del ecosistema"]
        r1["nexo-transfer-api"]
        r2["nexo-web-banking-e2e"]
        r3["nexo-wallet-mobile"]
        r4["nexo-cross-channel-regression"]
    end
    tower["nexo-quality-control-tower<br/>(este repositorio)"]
    jira["Jira / Xray Cloud"]

    r1 -->|JUnit XML| tower
    r2 -->|JUnit XML| tower
    r3 -->|JUnit XML| tower
    r4 -->|JUnit XML| tower
    tower --> rm
    tower -->|Test Execution| jira
    style tower fill:#1a3a5c,color:#fff
```

## Elementos

| Elemento | Rol |
|---|---|
| **Repositorios** | Producen resultados en JUnit XML (formato universal). |
| **Torre de control** | Agrega, calcula trazabilidad, decide (gate) y publica. |
| **Jira / Xray** | Donde vive la gestión de pruebas y defectos del negocio. |
| **Release manager** | Consume el tablero para decidir si se libera. |

## Decisión de contexto

La torre **no ejecuta pruebas**. Consume sus resultados. Eso la mantiene desacoplada de las cinco
herramientas del ecosistema y le permite crecer sin tocarlas.
