# Runbook — Setup local

## A) Modo simulado (sin cuenta de Jira) — el que corre en CI

| Herramienta | Versión |
|---|---|
| JDK | 21 |
| Maven | 3.9+ |

```bash
mvn test                                                  # 9 pruebas
mvn exec:java -Dexec.args="src/test/resources/fixtures"   # la torre completa
```

Genera:
- `target/quality-report.md` — el tablero.
- `target/xray-payload.json` — el payload **exacto** que se enviaría a Jira.

Termina con **exit 1** porque los fixtures incluyen un requisito sin cobertura. Es correcto.

## B) Modo real (Jira / Xray Cloud)

> Esta publicación **no se ejecutó** en el entorno donde se construyó el repositorio: requiere una
> cuenta de Jira con Xray. Estos son los pasos exactos.

### 1. Obtener credenciales

En Jira: **Xray → API Keys → Create API Key**. Se obtiene un `Client ID` y un `Client Secret`.

### 2. Configurar el entorno

```bash
cp .env.example .env
# completar XRAY_CLIENT_ID y XRAY_CLIENT_SECRET
export $(grep -v '^#' .env | xargs)
export XRAY_MODE=cloud
```

> Las credenciales **nunca** se versionan. `.env` está en `.gitignore`.

### 3. Alinear las claves

Los `requirementId` de `config/requirements.csv` deben ser **claves reales de Jira** (ej: `NEXO-1`),
y `XRAY_TEST_PLAN_KEY` debe apuntar a un Test Plan existente.

### 4. Ejecutar

```bash
mvn exec:java -Dexec.args="/ruta/a/los/reportes/surefire"
```

La torre autentica contra Xray (`POST /api/v2/authenticate`), publica la ejecución
(`POST /api/v2/import/execution`) e imprime la clave del Test Execution creado.

## Ingerir los resultados de todo el ecosistema

```bash
mkdir -p /tmp/nexo-results
cp ../nexo-transfer-api/target/surefire-reports/TEST-*.xml      /tmp/nexo-results/
cp ../nexo-web-banking-e2e/target/surefire-reports/TEST-*.xml   /tmp/nexo-results/
cp ../nexo-wallet-mobile/target/surefire-reports/TEST-*.xml     /tmp/nexo-results/
mvn exec:java -Dexec.args="/tmp/nexo-results"
```
