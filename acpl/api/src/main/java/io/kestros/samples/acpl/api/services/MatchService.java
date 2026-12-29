package io.kestros.samples.acpl.api.services;

import java.util.List;
import java.util.Map;

/**
 * Display-ready match data for the match-detail page datasources. An empty {@code matchId} falls back
 * to the featured match.
 */
public interface MatchService {

  /**
   * Header: homeSlug, homeName, awaySlug, awayName, score, meta (matchweek · date · venue), base
   * (the site) and href (the match's page).
   */
  Map<String, String> getMatchHeader(String matchId, String contextPath);

  /**
   * The two clubs of a match, home first: slug, name, record ("10-2-5"). Empty if the match is
   * unknown.
   */
  List<Map<String, String>> getMatchClubs(String matchId, String contextPath);

  /**
   * What a match page says about the match itself: title ("Harborside United 3–0 Northgate
   * Rovers"), label ("Full Time" or "Match Preview — Matchweek 18"), homeScore and awayScore of a
   * played match or kickoff of an unplayed one, and lines (matchweek, date, venue, attendance and
   * referee). Empty if the match is unknown.
   */
  Map<String, Object> getMatchSummary(String matchId);

  /** Facts of a match, each a label and a value; a fact the match does not have is left out. */
  List<Map<String, String>> getMatchInfoRows(String matchId);

  /** Booking rows: minute, player, card ("Yellow" or "Red"), teamSlug, teamName, base. */
  List<Map<String, String>> getBookingRows(String matchId, String contextPath);

  /**
   * The top scorer of each club, home first: name, number, detail (position, club and figures),
   * portrait, href, base.
   */
  List<Map<String, String>> getPlayersToWatch(String matchId, String contextPath);

  /**
   * The match in a few sentences: both clubs' places, points and records, and where they play.
   * Empty if the match is unknown.
   */
  String getMatchOutlook(String matchId);

  /** Goal rows: minute, scorer, href (player page or empty), teamSlug, teamName, note, assist. */
  List<Map<String, String>> getGoalRows(String matchId, String contextPath);

  /** Stat rows: h, label, a. */
  List<Map<String, String>> getMatchStatRows(String matchId);

  /**
   * Fixture-preview info for an unplayed match: date, kickoff, venue, referee, homeName/awayName,
   * homePos/awayPos (ordinal standings), homeForm/awayForm ("W W D W L"), and previewHref when an
   * editorial preview story exists. Empty if the match is unknown.
   */
  Map<String, String> getPreviewInfo(String matchId, String contextPath);

  /**
   * Past meetings between the two clubs of a match (all seasons, newest first, max 5) in
   * result-row shape: homeSlug/homeShort/homeName, awaySlug/…, mid (score), href, base, plus
   * "season" for context.
   */
  List<Map<String, String>> getHeadToHeadRows(String matchId, String contextPath);
}
