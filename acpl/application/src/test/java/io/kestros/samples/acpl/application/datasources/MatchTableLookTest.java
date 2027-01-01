package io.kestros.samples.acpl.application.datasources;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.kestros.cms.components.basic.api.table.KestrosTable;
import io.kestros.cms.components.basic.api.table.KestrosTableCell;
import io.kestros.cms.components.basic.api.table.KestrosTableRow;
import io.kestros.samples.acpl.api.services.MatchService;
import io.kestros.samples.acpl.api.services.ScheduleService;
import io.kestros.samples.acpl.application.htl.TableMarkup;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.testing.mock.sling.junit.SlingContext;
import org.junit.Rule;
import org.junit.Test;

/**
 * Matches, goals and match stats are basic tables, so any framework can draw them (D-CMS-150,
 * #2756).
 */
public class MatchTableLookTest {

  private static final String SITE = "/content/sites/acpl";
  private static final String SHOWPIECE = "0.3.0";

  @Rule
  public SlingContext context = new SlingContext();

  /** The figures of both sides are in the row as text, whatever share of the total they are. */
  @Test
  public void testAStatRowSaysBothFigures() throws Exception {
    for (final String share : new String[] {"63", null, "", "n/a"}) {
      final Map<String, String> row = stat("12", "7", "63", "37", "", "");
      row.put("hPct", share);
      row.put("aPct", share);
      for (final String framework : List.of(SHOWPIECE, "0.0.1")) {
        final KestrosTableRow stats = stats(framework, row).getRowElements().get(0);
        assertEquals(List.of("12", "Shots", "7"), stats.getCellElements().stream()
            .map(KestrosTableCell::getText).collect(Collectors.toList()));
        assertEquals("", stats.getInlineVariations());
      }
    }
  }

  @Test
  public void testAGoalWithoutAnAssistNamesNone() throws Exception {
    final KestrosTable goals = goals(SHOWPIECE, goal("home", "B. Cole"), goal("away", null));
    final String html = new TableMarkup(SHOWPIECE).print("no-headings", goals, "event-table");
    assertTrue(html, html.contains("assist B. Cole"));
    assertFalse("no assist is not a word", html.contains("null"));
  }

  /** An author adds a row first and its cells after: a row without cells is there to be edited. */
  @Test
  public void testARowWithoutCellsIsDrawn() {
    final KestrosTableRow empty = mock(KestrosTableRow.class);
    when(empty.getInlineVariations()).thenReturn("striped");
    when(empty.getCellElements()).thenReturn(List.of());
    final KestrosTableRow full = mock(KestrosTableRow.class);
    when(full.getInlineVariations()).thenReturn("");
    final KestrosTableCell cell = mock(KestrosTableCell.class);
    when(cell.getInlineVariations()).thenReturn("");
    when(cell.getText()).thenReturn("Shots");
    when(cell.getCellContentElements()).thenReturn(List.of());
    when(full.getCellElements()).thenReturn(List.of(cell, cell));
    final KestrosTable table = mock(KestrosTable.class);
    when(table.getHeaderElements()).thenReturn(List.of());
    when(table.getRowElements()).thenReturn(List.of(empty, full));
    for (final String layout : List.of("default", "no-headings")) {
      final String html = new TableMarkup(SHOWPIECE).print(layout, table, "");
      final String body = html.substring(html.indexOf("<tbody"));
      assertTrue(body, body.contains("<tr class=\"striped\" role=\"row\"> </tr>"));
      assertEquals(body, 2, body.split("<tr", -1).length - 1);
      assertEquals(body, 2, body.split("<td", -1).length - 1);
    }
  }

  /** The match filter keeps a row by the club pages it links to. */
  @Test
  public void testEveryMatchRowLinksItsTwoClubs() throws Exception {
    for (final String mode : List.of("results", "fixtures")) {
      final KestrosTable table = matches(SHOWPIECE, mode, Map.of("rowDetail", "full"));
      final String html = new TableMarkup(SHOWPIECE).print("no-headings", table, "two-sides");
      final String row = html.substring(html.indexOf("<tbody"));
      assertTrue(row, row.contains("href=\"" + SITE + "/teams/harborside.html\""));
      assertTrue(row, row.contains("href=\"" + SITE + "/teams/albion.html\""));
      assertTrue(row, row.contains("alt=\"Harborside United crest\""));
      assertEquals(row, "fixtures".equals(mode), row.contains(match().get("time")));
      assertEquals(row, "results".equals(mode), row.contains(match().get("score")));
    }
  }

  @Test
  public void testAMatchRowWithoutAClubShowsNoCrest() throws Exception {
    final ScheduleService service = mock(ScheduleService.class);
    final Map<String, String> match = match();
    match.put("homeSlug", "");
    when(service.getResultsByMatchweek(anyString())).thenReturn(
        List.of(Map.of("matchweek", "Matchweek 1", "matches", List.of(match))));
    final KestrosTable table = FrameworkSite.prepare(context, new MatchTableDataSource(),
        "scheduleService", service, SHOWPIECE, Map.of("rowDetail", "full"));
    final String html = new TableMarkup(SHOWPIECE).print("no-headings", table, "");
    assertFalse(html, html.contains("/crests/.svg"));
    assertTrue(html, html.contains("/crests/albion.svg"));
  }

  /** The results page has a table for each matchweek: the season's results are worked out once. */
  @Test
  public void testTheTablesOfOnePageReadTheResultsOnce() throws Exception {
    final ScheduleService service = mock(ScheduleService.class);
    when(service.getResultsByMatchweek(anyString())).thenReturn(
        List.of(Map.of("matchweek", "Matchweek 1", "matches", List.of(match())),
            Map.of("matchweek", "Matchweek 2", "matches", List.of(match(), match()))));
    when(service.getFixturesByMatchweek(anyString())).thenReturn(List.of());
    final Map<String, String> settings = new HashMap<>(Map.of("rowDetail", "full"));
    final int[] rows = new int[3];
    for (int week = 1; week <= 2; week++) {
      settings.put("matchweek", "" + week);
      rows[week] = onPage(service, settings).getRowElements().size();
    }
    assertEquals(1, rows[1]);
    assertEquals(2, rows[2]);
    verify(service, times(1)).getResultsByMatchweek(anyString());
    settings.put("mode", "fixtures");
    assertEquals(0, onPage(service, settings).getRowElements().size());
  }

  private MatchTableDataSource onPage(final ScheduleService service,
      final Map<String, String> settings) throws Exception {
    final MatchTableDataSource table = FrameworkSite.prepare(context, new MatchTableDataSource(),
        "scheduleService", service, SHOWPIECE, new HashMap<>(settings));
    doReturn(context.request()).when(table).getRequest();
    return table;
  }

  /** Tables of two sites on one request each link to their own site. */
  @Test
  public void testATableOfAnotherSiteReadsItsOwnMatches() throws Exception {
    final ScheduleService service = mock(ScheduleService.class);
    when(service.getResultsByMatchweek(anyString())).thenAnswer(call -> {
      final Map<String, String> match = match();
      match.put("base", String.valueOf((Object) call.getArgument(0)).startsWith(SITE + "/")
          ? SITE : "/content/sites/other");
      return List.of(Map.of("matchweek", "Matchweek 1", "matches", List.of(match)));
    });
    final MatchTableDataSource here = onPage(service, Map.of("rowDetail", "full"));
    final MatchTableDataSource there = onPage(service, Map.of("rowDetail", "full"));
    final Resource table = spy(here.getResource());
    when(table.getPath()).thenReturn(SITE + "/results/jcr:content/table");
    doReturn(table).when(here).getResource();
    final Resource other = spy(there.getResource());
    when(other.getPath()).thenReturn("/content/sites/other/results/jcr:content/table");
    doReturn(other).when(there).getResource();
    assertTrue(print(here).contains("href=\"" + SITE + "/teams/harborside.html\""));
    assertTrue(print(there).contains("href=\"/content/sites/other/teams/harborside.html\""));
  }

  /** The next fixtures say the day as well as the time, with a matchweek picked or not. */
  @Test
  public void testShortFixturesShowTheDayAndTheTime() throws Exception {
    for (final Map<String, Object> settings : List.of(Map.<String, Object>of(),
        Map.<String, Object>of("matchweek", "1"))) {
      final String html = print(matches(SHOWPIECE, "fixtures", settings));
      assertTrue(settings + html, html.contains("Sat 15:00"));
    }
  }

  @Test
  public void testAnAuthorPicksHowClubsAreNamed() throws Exception {
    for (final String mode : List.of("results", "fixtures")) {
      for (final String detail : List.of("short", "full")) {
        for (final String[] names : new String[][] {{"full", "Harborside United"},
            {"short", "Harborside"}, {"code", "HU"}}) {
          assertEquals(mode + " " + detail, names[1], home(matches(SHOWPIECE, mode,
              Map.of("rowDetail", detail, "clubNames", names[0]))));
        }
      }
    }
  }

  /** Tables saved before there was a choice keep the names they had. */
  @Test
  public void testATableWithoutAChoiceNamesClubsAsBefore() throws Exception {
    assertEquals("HU", home(matches(SHOWPIECE, "results", Map.of())));
    assertEquals("Harborside United", home(matches(SHOWPIECE, "fixtures", Map.of())));
    for (final String mode : List.of("results", "fixtures")) {
      assertEquals("Harborside United",
          home(matches(SHOWPIECE, mode, Map.of("rowDetail", "full"))));
    }
  }

  @Test
  public void testTheEditDialogOffersTheClubNames() throws Exception {
    for (final String source : List.of("results", "fixtures")) {
      final JsonNode field = new ObjectMapper().readTree(new File("src/main/resources/apps/kestros"
          + "/commons/components/content/table/datasources/" + source + ".json")).at(
          "/edit/content/clubNames");
      assertEquals("Club names", field.path("label").asText());
      assertEquals("clubNames", field.path("name").asText());
      final List<String> options = new ArrayList<>();
      field.path("options").forEach(option -> {
        if (option.isObject()) {
          options.add(option.path("value").asText() + "=" + option.path("text").asText());
        }
      });
      assertEquals("results".equals(source)
          ? List.of("=Default", "full=Full name", "short=Short name", "code=Code")
          : List.of("full=Full name", "short=Short name", "code=Code"), options);
    }
  }

  /** The dialog saves the option it shows first, so a table without a choice must not change. */
  @Test
  public void testSavingTheDialogUntouchedKeepsTheClubNames() throws Exception {
    for (final String mode : List.of("results", "fixtures")) {
      final List<String> shown = new ArrayList<>();
      new ObjectMapper().readTree(new File("src/main/resources/apps/kestros/commons/components"
          + "/content/table/datasources/" + mode + ".json"))
          .at("/edit/content/clubNames/options").forEach(option -> {
            if (option.path("selected").asBoolean()) {
              shown.add(option.path("value").asText());
            }
          });
      assertEquals(mode, 1, shown.size());
      for (final String detail : List.of("short", "full")) {
        assertEquals(mode + " " + detail,
            print(matches(SHOWPIECE, mode, Map.of("rowDetail", detail))),
            print(matches(SHOWPIECE, mode, Map.of("rowDetail", detail, "clubNames", shown.get(0)))));
      }
    }
  }

  private static String home(final KestrosTable table) throws Exception {
    final Matcher link = Pattern.compile("/teams/harborside\\.html\"[^>]*>([^<]+)</a>")
        .matcher(print(table));
    assertTrue(link.find());
    return link.group(1).trim();
  }

  private static String print(final KestrosTable table) throws Exception {
    final String html = new TableMarkup(SHOWPIECE).print("no-headings", table, "two-sides");
    return html.substring(html.indexOf("<tbody"));
  }

  /** Screen readers still hear what the columns are, and the row looks stay a table for them. */
  @Test
  public void testNoHeadingsKeepsThemForScreenReaders() throws Exception {
    final String html = new TableMarkup(SHOWPIECE).print("no-headings",
        matches(SHOWPIECE, "results", Map.of()), "two-sides large-middle");
    assertTrue(html,
        html.startsWith("<table class=\"table two-sides large-middle\" role=\"table\""));
    assertTrue(html, html.contains("<thead class=\"headings-hidden\" role=\"rowgroup\""));
    for (final String part : List.of("role=\"row\"", "role=\"cell\"", "role=\"columnheader\"",
        ">Home</th>", ">Score</th>", ">Away</th>")) {
      assertTrue(part + " in " + html, html.contains(part));
    }
  }

  private static Map<String, String> stat(final String home, final String away,
      final String homePct, final String awayPct, final String homeColor, final String awayColor) {
    return new HashMap<>(Map.of("h", home, "label", "Shots", "a", away, "hPct", homePct, "aPct",
        awayPct, "homeColor", homeColor, "awayColor", awayColor));
  }

  private static Map<String, String> goal(final String side, final String assist) {
    final Map<String, String> goal = new HashMap<>(Map.of("minute", "23", "scorer", "A. Reid",
        "href", "/a-reid.html", "teamName", "Albion FC", "note", "", "side", side));
    goal.put("assist", assist);
    return goal;
  }

  private static Map<String, String> match() {
    final Map<String, String> match = new HashMap<>();
    for (final String[] side : new String[][] {{"home", "harborside", "Harborside United", "HU"},
        {"away", "albion", "Albion FC", "AFC"}}) {
      match.put(side[0] + "Slug", side[1]);
      match.put(side[0] + "Name", side[2]);
      match.put(side[0] + "Short", side[2].substring(0, side[2].indexOf(' ')));
      match.put(side[0] + "Code", side[3]);
      match.put(side[0] + "Record", "(1-0-0)");
    }
    match.putAll(Map.of("base", SITE, "href", SITE + "/matches/1.html", "score", "2 – 1", "date",
        "Sat, 7 Feb 2026", "time", "15:00"));
    return match;
  }

  private KestrosTable matches(final String framework, final String mode,
      final Map<String, Object> settings) throws Exception {
    final ScheduleService service = mock(ScheduleService.class);
    final List<Map<String, Object>> weeks =
        List.of(Map.of("matchweek", "Matchweek 1", "matches", List.of(match())));
    when(service.getResultsByMatchweek(anyString())).thenReturn(weeks);
    final Map<String, String> fixture = match();
    fixture.put("mid", "Sat 15:00");
    when(service.getFixturesByMatchweek(anyString())).thenReturn(
        List.of(Map.of("matchweek", "Matchweek 1", "matches", List.of(fixture))));
    when(service.getRecentResultRows(anyString(), anyInt())).thenReturn(List.of(match()));
    when(service.getUpcomingFixtureRows(anyString(), anyInt())).thenReturn(List.of(fixture));
    final Map<String, Object> all = new HashMap<>(settings);
    all.put("mode", mode);
    return FrameworkSite.prepare(context, new MatchTableDataSource(), "scheduleService", service,
        framework, all);
  }

  @SafeVarargs
  private final KestrosTable stats(final String framework, final Map<String, String>... rows)
      throws Exception {
    final MatchService service = mock(MatchService.class);
    when(service.getMatchStatRows(any())).thenReturn(List.of(rows));
    when(service.getMatchClubs(any(), anyString())).thenReturn(
        List.of(Map.of("slug", "harborside", "name", "Harborside United"),
            Map.of("slug", "albion", "name", "Albion FC")));
    return FrameworkSite.prepare(context, new MatchStatsTableDataSource(), "matchService", service,
        framework, Map.of("match", "one"));
  }

  @SafeVarargs
  private final KestrosTable goals(final String framework, final Map<String, String>... rows)
      throws Exception {
    final MatchService service = mock(MatchService.class);
    when(service.getGoalRows(any(), anyString())).thenReturn(List.of(rows));
    return FrameworkSite.prepare(context, new MatchGoalsTableDataSource(), "matchService", service,
        framework, Map.of("match", "one"));
  }
}
