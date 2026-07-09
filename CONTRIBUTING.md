# Cómo contribuir

## Flujo
1. Rama desde `main`. 2. Cambio + pruebas + docs. 3. `mvn test` en verde antes del PR.

## Reglas de oro

- **Nunca reportar `PASSED` algo que no se probó.** Un requisito sin cobertura es `TODO`. La torre de
  control existe para decir la verdad sobre la calidad, no para maquillarla.
- **La tasa de éxito se calcula sobre pruebas ejecutadas.** No cambiar esto: incluir las omitidas
  crearía el incentivo de saltear las pruebas que fallan.
- **Credenciales sólo por entorno.** Nunca en el código, nunca en `requirements.csv`, nunca en un test.
- Si agregás un requisito a `config/requirements.csv`, **debe tener al menos una prueba** o el gate
  fallará — que es exactamente lo que queremos.

## Al tocar la integración con Xray

`XrayCloudClient` no puede ejecutarse en CI (requiere cuenta). Toda su lógica verificable debe estar
en `XrayPayloadBuilder` y probarse con `SimulatedXrayClient`, que escribe el **payload real**.

Definición de Hecho: [`docs/quality/definition-of-done.md`](docs/quality/definition-of-done.md).
