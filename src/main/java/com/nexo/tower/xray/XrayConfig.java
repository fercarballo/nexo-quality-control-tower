package com.nexo.tower.xray;

/**
 * Configuración de la integración con Xray Cloud. **Todos los valores provienen del entorno**:
 * las credenciales de Xray jamás se versionan. Ver `.env.example`.
 */
public record XrayConfig(
    String baseUrl,
    String clientId,
    String clientSecret,
    String projectKey,
    String testPlanKey) {

  public static XrayConfig fromEnvironment() {
    return new XrayConfig(
        env("XRAY_BASE_URL", "https://xray.cloud.getxray.app"),
        env("XRAY_CLIENT_ID", ""),
        env("XRAY_CLIENT_SECRET", ""),
        env("XRAY_PROJECT_KEY", "NEXO"),
        env("XRAY_TEST_PLAN_KEY", "NEXO-100"));
  }

  /** ¿Hay credenciales suficientes para hablar con Xray Cloud? */
  public boolean hasCredentials() {
    return !clientId.isBlank() && !clientSecret.isBlank();
  }

  private static String env(String key, String defaultValue) {
    String value = System.getenv(key);
    return (value == null || value.isBlank()) ? defaultValue : value;
  }
}
