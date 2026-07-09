# Trazabilidad (de la propia torre)

Meta: la herramienta que mide trazabilidad también debe ser trazable.

| Requisito de la torre | Prueba que lo verifica | Estado |
|---|---|---|
| Normaliza pruebas pasadas, fallidas y omitidas desde JUnit XML | `JUnitXmlParserTest.parsesAllStatuses` | ✅ |
| Conserva el mensaje de fallo y convierte la duración a ms | `JUnitXmlParserTest.capturesFailureMessageAndDuration` | ✅ |
| La tasa de éxito excluye las pruebas omitidas | `MetricsCalculatorTest.passRateIgnoresSkipped` | ✅ |
| Agrega duración por suite y ordena las más lentas | `MetricsCalculatorTest.aggregatesDurations` | ✅ |
| Clasifica los cuatro estados de cobertura | `TraceabilityMatrixTest.classifiesEachRequirement` | ✅ |
| Calcula el % de cobertura y los requisitos en riesgo | `TraceabilityMatrixTest.computesCoverageAndRisk` | ✅ |
| El payload usa el vocabulario de Xray y no miente | `XrayIntegrationTest.buildsXrayPayload` | ✅ |
| El cliente simulado escribe el payload real | `XrayIntegrationTest.simulatedClientWritesRealPayload` | ✅ |
| Sin credenciales, no intenta hablar con Jira | `XrayIntegrationTest.detectsMissingCredentials` | ✅ |
| **El gate falla ante un requisito sin cobertura** | Ejecución de `ControlTowerCli` → exit 1 | ✅ verificado ejecutando |
| Publicación real contra Jira/Xray Cloud | — | 🔴 no ejecutada (requiere cuenta) |

## Cobertura de los estados de un requisito

Los cuatro estados (`COVERED_PASSING`, `COVERED_FAILING`, `COVERED_SKIPPED`, `NOT_COVERED`) están
ejercitados por los fixtures con datos reales.

## Huecos conocidos

- El transporte HTTP de `XrayCloudClient` no está cubierto (extensión: WireMock).
- El matcheo por patrón de nombre puede dar falsos positivos si dos pruebas comparten subcadena.
