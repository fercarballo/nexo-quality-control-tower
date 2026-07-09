# Empezar aquí

## En qué orden leer
1. **[README.md](../README.md)** — qué es y qué está verificado.
2. **[01-el-problema-de-la-trazabilidad.md](01-el-problema-de-la-trazabilidad.md)** — por qué existe.
3. **[architecture/containers.md](architecture/containers.md)** — cómo está armada.
4. **[adr/](adr/)** — las tres decisiones que la hacen honesta.
5. **[quality/test-strategy.md](quality/test-strategy.md)**.

## Correr en 2 pasos

```bash
mvn test                                                 # 9 pruebas
mvn exec:java -Dexec.args="src/test/resources/fixtures"  # la torre completa (modo simulado)
```

Termina con **exit 1** a propósito: los fixtures incluyen un requisito sin cobertura (`NEXO-8`), y el
gate lo detecta. Ése es el comportamiento correcto.

## La idea que hay que llevarse

"98 % de pruebas en verde" no es una métrica de calidad si el 2 % rojo cubre el requisito más crítico
— y no dice **nada** sobre los requisitos que nadie prueba.
