package com.nexo.tower.junit;

import com.nexo.tower.model.TestCaseResult;
import com.nexo.tower.model.TestStatus;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;
import javax.xml.parsers.DocumentBuilderFactory;
import javax.xml.parsers.ParserConfigurationException;
import org.w3c.dom.Document;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;
import org.xml.sax.SAXException;

/**
 * Lee reportes JUnit XML (el formato que emite surefire y casi toda herramienta de testing) y los
 * normaliza a {@link TestCaseResult}.
 *
 * <p>Elegir JUnit XML como formato de entrada es lo que permite que una sola torre de control
 * agregue los resultados de Java, Selenium, Appium, Cucumber y JMeter sin acoplarse a ninguno.
 */
public class JUnitXmlParser {

  /** Parsea todos los archivos {@code *.xml} de un directorio (no recursivo). */
  public List<TestCaseResult> parseDirectory(Path directory) throws IOException {
    if (!Files.isDirectory(directory)) {
      throw new IllegalArgumentException("No es un directorio: " + directory);
    }
    List<TestCaseResult> results = new ArrayList<>();
    try (Stream<Path> files = Files.list(directory)) {
      for (Path file : files.filter(p -> p.toString().endsWith(".xml")).sorted().toList()) {
        results.addAll(parseFile(file));
      }
    }
    return results;
  }

  public List<TestCaseResult> parseFile(Path file) throws IOException {
    List<TestCaseResult> results = new ArrayList<>();
    Document document = parseXml(file);

    NodeList testcases = document.getElementsByTagName("testcase");
    for (int i = 0; i < testcases.getLength(); i++) {
      Element testcase = (Element) testcases.item(i);
      String suite = testcase.getAttribute("classname");
      String name = testcase.getAttribute("name");
      long durationMs = parseSeconds(testcase.getAttribute("time"));

      TestStatus status = TestStatus.PASSED;
      String failureMessage = null;

      if (testcase.getElementsByTagName("failure").getLength() > 0
          || testcase.getElementsByTagName("error").getLength() > 0) {
        status = TestStatus.FAILED;
        Element failure = firstOf(testcase, "failure", "error");
        failureMessage = failure == null ? "" : failure.getAttribute("message");
      } else if (testcase.getElementsByTagName("skipped").getLength() > 0) {
        status = TestStatus.SKIPPED;
      }

      results.add(new TestCaseResult(suite, name, status, durationMs, failureMessage));
    }
    return results;
  }

  private static Element firstOf(Element parent, String... tags) {
    for (String tag : tags) {
      NodeList nodes = parent.getElementsByTagName(tag);
      if (nodes.getLength() > 0) {
        return (Element) nodes.item(0);
      }
    }
    return null;
  }

  private static long parseSeconds(String value) {
    if (value == null || value.isBlank()) {
      return 0L;
    }
    try {
      return Math.round(Double.parseDouble(value) * 1000);
    } catch (NumberFormatException e) {
      return 0L;
    }
  }

  private static Document parseXml(Path file) throws IOException {
    try {
      DocumentBuilderFactory factory = DocumentBuilderFactory.newInstance();
      // Endurecimiento contra XXE: un reporte de pruebas es entrada no confiable.
      factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
      factory.setXIncludeAware(false);
      factory.setExpandEntityReferences(false);
      return factory.newDocumentBuilder().parse(file.toFile());
    } catch (ParserConfigurationException | SAXException e) {
      throw new IOException("No se pudo parsear el reporte JUnit: " + file, e);
    }
  }
}
