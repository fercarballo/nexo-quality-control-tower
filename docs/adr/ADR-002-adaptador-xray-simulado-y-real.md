# ADR-002 — Adaptador de Xray: implementación simulada y cliente real

- **Estado:** Aceptada · **Fecha:** 2026-07-09

## Contexto

La integración con Jira/Xray Cloud requiere una **cuenta y credenciales**. Un pipeline público no
puede (ni debe) hablar con Jira. Pero dejar la integración sin verificar la convertiría en código
muerto que sólo se descubre roto el día del release.

## Decisión

Una interfaz `XrayClient` con dos implementaciones:

- **`SimulatedXrayClient`** (por defecto): serializa el **payload real** y lo escribe en disco.
- **`XrayCloudClient`**: autenticación JWT + `POST /api/v2/import/execution` contra Xray Cloud.

Toda la lógica de negocio (traducir la matriz al contrato de Xray) vive en `XrayPayloadBuilder`, no
en el cliente HTTP. Por eso se puede probar **por completo** sin credenciales.

## Alternativas consideradas

| Alternativa | Por qué se descartó |
|---|---|
| **Mockear el cliente HTTP** | Se probaría el mock, no el payload. Sin valor. |
| **Sólo el cliente real** | La torre no correría en CI ni en la máquina de nadie sin credenciales. |
| **Un servidor Xray falso (WireMock)** | Verifica el transporte HTTP, no el contenido semántico. Buena extensión futura, no un sustituto. |

## Consecuencias

- (+) La integración se verifica **campo por campo** en cada commit, sin cuenta de Jira.
- (+) El payload simulado es un artefacto revisable en un PR: se ve qué se publicará.
- (−) **No se prueba el transporte real** (autenticación, códigos de error de Xray). Declarado
  explícitamente en el README y en `evidence/`.

## Cómo se verifica

`XrayIntegrationTest` construye el payload desde la matriz real y comprueba estados y comentarios;
`SimulatedXrayClient` lo escribe y el test lo vuelve a leer como JSON.
