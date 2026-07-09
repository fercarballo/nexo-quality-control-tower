# Matriz de riesgos

## Riesgos de negocio

| ID | Riesgo | Impacto | Prob. | Mitigación | Verificación |
|---|---|---|---|---|---|
| RB1 | **Un requisito crítico sin ninguna prueba**, sin que nadie lo note | Alto | Alta | Estado `NOT_COVERED` + gate que falla | CLI sobre fixtures → exit 1 (`NEXO-8`) |
| RB2 | **Confianza injustificada**: "98 % verde" mientras el requisito clave está rojo | Alto | Alta | Matriz por requisito y sección "requisitos en riesgo" | `TraceabilityMatrixTest` |
| RB3 | **Métrica manipulable**: saltear pruebas rojas mejora el número | Alto | Media | Tasa de éxito sobre **ejecutadas** (ADR-003) | `MetricsCalculatorTest` |
| RB4 | **Mentir a Jira**: publicar `PASSED` un requisito no probado | Alto | Media | `TODO` para `NOT_COVERED` y `COVERED_SKIPPED` | `XrayIntegrationTest` |

## Riesgos técnicos

| ID | Riesgo | Impacto | Prob. | Mitigación | Verificación |
|---|---|---|---|---|---|
| RT1 | **Credenciales de Jira filtradas** en el repositorio | Alto | Baja | Todo por entorno; `.env` ignorado; barrido en CI | `XrayConfig.fromEnvironment()` |
| RT2 | **XXE** al parsear un reporte XML de origen no confiable | Alto | Baja | DTDs y entidades externas deshabilitadas | Configuración del `DocumentBuilderFactory` |
| RT3 | La integración con Xray **se rompe sin que nadie lo note** (código muerto) | Medio | Alta | El payload se construye y verifica en cada commit | `XrayIntegrationTest` |
| RT4 | **El mapeo requisito→prueba se desactualiza** | Medio | Alta | Vive versionado en el repo y se revisa en el PR | Revisión de PR |
| RT5 | El patrón de nombre de prueba **matchea de más** (falso positivo de cobertura) | Medio | Media | Patrones específicos; revisión en PR | Extensión futura: anotaciones o ids explícitos |

## Lectura

**RB1 es la razón de existir de este repositorio.** RB3 y RB4 son los que convierten un tablero de
calidad en un instrumento de autoengaño, y por eso están cerrados con decisiones de diseño (ADR-003).
