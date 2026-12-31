package io.kestros.samples.acpl.core.services;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import io.kestros.samples.acpl.api.services.LeagueDataService;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.Test;

/**
 * A club, a player and a match have a page only when the league data knows them. What the cards and
 * tables get links to no other one (#2756).
 */
public class LinksToPagesTest {

  private static final String SITE = "/content/sites/acpl";
  private static final String PATH = SITE + "/jcr:content/main/list";

  /** Keys that name a club for its link and crest. */
  private static final List<String> CLUB_KEYS =
      Arrays.asList("clubSlug", "oppSlug", "homeSlug", "awaySlug", "slug");

  private static LeagueDataService league(final boolean clubs, final boolean players,
      final boolean matches) throws Exception {
    final LeagueDataServiceImpl data = new LeagueDataServiceImpl() {
      @Override
      public Map<String, Object> getClub(final String slug) {
        return clubs ? super.getClub(slug) : Collections.emptyMap();
      }

      @Override
      public Map<String, Object> getPlayer(final String slug) {
        return players ? super.getPlayer(slug) : Collections.emptyMap();
      }

      @Override
      public Map<String, Object> getMatch(final String id) {
        return matches ? super.getMatch(id) : Collections.emptyMap();
      }
    };
    data.activate();
    return data;
  }

  private static <T> T over(final LeagueDataService data, final T service) throws Exception {
    final Field field = service.getClass().getDeclaredField("leagueDataService");
    field.setAccessible(true);
    field.set(service, data);
    return service;
  }

  /** Every row the cards and tables link from. */
  private static List<Map<String, String>> rows(final LeagueDataService data) throws Exception {
    final List<Map<String, String>> rows = new ArrayList<>();
    final PlayerServiceImpl players = over(data, new PlayerServiceImpl());
    rows.add(players.getPlayerHeader("mateo-reyes", PATH));
    rows.addAll(players.getLast5Rows("mateo-reyes", PATH));
    rows.addAll(players.getCareerRows("mateo-reyes", PATH));
    rows.addAll(players.getLeagueLeaders("goals", 5, PATH));
    final TeamServiceImpl teams = over(data, new TeamServiceImpl());
    rows.addAll(teams.getSquadRows("albion", PATH));
    rows.addAll(teams.getTopScorerRows("albion", PATH));
    rows.add(teams.getNextFixtureCard("albion", PATH));
    final MatchServiceImpl match = over(data, new MatchServiceImpl());
    for (final String id : new String[] {"", "next"}) {
      rows.add(match.getMatchHeader(id, PATH));
      rows.add(match.getPreviewInfo(id, PATH));
      rows.addAll(match.getPlayersToWatch(id, PATH));
      rows.addAll(match.getGoalRows(id, PATH));
      rows.addAll(match.getHeadToHeadRows(id, PATH));
    }
    final ScheduleServiceImpl schedule = over(data, new ScheduleServiceImpl());
    rows.addAll(schedule.getRecentResultRows(PATH, 0));
    rows.addAll(schedule.getUpcomingFixtureRows(PATH, 0));
    for (final List<Map<String, Object>> weeks : Arrays.asList(
        schedule.getResultsByMatchweek(PATH), schedule.getFixturesByMatchweek(PATH))) {
      for (final Map<String, Object> week : weeks) {
        @SuppressWarnings("unchecked")
        final List<Map<String, String>> matches = (List<Map<String, String>>) week.get("matches");
        rows.addAll(matches);
      }
    }
    final StandingsServiceImpl standings = over(data, new StandingsServiceImpl());
    rows.add(standings.getClubCell("albion", "rich-name", PATH));
    rows.addAll(over(data, new StoryServiceImpl()).getStoryCards(PATH, 0));
    return rows;
  }

  private static List<Map<String, String>> linkingTo(final String folder,
      final List<Map<String, String>> rows) {
    return rows.stream().filter(row -> row.values().stream()
        .anyMatch(value -> value.startsWith(SITE + folder))).collect(Collectors.toList());
  }

  private static List<Map<String, String>> namingAClub(final List<Map<String, String>> rows) {
    return rows.stream().filter(row -> CLUB_KEYS.stream()
        .anyMatch(key -> !row.getOrDefault(key, "").isEmpty())).collect(Collectors.toList());
  }

  @Test
  public void testWhatTheLeagueKnowsIsLinked() throws Exception {
    final List<Map<String, String>> rows = rows(league(true, true, true));
    assertFalse(linkingTo("/teams/", rows).isEmpty());
    assertFalse(linkingTo("/players/", rows).isEmpty());
    assertFalse(linkingTo("/matches/", rows).isEmpty());
    assertFalse(namingAClub(rows).isEmpty());
  }

  /** The table cells and the cards make a club's link and crest out of its slug. */
  @Test
  public void testAClubWithoutAPageIsNamedAndNotLinked() throws Exception {
    final List<Map<String, String>> rows = rows(league(false, true, true));
    assertEquals(List.of(), linkingTo("/teams/", rows));
    assertEquals(List.of(), namingAClub(rows));
    final Map<String, String> player = rows.get(0);
    assertEquals("", player.get("clubHref"));
    assertFalse("the club is still named", player.get("club").isEmpty());
  }

  @Test
  public void testAPlayerWithoutAPageIsNotLinked() throws Exception {
    final List<Map<String, String>> rows = rows(league(true, false, true));
    assertEquals(List.of(), linkingTo("/players/", rows));
    assertTrue(rows.stream().anyMatch(row -> !row.getOrDefault("scorer", "").isEmpty()));
  }

  @Test
  public void testAMatchWithoutAPageIsNotLinked() throws Exception {
    assertEquals(List.of(), linkingTo("/matches/", rows(league(true, true, false))));
  }

  /** The match header keeps the club's slug: the lists beside it are picked by it. */
  @Test
  public void testAMatchHeadersClubWithoutAPage() throws Exception {
    for (final Map<String, String> club
        : over(league(false, true, true), new MatchServiceImpl()).getMatchClubs("", PATH)) {
      assertEquals("", club.get("href"));
      assertEquals("", club.get("crest"));
      assertFalse(club.get("slug").isEmpty());
      assertFalse(club.get("name").isEmpty());
    }
  }
}
