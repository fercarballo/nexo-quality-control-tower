# ADR-001 — JUnit XML como formato de entrada universal

- **Estado:** Aceptada · **Fecha:** 2026-07-09

## Contexto

Cinco repositorios con cinco herramientas: JUnit + REST-assured, Cucumber + Selenium, Cucumber +
Appium, Katalon y JMeter. La torre necesita agregar sus resultados sin acoplarse a ninguna.

## Decisión

Consumir **JUnit XML** (el formato de surefire), que todas emiten de forma nativa o mediante un
reporter estándar.

## Alternativas consideradas

| Alternativa | Por qué se descartó |
|---|---|
| **Un adaptador por herramienta** | Cinco parsers que mantener y romper. La torre quedaría acoplada a versiones de terceros. |
| **Allure / ReportPortal** | Excelentes, pero agregan una dependencia pesada y un servidor. La torre debe correr con un `java -jar`. |
| **API de cada herramienta** | No todas tienen una; y las que tienen, cambian. |

## Consecuencias

- (+) Una sola entrada, un solo parser, cero acoplamiento.
- (+) Cualquier herramienta futura que emita JUnit XML se integra sin tocar código.
- (−) Se pierde información específica (pasos de Cucumber, percentiles de JMeter). Aceptado: la torre
  responde por **requisitos**, no por detalles de ejecución.

## Nota de seguridad

Un reporte XML es **entrada no confiable** (puede venir de un pipeline de terceros). El parser
deshabilita DTDs y entidades externas para evitar ataques **XXE**.
