# ADR-003 — Métricas honestas: tasa sobre ejecutadas y `TODO` para lo no probado

- **Estado:** Aceptada · **Fecha:** 2026-07-09

## Contexto

Las métricas de calidad **cambian el comportamiento del equipo**. Una métrica mal definida crea un
incentivo perverso: la gente optimiza el número, no la calidad.

## Decisión

1. **La tasa de éxito se calcula sobre las pruebas ejecutadas** (`pasadas / (pasadas + fallidas)`),
   excluyendo las omitidas.
2. **Un requisito sin cobertura, o cubierto sólo por pruebas omitidas, se publica como `TODO`**, jamás
   como `PASSED`.
3. **El gate falla si un requisito no tiene ninguna prueba.**

## Fundamento

- Si las **omitidas contaran como éxito**, saltear una prueba que falla subiría la métrica. Se
  premiaría esconder problemas.
- Si las **omitidas contaran como fallo**, un `@Ignore` legítimo (una feature aún no liberada)
  hundiría el tablero y la métrica se volvería ruido que nadie mira.
- Excluirlas es la única opción que no crea un incentivo: **una prueba omitida no aporta información**.

Sobre el punto 2: reportar `PASSED` un requisito que nadie probó es **mentirle a Jira**, y esa mentira
se propaga a la decisión de liberar.

## Alternativas consideradas

| Alternativa | Por qué se descartó |
|---|---|
| Tasa sobre el total | Crea el incentivo de saltear pruebas rojas. |
| Omitidas como fallo | Castiga los `@Ignore` legítimos; el tablero se vuelve inútil. |
| No gatear los requisitos sin cobertura | Es el hueco más peligroso y el único que ninguna suite detecta. |

## Consecuencias

- (+) La métrica es **incorruptible**: no se puede mejorar salteando pruebas.
- (+) El tablero distingue "rojo" de "no probado", que son problemas distintos.
- (−) Un equipo puede seguir sin escribir la prueba y convivir con el gate en rojo. La disciplina no se
  automatiza; la **visibilidad** sí.

## Cómo se verifica

`MetricsCalculatorTest` comprueba que 2 pasadas, 1 fallida y 7 omitidas dan **66,7 %** y no 20 %.
`XrayIntegrationTest` comprueba que `NEXO-8` (sin cobertura) se publica como `TODO` con el comentario
"SIN COBERTURA".
