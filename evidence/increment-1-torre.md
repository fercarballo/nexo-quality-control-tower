# Evidencia — Incremento 1: torre de control ejecutada

Fecha: 2026-07-09 · Entorno: local (JDK 21, Maven, Jackson 2.18)

> ## ⚠️ Alcance honesto
>
> **Verificado aquí:** ingesta de JUnit XML, métricas, matriz de trazabilidad, construcción del
> payload de Xray, publicación en **modo simulado**, y el **gate** (verificado en su modo de fallo).
>
> **NO verificado aquí:** la publicación real contra **Jira/Xray Cloud** (requiere cuenta y
> credenciales). `XrayCloudClient` es código real que compila, pero **no se ejecutó**.

## 1. Pruebas — `mvn test`

```
Tests run: 2  -- com.nexo.tower.JUnitXmlParserTest
Tests run: 2  -- com.nexo.tower.MetricsCalculatorTest
Tests run: 2  -- com.nexo.tower.TraceabilityMatrixTest
Tests run: 3  -- com.nexo.tower.XrayIntegrationTest
Tests run: 9, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

Entre ellas, dos que sostienen las decisiones de diseño:

- `passRateIgnoresSkipped`: con 2 pasadas, 1 fallida y 7 omitidas, la tasa es **66,7 %**, no 20 %.
  **Saltear una prueba que falla no puede mejorar la métrica.**
- `buildsXrayPayload`: el requisito sin cobertura se publica como **`TODO`**, no como `PASSED`.

## 2. La torre ejecutada sobre resultados reales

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

`exit 1`. **Es el resultado correcto:** el gate encontró un requisito de negocio que ninguna prueba
verifica. Los reportes individuales decían "casi todo bien" (83,3 % de éxito) y nadie lo habría notado.

## 3. El payload real que se enviaría a Jira

Extracto de `target/xray-payload.json`, generado por `SimulatedXrayClient`:

```json
{
  "info": {
    "summary": "Ejecución automatizada — Nexo Finanzas",
    "project": "NEXO",
    "testPlanKey": "NEXO-100"
  },
  "tests": [
    { "testKey": "NEXO-1", "status": "PASSED", "comment": "1 prueba(s) en verde." },
    { "testKey": "NEXO-2", "status": "PASSED", "comment": "1 prueba(s) en verde." },
    { "testKey": "NEXO-8", "status": "TODO",
      "comment": "SIN COBERTURA: ninguna prueba verifica este requisito." }
  ]
}
```

Es el contrato exacto de `POST /api/v2/import/execution` de Xray Cloud. Se puede revisar en un PR
**antes** de publicarlo en Jira.

## 4. Modo de fallo del gate — verificado

Correr la CLI sobre los fixtures termina en `exit 1` y **nombra el requisito**. Un gate que nunca
falla no prueba nada.

## Cómo regenerar

```bash
mvn test
mvn exec:java -Dexec.args="src/test/resources/fixtures"   # exit 1 (esperado)
cat target/quality-report.md
cat target/xray-payload.json
```
