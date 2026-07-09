package com.nexo.tower.metrics;

import com.nexo.tower.model.TestCaseResult;
import java.util.List;
import java.util.Map;

/** Métricas agregadas de una ejecución de pruebas. */
public record QualityMetrics(
    int total,
    int passed,
    int failed,
    int skipped,
    double passRatePct,
    long totalDurationMs,
    Map<String, Long> durationBySuite,
    List<TestCaseResult> slowest,
    List<TestCaseResult> failures) {
}
