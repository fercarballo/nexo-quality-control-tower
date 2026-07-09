package com.nexo.tower.report;

import com.nexo.tower.metrics.QualityMetrics;
import com.nexo.tower.traceability.CoverageStatus;
import com.nexo.tower.traceability.RequirementCoverage;
import java.util.List;

/**
 * Renderiza el tablero de calidad en Markdown: métricas, requisitos en riesgo y la matriz de
 * trazabilidad completa. Markdown se elige a propósito: se lee en un PR, en GitHub y en una terminal,
 * y se versiona como evidencia.
 */
public class MarkdownReport {

  public String render(QualityMetrics metrics, List<RequirementCoverage> coverages, double coveragePct) {
    StringBuilder out = new StringBuilder();
    out.append("# Tablero de calidad — Nexo Finanzas\n\n");

    out.append("## Resumen de la ejecución\n\n");
    out.append("| Métrica | Valor |\n|---|---|\n");
    out.append(String.format("| Pruebas totales | %d |%n", metrics.total()));
    out.append(String.format("| Pasaron | %d |%n", metrics.passed()));
    out.append(String.format("| Fallaron | %d |%n", metrics.failed()));
    out.append(String.format("| Omitidas | %d |%n", metrics.skipped()));
    out.append(String.format("| Tasa de éxito (sobre ejecutadas) | %.1f %%|%n", metrics.passRatePct()));
    out.append(String.format("| Duración total | %.1f s |%n", metrics.totalDurationMs() / 1000.0));
    out.append(String.format("| Cobertura de requisitos | %.1f %%|%n", coveragePct));
    out.append('\n');

    List<RequirementCoverage> atRisk = coverages.stream()
        .filter(coverage -> coverage.status() != CoverageStatus.COVERED_PASSING)
        .toList();

    out.append("## Requisitos en riesgo\n\n");
    if (atRisk.isEmpty()) {
      out.append("Ninguno: todos los requisitos están cubiertos y en verde.\n\n");
    } else {
      out.append("| Requisito | Descripción | Estado |\n|---|---|---|\n");
      for (RequirementCoverage coverage : atRisk) {
        out.append(String.format("| `%s` | %s | %s |%n",
            coverage.requirement().id(), coverage.requirement().description(), label(coverage.status())));
      }
      out.append('\n');
    }

    out.append("## Matriz de trazabilidad\n\n");
    out.append("| Requisito | Pruebas | Estado |\n|---|---|---|\n");
    for (RequirementCoverage coverage : coverages) {
      String tests = coverage.tests().isEmpty()
          ? "_ninguna_"
          : String.valueOf(coverage.tests().size());
      out.append(String.format("| `%s` — %s | %s | %s |%n",
          coverage.requirement().id(), coverage.requirement().description(), tests, label(coverage.status())));
    }
    out.append('\n');

    if (!metrics.failures().isEmpty()) {
      out.append("## Fallos\n\n");
      metrics.failures().forEach(failure ->
          out.append(String.format("- **%s** (`%s`): %s%n",
              failure.name(), failure.suite(), failure.failureMessage())));
      out.append('\n');
    }

    out.append("## Pruebas más lentas\n\n");
    metrics.slowest().forEach(test ->
        out.append(String.format("- %s — %.2f s%n", test.name(), test.durationMs() / 1000.0)));

    return out.toString();
  }

  private String label(CoverageStatus status) {
    return switch (status) {
      case COVERED_PASSING -> "✅ cubierto y en verde";
      case COVERED_FAILING -> "❌ prueba fallando";
      case COVERED_SKIPPED -> "⚠️ sólo pruebas omitidas";
      case NOT_COVERED -> "🚨 SIN COBERTURA";
    };
  }
}
