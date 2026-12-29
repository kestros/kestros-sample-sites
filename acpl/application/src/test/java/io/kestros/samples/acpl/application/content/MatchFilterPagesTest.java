package io.kestros.samples.acpl.application.content;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.stream.Collectors;
import org.junit.Test;
import org.w3c.dom.Element;

/** Which sites have the match filter: Phase 4, Phase 5 and the full site, not Phase 3 (#1262). */
public class MatchFilterPagesTest {

  @Test
  public void testPhase3HasNoMatchFilter() {
    for (final Path page : SamplePages.of("acpl-p3-datasources")) {
      for (final Element node : SamplePages.nodes(page)) {
        assertFalse(page + " has a match filter",
            node.getAttribute("sling:resourceType").endsWith("/match-filter"));
        assertFalse(page + " offers the match filter in Add Component",
            node.getAttribute("kes:allowedComponents").contains("match-filter"));
      }
    }
  }

  @Test
  public void testPhase3ListsItsMatchweeksUnfiltered() {
    assertEquals(Arrays.asList("17", "16", "15", "14", "13", "12"),
        matchweeks("results", "results"));
    assertEquals(Arrays.asList("18", "19", "20", "21", "22"), matchweeks("schedule", "fixtures"));
  }

  @Test
  public void testTheOtherSitesKeepIt() {
    for (final String site : Arrays.asList("acpl-p4-bootstrap-versions", "acpl-p5-bulma-versions",
        "acpl")) {
      for (final String page : Arrays.asList("results", "schedule")) {
        assertEquals(site + " " + page, 1,
            SamplePages.components(SamplePages.page(site, page), "match-filter").size());
      }
    }
  }

  private static java.util.List<String> matchweeks(final String page, final String dataSource) {
    return SamplePages.components(SamplePages.page("acpl-p3-datasources", page), "table").stream()
        .filter(table -> dataSource.equals(table.getAttribute("kes:datasource")))
        .map(table -> table.getAttribute("matchweek")).collect(Collectors.toList());
  }
}
