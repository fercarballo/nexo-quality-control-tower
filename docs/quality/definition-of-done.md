# Definición de Hecho (Definition of Done)

- [ ] **Funciona:** `mvn test` en verde.
- [ ] **Honesto:** ningún requisito no probado se reporta como `PASSED`.
- [ ] **Incorruptible:** la tasa de éxito sigue calculándose sobre pruebas **ejecutadas**.
- [ ] **Verificable sin credenciales:** toda lógica nueva de Xray se prueba a través del payload.
- [ ] **Seguro:** cero credenciales en el código, los fixtures o los tests.
- [ ] **Trazable:** `docs/quality/traceability.md` actualizado.
- [ ] **Gate probado:** si se tocó el gate, se verificó también su **modo de fallo** (exit 1).
- [ ] **Documentado:** README/docs; ADR si hubo una decisión con alternativas.

## Por qué

Esta herramienta le dice a la organización si puede liberar. **Un bug acá no rompe una prueba: rompe
la confianza en todas.**
