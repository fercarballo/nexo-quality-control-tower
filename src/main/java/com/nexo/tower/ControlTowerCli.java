package com.nexo.tower;

import com.nexo.tower.junit.JUnitXmlParser;
import com.nexo.tower.metrics.MetricsCalculator;
import com.nexo.tower.metrics.QualityMetrics;
import com.nexo.tower.model.TestCaseResult;
import com.nexo.tower.report.MarkdownReport;
import com.nexo.tower.traceability.CoverageStatus;
import com.nexo.tower.traceability.Requirement;
import com.nexo.tower.traceability.RequirementCoverage;
import com.nexo.tower.traceability.RequirementsLoader;
import com.nexo.tower.traceability.TraceabilityMatrix;
import com.nexo.tower.xray.XrayClient;
import com.nexo.tower.xray.XrayClientFactory;
import com.nexo.tower.xray.XrayConfig;
import com.nexo.tower.xray.XrayPayload;
import com.nexo.tower.xray.XrayPayloadBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;

/**
 * Torre de control: ingiere resultados, calcula métricas y trazabilidad, publica el tablero y
 * envía la ejecución a Xray (real o simulado).
 *
 * <p>Además actúa como <b>gate</b>: si algún requisito queda sin cobertura, termina con código
 * distinto de cero. Un requisito que nadie prueba es el hueco más peligroso de un sistema
 * financiero, y no debería pasar inadvertido.
 *
 * <pre>
 * Uso: java -jar tower.jar &lt;dir-resultados&gt; [requirements.csv] [salida.md]
 * </pre>
 */
public class ControlTowerCli {

  public static void main(String[] args) throws Exception {
    if (args.length < 1) {
      System.err.println("Uso: ControlTowerCli <dir-resultados> [requirements.csv] [salida.md]");
      System.exit(2);
    }
    Path resultsDir = Path.of(args[0]);
    Path requirementsCsv = Path.of(args.length > 1 ? args[1] : "config/requirements.csv");
    Path reportOut = Path.of(args.length > 2 ? args[2] : "target/quality-report.md");
    Path payloadOut = Path.of("target/xray-payload.json");

    Instant start = Instant.now();

    List<TestCaseResult> results = new JUnitXmlParser().parseDirectory(resultsDir);
    QualityMetrics metrics = new MetricsCalculator().calculate(results);

    List<Requirement> requirements = new RequirementsLoader().load(requirementsCsv);
    TraceabilityMatrix matrix = new TraceabilityMatrix();
    List<RequirementCoverage> coverages = matrix.build(requirements, results);
    double coveragePct = matrix.coveragePct(coverages);

    String report = new MarkdownReport().render(metrics, coverages, coveragePct);
    Files.createDirectories(reportOut.getParent());
    Files.writeString(reportOut, report);

    XrayConfig config = XrayConfig.fromEnvironment();
    XrayClient client = XrayClientFactory.create(config, payloadOut);
    XrayPayload payload = new XrayPayloadBuilder().build(coverages, config, start, Instant.now());
    String executionKey = client.importExecution(payload);

    System.out.printf("Torre de control — Nexo Finanzas%n%n");
    System.out.printf("  Pruebas          : %d (%d ✓ · %d ✗ · %d omitidas)%n",
        metrics.total(), metrics.passed(), metrics.failed(), metrics.skipped());
    System.out.printf("  Tasa de éxito    : %.1f%%%n", metrics.passRatePct());
    System.out.printf("  Cobertura req.   : %.1f%%%n", coveragePct);
    System.out.printf("  Tablero          : %s%n", reportOut);
    System.out.printf("  Ejecución Xray   : %s (%s)%n", executionKey,
        client.getClass().getSimpleName());

    List<RequirementCoverage> uncovered = coverages.stream()
        .filter(coverage -> coverage.status() == CoverageStatus.NOT_COVERED)
        .toList();

    if (!uncovered.isEmpty()) {
      System.out.printf("%n❌ Gate FALLA: %d requisito(s) sin ninguna prueba que los verifique:%n",
          uncovered.size());
      uncovered.forEach(coverage ->
          System.out.printf("  • %s — %s%n", coverage.requirement().id(), coverage.requirement().description()));
      System.exit(1);
    }

    System.out.printf("%n✅ Gate OK: todos los requisitos tienen cobertura.%n");
  }
}
