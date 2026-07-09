package com.nexo.tower.xray;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Implementación simulada: en lugar de llamar a Xray Cloud, **serializa el payload exacto** que se
 * enviaría y lo escribe en disco.
 *
 * <p>Esto no es un mock vacío: produce el artefacto real y verificable. Permite revisar en un PR
 * qué se va a publicar en Jira, y correr toda la torre de control en un pipeline público sin
 * credenciales.
 */
public class SimulatedXrayClient implements XrayClient {

  private final Path output;
  private final ObjectMapper mapper = new ObjectMapper().enable(SerializationFeature.INDENT_OUTPUT);

  public SimulatedXrayClient(Path output) {
    this.output = output;
  }

  @Override
  public String importExecution(XrayPayload payload) throws Exception {
    Path parent = output.getParent();
    if (parent != null) {
      Files.createDirectories(parent);
    }
    Files.writeString(output, mapper.writeValueAsString(payload));
    return "SIMULATED-" + Math.abs(payload.hashCode() % 10000);
  }
}
