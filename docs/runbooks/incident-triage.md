# Runbook — Triage

## 1. ¿Qué falló?

| Señal | Significado | Severidad |
|---|---|---|
| Gate: **requisito sin cobertura** | Nadie prueba un requisito de negocio | **Alta**: en un sistema financiero es el hueco más peligroso |
| Requisito `COVERED_FAILING` | Hay un bug o una prueba desactualizada | Alta: la suite dueña ya lo señaló |
| Requisito `COVERED_SKIPPED` | Se está omitiendo la única verificación | Media: ¿por qué se omitió? |
| Cobertura bajó de golpe | Se renombraron pruebas y los patrones dejaron de matchear | Media: falso negativo, muy peligroso |
| La publicación en Xray falla | Credenciales, red o claves de Jira | Baja: no afecta la calidad, sí la visibilidad |

## 2. El caso más traicionero: falso negativo de cobertura

Si alguien **renombra una prueba**, su `testPattern` deja de matchear y el requisito pasa a
`NOT_COVERED` — aunque la prueba exista y esté en verde. El gate lo detecta (bien), pero la causa no
es "falta una prueba" sino "cambió un nombre".

**Cómo distinguirlo:** si la cobertura cae y ninguna prueba desapareció, es un patrón roto. Se arregla
en `requirements.csv`, no escribiendo una prueba nueva.

## 3. El caso opuesto (peor): falso positivo

Un `testPattern` demasiado genérico (ej: `transfer`) matchea pruebas que **no** verifican ese
requisito. El tablero dice "cubierto" y nadie lo prueba de verdad. **No hay alarma automática para
esto**: se previene con patrones específicos y revisión de PR.

## 4. Cierre

Todo hueco de cobertura detectado se cierra con una **prueba en el repositorio dueño de ese riesgo**
(no en la torre), y se verifica que la matriz vuelva a verde.
