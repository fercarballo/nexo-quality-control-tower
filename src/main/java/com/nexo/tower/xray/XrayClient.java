package com.nexo.tower.xray;

/**
 * Publica resultados en Xray. Dos implementaciones:
 * <ul>
 *   <li>{@link SimulatedXrayClient} — escribe el payload en disco. Sin credenciales, ejecutable en CI.</li>
 *   <li>{@link XrayCloudClient} — habla con la API real de Xray Cloud. Requiere credenciales.</li>
 * </ul>
 * El resto del sistema no sabe cuál está usando.
 */
public interface XrayClient {

  /** Publica la ejecución y devuelve la clave del Test Execution creado. */
  String importExecution(XrayPayload payload) throws Exception;
}
