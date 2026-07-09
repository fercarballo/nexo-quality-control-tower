package com.nexo.tower.traceability;

import com.nexo.tower.model.TestCaseResult;
import com.nexo.tower.model.TestStatus;
import java.util.List;

/**
 * Construye la matriz de trazabilidad: para cada requisito, qué pruebas lo verifican y cómo les fue.
 *
 * <p>Responde la pregunta que ningún reporte de pruebas responde por sí solo: <b>"¿qué requisito
 * está en riesgo?"</b>. Un 98 % de pruebas en verde no dice nada si el 2 % rojo cubre el requisito
 * más crítico — y no dice nada en absoluto sobre los requisitos que <b>nadie prueba</b>.
 */
public class TraceabilityMatrix {

  public List<RequirementCoverage> build(List<Requirement> requirements, List<TestCaseResult> results) {
    return requirements.stream().map(requirement -> {
      List<TestCaseResult> matching = results.stream()
          .filter(result -> result.name().contains(requirement.testPattern()))
          .toList();
      return new RequirementCoverage(requirement, matching, statusOf(matching));
    }).toList();
  }

  private CoverageStatus statusOf(List<TestCaseResult> tests) {
    if (tests.isEmpty()) {
      return CoverageStatus.NOT_COVERED;
    }
    if (tests.stream().anyMatch(TestCaseResult::isFailure)) {
      return CoverageStatus.COVERED_FAILING;
    }
    if (tests.stream().allMatch(test -> test.status() == TestStatus.SKIPPED)) {
      return CoverageStatus.COVERED_SKIPPED;
    }
    return CoverageStatus.COVERED_PASSING;
  }

  /** Porcentaje de requisitos con al menos una prueba (cubiertos, sin importar el resultado). */
  public double coveragePct(List<RequirementCoverage> coverages) {
    if (coverages.isEmpty()) {
      return 0.0;
    }
    long covered = coverages.stream()
        .filter(coverage -> coverage.status() != CoverageStatus.NOT_COVERED)
        .count();
    return covered * 100.0 / coverages.size();
  }

  /** Requisitos en riesgo: sin cobertura, con pruebas fallando, o cubiertos sólo por pruebas omitidas. */
  public List<RequirementCoverage> atRisk(List<RequirementCoverage> coverages) {
    return coverages.stream()
        .filter(coverage -> coverage.status() != CoverageStatus.COVERED_PASSING)
        .toList();
  }
}
