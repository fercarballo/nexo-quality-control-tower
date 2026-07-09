# Estrategia de pruebas

## Objetivo

Garantizar que la torre de control **dice la verdad**. Una herramienta de métricas con un bug es peor
que no tener métricas: genera confianza injustificada.

## Qué se prueba y por qué

| Componente | Nivel | Por qué ahí |
|---|---|---|
| `JUnitXmlParser` | Unitario, con fixtures XML reales | La ingesta es la base: si normaliza mal, todo lo demás miente. |
| `MetricsCalculator` | Unitario | Se verifica explícitamente el **incentivo perverso** (omitidas no cuentan). |
| `TraceabilityMatrix` | Unitario, con fixtures + `requirements.csv` reales | Los cuatro estados, incluido `NOT_COVERED`. |
| `XrayPayloadBuilder` | Unitario | El contrato con Jira: estados y comentarios, campo por campo. |
| `SimulatedXrayClient` | Integración ligera | Escribe el payload real y se vuelve a leer como JSON. |
| `XrayCloudClient` | 🔴 no probado | Requiere cuenta. Su lógica valiosa está en el builder, que sí se prueba. |
| `ControlTowerCli` | Verificado ejecutando | Se corre sobre los fixtures y se comprueba el **exit 1** del gate. |

## Los fixtures son deliberados

`src/test/resources/fixtures` contiene una suite en verde y otra con **un fallo y una omisión**, y
`config/requirements.csv` incluye un requisito (`NEXO-8`) **sin ninguna prueba**. Así, cada estado del
sistema queda ejercitado por datos reales, no por mocks.

## El gate se verifica en su modo de fallo

Correr la CLI sobre los fixtures **debe** terminar en `exit 1`. Un gate que nunca falla no prueba nada.

## Fuera de alcance

El transporte HTTP contra Xray Cloud (autenticación, reintentos, códigos de error). Extensión natural:
un servidor falso con WireMock.
