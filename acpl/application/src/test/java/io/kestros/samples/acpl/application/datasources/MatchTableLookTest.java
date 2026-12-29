package io.kestros.samples.acpl.application.datasources;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.endsWith;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.table.KestrosTable;
import io.kestros.cms.components.basic.api.table.KestrosTableRow;
import io.kestros.samples.acpl.api.services.MatchService;
import io.kestros.samples.acpl.api.services.ScheduleService;
import io.kestros.samples.acpl.application.htl.TableMarkup;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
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
 * Matches, goals and match stats are basic tables. The sources say whose bar a cell is, how long it
 * is and whose goal a row is with fixed classes; framework 0.2.12 gives them a look (D-CMS-107,
 * D-CMS-150, #2756).
 */
public class MatchTableLookTest {

  private static final String SITE = "/content/sites/acpl";
  private static final String BULMA = "0.2.12";
  private static final String BULMA_BEFORE = "0.2.11";
  private static final String BOOTSTRAP = "0.1.4";
  private static final Path CSS = Path.of("src/content/jcr_root/etc/ui-frameworks/acpl-framework"
      + "/versions/" + BULMA + "/css/main.css");
  private static final File CLUBS = new File("../core/src/main/resources/data/clubs.json");

  @Rule
  public SlingContext context = new SlingContext();

  @Test
  public void testStatCellsCarryTheirClubAndTheLengthOfTheirBar() throws Exception {
    final KestrosTable stats = stats(BULMA, stat("12", "7", "63", "37", "#0B1E3F", "#C8102E"));
    assertEquals(List.of("bar-65 club-harborside", "", "bar-35 club-albion"), marks(stats));
    assertEquals("the headings say which colour is whose",
        List.of("club-harborside", "", "club-albion"), stats.getHeaderElements().stream()
            .map(KestrosBasicComponentElement::getInlineVariations).collect(Collectors.toList()));
  }

  /** Two clubs with the same colour: the away side has none, and the framework's own shows. */
  @Test
  public void testAClubWithoutAColourOfItsOwnIsNotNamed() throws Exception {
    final KestrosTable stats = stats(BULMA, stat("12", "7", "63", "37", "#0B1E3F", ""));
    assertEquals(List.of("bar-65 club-harborside", "", "bar-35"), marks(stats));
    assertEquals("", stats.getHeaderElements().get(2).getInlineVariations());
  }

  /** The two bars fill the line together, and a side with something never shows nothing. */
  @Test
  public void testBarsAreInStepsOfFive() throws Exception {
    final Map<Integer, String> steps = new HashMap<>();
    for (int home = 0; home <= 100; home++) {
      final List<String> marks = marks(stats(BULMA, stat("x", "y", String.valueOf(home),
          String.valueOf(100 - home), "", "")));
      final int left = Integer.parseInt(marks.get(0).replace("bar-", ""));
      final int right = Integer.parseInt(marks.get(2).replace("bar-", ""));
      assertEquals("" + home, 100, left + right);
      assertEquals("" + home, 0, left % 5);
      assertEquals("" + home, home == 0, left == 0);
      assertEquals("" + home, home == 100, right == 0);
      assertTrue(home + " " + left, Math.abs(home - left) < 5);
      steps.put(left, marks.get(0));
    }
    assertEquals(21, steps.size());
  }

  /** Values the match has no number for draw no bar, and the row stays. */
  @Test
  public void testAStatWithoutNumbersKeepsItsRow() throws Exception {
    for (final String none : new String[] {null, "", "n/a"}) {
      final Map<String, String> row = stat("12", "7", "63", "37", "", "");
      row.put("hPct", none);
      row.put("aPct", none);
      assertEquals(List.of("", "", ""), marks(stats(BULMA, row)));
    }
  }

  @Test
  public void testAGoalWithoutAnAssistNamesNone() throws Exception {
    final KestrosTable goals = goals(BULMA, goal("home", "B. Cole"), goal("away", null));
    final String html = new TableMarkup(BULMA).print("no-headings", goals, "event-table");
    assertTrue(html, html.contains("assist B. Cole"));
    assertFalse("no assist is not a word", html.contains("null"));
  }

  /** The match filter keeps a row by the club pages it links to. */
  @Test
  public void testEveryMatchRowLinksItsTwoClubs() throws Exception {
    for (final String mode : List.of("results", "fixtures")) {
      final KestrosTable table = matches(BULMA, mode, Map.of("rowDetail", "full"));
      final String html = new TableMarkup(BULMA).print("no-headings", table, "two-sides");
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
        "scheduleService", service, BULMA, Map.of("rowDetail", "full"));
    final String html = new TableMarkup(BULMA).print("no-headings", table, "");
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
        "scheduleService", service, BULMA, new HashMap<>(settings));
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
      final String html = print(matches(BULMA, "fixtures", settings));
      assertTrue(settings + html, html.contains("Sat 15:00"));
    }
  }

  @Test
  public void testAnAuthorPicksHowClubsAreNamed() throws Exception {
    for (final String mode : List.of("results", "fixtures")) {
      for (final String detail : List.of("short", "full")) {
        for (final String[] names : new String[][] {{"full", "Harborside United"},
            {"short", "Harborside"}, {"code", "HU"}}) {
          assertEquals(mode + " " + detail, names[1], home(matches(BULMA, mode,
              Map.of("rowDetail", detail, "clubNames", names[0]))));
        }
      }
    }
  }

  /** Tables saved before there was a choice keep the names they had. */
  @Test
  public void testATableWithoutAChoiceNamesClubsAsBefore() throws Exception {
    assertEquals("HU", home(matches(BULMA, "results", Map.of())));
    assertEquals("Harborside United", home(matches(BULMA, "fixtures", Map.of())));
    for (final String mode : List.of("results", "fixtures")) {
      assertEquals("Harborside United",
          home(matches(BULMA, mode, Map.of("rowDetail", "full"))));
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
            print(matches(BULMA, mode, Map.of("rowDetail", detail))),
            print(matches(BULMA, mode, Map.of("rowDetail", detail, "clubNames", shown.get(0)))));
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
    final String html = new TableMarkup(BULMA).print("no-headings", table, "two-sides");
    return html.substring(html.indexOf("<tbody"));
  }

  /** Screen readers still hear what the columns are, and the row looks stay a table for them. */
  @Test
  public void testNoHeadingsKeepsThemForScreenReaders() throws Exception {
    final String html = new TableMarkup(BULMA).print("no-headings",
        matches(BULMA, "results", Map.of()), "two-sides large-middle");
    assertTrue(html,
        html.startsWith("<table class=\"table two-sides large-middle\" role=\"table\""));
    assertTrue(html, html.contains("<thead class=\"headings-hidden\" role=\"rowgroup\""));
    for (final String part : List.of("role=\"row\"", "role=\"cell\"", "role=\"columnheader\"",
        ">Home</th>", ">Score</th>", ">Away</th>")) {
      assertTrue(part + " in " + html, html.contains(part));
    }
  }

  @Test
  public void testFrameworksWithoutTheMarksStayAsTheyAre() throws Exception {
    for (final String framework : List.of(BULMA_BEFORE, BOOTSTRAP)) {
      assertEquals(List.of("", "", ""),
          marks(stats(framework, stat("12", "7", "63", "37", "#0B1E3F", "#C8102E"))));
      assertEquals("", goals(framework, goal("away", "")).getRowElements().get(0)
          .getInlineVariations());
    }
  }

  @Test
  public void testMarksAreLookedUpOncePerTable() throws Exception {
    final MatchStatsTableDataSource table = (MatchStatsTableDataSource) stats(BULMA,
        stat("1", "2", "33", "67", "#0B1E3F", "#C8102E"),
        stat("1", "2", "33", "67", "#0B1E3F", "#C8102E"));
    for (final KestrosTableRow row : table.getRowElements()) {
      row.getCellElements().forEach(KestrosBasicComponentElement::getInlineVariations);
    }
    verify(table.getComponentUiFrameworkViewRetrievalService(), times(1))
        .getResolvedComponentUiFrameworkView(endsWith("/table-cell"), any(), any());
    verify(table.getComponentVariationRetrievalService(), times(1))
        .getComponentVariation(endsWith("/marks/club-harborside"), any());
  }

  /** The colour a club had from the league data is the colour of its class. */
  @Test
  public void testEveryClubHasItsColour() throws Exception {
    final String css = css();
    final List<String> clubs = new ArrayList<>();
    for (final JsonNode club : new ObjectMapper().readTree(CLUBS)) {
      final String slug = club.get("slug").asText();
      clubs.add("club-" + slug);
      final Matcher rule = Pattern.compile("\\.club-" + slug + "\\s*\\{([^}]*)}").matcher(css);
      assertTrue(slug, rule.find());
      assertTrue(slug + rule.group(1), rule.group(1).toLowerCase().contains(
          "--club-color: " + onLight(club.get("primary").asText())));
    }
    assertEquals(12, clubs.size());
    for (final String part : List.of("card", "table-cell", "table-header")) {
      assertTrue(part, FrameworkSite.names(FrameworkSite.marksOf(part, BULMA)).containsAll(clubs));
    }
  }

  @Test
  public void testEveryBarLengthHasItsWidth() throws Exception {
    final String css = css();
    for (int length = 0; length <= 100; length += 5) {
      assertTrue("" + length, Pattern.compile("\\.bar-" + length
          + "\\s*\\{\\s*--bar:\\s*" + length + "%").matcher(css).find());
      assertTrue("" + length, FrameworkSite.names(FrameworkSite.marksOf("table-cell", BULMA))
          .contains("bar-" + length));
    }
  }

  /** Same names and words as on Bootstrap, so an author finds the same looks on every site. */
  @Test
  public void testTheTableLooksAreTheOnesAuthorsKnow() throws Exception {
    for (final String look : List.of("two-sides", "large-middle", "wide-rows", "event-table")) {
      assertTrue(look, FrameworkSite.names(FrameworkSite.offered("table", BULMA)).contains(look));
      assertTrue(look, css().contains("." + look));
      assertEquals(look, words(look, BOOTSTRAP), words(look, BULMA));
    }
    final String layout = "table/acpl-framework/%s/layouts/no-headings/.content.xml";
    assertEquals(Files.readString(view(String.format(layout, BOOTSTRAP))),
        Files.readString(view(String.format(layout, BULMA))));
  }

  private static String words(final String look, final String framework) throws Exception {
    final Matcher node = Pattern.compile("<" + look + "\\s([^>]*)/>").matcher(Files.readString(view(
        "table/acpl-framework/" + framework + "/variations/table-look/.content.xml")));
    assertTrue(framework + " " + look, node.find());
    return node.group(1).replaceAll("\\s+", " ");
  }

  private static Path view(final String path) {
    return Path.of("src/content/jcr_root/apps/kestros/commons/components/content", path);
  }

  private static String css() throws Exception {
    return Files.readString(CSS).replaceAll("(?s)/\\*.*?\\*/", "");
  }

  /** What the league data makes of a club's first colour: a light one is darkened to be read. */
  private static String onLight(final String hex) {
    final int[] rgb = new int[3];
    for (int i = 0; i < 3; i++) {
      rgb[i] = Integer.parseInt(hex.substring(1 + 2 * i, 3 + 2 * i), 16);
    }
    final double light = (0.2126 * rgb[0] + 0.7152 * rgb[1] + 0.0722 * rgb[2]) / 255d;
    final double factor = light <= 0.55 ? 1 : 0.55 / light;
    return String.format("#%02x%02x%02x", (int) (rgb[0] * factor), (int) (rgb[1] * factor),
        (int) (rgb[2] * factor));
  }

  private static List<String> marks(final KestrosTable table) {
    return table.getRowElements().get(0).getCellElements().stream()
        .map(KestrosBasicComponentElement::getInlineVariations).collect(Collectors.toList());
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
