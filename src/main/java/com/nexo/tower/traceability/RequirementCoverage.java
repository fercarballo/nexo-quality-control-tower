package com.nexo.tower.traceability;

import com.nexo.tower.model.TestCaseResult;
import java.util.List;

/** Un requisito con las pruebas que lo cubren y el veredicto de su cobertura. */
public record RequirementCoverage(
    Requirement requirement,
    List<TestCaseResult> tests,
    CoverageStatus status) {
}
