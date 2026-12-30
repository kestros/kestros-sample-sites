package io.kestros.samples.acpl.application.datasources;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.kestros.cms.componenttypes.api.services.ComponentUiFrameworkViewRetrievalService;
import io.kestros.cms.componenttypes.api.services.ComponentVariationRetrievalService;
import io.kestros.samples.acpl.api.services.PlayerService;
import io.kestros.samples.acpl.api.services.StoryService;
import io.kestros.samples.acpl.api.services.TeamService;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.apache.sling.testing.mock.sling.junit.SlingContext;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

/** The list settings an author can leave blank: photos folder, player limit and whose scorers. */
public class ListSettingsTest {

  private static final String OWN = "/content/assets/acpl/story-1.jpg";

  /** Scorers the list asked for, in order; the cards need a framework this test does not have. */
  private final Set<String> read = new LinkedHashSet<>();

  private TeamService teamService;
  private PlayerService playerService;

  @Rule
  public SlingContext context = new SlingContext();

  @Before
  public void setUp() {
    context.addModelsForPackage("io.kestros.samples.acpl.application.datasources");
    final List<Map<String, String>> scorers = new ArrayList<>();
    for (int i = 0; i < 8; i++) {
      final String name = "Player " + i;
      scorers.add(new HashMap<String, String>() {
        @Override
        public String get(final Object key) {
          read.add(name);
          return name;
        }
      });
    }
    teamService = mock(TeamService.class);
    playerService = mock(PlayerService.class);
    context.registerService(PlayerService.class, playerService);
    when(teamService.getTopScorerRows(any(), anyString())).thenReturn(scorers);
    context.registerService(TeamService.class, teamService);
    context.registerService(StoryService.class, mock(StoryService.class));
    context.registerService(ComponentVariationRetrievalService.class,
        mock(ComponentVariationRetrievalService.class));
    context.registerService(ComponentUiFrameworkViewRetrievalService.class,
        mock(ComponentUiFrameworkViewRetrievalService.class));
  }

  private String storyImage(final String image, final Object... properties) {
    final StoriesCardListDataSource list =
        context.create().resource("/content/acpl/jcr:content/stories", properties)
            .adaptTo(StoriesCardListDataSource.class);
    assertNotNull(list);
    return list.storyImage(image);
  }

  private int scorers(final Object... properties) {
    final TopScorersCardListDataSource list =
        context.create().resource("/content/acpl/jcr:content/scorers", properties)
            .adaptTo(TopScorersCardListDataSource.class);
    assertNotNull(list);
    list.getCardElements();
    return read.size();
  }

  @Test
  public void testAStoryKeepsItsOwnPictureWhenNoFolderIsNamed() {
    assertEquals(OWN, storyImage(OWN));
  }

  @Test
  public void testABlankFolderIsNoFolder() {
    assertEquals(OWN, storyImage(OWN, "photosFolder", "  "));
  }

  @Test
  public void testAFolderSwapsInThePictureOfTheSameName() {
    assertEquals("/content/assets/acpl/matchday/story-1.jpg",
        storyImage(OWN, "photosFolder", "/content/assets/acpl/matchday"));
  }

  @Test
  public void testATrailingSlashOnTheFolderIsFine() {
    assertEquals("/content/assets/acpl/matchday/story-1.jpg",
        storyImage(OWN, "photosFolder", "/content/assets/acpl/matchday/"));
  }

  @Test
  public void testAStoryWithoutAPictureStaysWithoutOne() {
    assertEquals("", storyImage(null, "photosFolder", "/content/assets/acpl/matchday"));
  }

  @Test
  public void testEveryScorerShowsWithoutALimit() {
    assertEquals(8, scorers());
  }

  @Test
  public void testZeroIsNoLimit() {
    assertEquals(8, scorers("limit", 0));
  }

  @Test
  public void testTheLimitCutsTheList() {
    assertEquals(5, scorers("limit", 5));
  }

  @Test
  public void testALimitAboveTheListShowsTheWholeList() {
    assertEquals(8, scorers("limit", 20));
  }

  @Test
  public void testScorersAreThePagesClubUnlessAllClubsIsPicked() {
    scorers("clubs", "page");
    verify(teamService).getTopScorerRows(any(), anyString());
    verify(playerService, never()).getLeagueLeaders(anyString(), anyInt(), anyString());
  }

  @Test
  public void testAllClubsReadsTheLeagueLeaders() {
    scorers("clubs", "all", "limit", 6);
    verify(playerService).getLeagueLeaders(eq("goals"), eq(6), anyString());
    verify(teamService, never()).getTopScorerRows(any(), anyString());
  }

  @Test
  public void testAllClubsWithoutALimitShowsEveryScorer() {
    scorers("clubs", "all");
    verify(playerService).getLeagueLeaders(eq("goals"), eq(Integer.MAX_VALUE), anyString());
  }
}
