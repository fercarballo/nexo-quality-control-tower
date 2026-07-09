package com.nexo.tower.metrics;

import com.nexo.tower.model.TestCaseResult;
import com.nexo.tower.model.TestStatus;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Calcula las métricas de calidad de una ejecución.
 *
 * <p>La tasa de éxito se calcula sobre las pruebas <b>ejecutadas</b> (excluyendo las omitidas):
 * incluir las omitidas inflaría o hundiría la métrica según cuántas se salteen, y haría que
 * "saltear una prueba que falla" mejore el número. Eso convertiría la métrica en un incentivo perverso.
 */
public class MetricsCalculator {

  private static final int SLOWEST_LIMIT = 5;

  public QualityMetrics calculate(List<TestCaseResult> results) {
    int total = results.size();
    int passed = (int) results.stream().filter(r -> r.status() == TestStatus.PASSED).count();
    int failed = (int) results.stream().filter(r -> r.status() == TestStatus.FAILED).count();
    int skipped = (int) results.stream().filter(r -> r.status() == TestStatus.SKIPPED).count();

    int executed = passed + failed;
    double passRate = executed == 0 ? 0.0 : (passed * 100.0) / executed;

    long totalDuration = results.stream().mapToLong(TestCaseResult::durationMs).sum();

    Map<String, Long> durationBySuite = new LinkedHashMap<>();
    for (TestCaseResult result : results) {
      durationBySuite.merge(result.suite(), result.durationMs(), Long::sum);
    }

    List<TestCaseResult> slowest = results.stream()
        .sorted(Comparator.comparingLong(TestCaseResult::durationMs).reversed())
        .limit(SLOWEST_LIMIT)
        .toList();

    List<TestCaseResult> failures = results.stream().filter(TestCaseResult::isFailure).toList();

    return new QualityMetrics(total, passed, failed, skipped, passRate, totalDuration,
        durationBySuite, slowest, failures);
  }
}
