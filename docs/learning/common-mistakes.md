# Errores frecuentes (y cómo evitarlos)

## 1. Reportar `PASSED` un requisito que nadie probó

Es el error más grave: la mentira se propaga a la decisión de liberar. **Solución:** `NOT_COVERED` y
`COVERED_SKIPPED` se publican como `TODO`.

## 2. Calcular la tasa de éxito sobre el total

Si las omitidas cuentan, **saltear una prueba roja mejora la métrica**. El equipo aprende a saltear.
**Solución:** tasa sobre pruebas ejecutadas (ADR-003).

## 3. Confundir cobertura de requisitos con cobertura de código

Tener 90 % de líneas cubiertas no dice nada sobre si el requisito "no se puede transferir sin fondos"
está verificado. **Son métricas de cosas distintas.**

## 4. Creer que "98 % en verde" es una métrica de calidad

Depende enteramente de **cuál** es el 2 % rojo. Si cubre el requisito más crítico, no se libera.
**Solución:** mirar la matriz por requisito, no el porcentaje global.

## 5. Patrones de matcheo demasiado genéricos

Un `testPattern` de `transfer` matchea 20 pruebas y da un **falso positivo de cobertura**: el tablero
dice "cubierto" y nadie lo prueba. No hay alarma automática para esto. **Solución:** patrones
específicos y revisión de PR.

## 6. Mantener la matriz a mano en Jira

Se desactualiza en la primera semana. **Solución:** el mapeo vive versionado (`requirements.csv`) y la
matriz se **recalcula** en cada ejecución.

## 7. Parsear XML de terceros sin endurecer el parser

Un reporte XML puede venir de un pipeline ajeno. Sin deshabilitar DTDs y entidades externas, es un
vector de **XXE**. **Solución:** `disallow-doctype-decl` y `expandEntityReferences(false)`.

## 8. Versionar credenciales de Jira "sólo para probar"

Un `client_secret` en un commit vive para siempre en el historial. **Solución:** todo por entorno,
`.env` ignorado, y el modo simulado como valor por defecto.
