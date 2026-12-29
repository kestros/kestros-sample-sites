package io.kestros.samples.acpl.application.datasources;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.content.KestrosButton;
import io.kestros.cms.components.basic.api.content.KestrosImage;
import io.kestros.cms.components.basic.api.content.KestrosLink;
import io.kestros.cms.components.basic.api.content.KestrosText;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import io.kestros.cms.componenttypes.api.exceptions.ComponentVariationRetrievalException;
import io.kestros.cms.componenttypes.api.models.ComponentUiFrameworkView;
import io.kestros.cms.componenttypes.api.models.ComponentVariation;
import io.kestros.cms.componenttypes.api.services.ComponentUiFrameworkViewRetrievalService;
import io.kestros.cms.componenttypes.api.services.ComponentVariationRetrievalService;
import io.kestros.cms.uiframeworks.api.models.UiFramework;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.testing.mock.sling.junit.SlingContext;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

/**
 * The league's table cells and story cards are made of basic elements only, so a view that knows
 * nothing about the league can render them (D-CMS-146).
 */
public class LeagueTableCellsTest {

  private static final String SITE = "/content/sites/acpl";

  @Rule
  public SlingContext context = new SlingContext();

  private BaseSlingModelDataSource dataSource;

  @Before
  public void setUp() throws Exception {
    final Resource resource = context.create().resource(SITE + "/jcr:content/main/table");
    dataSource = mock(BaseSlingModelDataSource.class);
    when(dataSource.getResourceResolver()).thenReturn(context.resourceResolver());
    when(dataSource.getResource()).thenReturn(resource);
    when(dataSource.getUiFramework()).thenReturn(mock(UiFramework.class));
    when(dataSource.getLayout(anyString())).thenReturn("default");
    when(dataSource.getElementVariations(anyString(), anyString())).thenReturn(new ArrayList<>());
    when(dataSource.getComponentVariationRetrievalService()).thenReturn(
        mock(ComponentVariationRetrievalService.class));
    when(dataSource.getComponentUiFrameworkViewRetrievalService()).thenReturn(
        mock(ComponentUiFrameworkViewRetrievalService.class));
  }

  @Test
  public void testClubCellIsACrestThenTheClubLink() throws Exception {
    final List<KestrosBasicComponentElement> content = LeagueTableCells.club("riverside",
        "Riverside Town", SITE, false, dataSource, "c").getCellContentElements();

    assertEquals(2, content.size());
    final KestrosImage crest = (KestrosImage) content.get(0);
    final KestrosLink link = (KestrosLink) content.get(1);
    assertEquals("/content/assets/acpl/crests/riverside.svg", crest.getImagePath());
    assertEquals("Riverside Town crest", crest.getAltText());
    assertEquals("Riverside Town", link.getText());
    assertEquals(SITE + "/teams/riverside.html", link.getHref());
  }

  @Test
  public void testClubCellCanPutTheCrestLast() throws Exception {
    final List<KestrosBasicComponentElement> content = LeagueTableCells.club("riverside", "RIV",
        "Riverside Town", null, SITE, true, dataSource, "c").getCellContentElements();

    assertEquals("RIV", ((KestrosLink) content.get(0)).getText());
    assertEquals("Riverside Town crest", ((KestrosImage) content.get(1)).getAltText());
  }

  @Test
  public void testMissingPartsAreLeftOut() throws Exception {
    assertEquals("no club at all", List.of(), LeagueTableCells.club(null, null, SITE, false,
        dataSource, "c").getCellContentElements());
    final List<KestrosBasicComponentElement> nameOnly = LeagueTableCells.club("", "Riverside Town",
        "Riverside Town", "(1-0-0)", SITE, true, dataSource, "c").getCellContentElements();
    assertEquals("record, then the name with nothing to link to", 2, nameOnly.size());
    assertEquals("(1-0-0)", ((KestrosText) nameOnly.get(0)).getText());
    assertEquals("Riverside Town", ((KestrosText) nameOnly.get(1)).getText());
    assertEquals("no picture", List.of(), LeagueTableCells.image(null, "Jo Reed", "/jo.html",
        dataSource, "c").getCellContentElements());
    assertEquals("no text", List.of(), LeagueTableCells.link(null, null, null, dataSource, "c")
        .getCellContentElements());
  }

  @Test
  public void testLinkCellHasALineUnderItOnlyWhenThereIsOne() throws Exception {
    final List<KestrosBasicComponentElement> fixture = LeagueTableCells.link("vs",
        SITE + "/matches/1.html", "14:00", dataSource, "c").getCellContentElements();
    assertEquals(2, fixture.size());
    assertEquals("14:00", ((KestrosText) fixture.get(1)).getText());

    assertEquals("a result has no line under the score", 1, LeagueTableCells.link("2 – 1",
        SITE + "/matches/1.html", null, dataSource, "c").getCellContentElements().size());
  }

  /** A link that says what it is for is nothing without a page to go to (#2756). */
  @Test
  public void testALabelledLinkWithoutAPageIsLeftOut() throws Exception {
    for (final String none : new String[] {null, "", " "}) {
      assertEquals(List.of(), LeagueTableCells.labelledLink("Preview", none,
          "Preview Riverside Town v Albion FC", dataSource, "c").getCellContentElements());
    }
  }

  @Test
  public void testMatchTableHeadings() {
    assertArrayEquals(new String[] {"Home", "Kick-off", "Away"},
        MatchTableDataSource.headingsFor(true, false));
    assertArrayEquals(new String[] {"Home", "Score", "Away"},
        MatchTableDataSource.headingsFor(false, false));
    assertArrayEquals("full results keep the three columns", new String[] {"Home", "Score", "Away"},
        MatchTableDataSource.headingsFor(false, true));
    assertArrayEquals(new String[] {"Home", "", "Away", "Kick-off", "Preview"},
        MatchTableDataSource.headingsFor(true, true));
  }

  @Test
  public void testMatchesOfAMatchweek() {
    final List<Map<String, String>> latest = List.of(Map.of("href", "/17"));
    final List<Map<String, String>> older = List.of(Map.of("href", "/1"));
    final List<Map<String, Object>> weeks = List.of(
        Map.of("matchweek", "Matchweek 17", "matches", latest),
        Map.of("matchweek", "Matchweek 1", "matches", older));

    assertEquals("blank is the first group", latest, MatchTableDataSource.matchesOf(weeks, ""));
    assertEquals("1 is not 17", older, MatchTableDataSource.matchesOf(weeks, " 1 "));
    assertEquals(List.of(), MatchTableDataSource.matchesOf(weeks, "40"));
    assertEquals(List.of(), MatchTableDataSource.matchesOf(List.of(), ""));
  }

  @Test
  public void testClubCellPutsTheRecordBesideTheName() throws Exception {
    final List<KestrosBasicComponentElement> home = LeagueTableCells.club("riverside",
        "Riverside Town", "Riverside Town", "(10-2-5)", SITE, false, dataSource, "c")
        .getCellContentElements();
    assertEquals("Riverside Town", ((KestrosLink) home.get(1)).getText());
    assertEquals("(10-2-5)", ((KestrosText) home.get(2)).getText());

    final List<KestrosBasicComponentElement> away = LeagueTableCells.club("riverside",
        "Riverside Town", "Riverside Town", "(10-2-5)", SITE, true, dataSource, "c")
        .getCellContentElements();
    assertEquals("(10-2-5)", ((KestrosText) away.get(0)).getText());
    assertEquals("Riverside Town", ((KestrosLink) away.get(1)).getText());
    assertEquals("Riverside Town crest", ((KestrosImage) away.get(2)).getAltText());

    assertEquals("a blank record adds nothing", 2, LeagueTableCells.club("riverside",
        "Riverside Town", "Riverside Town", "", SITE, false, dataSource, "c")
        .getCellContentElements().size());
  }

  @Test
  public void testLinesCell() throws Exception {
    final List<KestrosBasicComponentElement> lines =
        LeagueTableCells.lines("14:00", "KO", dataSource, "c").getCellContentElements();
    assertEquals("14:00", ((KestrosText) lines.get(0)).getText());
    assertEquals("KO", ((KestrosText) lines.get(1)).getText());
  }

  @Test
  public void testMarkedRowGetsTheVariationTheSiteOffers() throws Exception {
    final ComponentVariation top = mock(ComponentVariation.class);
    when(top.getName()).thenReturn("league-qualify");
    when(top.isInlineVariation()).thenReturn(true);
    final ComponentUiFrameworkView view = mock(ComponentUiFrameworkView.class);
    when(view.getPath()).thenReturn("/apps/table-row/acpl-framework/0.1.4");
    when(dataSource.getComponentUiFrameworkViewRetrievalService()
        .getResolvedComponentUiFrameworkView(anyString(), any(), any())).thenReturn(view);
    final ComponentVariationRetrievalService variations =
        dataSource.getComponentVariationRetrievalService();
    doThrow(new ComponentVariationRetrievalException("booking-red", "not there")).when(variations)
        .getComponentVariation(anyString(), any());
    doReturn(top).when(variations).getComponentVariation(
        eq("/apps/table-row/acpl-framework/0.1.4/marks/league-qualify"), any());

    assertEquals("league-qualify", row("league-qualify").getInlineVariations());
    assertEquals("", row("booking-red").getInlineVariations());
    assertEquals("", row(null).getInlineVariations());
  }

  @Test
  public void testPreviewLinkSaysWhichMatch() throws Exception {
    final KestrosLink link = (KestrosLink) LeagueTableCells.labelledLink("Preview",
        SITE + "/matches/1.html", "Preview A v B", dataSource, "c").getCellContentElements().get(0);

    assertEquals("Preview", link.getText());
    assertEquals("Preview A v B", link.getAriaLabel());
  }

  private SyntheticTableRow row(final String mark) throws Exception {
    return new SyntheticTableRow(new ArrayList<>(), dataSource, "tableRow", "r", mark);
  }

  private SyntheticStoryCard story(final String category, final String byline) throws Exception {
    return new SyntheticStoryCard("Title", "Excerpt", "/content/assets/acpl/story-1.jpg",
        SITE + "/stories/a.html", category, byline, dataSource, "card", "story");
  }

  @Test
  public void testStoryCardTakesTheLayoutTheAuthorChose() throws Exception {
    when(dataSource.getLayout("card")).thenReturn("hero");
    assertEquals("hero", story("News", "By A").getLayout());
  }

  @Test
  public void testStoryCardButtons() throws Exception {
    final SyntheticStoryCard one = story("News", "By A").withSecondButton("Match stats", "");
    assertEquals("a blank target adds no second button", 1,
        one.getButtonGroupElement().getButtonsElements().size());

    final List<KestrosButton> two = story("News", "By A")
        .withSecondButton("Match stats", SITE + "/matches/1.html")
        .getButtonGroupElement().getButtonsElements();
    assertEquals(2, two.size());
    assertEquals("Match stats", two.get(1).getText());
    assertEquals(SITE + "/matches/1.html", two.get(1).getHref());
  }

  @Test
  public void testStoryCardHandsOutCategoryAndBylineOnlyWhenPresent() throws Exception {
    final List<String> texts = story("News", "By A").getChildElements().stream()
        .filter(KestrosText.class::isInstance)
        .map(e -> ((KestrosText) e).getText())
        .collect(Collectors.toList());
    assertEquals(List.of("News", "By A"), texts);

    assertEquals(0, story("", "").getChildElements().stream()
        .filter(KestrosText.class::isInstance).count());
  }
}
