package com.nexo.tower;

import static org.assertj.core.api.Assertions.assertThat;

import com.nexo.tower.junit.JUnitXmlParser;
import com.nexo.tower.model.TestCaseResult;
import com.nexo.tower.model.TestStatus;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class JUnitXmlParserTest {

  private static final Path FIXTURES = Path.of("src/test/resources/fixtures");

  @Test
  @DisplayName("Normaliza pruebas pasadas, fallidas y omitidas desde JUnit XML")
  void parsesAllStatuses() throws Exception {
    List<TestCaseResult> results = new JUnitXmlParser().parseDirectory(FIXTURES);

    assertThat(results).hasSize(7);
    assertThat(results).filteredOn(r -> r.status() == TestStatus.PASSED).hasSize(5);
    assertThat(results).filteredOn(r -> r.status() == TestStatus.FAILED).hasSize(1);
    assertThat(results).filteredOn(r -> r.status() == TestStatus.SKIPPED).hasSize(1);
  }

  @Test
  @DisplayName("Conserva el mensaje de fallo y convierte la duración a milisegundos")
  void capturesFailureMessageAndDuration() throws Exception {
    List<TestCaseResult> results = new JUnitXmlParser().parseDirectory(FIXTURES);

    TestCaseResult failed = results.stream().filter(TestCaseResult::isFailure).findFirst().orElseThrow();
    assertThat(failed.name()).isEqualTo("Rechazo por fondos insuficientes");
    assertThat(failed.failureMessage()).contains("Fondos insuficientes");
    assertThat(failed.durationMs()).isEqualTo(3900);

    TestCaseResult happy = results.stream()
        .filter(r -> r.name().equals("happyPath")).findFirst().orElseThrow();
    assertThat(happy.durationMs()).isEqualTo(41);
  }
}
