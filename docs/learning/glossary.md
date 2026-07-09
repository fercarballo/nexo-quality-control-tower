# Glosario

- **Trazabilidad:** poder responder "¿qué prueba verifica este requisito?" y su inversa.
- **Matriz de trazabilidad:** la tabla requisito → pruebas → resultado. Aquí se **calcula**, no se
  mantiene a mano.
- **Requisito:** una afirmación verificable sobre el comportamiento del sistema, con una clave de Jira.
- **Cobertura de requisitos:** el % de requisitos con al menos una prueba. **No** es cobertura de código.
- **JUnit XML:** el formato de reporte que emiten surefire y casi todas las herramientas de testing.
- **Xray:** el plugin de gestión de pruebas para Jira.
- **Test Execution:** en Xray, el objeto que registra el resultado de correr un conjunto de pruebas.
- **Test Plan:** en Xray, el conjunto de pruebas que se planifica ejecutar.
- **`PASSED` / `FAILED` / `TODO`:** el vocabulario de estados de Xray. `TODO` = no ejecutado/desconocido.
- **Gate:** un control automático que bloquea el pipeline. Aquí falla si un requisito no tiene pruebas.
- **Tasa de éxito:** `pasadas / (pasadas + fallidas)`. **Excluye las omitidas**, para no crear un
  incentivo perverso.
- **Incentivo perverso:** cuando mejorar la métrica empeora la realidad (ej: saltear pruebas rojas).
- **XXE (XML External Entity):** ataque que aprovecha el parseo de XML no confiable para leer archivos
  del servidor. Se previene deshabilitando DTDs.
