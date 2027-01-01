package io.kestros.samples.acpl.application.content;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.Test;
import org.w3c.dom.Element;

/** Which sites have the match filter: the showpiece and the original site, no other (#1262). */
public class MatchFilterPagesTest {

  private static final List<String> STOCK =
      Arrays.asList("acpl-p3-datasources", "acpl-p5-bulma-versions");

  @Test
  public void testTheStockSitesHaveNoMatchFilter() {
    for (final String site : STOCK) {
      for (final Path page : SamplePages.of(site)) {
        for (final Element node : SamplePages.nodes(page)) {
          assertFalse(page + " has a match filter",
              node.getAttribute("sling:resourceType").endsWith("/match-filter"));
          assertFalse(page + " offers the match filter in Add Component",
              node.getAttribute("kes:allowedComponents").contains("match-filter"));
        }
      }
    }
  }

  @Test
  public void testTheStockSitesListTheirMatchweeksUnfiltered() {
    for (final String site : STOCK) {
      assertEquals(site, Arrays.asList("17", "16", "15", "14", "13", "12"),
          matchweeks(site, "results", "results"));
      assertEquals(site, Arrays.asList("18", "19", "20", "21", "22"),
          matchweeks(site, "schedule", "fixtures"));
    }
  }

  @Test
  public void testTheOtherSitesKeepIt() {
    for (final String site : Arrays.asList("acpl-showpiece", "acpl")) {
      for (final String page : Arrays.asList("results", "schedule")) {
        assertEquals(site + " " + page, 1,
            SamplePages.components(SamplePages.page(site, page), "match-filter").size());
      }
    }
  }

  private static List<String> matchweeks(final String site, final String page,
      final String dataSource) {
    return SamplePages.components(SamplePages.page(site, page), "table").stream()
        .filter(table -> dataSource.equals(table.getAttribute("kes:datasource")))
        .map(table -> table.getAttribute("matchweek")).collect(Collectors.toList());
  }
}
