# Runbook — Resolución de problemas

| Síntoma | Causa probable | Solución |
|---|---|---|
| `exit 1` con "requisito sin cobertura" | **Comportamiento correcto**: falta una prueba | Escribir la prueba, o quitar el requisito si ya no aplica. |
| `No es un directorio: ...` | La ruta de resultados no existe | Verificar que las suites hayan corrido y generado `surefire-reports/`. |
| `Línea inválida en requirements.csv` | Falta una coma o un campo | El CSV tiene exactamente 3 columnas: `requirementId,description,testPattern`. |
| Un requisito aparece `NOT_COVERED` pero sí hay prueba | El `testPattern` no coincide con el nombre real | El patrón es una **subcadena** del nombre de la prueba. Verificar mayúsculas y acentos. |
| Un requisito matchea pruebas que no le corresponden | Patrón demasiado genérico | Usar un patrón más específico (ej: `happyPathTransfer` en vez de `happy`). |
| `Faltan credenciales de Xray` | `XRAY_MODE=cloud` sin `CLIENT_ID`/`SECRET` | Exportarlas, o volver al modo simulado. |
| `Autenticación con Xray falló: HTTP 401` | Credenciales inválidas o revocadas | Regenerar la API Key en Jira. |
| `Publicación en Xray falló: HTTP 400` | Claves inexistentes en Jira o Test Plan inválido | Los `requirementId` deben existir como issues de Jira. |
| El parser ignora un reporte | El archivo no termina en `.xml` o está en un subdirectorio | El parser lee `*.xml` del directorio indicado (no recursivo). |

## Revisar qué se publicaría antes de publicar

```bash
mvn exec:java -Dexec.args="src/test/resources/fixtures"
cat target/xray-payload.json
```

Es el payload real. Revisarlo en un PR es la mejor defensa contra publicar basura en Jira.
