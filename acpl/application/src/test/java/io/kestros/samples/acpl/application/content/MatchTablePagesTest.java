package io.kestros.samples.acpl.application.content;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;
import org.junit.Test;
import org.w3c.dom.Element;

/**
 * On the two 0.2.x sites matches, goals and match stats are basic tables and a match's header is the
 * Match Header component, as on the Phase 4 site (D-CMS-150, #2756).
 */
public class MatchTablePagesTest {

  private static final List<String> SITES = Arrays.asList("acpl", "acpl-p5-bulma-versions");

  private static final List<String> MATCH_CARDS = Arrays.asList("results", "fixtures",
      "grouped-results", "grouped-fixtures", "match-h2h", "match-goals", "match-stat-bars",
      "match-header", "match-preview", "match-timeline");

  private static final Path VIEWS =
      Paths.get("src", "content", "jcr_root", "apps", "kestros", "commons", "components");

  @Test
  public void testNoCardListShowsAMatch() {
    for (final String site : SITES) {
      for (final Path page : SamplePages.of(site)) {
        for (final Element list : SamplePages.components(page, "card-list")) {
          assertTrue(page + " " + list.getTagName(),
              !MATCH_CARDS.contains(list.getAttribute("kes:datasource")));
        }
      }
    }
  }

  @Test
  public void testTheTablesOfEachPage() {
    for (final String site : SITES) {
      final List<String> results = weeks("results", 17, 1);
      assertEquals(site, results, tables(site, "results"));
      final List<String> fixtures = weeks("fixtures", 18, 22);
      assertEquals(site, fixtures, tables(site, "schedule"));
      assertEquals(site, Arrays.asList("results", "fixtures"), tables(site, "matches"));
      assertEquals(site, Arrays.asList("fixtures", "standings", "results"), tables(site, ""));
      assertEquals(site, Arrays.asList("match-goals", "match-stats", "match-meetings"),
          tables(site, "match"));
      assertEquals(site, Arrays.asList("standings", "match-meetings"),
          tables(site, "match-preview"));
    }
  }

  /** The match filter pairs a heading "Matchweek 17" with the table after it. */
  @Test
  public void testEveryMatchweekTableHasItsHeading() {
    for (final String site : SITES) {
      for (final String page : Arrays.asList("results", "schedule")) {
        String heading = "";
        for (final Element node : SamplePages.nodes(SamplePages.page(site, page))) {
          final String type = node.getAttribute("sling:resourceType");
          if (type.endsWith("/heading")) {
            heading = node.getAttribute("headingText");
          } else if (type.endsWith("/table")) {
            assertEquals(site + " " + page, "Matchweek " + node.getAttribute("matchweek"),
                heading);
          }
        }
      }
    }
  }

  @Test
  public void testAMatchHasTheMatchHeader() {
    for (final String site : SITES) {
      for (final String page : Arrays.asList("match", "match-preview")) {
        final List<Element> headers =
            SamplePages.components(SamplePages.page(site, page), "match-header");
        assertEquals(site + " " + page, 1, headers.size());
        assertEquals("h1", headers.get(0).getAttribute("headingType"));
        assertTrue("an author can add it again next to it", ((Element) headers.get(0)
            .getParentNode()).getAttribute("kes:allowedComponents")
            .contains("*acpl/components/match-header*"));
      }
    }
  }

  /** A layout or variation the framework does not have falls back without a word. */
  @Test
  public void testEveryLookOnAMatchPageExists() throws Exception {
    for (final String site : SITES) {
      for (final String page : Arrays.asList("", "results", "schedule", "matches", "match",
          "match-preview")) {
        for (final Element table : SamplePages.components(SamplePages.page(site, page), "table")) {
          final Path view = VIEWS.resolve("content/table/acpl-framework/0.2.12");
          final String layout = table.getAttribute("layout");
          assertTrue(site + " " + page + " " + layout,
              layout.isEmpty() || Files.isDirectory(view.resolve("layouts").resolve(layout)));
          final String offered = read(view.resolve("variations"));
          for (final String look : values(table.getAttribute("variations"))) {
            assertTrue(site + " " + page + " " + look, offered.contains("<" + look + " "));
          }
        }
      }
    }
  }

  private static List<String> weeks(final String source, final int first, final int last) {
    final List<String> weeks = IntStream.rangeClosed(Math.min(first, last), Math.max(first, last))
        .mapToObj(week -> source + " " + week).collect(Collectors.toList());
    if (first > last) {
      Collections.reverse(weeks);
    }
    return weeks;
  }

  private static List<String> tables(final String site, final String page) {
    return SamplePages.components(SamplePages.page(site, page), "table").stream()
        .map(table -> (table.getAttribute("kes:datasource") + " "
            + table.getAttribute("matchweek")).trim()).collect(Collectors.toList());
  }

  private static List<String> values(final String property) {
    return property.isEmpty() ? new ArrayList<>()
        : Arrays.asList(property.replaceAll("[\\[\\]]", "").split(","));
  }

  private static String read(final Path folder) throws Exception {
    final StringBuilder all = new StringBuilder();
    try (Stream<Path> files = Files.walk(folder)) {
      for (final Path file : files.filter(Files::isRegularFile).collect(Collectors.toList())) {
        all.append(new String(Files.readAllBytes(file)).replaceAll("\\s+", " "));
      }
    }
    return all.toString();
  }
}
