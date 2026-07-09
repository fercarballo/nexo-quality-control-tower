package com.nexo.tower.traceability;

/** Estado de cobertura de un requisito. */
public enum CoverageStatus {
  /** Tiene al menos una prueba y todas pasan. */
  COVERED_PASSING,
  /** Tiene pruebas, pero alguna falla. */
  COVERED_FAILING,
  /** Tiene pruebas, pero todas fueron omitidas. */
  COVERED_SKIPPED,
  /** No existe ninguna prueba que lo verifique. El hueco más peligroso. */
  NOT_COVERED
}
