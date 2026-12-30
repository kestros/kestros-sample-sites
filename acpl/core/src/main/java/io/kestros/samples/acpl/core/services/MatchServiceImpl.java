package io.kestros.samples.acpl.core.services;

import io.kestros.samples.acpl.api.services.LeagueDataService;
import io.kestros.samples.acpl.api.services.MatchService;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.annotation.Nonnull;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/** Display-ready match data, backed by {@link LeagueDataService}. */
@Component(service = MatchService.class, immediate = true)
public class MatchServiceImpl extends AbstractDisplayService implements MatchService {

  @Reference
  private LeagueDataService leagueDataService;

  /** Asks for the next match to be played, in place of a match id. */
  private static final String NEXT_MATCH = "next";

  private Map<String, Object> match(final String matchId) {
    if (NEXT_MATCH.equals(matchId)) {
      final List<Map<String, Object>> upcoming = leagueDataService.getUpcomingFixtures();
      return upcoming.isEmpty() ? leagueDataService.getFeaturedMatch() : upcoming.get(0);
    }
    return matchId == null || matchId.isEmpty()
        ? leagueDataService.getFeaturedMatch()
        : leagueDataService.getMatch(matchId);
  }

  @Nonnull
  @Override
  public Map<String, String> getMatchHeader(final String matchId, final String contextPath) {
    final Map<String, String> header = new LinkedHashMap<>();
    final Map<String, Object> m = match(matchId);
    if (m == null || m.isEmpty()) {
      return header;
    }
    final String home = str(m.get("home"));
    final String away = str(m.get("away"));
    header.put("homeSlug", linkedClub(leagueDataService, home));
    header.put("homeName", leagueDataService.getClubName(home));
    header.put("awaySlug", linkedClub(leagueDataService, away));
    header.put("awayName", leagueDataService.getClubName(away));
    final boolean played = Boolean.TRUE.equals(m.get("played"));
    header.put("played", played ? "true" : "false");
    header.put("score", played ? str(m.get("hg")) + " – " + str(m.get("ag")) : "vs");
    final StringBuilder meta = new StringBuilder();
    if (!str(m.get("mw")).isEmpty()) {
      meta.append("Matchweek ").append(str(m.get("mw")));
    }
    if (!str(m.get("date")).isEmpty()) {
      meta.append(meta.length() > 0 ? " · " : "").append(formatDateLong(str(m.get("date"))));
    }
    if (!str(m.get("venue")).isEmpty()) {
      meta.append(meta.length() > 0 ? " · " : "").append(str(m.get("venue")));
    }
    if (!played && !str(m.get("kickoff")).isEmpty()) {
      meta.append(meta.length() > 0 ? " · " : "").append("Kick-off ").append(str(m.get("kickoff")));
    }
    if (played) {
      if (!str(m.get("referee")).isEmpty()) {
        meta.append(meta.length() > 0 ? " · " : "").append("Referee: ").append(str(m.get("referee")));
      }
      final int att = asInt(m.get("attendance"));
      if (att > 0) {
        meta.append(meta.length() > 0 ? " · " : "")
            .append("Attendance: ").append(String.format(Locale.US, "%,d", att));
      }
    }
    header.put("meta", meta.toString());
    header.put("base", siteRoot(contextPath));
    header.put("href", matchHref(leagueDataService, str(m.get("id")), contextPath));
    if (played) {
      // link the editorial report when one exists (report slugs are mw{n}-{winner}-{loser})
      final String slugA = "mw" + str(m.get("mw")) + "-" + home + "-" + away;
      final String slugB = "mw" + str(m.get("mw")) + "-" + away + "-" + home;
      for (final Map<String, Object> story : leagueDataService.getStories()) {
        final String slug = str(story.get("slug"));
        if (slug.equals(slugA) || slug.equals(slugB)) {
          header.put("reportHref", siteRoot(contextPath) + "/stories/" + slug + ".html");
          break;
        }
      }
    }
    return header;
  }

  @Nonnull
  @Override
  public List<Map<String, String>> getMatchClubs(final String matchId,
      final String contextPath) {
    final List<Map<String, String>> clubs = new ArrayList<>();
    final Map<String, Object> m = match(matchId);
    if (m == null || m.isEmpty()) {
      return clubs;
    }
    for (final String side : new String[] {"home", "away"}) {
      final String slug = str(m.get(side));
      final Map<String, String> club = new LinkedHashMap<>();
      club.put("slug", slug);
      club.put("name", leagueDataService.getClubName(slug));
      club.put("record", record(slug));
      club.put("crest", linkedClub(leagueDataService, slug).isEmpty() ? ""
          : assetRoot(contextPath) + "/crests/" + slug + ".svg");
      club.put("href", clubHref(leagueDataService, slug, contextPath));
      clubs.add(club);
    }
    return clubs;
  }

  @Nonnull
  @Override
  public Map<String, Object> getMatchSummary(final String matchId) {
    final Map<String, Object> summary = new LinkedHashMap<>();
    final Map<String, Object> m = match(matchId);
    if (m == null || m.isEmpty()) {
      return summary;
    }
    final boolean played = Boolean.TRUE.equals(m.get("played"));
    final String home = leagueDataService.getClubName(str(m.get("home")));
    final String away = leagueDataService.getClubName(str(m.get("away")));
    summary.put("label",
        played ? "Full Time" : "Match Preview — Matchweek " + str(m.get("mw")));
    if (played) {
      summary.put("homeScore", str(m.get("hg")));
      summary.put("awayScore", str(m.get("ag")));
    } else {
      summary.put("kickoff", str(m.get("kickoff")));
    }
    summary.put("title", home + " " + (played ? str(m.get("hg")) + "–" + str(m.get("ag")) : "vs")
        + " " + away);
    final List<String> lines = new ArrayList<>();
    if (played) {
      lines.add("ACPL Matchweek " + str(m.get("mw")));
      lines.add(dayAndDate(m) + " · " + str(m.get("kickoff")));
      lines.add(str(m.get("venue")));
      lines.add(attendanceAndReferee(m));
    } else {
      lines.add(dayAndDate(m));
      lines.add(str(m.get("venue")));
    }
    lines.removeIf(String::isEmpty);
    summary.put("lines", lines);
    return summary;
  }

  /** {@code Sat, 7 February 2026}. */
  private static String dayAndDate(final Map<String, Object> m) {
    final String date = formatDateLong(str(m.get("date")));
    return str(m.get("day")).isEmpty() ? date : str(m.get("day")) + ", " + date;
  }

  private static String attendanceAndReferee(final Map<String, Object> m) {
    final List<String> parts = new ArrayList<>();
    if (asInt(m.get("attendance")) > 0) {
      parts.add("Att: " + String.format(Locale.US, "%,d", asInt(m.get("attendance"))));
    }
    if (!str(m.get("referee")).isEmpty()) {
      parts.add("Ref: " + str(m.get("referee")));
    }
    return String.join(" · ", parts);
  }

  @Nonnull
  @Override
  public List<Map<String, String>> getMatchInfoRows(final String matchId) {
    final List<Map<String, String>> rows = new ArrayList<>();
    final Map<String, Object> m = match(matchId);
    if (m == null || m.isEmpty()) {
      return rows;
    }
    final boolean played = Boolean.TRUE.equals(m.get("played"));
    addFact(rows, "Competition", "Atlantic Coast Premier League");
    addFact(rows, "Matchweek", str(m.get("mw")));
    addFact(rows, "Date", dayAndDate(m));
    addFact(rows, "Kick-off", str(m.get("kickoff")));
    addFact(rows, "Venue", str(m.get("venue")));
    if (played && asInt(m.get("attendance")) > 0) {
      addFact(rows, "Attendance", String.format(Locale.US, "%,d", asInt(m.get("attendance"))));
    }
    addFact(rows, "Referee", str(m.get("referee")));
    if (played) {
      addFact(rows, "Weather", str(m.get("weather")));
    }
    return rows;
  }

  @Nonnull
  @Override
  public List<Map<String, String>> getPlayersToWatch(final String matchId,
      final String contextPath) {
    final List<Map<String, String>> rows = new ArrayList<>();
    final Map<String, Object> m = match(matchId);
    if (m == null || m.isEmpty()) {
      return rows;
    }
    final String base = siteRoot(contextPath);
    for (final String side : new String[] {"home", "away"}) {
      final String club = str(m.get(side));
      for (final Map<String, Object> player : leagueDataService.getTopScorers(club, 1)) {
        final Map<?, ?> season = player.get("season") instanceof Map
            ? (Map<?, ?>) player.get("season") : new LinkedHashMap<>();
        final Map<String, String> row = new LinkedHashMap<>();
        row.put("name", str(player.get("name")));
        row.put("number", str(player.get("num")));
        row.put("pos", str(player.get("pos")));
        row.put("detail", leagueDataService.getClubName(club) + " · " + counted(season.get("goals"), "goal")
            + ", " + counted(season.get("assists"), "assist") + " this season");
        row.put("portrait", portraitFor(str(player.get("name")), contextPath));
        row.put("href", playerHref(leagueDataService, str(player.get("slug")), contextPath));
        row.put("base", base);
        rows.add(row);
      }
    }
    return rows;
  }

  @Nonnull
  @Override
  public String getMatchOutlook(final String matchId) {
    final Map<String, Object> m = match(matchId);
    if (m == null || m.isEmpty()) {
      return "";
    }
    final String home = str(m.get("home"));
    final String away = str(m.get("away"));
    return clubInTable(home) + " host " + clubInTable(away) + " at " + str(m.get("venue"))
        + " in Matchweek " + str(m.get("mw")) + ". Records so far: "
        + leagueDataService.getClubShort(home) + " " + record(home) + ", "
        + leagueDataService.getClubShort(away) + " " + record(away) + ".";
  }

  /** {@code Harborside United (1st, 40 pts)}. */
  private String clubInTable(final String club) {
    final Map<String, Object> standing = leagueDataService.getStanding(club);
    return leagueDataService.getClubName(club) + (standing.isEmpty() ? ""
        : " (" + ordinal(asInt(standing.get("pos"))) + ", " + str(standing.get("pts")) + " pts)");
  }

  /** Wins, draws and losses, {@code 10-2-5}; empty for a club without a standing. */
  private String record(final String club) {
    final Map<String, Object> standing = leagueDataService.getStanding(club);
    return standing.isEmpty() ? "" : str(standing.get("w")) + "-" + str(standing.get("d")) + "-"
        + str(standing.get("l"));
  }

  private static void addFact(final List<Map<String, String>> rows, final String label,
      final String value) {
    if (value.isEmpty()) {
      return;
    }
    final Map<String, String> row = new LinkedHashMap<>();
    row.put("label", label);
    row.put("value", value);
    rows.add(row);
  }

  @SuppressWarnings("unchecked")
  @Nonnull
  @Override
  public List<Map<String, String>> getBookingRows(final String matchId, final String contextPath) {
    final List<Map<String, String>> rows = new ArrayList<>();
    final Map<String, Object> m = match(matchId);
    if (m == null || !(m.get("cards") instanceof List)) {
      return rows;
    }
    for (final Map<String, Object> booking : (List<Map<String, Object>>) m.get("cards")) {
      final Map<String, String> row = new LinkedHashMap<>();
      row.put("minute", str(booking.get("minute")));
      row.put("player", str(booking.get("player")));
      row.put("card", capitalized(str(booking.get("card"))));
      row.put("teamSlug", str(booking.get("team")));
      row.put("teamName", leagueDataService.getClubName(str(booking.get("team"))));
      row.put("base", siteRoot(contextPath));
      rows.add(row);
    }
    return rows;
  }

  private static String capitalized(final String text) {
    return text.isEmpty() ? text : text.substring(0, 1).toUpperCase(Locale.ENGLISH)
        + text.substring(1);
  }

  @SuppressWarnings("unchecked")
  @Nonnull
  @Override
  public List<Map<String, String>> getGoalRows(final String matchId, final String contextPath) {
    final List<Map<String, String>> rows = new ArrayList<>();
    final Map<String, Object> m = match(matchId);
    if (m == null || !(m.get("goals") instanceof List)) {
      return rows;
    }
    final String base = siteRoot(contextPath);
    for (final Map<String, Object> g : (List<Map<String, Object>>) m.get("goals")) {
      final Map<String, String> row = new LinkedHashMap<>();
      row.put("minute", str(g.get("minute")));
      row.put("scorer", str(g.get("scorer")));
      row.put("portrait", portraitFor(str(g.get("scorer")), contextPath));
      row.put("href", playerHref(leagueDataService, str(g.get("scorerSlug")), contextPath));
      row.put("teamSlug", str(g.get("team")));
      row.put("teamName", leagueDataService.getClubName(str(g.get("team"))));
      row.put("note", capitalized(str(g.get("note"))));
      row.put("side", str(g.get("team")).equals(str(m.get("home"))) ? "home" : "away");
      final int minute = asInt(g.get("minute"));
      row.put("leftPct", String.valueOf(Math.min(94, Math.max(6, Math.round(minute * 100f / 95f)))));
      row.put("color", clubColorOnLight(
          str(leagueDataService.getClub(str(g.get("team"))).get("primary"))));
      row.put("assist", str(g.get("assist")));
      row.put("base", base);
      rows.add(row);
    }
    return rows;
  }

  @Nonnull
  @Override
  public Map<String, String> getPreviewInfo(final String matchId, final String contextPath) {
    final Map<String, String> info = new LinkedHashMap<>();
    final Map<String, Object> m = match(matchId);
    if (m == null || m.isEmpty()) {
      return info;
    }
    final String base = siteRoot(contextPath);
    final String home = str(m.get("home"));
    final String away = str(m.get("away"));
    info.put("base", base);
    info.put("homeSlug", linkedClub(leagueDataService, home));
    info.put("awaySlug", linkedClub(leagueDataService, away));
    info.put("date", formatDateLong(str(m.get("date"))));
    info.put("kickoff", str(m.get("kickoff")));
    info.put("venue", str(m.get("venue")));
    info.put("referee", str(m.get("referee")));
    info.put("homeName", leagueDataService.getClubName(home));
    info.put("awayName", leagueDataService.getClubName(away));
    info.put("homePos", ordinal(asInt(leagueDataService.getStanding(home).get("pos"))));
    info.put("awayPos", ordinal(asInt(leagueDataService.getStanding(away).get("pos"))));
    info.put("homeForm", formString(home));
    info.put("awayForm", formString(away));
    // link the editorial preview story when one exists for this fixture
    final String previewSlug = "preview-mw" + str(m.get("mw")) + "-" + home + "-" + away;
    for (final Map<String, Object> story : leagueDataService.getStories()) {
      if (previewSlug.equals(str(story.get("slug")))) {
        info.put("previewHref", base + "/stories/" + previewSlug + ".html");
        break;
      }
    }
    return info;
  }

  @Nonnull
  @Override
  public List<Map<String, String>> getHeadToHeadRows(final String matchId,
      final String contextPath) {
    final List<Map<String, String>> rows = new ArrayList<>();
    final Map<String, Object> m = match(matchId);
    if (m == null || m.isEmpty()) {
      return rows;
    }
    final String base = siteRoot(contextPath);
    for (final Map<String, Object> meeting
        : leagueDataService.getMeetings(str(m.get("home")), str(m.get("away")), 6)) {
      if (str(meeting.get("id")).equals(str(m.get("id")))) {
        // the match being viewed is not one of its own "recent meetings"
        continue;
      }
      if (rows.size() >= 5) {
        break;
      }
      final String home = str(meeting.get("home"));
      final String away = str(meeting.get("away"));
      final Map<String, String> row = new LinkedHashMap<>();
      row.put("homeSlug", linkedClub(leagueDataService, home));
      row.put("homeShort", leagueDataService.getClubShort(home));
      row.put("homeName", leagueDataService.getClubName(home));
      row.put("awaySlug", linkedClub(leagueDataService, away));
      row.put("awayShort", leagueDataService.getClubShort(away));
      row.put("awayName", leagueDataService.getClubName(away));
      row.put("mid", str(meeting.get("hg")) + " – " + str(meeting.get("ag")));
      // only current-season meetings have live match pages
      final String season = str(meeting.get("season"));
      row.put("href", season.equals("2025-26")
          ? matchHref(leagueDataService, str(meeting.get("id")), contextPath) : "");
      row.put("subText", "MW" + str(meeting.get("mw")) + " · " + season);
      row.put("base", base);
      rows.add(row);
    }
    return rows;
  }

  /** Last-5 form as a compact string, e.g. "W W D W L". */
  private String formString(final String club) {
    final StringBuilder out = new StringBuilder();
    for (final Map<String, Object> fRow : leagueDataService.getClubForm(club, 5)) {
      if (out.length() > 0) {
        out.append(' ');
      }
      out.append(str(fRow.get("result")));
    }
    return out.toString();
  }

  @SuppressWarnings("unchecked")
  @Nonnull
  @Override
  public List<Map<String, String>> getMatchStatRows(final String matchId) {
    final List<Map<String, String>> rows = new ArrayList<>();
    final Map<String, Object> m = match(matchId);
    if (m == null || !(m.get("stats") instanceof List)) {
      return rows;
    }
    for (final Map<String, Object> s : (List<Map<String, Object>>) m.get("stats")) {
      final Map<String, String> row = new LinkedHashMap<>();
      row.put("h", str(s.get("h")));
      row.put("label", str(s.get("label")));
      row.put("a", str(s.get("a")));
      final float hv = asFloat(str(s.get("h")).replace("%", ""));
      final float av = asFloat(str(s.get("a")).replace("%", ""));
      final int hPct = (hv + av) == 0 ? 50 : Math.round(100f * hv / (hv + av));
      row.put("hPct", String.valueOf(hPct));
      row.put("aPct", String.valueOf(100 - hPct));
      row.put("homeColor", homeColor(m));
      row.put("awayColor", awayColor(m));
      rows.add(row);
    }
    return rows;
  }

  private float asFloat(final String value) {
    try {
      return Float.parseFloat(value);
    } catch (final NumberFormatException e) {
      return 0f;
    }
  }

  private String homeColor(final Map<String, Object> m) {
    return clubColorOnLight(str(leagueDataService.getClub(str(m.get("home"))).get("primary")));
  }

  /** Away color falls back to league navy when the two brands share a hue family. */
  private String awayColor(final Map<String, Object> m) {
    final String home = str(leagueDataService.getClub(str(m.get("home"))).get("primary"));
    final String away = str(leagueDataService.getClub(str(m.get("away"))).get("primary"));
    if (home.length() == 7 && away.length() == 7 && hueDistance(home, away) < 30) {
      return "";
    }
    return clubColorOnLight(away);
  }

  /** "1 assist", "8 goals". */
  private static String counted(final Object number, final String word) {
    final int count = asInt(number);
    return count + " " + word + (count == 1 ? "" : "s");
  }
}
