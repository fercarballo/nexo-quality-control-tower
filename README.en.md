# nexo-quality-control-tower

Internal **quality traceability and visibility** application for the **Nexo Finanzas** ecosystem. It
ingests every suite's results (JUnit XML), computes metrics, builds the **requirement → test → result**
traceability matrix, publishes a dashboard and pushes the execution to **Jira/Xray**.

![CI](https://github.com/fercarballo/nexo-quality-control-tower/actions/workflows/ci.yml/badge.svg)

## Verification status (read first)

| Component | Status |
|---|---|
| JUnit XML ingestion, metrics and traceability matrix | ✅ **Executed and verified** (9 tests) |
| **Xray payload** built and published in **simulated** mode | ✅ **Executed**: the real payload is serialized and verified |
| **Gate**: fails when a requirement has no test at all | ✅ **Verified by running it** (detects `NEXO-8`, exit 1) |
| Real push to **Jira/Xray Cloud** | 🔴 **Not executed here** — needs an account and credentials. The HTTP client is real and compiles. |

## In 5 minutes

```bash
mvn test
mvn exec:java -Dexec.args="src/test/resources/fixtures"
```

## The question it answers

A test report says *"98 % green"*. It does **not** say which requirement is at risk — nor, most
dangerously, **which requirement nobody tests at all**. This tower answers exactly that.

## Decisions that matter

- **Pass rate is computed over *executed* tests**, not the total. Otherwise, skipping a failing test
  would *improve* the metric — a perverse incentive.
- **An uncovered requirement is published as `TODO`, never `PASSED`.** Reporting green for something
  nobody tested is lying to Jira.
- **The gate fails when a requirement has no test.** In a financial system that is the most dangerous
  gap.

The full documentation set is in Spanish under [`docs/`](docs/).

## License

MIT — see [`LICENSE`](LICENSE).
