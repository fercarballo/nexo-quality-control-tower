package com.nexo.tower.xray;

import com.fasterxml.jackson.annotation.JsonInclude;
import java.util.List;

/**
 * Payload del endpoint "Import Execution Results" de Xray Cloud
 * ({@code POST /api/v2/import/execution}). La forma sigue el contrato público de Xray.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record XrayPayload(Info info, List<XrayTest> tests) {

  @JsonInclude(JsonInclude.Include.NON_NULL)
  public record Info(
      String summary,
      String description,
      String startDate,
      String finishDate,
      String project,
      String testPlanKey) {
  }

  @JsonInclude(JsonInclude.Include.NON_NULL)
  public record XrayTest(String testKey, String status, String comment) {
  }
}
