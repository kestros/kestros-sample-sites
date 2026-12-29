package io.kestros.samples.acpl.application.content;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.xml.parsers.DocumentBuilderFactory;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/** The pages of the sample sites, as the checkpoints package installs them. */
final class SamplePages {

  private static final Path SITES =
      Paths.get("..", "checkpoints", "src", "content", "jcr_root", "content", "sites");

  private SamplePages() {
  }

  /** Every page file of a site. */
  static List<Path> of(final String site) {
    try (Stream<Path> files = Files.walk(SITES.resolve(site))) {
      return files.filter(file -> file.endsWith(".content.xml")).sorted()
          .collect(Collectors.toList());
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  /** One page of a site. */
  static Path page(final String site, final String page) {
    return SITES.resolve(site).resolve(page).resolve(".content.xml");
  }

  /** Every node of a page, in the order of the page. */
  static List<Element> nodes(final Path page) {
    try {
      final NodeList found = DocumentBuilderFactory.newInstance().newDocumentBuilder()
          .parse(page.toFile()).getElementsByTagName("*");
      final List<Element> nodes = new ArrayList<>();
      for (int i = 0; i < found.getLength(); i++) {
        nodes.add((Element) found.item(i));
      }
      return nodes;
    } catch (final Exception e) {
      throw new IllegalStateException(page + ": " + e.getMessage(), e);
    }
  }

  /** The nodes of a page whose component has this name. */
  static List<Element> components(final Path page, final String component) {
    return nodes(page).stream()
        .filter(node -> node.getAttribute("sling:resourceType").endsWith("/" + component))
        .collect(Collectors.toList());
  }
}
