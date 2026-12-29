package io.kestros.samples.acpl.application.content;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Iterator;
import java.util.List;
import java.util.TreeSet;
import java.util.stream.Collectors;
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

  private static final File MATCHES = new File("../core/src/main/resources/data/matches.json");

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

  /** The results pages have a table for each matchweek of the league data, newest or next first. */
  @Test
  public void testTheTablesOfEachPage() throws Exception {
    for (final String site : SITES) {
      final List<String> results = new ArrayList<>(tables(site, "results"));
      results.addAll(tables(site, "results/matchweeks-6-11"));
      results.addAll(tables(site, "results/matchweeks-1-5"));
      assertEquals(site, weeks("results", true), results);
      final List<String> fixtures = weeks("fixtures", false);
      assertEquals(site, fixtures, tables(site, "schedule"));
      assertEquals(site, Arrays.asList("results", "fixtures"), tables(site, "matches"));
      assertEquals(site, Arrays.asList("fixtures", "standings", "results"), tables(site, ""));
      assertEquals(site, Arrays.asList("match-goals", "match-stats", "match-meetings"),
          tables(site, "match"));
      assertEquals(site, Arrays.asList("standings", "match-meetings"),
          tables(site, "match-preview"));
    }
  }

  /**
   * Sling answers 500 to a page that includes more than 1000 components, and a full results row
   * takes about twelve. Seventeen matchweeks on one page were 1292.
   */
  @Test
  public void testNoPageHasMoreThanSixFullTables() {
    for (final String site : Arrays.asList("acpl", "acpl-p3-datasources",
        "acpl-p4-bootstrap-versions", "acpl-p5-bulma-versions")) {
      for (final Path page : SamplePages.of(site)) {
        final long full = SamplePages.components(page, "table").stream()
            .filter(table -> "full".equals(table.getAttribute("rowDetail"))).count();
        assertTrue(page + " has " + full, full <= 6);
      }
    }
  }

  /** The three results pages lead to each other: earlier ones, and back to newer ones. */
  @Test
  public void testTheResultsPagesLinkToEachOther() {
    for (final String site : SITES) {
      final String results = "/content/sites/" + site + "/results";
      assertEquals(site, Arrays.asList(results + "/matchweeks-6-11.html"),
          buttons(site, "results"));
      assertEquals(site, Arrays.asList(results + ".html", results + "/matchweeks-1-5.html"),
          buttons(site, "results/matchweeks-6-11"));
      assertEquals(site, Arrays.asList(results + "/matchweeks-6-11.html"),
          buttons(site, "results/matchweeks-1-5"));
    }
  }

  /** A short results table names clubs by their codes unless it says so, and these all say. */
  @Test
  public void testTheShortResultsSayHowTheyNameClubs() {
    for (final String site : Arrays.asList("acpl", "acpl-p5-bulma-versions",
        "acpl-p3-datasources", "acpl-p4-bootstrap-versions")) {
      final String names = SITES.contains(site) ? "short" : "code";
      int tables = 0;
      for (final Path page : SamplePages.of(site)) {
        for (final Element table : SamplePages.components(page, "table")) {
          if ("results".equals(table.getAttribute("kes:datasource"))
              && !"full".equals(table.getAttribute("rowDetail"))
              && !"page".equals(table.getAttribute("clubs"))) {
            assertEquals(page.toString(), names, table.getAttribute("clubNames"));
            tables++;
          }
        }
      }
      assertEquals(site, SITES.contains(site) ? 2 : 4, tables);
    }
  }

  /** The match filter pairs a heading "Matchweek 17" with the table after it. */
  @Test
  public void testEveryMatchweekTableHasItsHeading() {
    for (final String site : SITES) {
      for (final String page : Arrays.asList("results", "results/matchweeks-6-11",
          "results/matchweeks-1-5", "schedule")) {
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
      for (final String page : Arrays.asList("", "results", "results/matchweeks-6-11",
          "results/matchweeks-1-5", "schedule", "matches", "match", "match-preview")) {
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

  /** The matchweeks of the newest season with results, newest first, or with fixtures. */
  private static List<String> weeks(final String source, final boolean played) throws Exception {
    final JsonNode seasons = new ObjectMapper().readTree(MATCHES);
    String newest = "";
    for (final Iterator<String> names = seasons.fieldNames(); names.hasNext(); ) {
      final String season = names.next();
      newest = season.compareTo(newest) > 0 ? season : newest;
    }
    final TreeSet<Integer> weeks = new TreeSet<>();
    for (final JsonNode match : seasons.get(newest)) {
      if (match.get("played").asBoolean() == played) {
        weeks.add(match.get("mw").asInt());
      }
    }
    assertFalse(source, weeks.isEmpty());
    return (played ? weeks.descendingSet() : weeks).stream().map(week -> source + " " + week)
        .collect(Collectors.toList());
  }

  private static List<String> tables(final String site, final String page) {
    return SamplePages.components(SamplePages.page(site, page), "table").stream()
        .map(table -> (table.getAttribute("kes:datasource") + " "
            + table.getAttribute("matchweek")).trim()).collect(Collectors.toList());
  }

  private static List<String> buttons(final String site, final String page) {
    return SamplePages.components(SamplePages.page(site, page), "button").stream()
        .map(button -> button.getAttribute("href")).collect(Collectors.toList());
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
