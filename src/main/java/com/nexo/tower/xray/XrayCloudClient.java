package com.nexo.tower.xray;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Cliente REAL de Xray Cloud.
 *
 * <p>Implementa el flujo documentado por Xray: autenticarse con client id/secret para obtener un
 * token JWT, y publicar los resultados en {@code POST /api/v2/import/execution}.
 *
 * <p>⚠️ Este código es real y compila, pero <b>no se ejecutó</b> en el entorno donde se construyó el
 * repositorio: requiere una cuenta de Jira/Xray Cloud y credenciales. Ver docs/runbooks/local-setup.md.
 */
public class XrayCloudClient implements XrayClient {

  private final XrayConfig config;
  private final HttpClient http;
  private final ObjectMapper mapper = new ObjectMapper();

  public XrayCloudClient(XrayConfig config) {
    this.config = config;
    this.http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();
  }

  @Override
  public String importExecution(XrayPayload payload) throws Exception {
    if (!config.hasCredentials()) {
      throw new IllegalStateException(
          "Faltan credenciales de Xray (XRAY_CLIENT_ID / XRAY_CLIENT_SECRET). "
              + "Usá el modo simulado o exportá las variables. Ver .env.example");
    }
    String token = authenticate();
    return publish(payload, token);
  }

  /** POST /api/v2/authenticate → devuelve un JWT (entre comillas) válido por 24 h. */
  private String authenticate() throws Exception {
    String body = mapper.writeValueAsString(
        java.util.Map.of("client_id", config.clientId(), "client_secret", config.clientSecret()));

    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(config.baseUrl() + "/api/v2/authenticate"))
        .header("Content-Type", "application/json")
        .timeout(Duration.ofSeconds(30))
        .POST(HttpRequest.BodyPublishers.ofString(body))
        .build();

    HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
    if (response.statusCode() != 200) {
      throw new IllegalStateException("Autenticación con Xray falló: HTTP " + response.statusCode());
    }
    // La respuesta es el token entre comillas: "eyJ...".
    return response.body().replace("\"", "");
  }

  /** POST /api/v2/import/execution → crea el Test Execution y devuelve su clave. */
  private String publish(XrayPayload payload, String token) throws Exception {
    HttpRequest request = HttpRequest.newBuilder()
        .uri(URI.create(config.baseUrl() + "/api/v2/import/execution"))
        .header("Content-Type", "application/json")
        .header("Authorization", "Bearer " + token)
        .timeout(Duration.ofSeconds(60))
        .POST(HttpRequest.BodyPublishers.ofString(mapper.writeValueAsString(payload)))
        .build();

    HttpResponse<String> response = http.send(request, HttpResponse.BodyHandlers.ofString());
    if (response.statusCode() / 100 != 2) {
      throw new IllegalStateException(
          "Publicación en Xray falló: HTTP " + response.statusCode() + " — " + response.body());
    }
    JsonNode node = mapper.readTree(response.body());
    return node.path("key").asText(node.path("id").asText("desconocida"));
  }
}
