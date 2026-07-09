# El problema de la trazabilidad

## El síntoma

Cinco repositorios, cinco suites, cinco reportes. Cada uno dice "todo verde". El release manager
pregunta: **"¿podemos liberar?"** Nadie sabe responder, porque nadie puede contestar estas tres
preguntas:

1. ¿Qué **requisito de negocio** está roto ahora mismo?
2. ¿Qué requisito **no prueba nadie**?
3. ¿Dónde está registrada esa relación?

## Por qué los reportes de pruebas no alcanzan

Un reporte de JUnit dice "37 pruebas, 36 verdes". No sabe qué es un **requisito**. La relación
requisito↔prueba vive en la cabeza del equipo o, con suerte, en Jira — donde se actualiza a mano y se
desactualiza sola.

## La solución de este repositorio

1. **Un mapeo versionado**: `config/requirements.csv` vincula cada requisito con el patrón de las
   pruebas que lo verifican. Vive junto al código, se revisa en un PR y no se pudre.
2. **Una entrada uniforme**: todos los repos emiten **JUnit XML**. La torre lo ingiere sin acoplarse a
   ninguna herramienta.
3. **Una matriz calculada, no mantenida a mano**: en cada ejecución se recalcula el estado de cada
   requisito.
4. **Un gate**: si un requisito no tiene ninguna prueba, el pipeline falla.

## Los cuatro estados de un requisito

| Estado | Significado | Qué se publica en Xray |
|---|---|---|
| ✅ `COVERED_PASSING` | Tiene pruebas y todas pasan | `PASSED` |
| ❌ `COVERED_FAILING` | Tiene pruebas y alguna falla | `FAILED` |
| ⚠️ `COVERED_SKIPPED` | Sólo lo cubren pruebas omitidas | `TODO` |
| 🚨 `NOT_COVERED` | **Ninguna prueba lo verifica** | `TODO` |

Los dos últimos **nunca** se reportan como `PASSED`. Un requisito omitido o sin cobertura no está
verificado, y decir lo contrario en Jira es peor que no decir nada.

## Ejemplo real (los fixtures de este repo)

8 requisitos, 7 con pruebas → **87,5 % de cobertura**. Uno (`NEXO-8`, "la billetera muestra el saldo")
**no tiene ninguna prueba**. La tasa de éxito era 83,3 % y todos los reportes decían "casi todo bien":
nadie habría notado que un requisito completo estaba sin verificar.
