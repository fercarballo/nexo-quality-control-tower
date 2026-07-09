package com.nexo.tower;

import static org.assertj.core.api.Assertions.assertThat;

import com.nexo.tower.junit.JUnitXmlParser;
import com.nexo.tower.model.TestCaseResult;
import com.nexo.tower.traceability.CoverageStatus;
import com.nexo.tower.traceability.Requirement;
import com.nexo.tower.traceability.RequirementCoverage;
import com.nexo.tower.traceability.RequirementsLoader;
import com.nexo.tower.traceability.TraceabilityMatrix;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class TraceabilityMatrixTest {

  private List<TestCaseResult> fixtures() throws Exception {
    return new JUnitXmlParser().parseDirectory(Path.of("src/test/resources/fixtures"));
  }

  private List<Requirement> requirements() throws Exception {
    return new RequirementsLoader().load(Path.of("config/requirements.csv"));
  }

  @Test
  @DisplayName("Clasifica cada requisito: en verde, fallando, sólo omitido, o SIN COBERTURA")
  void classifiesEachRequirement() throws Exception {
    List<RequirementCoverage> coverages = new TraceabilityMatrix().build(requirements(), fixtures());

    assertThat(byId(coverages, "NEXO-1").status()).isEqualTo(CoverageStatus.COVERED_PASSING);
    assertThat(byId(coverages, "NEXO-6").status()).isEqualTo(CoverageStatus.COVERED_FAILING);
    assertThat(byId(coverages, "NEXO-7").status()).isEqualTo(CoverageStatus.COVERED_SKIPPED);
    // NEXO-8 (saldo mobile) no tiene ninguna prueba en los resultados: es el hueco peligroso.
    assertThat(byId(coverages, "NEXO-8").status()).isEqualTo(CoverageStatus.NOT_COVERED);
  }

  @Test
  @DisplayName("Calcula la cobertura y lista los requisitos en riesgo")
  void computesCoverageAndRisk() throws Exception {
    TraceabilityMatrix matrix = new TraceabilityMatrix();
    List<RequirementCoverage> coverages = matrix.build(requirements(), fixtures());

    // 8 requisitos, 7 con al menos una prueba.
    assertThat(matrix.coveragePct(coverages)).isEqualTo(87.5);
    // En riesgo: NEXO-6 (falla), NEXO-7 (omitida), NEXO-8 (sin cobertura).
    assertThat(matrix.atRisk(coverages)).hasSize(3);
  }

  private RequirementCoverage byId(List<RequirementCoverage> coverages, String id) {
    return coverages.stream()
        .filter(coverage -> coverage.requirement().id().equals(id))
        .findFirst().orElseThrow();
  }
}
