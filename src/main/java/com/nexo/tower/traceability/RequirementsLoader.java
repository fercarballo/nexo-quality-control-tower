package com.nexo.tower.traceability;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/**
 * Carga los requisitos desde un CSV versionado (`config/requirements.csv`).
 *
 * <p>Se versiona junto al código a propósito: los requisitos y su mapeo a pruebas son parte del
 * producto, no un dato que vive sólo dentro de Jira. Así, la trazabilidad se puede calcular en
 * cualquier entorno, incluido un pipeline sin credenciales.
 */
public class RequirementsLoader {

  public List<Requirement> load(Path csv) throws IOException {
    List<Requirement> requirements = new ArrayList<>();
    List<String> lines = Files.readAllLines(csv);
    for (int i = 1; i < lines.size(); i++) { // se salta la cabecera
      String line = lines.get(i).trim();
      if (line.isEmpty()) {
        continue;
      }
      String[] parts = line.split(",", 3);
      if (parts.length < 3) {
        throw new IOException("Línea inválida en " + csv + " (línea " + (i + 1) + "): " + line);
      }
      requirements.add(new Requirement(parts[0].trim(), parts[1].trim(), parts[2].trim()));
    }
    return requirements;
  }
}
