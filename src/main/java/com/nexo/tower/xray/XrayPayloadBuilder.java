package com.nexo.tower.xray;

import com.nexo.tower.traceability.CoverageStatus;
import com.nexo.tower.traceability.RequirementCoverage;
import java.time.Instant;
import java.util.List;

/**
 * Traduce la matriz de trazabilidad al payload de Xray.
 *
 * <p>La clave del diseño: **se publica el estado del REQUISITO, no el de cada prueba**. A Jira le
 * importa "¿NEXO-2 está verde?", no que hayan corrido 37 pruebas. El mapeo requisito→testKey es
 * directo porque los ids de `requirements.csv` son las claves de Jira.
 */
public class XrayPayloadBuilder {

  public XrayPayload build(List<RequirementCoverage> coverages, XrayConfig config,
      Instant start, Instant finish) {

    List<XrayPayload.XrayTest> tests = coverages.stream()
        .map(coverage -> new XrayPayload.XrayTest(
            coverage.requirement().id(),
            statusFor(coverage.status()),
            commentFor(coverage)))
        .toList();

    XrayPayload.Info info = new XrayPayload.Info(
        "Ejecución automatizada — Nexo Finanzas",
        "Resultados agregados por la torre de control de calidad.",
        start.toString(),
        finish.toString(),
        config.projectKey(),
        config.testPlanKey());

    return new XrayPayload(info, tests);
  }

  /** Estados del vocabulario de Xray. Un requisito sin pruebas es TODO, no PASSED. */
  private String statusFor(CoverageStatus status) {
    return switch (status) {
      case COVERED_PASSING -> "PASSED";
      case COVERED_FAILING -> "FAILED";
      case COVERED_SKIPPED, NOT_COVERED -> "TODO";
    };
  }

  private String commentFor(RequirementCoverage coverage) {
    return switch (coverage.status()) {
      case COVERED_PASSING -> coverage.tests().size() + " prueba(s) en verde.";
      case COVERED_FAILING -> coverage.tests().stream()
          .filter(test -> test.isFailure())
          .map(test -> test.name() + ": " + test.failureMessage())
          .findFirst()
          .orElse("Prueba fallida.");
      case COVERED_SKIPPED -> "Todas las pruebas del requisito fueron omitidas.";
      case NOT_COVERED -> "SIN COBERTURA: ninguna prueba verifica este requisito.";
    };
  }
}
