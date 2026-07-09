# nexo-quality-control-tower

Aplicación interna de **trazabilidad y visibilidad de calidad** del ecosistema **Nexo Finanzas**.
Ingiere los resultados de *todas* las suites (JUnit XML), calcula métricas, construye la **matriz de
trazabilidad requisito → prueba → resultado**, publica un tablero y envía la ejecución a **Jira/Xray**.

![CI](https://github.com/fercarballo/nexo-quality-control-tower/actions/workflows/ci.yml/badge.svg)
![Java](https://img.shields.io/badge/Java-21-orange)
![Xray](https://img.shields.io/badge/Jira-Xray_Cloud-0052CC?logo=jira&logoColor=white)

> ⚠️ **Datos ficticios.**

---

## 🔍 Estado de verificación (léase primero)

| Componente | Estado |
|---|---|
| Ingesta de JUnit XML, métricas y matriz de trazabilidad | ✅ **Ejecutado y verificado** (9 pruebas) |
| Construcción del **payload de Xray** y publicación en modo **simulado** | ✅ **Ejecutado**: el payload real se serializa y se verifica |
| **Gate**: falla si un requisito no tiene ninguna prueba | ✅ **Verificado ejecutando** (detecta `NEXO-8`, exit 1) |
| Publicación real contra **Jira/Xray Cloud** | 🔴 **No ejecutada aquí** — requiere una cuenta y credenciales. El cliente HTTP es real y compila; ver [`docs/runbooks/local-setup.md`](docs/runbooks/local-setup.md). |

No se afirma ninguna llamada a Jira que no haya ocurrido. Ver [`evidence/`](evidence/).

---

## ⏱️ En 5 minutos

```bash
mvn test                                            # 9 pruebas
mvn exec:java -Dexec.args="src/test/resources/fixtures"   # corre la torre sobre resultados de ejemplo
```

Salida real:

```
Torre de control — Nexo Finanzas

  Pruebas          : 7 (5 ✓ · 1 ✗ · 1 omitidas)
  Tasa de éxito    : 83,3%
  Cobertura req.   : 87,5%
  Tablero          : target/quality-report.md
  Ejecución Xray   : SIMULATED-9775 (SimulatedXrayClient)

❌ Gate FALLA: 1 requisito(s) sin ninguna prueba que los verifique:
  • NEXO-8 — La billetera movil muestra el saldo
```

---

## 🧭 Para desarrolladores y QA

### La pregunta que responde

Un reporte de pruebas dice *"98 % en verde"*. **No dice qué requisito está en riesgo**, ni —lo más
peligroso— **qué requisito no prueba nadie**. Esta torre responde exactamente eso.

```mermaid
flowchart LR
    api["JUnit XML<br/>(API · Web · Mobile · Katalon)"] --> ing["Ingesta"]
    ing --> met["Métricas"]
    ing --> tra["Matriz de trazabilidad<br/>requisito → prueba → resultado"]
    req["config/requirements.csv"] --> tra
    met --> rep["Tablero (Markdown)"]
    tra --> rep
    tra --> gate{"¿algún requisito<br/>sin cobertura?"}
    gate -->|sí| fail["❌ exit 1"]
    gate -->|no| ok["✅ exit 0"]
    tra --> xr["Payload de Xray"]
    xr --> sim["SimulatedXrayClient<br/>(disco · CI)"]
    xr --> cloud["XrayCloudClient<br/>(Jira real)"]
    style tra fill:#1a3a5c,color:#fff
    style fail fill:#c0392b,color:#fff
```

### Decisiones que hacen la diferencia

- **La tasa de éxito se calcula sobre las pruebas *ejecutadas***, no sobre el total. Si contaran las
  omitidas, **saltear una prueba que falla mejoraría la métrica**: un incentivo perverso.
- **Un requisito sin cobertura se publica como `TODO`, nunca como `PASSED`.** Reportar verde algo que
  nadie probó es mentirle a Jira.
- **El gate falla si un requisito no tiene ninguna prueba.** En un sistema financiero, ése es el
  hueco más peligroso, y no debería pasar inadvertido.

### Estructura

```
src/main/java/com/nexo/tower/
├── junit/JUnitXmlParser        # ingesta uniforme (con endurecimiento anti-XXE)
├── metrics/                    # tasa de éxito, duraciones, más lentas
├── traceability/               # requisito → prueba → resultado; cobertura y riesgo
├── xray/                       # XrayClient: Simulated (disco) | Cloud (Jira real)
├── report/MarkdownReport       # tablero legible en un PR
└── ControlTowerCli             # orquesta todo y aplica el gate
config/requirements.csv         # los requisitos, versionados junto al código
```

### Por qué JUnit XML como entrada

Todas las herramientas del ecosistema (JUnit, Cucumber, Selenium, Appium, surefire) lo emiten. Una
sola entrada normalizada permite agregar resultados de cinco repositorios sin acoplarse a ninguno.

---

## 👔 Para líderes de proyecto y reclutadores

- **Qué demuestra:** capacidad de construir **tooling interno de calidad** que convierte resultados
  dispersos en una **decisión de negocio**: qué requisito está en riesgo, cuál no prueba nadie, y si
  se puede liberar.
- **Integración con Jira/Xray** implementada de punta a punta, con adaptador que permite correr todo
  el sistema en un pipeline público **sin credenciales**.
- **Trazabilidad auditable**: el vínculo requisito↔prueba está versionado, no atrapado dentro de Jira.

### Mapa de documentación

| Necesito… | Ir a |
|---|---|
| Empezar de cero | [`docs/00-empezar-aqui.md`](docs/00-empezar-aqui.md) |
| Qué problema resuelve | [`docs/01-el-problema-de-la-trazabilidad.md`](docs/01-el-problema-de-la-trazabilidad.md) |
| Arquitectura | [`docs/architecture/`](docs/architecture/) |
| Decisiones técnicas | [`docs/adr/`](docs/adr/) |
| Estrategia / riesgos / trazabilidad | [`docs/quality/`](docs/quality/) |
| Conectar con Jira/Xray real | [`docs/runbooks/local-setup.md`](docs/runbooks/local-setup.md) |
| Aprender los conceptos | [`docs/learning/`](docs/learning/) |

---

## Ecosistema Nexo Finanzas

Repositorio **6 de 7**. Agrega los resultados de
[`nexo-transfer-api`](https://github.com/fercarballo/nexo-transfer-api),
[`nexo-web-banking-e2e`](https://github.com/fercarballo/nexo-web-banking-e2e),
[`nexo-wallet-mobile`](https://github.com/fercarballo/nexo-wallet-mobile) y
[`nexo-cross-channel-regression`](https://github.com/fercarballo/nexo-cross-channel-regression).

## Licencia

MIT — ver [`LICENSE`](LICENSE). (English: [`README.en.md`](README.en.md).)
