# Ejercicios guiados

## 1. (Fácil) Ver el gate en acción

```bash
mvn exec:java -Dexec.args="src/test/resources/fixtures"   # exit 1: NEXO-8 sin cobertura
```

Ahora agregá una prueba llamada `balanceMobile` a un fixture XML y volvé a correr: el gate pasa. Acabás
de cerrar un hueco de cobertura.

## 2. (Fácil) Comprobar el incentivo perverso

Editá un fixture y marcá la prueba fallida como `<skipped/>`. Corré `mvn exec:java`:

- La **tasa de éxito** sube a 100 %… porque ya no hay fallos ejecutados.
- Pero el requisito `NEXO-6` pasa a `COVERED_SKIPPED` y **sigue apareciendo en "requisitos en riesgo"**,
  y en Xray se publica como `TODO`, no como `PASSED`.

Ésa es la diferencia entre una métrica y un tablero honesto.

## 3. (Media) Un falso positivo de cobertura

Cambiá el `testPattern` de `NEXO-8` a `a` (una sola letra). Corré: el requisito aparece "cubierto" por
pruebas que no lo verifican, y el gate pasa. **El sistema ahora miente.**

Lección: el patrón es una decisión de diseño, no un detalle. Revertí el cambio.

## 4. (Media) Ingerir el ecosistema completo

Corré las suites de los repos 1, 2 y 3, copiá sus `surefire-reports/TEST-*.xml` a un directorio y
pasáselo a la torre. Mirá el tablero agregado.

## 5. (Avanzada) Probar el transporte con un servidor falso

`XrayCloudClient` no está cubierto. Levantá un WireMock que responda `/api/v2/authenticate` y
`/api/v2/import/execution`, y escribí una prueba de integración del transporte (401, 400, 200).

## 6. (Avanzada) Reemplazar el patrón por ids explícitos

Sustituí el matcheo por subcadena por una anotación (`@Requirement("NEXO-1")`) o un tag de Cucumber.
Discutí el trade-off: precisión vs acoplar las pruebas a Jira.
