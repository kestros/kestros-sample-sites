package io.kestros.samples.acpl.application.datasources;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.content.KestrosImage;
import io.kestros.cms.components.basic.api.content.KestrosText;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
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
 * The parts of a team page are basic cards and cells, so any view can render them (D-CMS-150).
 */
public class TeamPageElementsTest {

  private static final String SITE = "/content/sites/acpl";

  @Rule
  public SlingContext context = new SlingContext();

  private BaseSlingModelDataSource dataSource;
  private Resource resource;

  @Before
  public void setUp() throws Exception {
    resource = context.create().resource(SITE + "/jcr:content/main/list", "club", "riverside",
        "cardLayout", "chosen");
    dataSource = mock(BaseSlingModelDataSource.class);
    when(dataSource.getResourceResolver()).thenReturn(context.resourceResolver());
    when(dataSource.getResource()).thenReturn(resource);
    when(dataSource.getUiFramework()).thenReturn(mock(UiFramework.class));
    when(dataSource.getLayout(anyString())).thenReturn("default");
    when(dataSource.getLayout("card")).thenReturn("chosen");
    when(dataSource.getElementVariations(anyString(), anyString())).thenReturn(new ArrayList<>());
    when(dataSource.getComponentVariationRetrievalService()).thenReturn(
        mock(ComponentVariationRetrievalService.class));
    when(dataSource.getComponentUiFrameworkViewRetrievalService()).thenReturn(
        mock(ComponentUiFrameworkViewRetrievalService.class));
  }

  private static List<String> texts(final List<KestrosBasicComponentElement> elements) {
    return elements.stream().filter(KestrosText.class::isInstance)
        .map(e -> ((KestrosText) e).getText()).collect(Collectors.toList());
  }

  @Test
  public void testTeamHeaderIsABasicCard() throws Exception {
    final SyntheticTeamHeaderCard card = new SyntheticTeamHeaderCard("riverside", "Riverside Town",
        "League — 2nd Place", "Riverside Park", SITE, dataSource, "card", "team-header");

    assertEquals("chosen", card.getLayout());
    assertEquals("Riverside Town", card.getTitleElement().getHeadingText());
    assertEquals("League — 2nd Place · Riverside Park", card.getDescription());
    assertEquals("/content/assets/acpl/crests/riverside.svg",
        card.getImageElement().getImagePath());
    assertEquals("its two match lists, in every layout", 2,
        card.getButtonGroupElement().getButtonsElements().size());
    assertEquals("the description says it all", List.of(), texts(card.getChildElements()));
  }

  @Test
  public void testFigureFormScorerAndFixtureAreBasicCards() throws Exception {
    final SyntheticStatCard stat = new SyntheticStatCard("17", "Played", dataSource, "card", "s");
    assertEquals("chosen", stat.getLayout());
    assertEquals("17", stat.getTitleElement().getHeadingText());
    assertEquals("Played", stat.getDescription());

    final SyntheticFormCard form = new SyntheticFormCard("W", "win", "Beat Oakvale", dataSource,
        "card", "f");
    assertEquals("W", form.getTitleElement().getHeadingText());
    assertEquals("Beat Oakvale", form.getDescription());

    final SyntheticScorerCard scorer = new SyntheticScorerCard("Mateo Reyes", "8",
        SITE + "/players/mateo-reyes.html", dataSource, "card", "p");
    assertEquals("Mateo Reyes", scorer.getTitleElement().getHeadingText());
    assertEquals("8 goals", scorer.getDescription());
    assertEquals(SITE + "/players/mateo-reyes.html",
        scorer.getButtonGroupElement().getButtonsElements().get(0).getHref());

    final SyntheticFixtureCard fixture = new SyntheticFixtureCard("oakvale", "Oakvale Wanderers",
        "Sat 7 Feb", SITE, SITE + "/matches/1.html", dataSource, "card", "n");
    assertEquals("Oakvale Wanderers", fixture.getTitleElement().getHeadingText());
    assertEquals("Sat 7 Feb", fixture.getDescription());
    assertEquals("/content/assets/acpl/crests/oakvale.svg",
        fixture.getImageElement().getImagePath());
  }

  @Test
  public void testPlayerHeaderIsABasicCard() throws Exception {
    final SyntheticPlayerHeaderCard card = new SyntheticPlayerHeaderCard("Mateo Reyes",
        "Riverside Town", SITE + "/teams/riverside.html", "#10", "CAM", "Age 26", "/p1.svg", SITE,
        dataSource, "card", "player-header");

    assertEquals("chosen", card.getLayout());
    assertEquals("Mateo Reyes", card.getTitleElement().getHeadingText());
    assertEquals("#10 · CAM · Age 26", card.getDescription());
    assertEquals("/p1.svg", card.getImageElement().getImagePath());
    assertNull("the portrait is on its own page already", card.getImageElement().getHref());
    assertEquals("Riverside Town",
        card.getButtonGroupElement().getButtonsElements().get(0).getText());
    assertEquals(SITE + "/teams/riverside.html",
        card.getButtonGroupElement().getButtonsElements().get(0).getHref());
    assertEquals("the description says it all", List.of(), texts(card.getChildElements()));
  }

  @Test
  public void testPortraitAndPositionCells() throws Exception {
    final KestrosImage portrait = (KestrosImage) LeagueTableCells.image("/p1.svg", "Mateo Reyes",
        SITE + "/players/mateo-reyes.html", dataSource, "c").getCellContentElements().get(0);
    assertEquals("/p1.svg", portrait.getImagePath());
    assertEquals("Mateo Reyes", portrait.getAltText());

    assertEquals(List.of("GK"),
        texts(LeagueTableCells.text("GK", dataSource, "c").getCellContentElements()));
    assertEquals("no position, no empty element", 0,
        LeagueTableCells.text("", dataSource, "c").getCellContentElements().size());
  }

  @Test
  public void testMatchesOfOneClub() {
    final Map<String, String> home = Map.of("home", "riverside", "away", "oakvale");
    final Map<String, String> away = Map.of("home", "bayview", "away", "riverside");
    final Map<String, String> other = Map.of("home", "bayview", "away", "oakvale");
    final List<Map<String, Object>> weeks = List.of(
        Map.of("matchweek", "Matchweek 17", "matches", List.of(other, home)),
        Map.of("matchweek", "Matchweek 16", "matches", List.of(away)));

    assertEquals(List.of(home, away), MatchTableDataSource.clubMatches(weeks, "riverside", 0));
    assertEquals(List.of(home), MatchTableDataSource.clubMatches(weeks, "riverside", 1));
    assertEquals(List.of(), MatchTableDataSource.clubMatches(weeks, "nobody", 0));
  }

  @Test
  public void testPageClubIsTheAddressThenTheComponentThenTheDefault() {
    context.request().setAttribute("team", "bayview");
    assertEquals("bayview", PageClub.of(context.request(), resource));
    context.request().setAttribute("team", "");
    assertEquals("riverside", PageClub.of(context.request(), resource));
    assertEquals("harborside", PageClub.of(null, context.create().resource("/none")));
  }
}
