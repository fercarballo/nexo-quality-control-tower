package com.nexo.tower.traceability;

/**
 * Un requisito de negocio y el patrón que identifica las pruebas que lo verifican.
 *
 * @param testPattern subcadena que debe aparecer en el nombre de la prueba. Es deliberadamente
 *                    simple: la alternativa (anotaciones en el código) acopla las pruebas a Jira.
 */
public record Requirement(String id, String description, String testPattern) {
}
