package com.nexo.tower;

import static org.assertj.core.api.Assertions.assertThat;

import com.nexo.tower.metrics.MetricsCalculator;
import com.nexo.tower.metrics.QualityMetrics;
import com.nexo.tower.model.TestCaseResult;
import com.nexo.tower.model.TestStatus;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MetricsCalculatorTest {

  private static TestCaseResult result(String name, TestStatus status, long ms) {
    return new TestCaseResult("suite", name, status, ms, null);
  }

  @Test
  @DisplayName("La tasa de éxito se calcula sobre las pruebas EJECUTADAS, no sobre el total")
  void passRateIgnoresSkipped() {
    // 2 pasan, 1 falla, 7 omitidas. Si las omitidas contaran, la tasa sería 20%.
    List<TestCaseResult> results = List.of(
        result("a", TestStatus.PASSED, 10),
        result("b", TestStatus.PASSED, 10),
        result("c", TestStatus.FAILED, 10),
        result("d", TestStatus.SKIPPED, 0),
        result("e", TestStatus.SKIPPED, 0),
        result("f", TestStatus.SKIPPED, 0),
        result("g", TestStatus.SKIPPED, 0),
        result("h", TestStatus.SKIPPED, 0),
        result("i", TestStatus.SKIPPED, 0),
        result("j", TestStatus.SKIPPED, 0));

    QualityMetrics metrics = new MetricsCalculator().calculate(results);

    assertThat(metrics.total()).isEqualTo(10);
    assertThat(metrics.skipped()).isEqualTo(7);
    // 2 de 3 ejecutadas = 66,7% (no 20%). Saltear una prueba no debe "mejorar" la métrica.
    assertThat(metrics.passRatePct()).isCloseTo(66.67, org.assertj.core.data.Offset.offset(0.01));
  }

  @Test
  @DisplayName("Ordena las pruebas más lentas y agrega duración por suite")
  void aggregatesDurations() {
    List<TestCaseResult> results = List.of(
        result("rapida", TestStatus.PASSED, 5),
        result("lenta", TestStatus.PASSED, 900),
        result("media", TestStatus.PASSED, 100));

    QualityMetrics metrics = new MetricsCalculator().calculate(results);

    assertThat(metrics.totalDurationMs()).isEqualTo(1005);
    assertThat(metrics.slowest().get(0).name()).isEqualTo("lenta");
    assertThat(metrics.durationBySuite()).containsEntry("suite", 1005L);
  }
}
