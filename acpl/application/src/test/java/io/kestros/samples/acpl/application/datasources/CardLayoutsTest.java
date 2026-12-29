package io.kestros.samples.acpl.application.datasources;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.kestros.cms.components.basic.api.content.KestrosCard;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import io.kestros.cms.componenttypes.api.services.ComponentUiFrameworkViewRetrievalService;
import io.kestros.cms.componenttypes.api.services.ComponentVariationRetrievalService;
import io.kestros.cms.uiframeworks.api.models.UiFramework;
import io.kestros.samples.acpl.application.htl.CardMarkup;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.testing.mock.sling.junit.SlingContext;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

/**
 * Every card layout of framework 0.2.12 reads the card only, so it shows the cards of any data
 * source: one with a title, text, image and button and nothing else (Child Pages, Static) as well
 * as the league's own cards, which have more texts, images and links inside (D-CMS-146, #2756).
 */
public class CardLayoutsTest {

  private static final String VERSION = "0.2.12";

  private static final String IMAGE = "/content/assets/one.jpg";

  private static final String PAGE = CardMarkup.SITE + "/one.html";

  /** Values no card field holds yet: the clubs' colours and a stat bar's widths. */
  private static final Pattern EXPRESSION = Pattern.compile("[$][{][^}]*[}]");

  private static final Pattern READS_PROPERTIES = Pattern.compile(
      "\\b(?:properties|pageProperties|inheritedPageProperties)\\s*[.\\[]\\s*'?([A-Za-z]*)");

  @Rule
  public SlingContext context = new SlingContext();

  private BaseSlingModelDataSource source;

  private final CardMarkup markup = new CardMarkup(VERSION);

  @Before
  public void setUp() throws Exception {
    final Resource resource = context.create().resource("/content/list");
    source = mock(BaseSlingModelDataSource.class);
    when(source.getResourceResolver()).thenReturn(context.resourceResolver());
    when(source.getResource()).thenReturn(resource);
    when(source.getUiFramework()).thenReturn(mock(UiFramework.class));
    when(source.getLayout(anyString())).thenReturn("default");
    when(source.getElementVariations(anyString(), anyString())).thenReturn(new ArrayList<>());
    when(source.getComponentVariationRetrievalService()).thenReturn(
        mock(ComponentVariationRetrievalService.class));
    when(source.getComponentUiFrameworkViewRetrievalService()).thenReturn(
        mock(ComponentUiFrameworkViewRetrievalService.class));
  }

  private List<String> layouts() throws Exception {
    try (Stream<Path> folders = Files.list(markup.layouts())) {
      return folders.filter(Files::isDirectory).map(folder -> folder.getFileName().toString())
          .filter(name -> !"default".equals(name)).sorted().collect(Collectors.toList());
    }
  }

  private SyntheticDetailCard plain(final String text, final String image, final String link)
      throws Exception {
    return new SyntheticDetailCard("One page", text, image, link, "Open it", source, "card",
        "card-0");
  }

  private String print(final String layout, final KestrosCard card) {
    final String html = markup.print(layout, card, Collections.emptyMap());
    assertSound(layout, html);
    return html;
  }

  /** Nothing empty, nothing dangling. */
  private static void assertSound(final String layout, final String html) {
    final String all = layout + ": " + html;
    assertFalse(all, html.contains("null"));
    assertFalse(all, html.contains("href=\"\""));
    assertFalse(all, html.contains("src=\"\""));
    assertFalse(all, Pattern.compile("<img(?![^>]* src=)").matcher(html).find());
    assertFalse(all, Pattern.compile("<a(?![^>]*( href=| aria-current=))[^>]*>").matcher(html)
        .find());
    assertFalse(all, Pattern.compile("<(a|p|h\\d|b|li|figcaption)\\b[^>]*>\\s*</\\1>").matcher(html)
        .find());
    assertFalse(all, html.contains("style=\"\""));
  }

  private static int count(final String html, final String part) {
    return html.split(Pattern.quote(part), -1).length - 1;
  }

  @Test
  public void testEveryLayoutShowsAPlainCard() throws Exception {
    assertFalse(layouts().isEmpty());
    for (final String layout : layouts()) {
      final String html = print(layout, plain("What it is about.", IMAGE, PAGE));
      final String all = layout + ": " + html;
      assertTrue(all, html.contains("One page"));
      assertEquals(all, 1, count(html, "What it is about."));
      assertEquals(all, 1, count(html, "src=\"" + IMAGE + "\""));
      assertTrue(all, html.contains("Open it"));
      assertTrue(all, html.contains("href=\"" + PAGE + "\""));
    }
  }

  @Test
  public void testAPlainCardShowsNothingOfAMatchOrAClub() throws Exception {
    for (final String layout : layouts()) {
      final String text = print(layout, plain("What it is about.", IMAGE, PAGE))
          .replaceAll("<[^>]*>", " ").replaceAll("\\s+", " ").trim();
      final String rest = text.replace("One page", "").replace("What it is about.", "")
          .replace("Open it", "").replace("Home", "").trim();
      assertEquals(layout + ": " + text, "", rest);
    }
  }

  @Test
  public void testEveryLayoutShowsACardWithATitleOnly() throws Exception {
    for (final String layout : layouts()) {
      final String html = print(layout, plain(null, null, null));
      final String all = layout + ": " + html;
      assertTrue(all, html.contains("One page"));
      assertFalse(all, html.contains("<img"));
      assertFalse(all, html.contains("btn") || html.contains("role=\"button\""));
      assertFalse(all, html.contains("border-top") || html.contains("card-footer"));
    }
  }

  @Test
  public void testEveryLayoutShowsACardWithoutALink() throws Exception {
    for (final String layout : layouts()) {
      final String html = print(layout, plain("What it is about.", IMAGE, null));
      assertTrue(layout + ": " + html, html.contains("One page"));
      assertTrue(layout + ": " + html, html.contains(IMAGE));
    }
  }

  private Map<String, String> match(final String score) {
    final Map<String, String> match = new HashMap<>();
    match.put("homeSlug", "harborside");
    match.put("homeShort", "HAR");
    match.put("homeName", "Harborside");
    match.put("homeRec", "9-2-1");
    match.put("homePos", "1st");
    match.put("awaySlug", "oakvale");
    match.put("awayShort", "OAK");
    match.put("awayName", "Oakvale");
    match.put("awayRec", "5-5-2");
    match.put("awayPos", "4th");
    match.put("href", CardMarkup.SITE + "/matches/1.html");
    match.put("previewHref", CardMarkup.SITE + "/stories/1.html");
    match.put("base", CardMarkup.SITE);
    match.put("time", "15:00");
    match.put("date", "Sat 14 March");
    match.put("kickoff", "15:00");
    match.put("venue", "Harbor Park");
    match.put("referee", "J. Pell");
    match.put("score", score);
    return match;
  }

  private static void assertHas(final String html, final String... parts) {
    for (final String part : parts) {
      assertTrue(part + " is missing in " + html, html.contains(part));
    }
  }

  private static final String HOME_LINK = "href=\"" + CardMarkup.SITE + "/teams/harborside.html\"";

  private static final String AWAY_LINK = "href=\"" + CardMarkup.SITE + "/teams/oakvale.html\"";

  @Test
  public void testMatchRows() throws Exception {
    for (final String layout : Arrays.asList("result-row", "fixture-row")) {
      final String html = print(layout, new SyntheticMatchCard(layout, CardMarkup.SITE, PAGE,
          "harborside", "HAR", "Harborside", "oakvale", "OAK", "Oakvale", "2-1", source, "card",
          "m"));
      assertHas(html, "crests/harborside.svg", "crests/oakvale.svg", ">HAR<", ">OAK<", ">2-1<",
          HOME_LINK, AWAY_LINK, "href=\"" + PAGE + "\"");
      assertFalse(html, html.contains("Harborside"));
      assertTrue(html, html.indexOf("HAR") < html.indexOf("2-1")
          && html.indexOf("2-1") < html.indexOf("OAK"));
    }
  }

  @Test
  public void testMatchweeks() throws Exception {
    final String results = print("results-group", new SyntheticMatchweekGroup("results-group",
        "Matchweek 3", CardMarkup.SITE, "", Arrays.asList(match("2-1"), match("0-0")), source,
        "card", "g"));
    assertEquals(results, 2, count(results, "class=\"result-row result-row-full"));
    assertHas(results, "Matchweek 3", ">Harborside<", ">HAR<", ">9-2-1<", ">2-1<", ">0-0<",
        ">Sat 14 March<", ">Report<", HOME_LINK, AWAY_LINK);
    assertFalse(results, results.contains("Harborside 2-1 Oakvale"));

    final String fixtures = print("fixtures-group", new SyntheticMatchweekGroup("fixtures-group",
        "Matchweek 4", CardMarkup.SITE, "", Collections.singletonList(match("")), source, "card",
        "g"));
    assertEquals(fixtures, 1, count(fixtures, "class=\"fixture-row fixture-row-full"));
    assertHas(fixtures, "Matchweek 4", ">Harborside<", ">5-5-2<", ">vs<", ">15:00<", ">KO<",
        ">Preview<", HOME_LINK, AWAY_LINK);
  }

  @Test
  public void testMatchHeaderAndPreview() throws Exception {
    final String header = print("match-header", new SyntheticMatchHeaderCard("harborside",
        "Harborside", "oakvale", "Oakvale", "2 – 1", "Matchweek 3", CardMarkup.SITE, source,
        "card", "h").withReportHref(PAGE));
    assertHas(header, "<span>Harborside 2 – 1 Oakvale</span>", ">Harborside<", ">Oakvale<",
        ">2 – 1<", ">Matchweek 3<", "← All results", "Read the report →", HOME_LINK, AWAY_LINK,
        "href=\"" + CardMarkup.SITE + "/results.html\"");

    final String preview = print("match-preview-info",
        new SyntheticMatchPreviewCard(match(""), source, "card", "p"));
    assertHas(preview, "Harborside vs Oakvale", ">1st<", ">4th<", "in the table", "VS", ">15:00<",
        "Sat 14 March · Harbor Park", "Referee: ", ">J. Pell<", "Read the match preview →",
        HOME_LINK, AWAY_LINK);
  }

  @Test
  public void testGoalsAreOnTheirClubsSide() throws Exception {
    final String home = print("goal-row", new SyntheticGoalCard("23", "A. Reid", PAGE,
        "harborside", "B. Cole", CardMarkup.SITE, "home", source, "card", "g"));
    assertHas(home, ">23'<", ">A. Reid<", "(assist: B. Cole)", "crests/harborside.svg");
    assertFalse(home, home.contains("flex-row-reverse"));
    final String away = print("goal-row", new SyntheticGoalCard("70", "C. Dunn", PAGE, "oakvale",
        "", CardMarkup.SITE, "away", source, "card", "g").withPortrait(IMAGE));
    assertHas(away, "flex-row-reverse text-end", IMAGE, "crests/oakvale.svg");
    assertFalse(away, away.contains("assist"));
  }

  @Test
  public void testMatchStats() throws Exception {
    final Map<String, Object> properties = new HashMap<>();
    properties.put("homePct", "63");
    properties.put("awayPct", "37");
    final KestrosCard bar =
        new SyntheticStatBarCard("Shots", "12", "7", "63", "37", source, "card", "s");
    final String noColour = markup.print("stat-bar", bar, properties);
    assertSound("stat-bar", noColour);
    assertHas(noColour, ">12<", ">Shots<", ">7<", "width: 63%", "width: 37%");
    assertFalse(noColour, noColour.contains("-color"));
    properties.put("homeColor", "#112233");
    properties.put("awayColor", "#445566");
    assertHas(markup.print("stat-bar", bar, properties),
        "style=\"--home-color: #112233; --away-color: #445566\"");

    assertHas(print("stat-legend",
        new SyntheticStatLegendCard("Harborside", "Oakvale", source, "card", "l")),
        ">Harborside<", ">Oakvale<");
  }

  @Test
  public void testClubAndPlayerCards() throws Exception {
    assertHas(print("club-card", new SyntheticClubCard("harborside", "Harborside", "Port City",
        "Harbor Park", "D. Lane", "1st", "9-2-1", CardMarkup.SITE, PAGE, source, "card", "c")),
        ">Harborside<", ">Port City<", ">1st<", ">9-2-1<", ">Harbor Park<", "Manager: ",
        ">D. Lane<", "Club page →", "href=\"" + PAGE + "\"");
    assertHas(print("team-header", new SyntheticTeamHeaderCard("harborside", "Harborside",
        "Premier · 1st", "Harbor Park · est. 1901", CardMarkup.SITE, source, "card", "t")
        .withLeague("Premier", "1st")), ">Harborside<", ">Premier<", ">1st<",
        "Harbor Park · est. 1901", "/results.html?club=harborside",
        "/schedule.html?club=harborside", ">Clubs<");
    assertHas(print("player-header", new SyntheticPlayerHeaderCard("A. Reid", "Harborside", PAGE,
        "9", "FWD", "27 years", IMAGE, CardMarkup.SITE, source, "card", "p")), ">A. Reid<",
        ">Harborside<", ">9<", ">FWD<", "27 years", IMAGE, ">Clubs<");
    assertHas(print("scorer-row",
        new SyntheticScorerCard("A. Reid", "14", PAGE, source, "card", "s")), ">A. Reid<",
        ">14<", "href=\"" + PAGE + "\"");
    assertHas(print("next-fixture", new SyntheticFixtureCard("oakvale", "Oakvale", "Sat · 15:00",
        CardMarkup.SITE, PAGE, source, "card", "f")), ">Oakvale<", "Sat · 15:00", AWAY_LINK,
        "href=\"" + PAGE + "\"");
  }

  @Test
  public void testFormBadges() throws Exception {
    final Map<String, String> colours = new HashMap<>();
    colours.put("W", "bg-success");
    colours.put("D", "bg-warning");
    colours.put("L", "bg-danger");
    for (final Map.Entry<String, String> one : colours.entrySet()) {
      final String html = print("form-badge", new SyntheticFormCard(one.getKey(), one.getValue(),
          "2-1 v Oakvale", source, "card", "f"));
      assertHas(html, "badge " + one.getValue(), "title=\"2-1 v Oakvale\"", ">" + one.getKey()
          + "<");
    }
  }

  @Test
  public void testStories() throws Exception {
    for (final String layout : Arrays.asList("featured-story", "story-card", "story-hero",
        "story-lead", "story-row")) {
      final String html = print(layout, new SyntheticStoryCard("Late winner", "It was close.",
          IMAGE, PAGE, "Match report", "By J. Pell", source, "card", "s"));
      assertHas(html, "Late winner", ">Match report<", ">By J. Pell<", IMAGE,
          "href=\"" + PAGE + "\"");
    }
  }

  @Test
  public void testLayoutsReadTheirModelOnly() throws Exception {
    final Map<String, TreeSet<String>> reads = new HashMap<>();
    for (final String version : Arrays.asList("0.1.4", VERSION)) {
      final Path components = Paths.get("src/content/jcr_root/apps/kestros/commons/components");
      try (Stream<Path> files = Files.walk(components)) {
        for (final Path file : files.filter(path -> path.toString().endsWith(".html")
            && path.toString().contains("/acpl-framework/" + version + "/"))
            .collect(Collectors.toList())) {
          final Matcher expression = EXPRESSION.matcher(
              new String(Files.readAllBytes(file), StandardCharsets.UTF_8));
          while (expression.find()) {
            final Matcher read = READS_PROPERTIES.matcher(expression.group());
            while (read.find()) {
              reads.computeIfAbsent(version + " " + file.getParent().getFileName(),
                  key -> new TreeSet<>()).add(read.group(1));
            }
          }
        }
      }
    }
    final Map<String, TreeSet<String>> allowed = new HashMap<>();
    allowed.put("0.2.12 player-header", new TreeSet<>(Collections.singleton("clubColor")));
    allowed.put("0.2.12 team-header", new TreeSet<>(Collections.singleton("color")));
    allowed.put("0.2.12 stat-bar", new TreeSet<>(
        Arrays.asList("homeColor", "awayColor", "homePct", "awayPct")));
    assertEquals(allowed, reads);
  }
}
