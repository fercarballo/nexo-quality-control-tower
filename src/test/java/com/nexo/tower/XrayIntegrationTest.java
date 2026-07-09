package com.nexo.tower;

import static org.assertj.core.api.Assertions.assertThat;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.nexo.tower.junit.JUnitXmlParser;
import com.nexo.tower.traceability.RequirementCoverage;
import com.nexo.tower.traceability.RequirementsLoader;
import com.nexo.tower.traceability.TraceabilityMatrix;
import com.nexo.tower.xray.SimulatedXrayClient;
import com.nexo.tower.xray.XrayConfig;
import com.nexo.tower.xray.XrayPayload;
import com.nexo.tower.xray.XrayPayloadBuilder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

/**
 * Verifica el camino de integración con Xray SIN credenciales: se construye el payload exacto que se
 * enviaría a Xray Cloud y se comprueba su contenido. Es la evidencia de que la integración real
 * está bien armada, sin poder ejecutarla contra Jira.
 */
class XrayIntegrationTest {

  private List<RequirementCoverage> coverages() throws Exception {
    var results = new JUnitXmlParser().parseDirectory(Path.of("src/test/resources/fixtures"));
    var requirements = new RequirementsLoader().load(Path.of("config/requirements.csv"));
    return new TraceabilityMatrix().build(requirements, results);
  }

  @Test
  @DisplayName("El payload publica el estado del REQUISITO, con el vocabulario de Xray")
  void buildsXrayPayload() throws Exception {
    XrayConfig config = new XrayConfig("https://xray.cloud.getxray.app", "", "", "NEXO", "NEXO-100");

    XrayPayload payload = new XrayPayloadBuilder()
        .build(coverages(), config, Instant.parse("2026-07-09T10:00:00Z"), Instant.parse("2026-07-09T10:05:00Z"));

    assertThat(payload.info().project()).isEqualTo("NEXO");
    assertThat(payload.info().testPlanKey()).isEqualTo("NEXO-100");
    assertThat(payload.tests()).hasSize(8);

    assertThat(status(payload, "NEXO-1")).isEqualTo("PASSED");
    assertThat(status(payload, "NEXO-6")).isEqualTo("FAILED");
    // Un requisito sin cobertura NO se reporta como PASSED: sería una mentira a Jira.
    assertThat(status(payload, "NEXO-8")).isEqualTo("TODO");
    assertThat(comment(payload, "NEXO-8")).contains("SIN COBERTURA");
  }

  @Test
  @DisplayName("El cliente simulado escribe el payload real, serializable y verificable")
  void simulatedClientWritesRealPayload(@TempDir Path temp) throws Exception {
    Path output = temp.resolve("xray-payload.json");
    XrayConfig config = new XrayConfig("https://xray.cloud.getxray.app", "", "", "NEXO", "NEXO-100");
    XrayPayload payload = new XrayPayloadBuilder()
        .build(coverages(), config, Instant.now(), Instant.now());

    String key = new SimulatedXrayClient(output).importExecution(payload);

    assertThat(key).startsWith("SIMULATED-");
    assertThat(output).exists();

    JsonNode json = new ObjectMapper().readTree(Files.readString(output));
    assertThat(json.path("info").path("project").asText()).isEqualTo("NEXO");
    assertThat(json.path("tests")).hasSize(8);
    assertThat(json.path("tests").get(0).path("testKey").asText()).isEqualTo("NEXO-1");
  }

  @Test
  @DisplayName("Sin credenciales, la configuración lo detecta y no intenta hablar con Jira")
  void detectsMissingCredentials() {
    XrayConfig config = new XrayConfig("https://xray.cloud.getxray.app", "", "", "NEXO", "NEXO-100");
    assertThat(config.hasCredentials()).isFalse();
  }

  private String status(XrayPayload payload, String key) {
    return payload.tests().stream().filter(t -> t.testKey().equals(key)).findFirst().orElseThrow().status();
  }

  private String comment(XrayPayload payload, String key) {
    return payload.tests().stream().filter(t -> t.testKey().equals(key)).findFirst().orElseThrow().comment();
  }
}
