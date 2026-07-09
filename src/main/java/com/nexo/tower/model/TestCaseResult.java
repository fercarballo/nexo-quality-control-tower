package com.nexo.tower.model;

/**
 * Resultado de una prueba individual, independiente de la herramienta que lo produjo
 * (JUnit, Cucumber, REST-assured, Selenium…). Todos los repositorios del ecosistema emiten
 * JUnit XML, lo que da a la torre de control una entrada uniforme.
 */
public record TestCaseResult(
    String suite,
    String name,
    TestStatus status,
    long durationMs,
    String failureMessage) {

  public boolean isFailure() {
    return status == TestStatus.FAILED;
  }
}
