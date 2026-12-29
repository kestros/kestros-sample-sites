package io.kestros.samples.acpl.core.services;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;

/** What the home page's match tables and hero need from the bundled {@code /data} resources. */
public class HomePageRowsTest {

  private static final String SITE = "/content/sites/acpl-p4-bootstrap-versions";
  private static final String CONTEXT_PATH = SITE + "/jcr:content/main/dashboard/table";

  private ScheduleServiceImpl scheduleService;
  private StoryServiceImpl storyService;

  @Before
  public void setUp() throws Exception {
    final LeagueDataServiceImpl data = new LeagueDataServiceImpl();
    data.activate();
    scheduleService = new ScheduleServiceImpl();
    inject(scheduleService, data);
    storyService = new StoryServiceImpl();
    inject(storyService, data);
  }

  private static void inject(final Object service, final LeagueDataServiceImpl data)
      throws Exception {
    final Field field = service.getClass().getDeclaredField("leagueDataService");
    field.setAccessible(true);
    field.set(service, data);
  }

  @Test
  public void testMatchRowsCarryClubCodesAndKickoffTime() {
    final List<Map<String, String>> fixtures =
        scheduleService.getUpcomingFixtureRows(CONTEXT_PATH, 3);
    assertEquals(3, fixtures.size());
    for (final Map<String, String> row : fixtures) {
      assertTrue("code of the home club", row.get("homeCode").matches("[A-Z]{2,4}"));
      assertTrue("code of the away club", row.get("awayCode").matches("[A-Z]{2,4}"));
      assertTrue("kick-off time alone", row.get("time").matches("\\d{2}:\\d{2}"));
    }
  }

  @Test
  @SuppressWarnings("unchecked")
  public void testFixturesOfAMatchweekCarryTheDayAndTheTime() {
    final List<Map<String, Object>> weeks = scheduleService.getFixturesByMatchweek(CONTEXT_PATH);
    assertFalse(weeks.isEmpty());
    for (final Map<String, String> row : (List<Map<String, String>>) weeks.get(0).get("matches")) {
      assertTrue(row.toString(),
          String.valueOf(row.get("mid")).matches("[A-Z][a-z]{2} \\d{2}:\\d{2}"));
    }
  }

  @Test
  public void testFeaturedStoryLinksToItsMatch() {
    assertEquals(SITE + "/matches/1361.html",
        storyService.getFeaturedStoryCard(CONTEXT_PATH).get("matchHref"));
  }

  @Test
  public void testAStoryWithoutAMatchHasNoMatchLink() {
    assertTrue(storyService.getStoryCards(CONTEXT_PATH, 0).stream()
        .anyMatch(card -> card.get("matchHref").isEmpty()));
  }

  @Test
  public void testAStoryIsFoundByItsSlug() {
    final Map<String, String> story =
        storyService.getStoryCard("mw17-westmoreland-highland", CONTEXT_PATH);
    assertEquals("Westmoreland Athletic cruise past Highland Park in Matchweek 17",
        story.get("headline"));
    assertEquals(SITE + "/matches/1362.html", story.get("matchHref"));
  }

  @Test
  public void testAnUnknownSlugHasNoStory() {
    assertTrue(storyService.getStoryCard("no-such-story", CONTEXT_PATH).isEmpty());
  }
}
