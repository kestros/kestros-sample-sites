package io.kestros.samples.acpl.application.content;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.TreeMap;
import java.util.stream.Collectors;
import org.junit.Test;
import org.w3c.dom.Attr;
import org.w3c.dom.Element;

/**
 * The Bulma step is the Bootstrap step in another framework: the same pages with the same content
 * and data sources. Only the framework, the layouts and the variations differ (#2756).
 */
public class StockSitesTest {

  private static final String BOOTSTRAP = "acpl-p3-datasources";

  private static final String BULMA = "acpl-p5-bulma-versions";

  /** What a framework change may change, and the title and description that name the framework. */
  private static final List<String> MAY_DIFFER = Arrays.asList("layout", "cardLayout",
      "variations", "buttonVariations", "imageVariations", "kes:theme", "jcr:title", "metaTitle",
      "jcr:description");

  /** Gives a Bulma page its side padding, which Bootstrap's container has of its own. */
  private static final String SECTION = "/libs/kestros/commons/components/structure/section";

  @Test
  public void testBothSitesHaveTheSameContentAndDataSources() {
    final List<Path> bootstrap = SamplePages.of(BOOTSTRAP);
    final List<Path> bulma = SamplePages.of(BULMA);
    assertEquals(names(bootstrap, BOOTSTRAP), names(bulma, BULMA));
    assertTrue("" + bootstrap.size(), bootstrap.size() > 20);
    for (int i = 0; i < bootstrap.size(); i++) {
      assertEquals(content(bootstrap.get(i), BOOTSTRAP), content(bulma.get(i), BULMA));
    }
  }

  private static List<String> names(final List<Path> pages, final String site) {
    return pages.stream().map(page -> page.toString().replace(site, "site"))
        .collect(Collectors.toList());
  }

  private static List<String> content(final Path page, final String site) {
    final List<String> content = new ArrayList<>();
    for (final Element node : SamplePages.nodes(page)) {
      if (SECTION.equals(node.getAttribute("sling:resourceType"))) {
        continue;
      }
      final TreeMap<String, String> properties = new TreeMap<>();
      for (int i = 0; i < node.getAttributes().getLength(); i++) {
        final Attr property = (Attr) node.getAttributes().item(i);
        final boolean isPage = "jcr:content".equals(node.getTagName());
        final boolean named = Arrays.asList("jcr:title", "metaTitle", "jcr:description")
            .contains(property.getName());
        if (!MAY_DIFFER.contains(property.getName()) || named && !isPage) {
          properties.put(property.getName(), property.getValue().replace(site, "site"));
        }
      }
      content.add(node.getTagName() + properties);
    }
    return content;
  }
}
