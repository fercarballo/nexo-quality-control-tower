package com.nexo.tower.xray;

import java.nio.file.Path;

/**
 * Elige el cliente de Xray según el entorno:
 * <ul>
 *   <li>{@code XRAY_MODE=cloud} y credenciales presentes → {@link XrayCloudClient} (real).</li>
 *   <li>en cualquier otro caso → {@link SimulatedXrayClient} (escribe el payload en disco).</li>
 * </ul>
 * Por defecto es simulado: un pipeline público nunca debe intentar hablar con Jira.
 */
public final class XrayClientFactory {

  private XrayClientFactory() {
  }

  public static XrayClient create(XrayConfig config, Path simulatedOutput) {
    boolean cloud = "cloud".equalsIgnoreCase(System.getenv().getOrDefault("XRAY_MODE", "simulated"));
    if (cloud && config.hasCredentials()) {
      return new XrayCloudClient(config);
    }
    return new SimulatedXrayClient(simulatedOutput);
  }
}
