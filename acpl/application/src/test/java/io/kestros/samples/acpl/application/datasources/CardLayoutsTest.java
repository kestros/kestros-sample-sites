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
import java.util.TreeMap;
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
 * Every card layout of framework 0.3.0 reads the card only, so it shows the cards of any data
 * source: one with a title, text, image and button and nothing else (Child Pages, Static) as well
 * as the league's own cards, which have more texts, images and links inside (D-CMS-146, #2756).
 */
public class CardLayoutsTest {

  private static final String VERSION = "0.3.0";

  private static final String IMAGE = "/content/assets/one.jpg";

  private static final String PAGE = CardMarkup.SITE + "/one.html";

  /** The one layout whose title is a name next to a crest, not a heading of the page. */
  private static final String NAME_ONLY = "logo";

  /** The layout that has shipped with a fixed heading level since the first framework version. */
  private static final String FIXED_LEVEL = "default";

  /** What a small layout leaves out of a card; every other one shows all of it (#2756). */
  private static final Map<String, List<String>> LEFT_OUT = new HashMap<>();

  static {
    LEFT_OUT.put("figure", Arrays.asList("image", "link", "button"));
    LEFT_OUT.put("image-card-compact", Arrays.asList("text", "button"));
    LEFT_OUT.put("logo", Arrays.asList("text", "button"));
    LEFT_OUT.put("overlay", Arrays.asList("button"));
    LEFT_OUT.put("row", Arrays.asList("button"));
  }

  /** Layouts that show a story with its text and its button. */
  private static final List<String> OF_STORIES =
      Arrays.asList("featured", "headline", "hero", "image-card", "side-image");

  private static final Pattern EXPRESSION = Pattern.compile("[$][{][^}]*[}]");

  /** Everything a view can reach past its model with, and the name it asks for, if any. */
  private static final Pattern PAST_THE_MODEL = Pattern.compile(
      "\\b(?:properties|pageProperties|inheritedPageProperties|valueMap|resourceType)\\b"
          + "|\\.(?:getChild|child)\\b"
          + "|\\.name\\s*[!=]=\\s*'([^']*)'|'([^']*)'\\s*[!=]=\\s*\\w+\\.name\\b");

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
    onFramework(VERSION);
  }

  /** The framework version of the site the cards are on. */
  private void onFramework(final String version) throws Exception {
    final ComponentUiFrameworkViewRetrievalService views = FrameworkSite.views(context, version);
    when(source.getComponentUiFrameworkViewRetrievalService()).thenReturn(views);
  }

  private List<String> layouts() throws Exception {
    try (Stream<Path> folders = Files.list(markup.layouts())) {
      return folders.filter(Files::isDirectory).map(folder -> folder.getFileName().toString())
          .sorted().collect(Collectors.toList());
    }
  }

  private SyntheticDetailCard plain(final String text, final String image, final String link)
      throws Exception {
    return new SyntheticDetailCard("One page", text, image, link, "Open it", source, "card",
        "card-0");
  }

  private String print(final String layout, final KestrosCard card) {
    final String html = markup.print(layout, card);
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
    assertTrue(layouts().containsAll(LEFT_OUT.keySet()));
    for (final String layout : layouts()) {
      final String html = print(layout, plain("What it is about.", IMAGE, PAGE));
      final String all = layout + ": " + html;
      assertTrue(all, html.contains("One page"));
      assertEquals(all, shows(layout, "text"), count(html, "What it is about."));
      assertEquals(all, shows(layout, "image"), count(html, "src=\"" + IMAGE + "\""));
      assertEquals(all, shows(layout, "button"), count(html, "Open it"));
      assertEquals(all, shows(layout, "link") == 1, html.contains("href=\"" + PAGE + "\""));
    }
  }

  private static int shows(final String layout, final String part) {
    return LEFT_OUT.getOrDefault(layout, Collections.emptyList()).contains(part) ? 0 : 1;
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
      assertEquals(layout + ": " + html, shows(layout, "image") == 1, html.contains(IMAGE));
      assertFalse(layout + ": " + html, html.contains("<a"));
    }
  }

  private static void assertHas(final String html, final String... parts) {
    for (final String part : parts) {
      assertTrue(part + " is missing in " + html, html.contains(part));
    }
  }

  /** The heading level is the one set on the list, in every layout that has a heading. */
  @Test
  public void testEveryHeadingHasTheLevelOfTheCard() throws Exception {
    for (final String level : Arrays.asList("h1", "h4")) {
      settings("headingType", level);
      for (final String layout : layouts()) {
        final String html = print(layout, plain("What it is about.", IMAGE, PAGE));
        final Matcher heading = Pattern.compile("<(h\\d)\\b").matcher(html);
        if (NAME_ONLY.equals(layout)) {
          assertFalse(layout + ": " + html, heading.find());
        } else {
          assertTrue(layout + ": " + html, heading.find());
          assertEquals(layout, FIXED_LEVEL.equals(layout) ? "h5" : level, heading.group(1));
          assertFalse(layout + ": " + html, heading.find());
        }
      }
    }
  }

  /** What the author set on the list. */
  private void settings(final Object... settings) {
    final Resource list = context.create().resource("/content/list-" + System.nanoTime(), settings);
    when(source.getResource()).thenReturn(list);
  }

  private SyntheticTeamHeaderCard team(final String slug) throws Exception {
    return new SyntheticTeamHeaderCard(slug, "Harborside", "Premier — 1st",
        "Harbor Park · est. 1901", CardMarkup.SITE, source, "card", "t")
        .withColor("#112233");
  }

  private SyntheticPlayerHeaderCard player(final String position, final String portrait)
      throws Exception {
    return new SyntheticPlayerHeaderCard("A. Reid", "Harborside",
        CardMarkup.SITE + "/teams/harborside.html", "#9", position, "27 years", portrait,
        CardMarkup.SITE, source, "card", "p");
  }

  private SyntheticClubCard club() throws Exception {
    return new SyntheticClubCard("harborside", "Harborside", "Port City", "Harbor Park", "D. Lane",
        "1st", "9-2-1", CardMarkup.SITE, PAGE, source, "card", "c");
  }

  @Test
  public void testClubCard() throws Exception {
    settings("cardLayout", "side-image");
    final String html = print("side-image", club());
    assertHas(html, ">Harborside</h3>",
        ">Port City · 1st (9-2-1) · Harbor Park · Manager: D. Lane</p>", ">Club page</a>",
        "href=\"" + PAGE + "\"", "alt=\"Harborside crest\"");
  }

  @Test
  public void testTeamHeader() throws Exception {
    settings("cardLayout", "banner-header");
    final String html = print("banner-header", team("harborside"));
    assertHas(html, ">Harborside</h3>", ">Premier — 1st · Harbor Park · est. 1901</p>",
        "href=\"" + CardMarkup.SITE + "/results.html?club=harborside\" role=\"button\">All results"
            + " →</a>",
        "href=\"" + CardMarkup.SITE + "/schedule.html?club=harborside\" role=\"button\">Fixtures"
            + " →</a>", "alt=\"Harborside crest\"");
    assertFalse(html, html.contains("style="));
  }

  /**
   * A card says the same in every layout: the club's place and the player's number and position are
   * the first words of its text, never a part of their own (#2756, "Card labels").
   */
  @Test
  public void testACardSaysTheSameInEveryLayout() throws Exception {
    for (final String version : Arrays.asList(VERSION, "0.2.11", "0.0.1")) {
      onFramework(version);
      settings();
      assertWhole();
      for (final String layout : Arrays.asList("banner-header", "profile-header", "side-image",
          "horizontal", "default")) {
        settings("cardLayout", layout);
        assertWhole();
      }
    }
  }

  /** Beside the image a card says all it has. */
  @Test
  public void testTheImageAtTheSideLeavesNothingOut() throws Exception {
    settings("cardLayout", "side-image");
    assertHas(print("side-image", story()), ">Late winner</",
        ">Match report · By J. Pell · It was close.</", "href=\"" + PAGE + "\"");
    assertHas(print("side-image", club()), ">Harborside</", ">Club page</");
  }

  private void assertWhole() throws Exception {
    assertWhole(team("harborside"), "Premier — 1st · Harbor Park · est. 1901");
    assertWhole(player("FWD", IMAGE), "#9 · FWD · 27 years");
    assertWhole(club(), "Port City · 1st (9-2-1) · Harbor Park · Manager: D. Lane");
    assertWhole(story(), "Match report · By J. Pell · It was close.");
  }

  private static void assertWhole(final KestrosCard card, final String text) {
    assertEquals(text, card.getDescription());
    assertEquals(Arrays.asList("titleElement", "imageElement", "buttonGroupElement"), names(card));
  }

  /**
   * The original site picks no layout: on its framework each league card is drawn in the layout of
   * its own kind, as it shipped. A layout the author picks wins, and a framework without those
   * layouts draws the card in the list's.
   */
  @Test
  public void testTheOriginalSiteKeepsItsOwnLayouts() throws Exception {
    settings();
    onFramework("0.2.11");
    assertEquals("team-header", team("harborside").getLayout());
    assertEquals("player-header", player("FWD", IMAGE).getLayout());
    assertEquals("club-card", club().getLayout());
    assertEquals("story-card", story().getLayout());
    settings("cardLayout", "default");
    assertEquals("default", team("harborside").getLayout());
    assertEquals("default", story().getLayout());
    settings();
    onFramework(VERSION);
    assertEquals("default", team("harborside").getLayout());
    assertEquals("default", player("FWD", IMAGE).getLayout());
    assertEquals("default", club().getLayout());
    assertEquals("default", story().getLayout());
  }

  private static List<String> names(final KestrosCard card) {
    return card.getChildElements().stream().map(element -> element.getForcedResourceName())
        .collect(Collectors.toList());
  }

  @Test
  public void testPlayerHeader() throws Exception {
    settings("cardLayout", "profile-header");
    final String html = print("profile-header", player("FWD", IMAGE));
    assertHas(html, ">A. Reid</h3>", ">Harborside</a>", ">#9 · FWD · 27 years</", IMAGE);
    assertFalse(html, html.contains("style="));

    final String bare = print("profile-header", player("", null));
    assertHas(bare, ">#9 · 27 years</");
    assertFalse("no portrait, no image", bare.contains("<img"));
  }

  /** Same rule as the trail: a club without a page is named, and links nowhere (#2756). */
  @Test
  public void testPlayerHeaderOfAClubWithoutAPage() throws Exception {
    for (final String look : Arrays.asList("profile-header", "side-image", "banner-header")) {
      settings("cardLayout", look);
      final SyntheticPlayerHeaderCard card = new SyntheticPlayerHeaderCard("A. Reid",
          "Harborside", "", "#9", "FWD", "27 years", IMAGE, CardMarkup.SITE, source, "card", "p");
      assertEquals(null, card.getButtonGroupElement());
      assertTrue(card.getDescription(), card.getDescription().startsWith("Harborside · "));
      final String html = print(look, card);
      assertHas(html, "Harborside · ", "27 years");
      assertFalse(html, html.contains("<a"));
    }
  }

  @Test
  public void testScorerAndNextFixture() throws Exception {
    final String scorer = print("row",
        new SyntheticScorerCard("A. Reid", "14", PAGE, source, "card", "s"));
    assertHas(scorer, ">A. Reid</a>", ">14 goals<", "href=\"" + PAGE + "\"");
    final String fixture = print("side-image", new SyntheticFixtureCard("oakvale", "Oakvale",
        "Sat · 15:00", CardMarkup.SITE, PAGE, source, "card", "f"));
    assertHas(fixture, ">Oakvale<", "Sat · 15:00", "alt=\"Oakvale crest\"",
        "href=\"" + PAGE + "\" role=\"button\">Match preview →</a>");
  }

  /** The button's link is to the match, so it is not the link of a club that has none (#2756). */
  @Test
  public void testAnOpponentWithoutAPageIsPlainText() throws Exception {
    final String html = print("side-image", new SyntheticFixtureCard("", "Oakvale", "Sat · 15:00",
        CardMarkup.SITE, PAGE, source, "card", "f"));
    assertHas(html, ">Oakvale</h3>");
    assertEquals(html, 1, count(html, "<a "));
    assertHas(html, "href=\"" + PAGE + "\" role=\"button\">Match preview →</a>");
  }

  /** A story in a club's or a player's header still says its category and byline. */
  @Test
  public void testAStoryUnderATeamOrPlayerHeader() throws Exception {
    for (final String layout : Arrays.asList("banner-header", "profile-header")) {
      assertHas(print(layout, story()), ">Late winner</h3>",
          ">Match report · By J. Pell · It was close.</p>", IMAGE, "href=\"" + PAGE + "\"");
    }
  }

  private SyntheticStoryCard story() throws Exception {
    return new SyntheticStoryCard("Late winner", "It was close.", IMAGE, PAGE, "Match report",
        "By J. Pell", source, "card", "s");
  }

  /** Nothing is known of the club but its name: no crest that is not there, no broken address. */
  @Test
  public void testAClubWithoutASlug() throws Exception {
    settings("cardLayout", "banner-header");
    for (final KestrosCard card : Arrays.asList(team(""), new SyntheticFixtureCard("",
        "Harborside", "Sat · 15:00", CardMarkup.SITE, PAGE, source, "card", "f"),
        new SyntheticClubCard("", "Harborside", "", "", "", "", "", CardMarkup.SITE, "", source,
            "card", "c"))) {
      assertEquals(null, card.getImageElement());
      for (final String layout : layouts()) {
        final String html = print(layout, card);
        assertHas(html, "Harborside");
        assertFalse(html, html.contains("/.svg") || html.contains("/.html")
            || html.contains("club=\""));
      }
    }
  }

  @Test
  public void testStories() throws Exception {
    for (final String layout : OF_STORIES) {
      assertHas(print(layout, story()), "Late winner",
          ">Match report · By J. Pell · It was close.</p>", IMAGE, "href=\"" + PAGE + "\"",
          ">Read story →</a>");
    }
  }

  /** A view that asks for a value only one of our own sources can give shows nothing for the others. */
  @Test
  public void testLayoutsReadTheirModelOnly() throws Exception {
    assertEquals(Collections.emptyMap(), readsOf(VERSION));
  }

  private static Map<String, TreeSet<String>> readsOf(final String version) throws Exception {
    final Map<String, TreeSet<String>> reads = new TreeMap<>();
    try (Stream<Path> files = Files.walk(Paths.get("src/content/jcr_root/apps/kestros"))) {
      final List<Path> views = files.filter(path -> path.toString().endsWith(".html")
          && path.toString().contains("/acpl-framework/" + version + "/"))
          .collect(Collectors.toList());
      assertTrue(version, views.size() > 20);
      for (final Path view : views) {
        reads(new String(Files.readAllBytes(view), StandardCharsets.UTF_8)).forEach(
            read -> reads.computeIfAbsent(view.getParent().getFileName().toString(),
                key -> new TreeSet<>()).add(read));
      }
    }
    return reads;
  }

  /** What the views of a version read besides their model. */
  private static List<String> reads(final String html) {
    final List<String> reads = new ArrayList<>();
    final Matcher expression = EXPRESSION.matcher(html);
    while (expression.find()) {
      final Matcher read = PAST_THE_MODEL.matcher(expression.group());
      while (read.find()) {
        reads.add(read.group(1) != null ? read.group(1)
            : read.group(2) != null ? read.group(2) : read.group());
      }
    }
    return reads;
  }

  /** The check above sees every way a view has reached past its model so far. */
  @Test
  public void testTheCheckSeesWhatItShould() {
    assertEquals(Arrays.asList("properties", "homeShortElement", "minuteElement", "valueMap",
        "resourceType", ".getChild"), reads("${properties.color} ${child.name == 'homeShortElement'}"
        + "${'minuteElement' == item.name} ${child.valueMap.x} ${child.resourceType == 'a'}"
        + "${resource.getChild['x']} ${card.description}"));
  }
}
