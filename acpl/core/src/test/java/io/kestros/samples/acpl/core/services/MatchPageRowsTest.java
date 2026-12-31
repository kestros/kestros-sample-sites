package io.kestros.samples.acpl.core.services;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;
import org.junit.Before;
import org.junit.Test;

/** What a match page needs from the bundled {@code /data} resources. */
public class MatchPageRowsTest {

  private static final String SITE = "/content/sites/acpl-p3-datasources";
  private static final String PATH = SITE + "/match/jcr:content/main/table";
  private static final String PLAYED = "1366";
  private static final String UNPLAYED = "1367";

  private MatchServiceImpl matchService;

  @Before
  public void setUp() throws Exception {
    final LeagueDataServiceImpl data = new LeagueDataServiceImpl();
    data.activate();
    matchService = new MatchServiceImpl();
    final Field field = MatchServiceImpl.class.getDeclaredField("leagueDataService");
    field.setAccessible(true);
    field.set(matchService, data);
  }

  private static List<String> column(final List<Map<String, String>> rows, final String name) {
    return rows.stream().map(row -> row.get(name)).collect(Collectors.toList());
  }

  @Test
  public void testClubsHomeFirst() {
    final List<Map<String, String>> clubs = matchService.getMatchClubs(PLAYED, PATH);
    assertEquals(List.of("albion", "marshall"), column(clubs, "slug"));
    assertEquals(SITE + "/teams/albion.html", clubs.get(0).get("href"));
    assertEquals("/content/assets/acpl/crests/albion.svg", clubs.get(0).get("crest"));
    assertTrue(clubs.get(0).get("record").matches("\\d+-\\d+-\\d+"));
  }

  @Test
  public void testTheHeaderKnowsTheMatchsOwnPage() {
    assertEquals(SITE + "/matches/" + PLAYED + ".html",
        matchService.getMatchHeader(PLAYED, PATH).get("href"));
    assertTrue(matchService.getMatchHeader("next", PATH).get("href")
        .matches(SITE + "/matches/\\d+\\.html"));
  }

  @Test
  public void testSummaryOfAPlayedMatch() {
    final Map<String, Object> summary = matchService.getMatchSummary(PLAYED);
    assertEquals("Full Time", summary.get("label"));
    assertEquals("2", summary.get("homeScore"));
    assertEquals("1", summary.get("awayScore"));
    assertFalse("a played match has no kick-off time to show", summary.containsKey("kickoff"));
    assertTrue(((String) summary.get("title")).contains(" 2–1 "));
    assertEquals(List.of("ACPL Matchweek 17", "Sun, 8 February 2026 · 16:30", "Albion Park",
        "Att: 20,502 · Ref: M. Fenton"), summary.get("lines"));
  }

  @Test
  public void testAttendanceReadsTheSameWhateverTheServersLanguage() {
    final Locale before = Locale.getDefault();
    try {
      Locale.setDefault(Locale.GERMANY);
      assertTrue(((List<?>) matchService.getMatchSummary(PLAYED).get("lines"))
          .contains("Att: 20,502 · Ref: M. Fenton"));
      assertTrue(column(matchService.getMatchInfoRows(PLAYED), "value").contains("20,502"));
      assertTrue(matchService.getMatchHeader(PLAYED, PATH).get("meta")
          .contains("Attendance: 20,502"));
    } finally {
      Locale.setDefault(before);
    }
  }

  @Test
  public void testSummaryOfAMatchNotPlayedYet() {
    final Map<String, Object> summary = matchService.getMatchSummary(UNPLAYED);
    assertEquals("Match Preview — Matchweek 18", summary.get("label"));
    assertEquals("16:30", summary.get("kickoff"));
    assertFalse(summary.containsKey("homeScore"));
    assertTrue(((String) summary.get("title")).contains(" vs "));
    assertEquals(2, ((List<?>) summary.get("lines")).size());
  }

  @Test
  public void testFactsLeaveOutWhatIsNotKnownYet() {
    assertTrue(column(matchService.getMatchInfoRows(PLAYED), "label")
        .containsAll(List.of("Competition", "Venue", "Attendance", "Referee", "Weather")));
    final List<String> unplayed = column(matchService.getMatchInfoRows(UNPLAYED), "label");
    assertTrue(unplayed.contains("Referee"));
    assertFalse(unplayed.contains("Attendance"));
    assertFalse(unplayed.contains("Weather"));
  }

  @Test
  public void testGoalsAndBookings() {
    final List<Map<String, String>> goals = matchService.getGoalRows(PLAYED, PATH);
    assertEquals(3, goals.size());
    assertTrue(column(goals, "note").contains("Penalty"));
    assertFalse(column(goals, "teamName").contains(""));

    final List<Map<String, String>> bookings = matchService.getBookingRows(PLAYED, PATH);
    assertEquals(4, bookings.size());
    assertEquals(1, column(bookings, "card").stream().filter("Red"::equals).count());
    assertEquals(0, matchService.getBookingRows(UNPLAYED, PATH).size());
  }

  @Test
  public void testPlayersToWatchAndOutlook() {
    final List<Map<String, String>> players = matchService.getPlayersToWatch(UNPLAYED, PATH);
    assertEquals("one from each club", 2, players.size());
    assertEquals("Harborside United · 8 goals, 1 assist this season",
        players.get(0).get("detail"));
    assertTrue(players.get(0).get("number").matches("\\d+"));
    assertEquals("CAM", players.get(0).get("pos"));
    assertTrue(matchService.getMatchOutlook(UNPLAYED).startsWith("Harborside United ("));
  }

  @Test
  public void testNextIsTheNextMatchToBePlayed() {
    assertTrue(matchService.getMatchSummary("next").containsKey("kickoff"));
  }

  @Test
  public void testAnUnknownMatchHasNothing() {
    assertEquals(0, matchService.getMatchClubs("0", PATH).size());
    assertEquals(0, matchService.getMatchSummary("0").size());
    assertEquals(0, matchService.getMatchInfoRows("0").size());
    assertEquals(0, matchService.getPlayersToWatch("0", PATH).size());
    assertEquals("", matchService.getMatchOutlook("0"));
  }
}
