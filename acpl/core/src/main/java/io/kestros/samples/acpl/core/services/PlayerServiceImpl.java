package io.kestros.samples.acpl.core.services;

import io.kestros.samples.acpl.api.services.LeagueDataService;
import io.kestros.samples.acpl.api.services.PlayerService;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.annotation.Nonnull;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;

/** Display-ready player data, backed by {@link LeagueDataService}. */
@Component(service = PlayerService.class, immediate = true)
public class PlayerServiceImpl extends AbstractDisplayService implements PlayerService {

  private static final String[][] STAT_TILES = {
      {"apps", "Appearances"}, {"goals", "Goals"}, {"assists", "Assists"},
      {"minutes", "Minutes"}, {"yellows", "Yellows"}, {"reds", "Reds"}
  };

  /** Goalkeepers: goals/assists tiles are noise — show the applicable ones. */
  private static final String[][] GK_STAT_TILES = {
      {"apps", "Appearances"}, {"minutes", "Minutes"},
      {"yellows", "Yellows"}, {"reds", "Reds"}
  };

  @Reference
  private LeagueDataService leagueDataService;

  @Nonnull
  @Override
  public Map<String, String> getPlayerHeader(final String slug, final String contextPath) {
    final Map<String, String> header = new LinkedHashMap<>();
    final Map<String, Object> player = leagueDataService.getPlayer(slug);
    if (player == null || player.isEmpty()) {
      return header;
    }
    final String name = str(player.get("name"));
    header.put("name", name);
    header.put("club", leagueDataService.getClubName(str(player.get("club"))));
    header.put("clubSlug", linkedClub(leagueDataService, str(player.get("club"))));
    header.put("clubHref", clubHref(leagueDataService, str(player.get("club")), contextPath));
    header.put("number", "#" + str(player.get("num")));
    header.put("pos", str(player.get("pos")));
    // position renders as its own chip in the header — keep it out of the meta line
    final StringBuilder meta = new StringBuilder();
    if (!str(player.get("age")).isEmpty()) {
      meta.append(meta.length() > 0 ? " · " : "").append("Age ").append(str(player.get("age")));
    }
    if (!str(player.get("height")).isEmpty()) {
      meta.append(" · ").append(str(player.get("height")));
    }
    if (!str(player.get("nationality")).isEmpty()) {
      meta.append(" · ").append(str(player.get("nationality")));
    }
    header.put("meta", meta.toString());
    header.put("photo", portraitFor(name, contextPath));
    header.put("base", siteRoot(contextPath));
    final Map<String, Object> clubData = leagueDataService.getClub(str(player.get("club")));
    header.put("clubColor",
        clubKeyline(str(clubData.get("primary")), str(clubData.get("secondary"))));
    return header;
  }

  @Nonnull
  @Override
  public List<Map<String, String>> getPlayerStatTiles(final String slug) {
    final List<Map<String, String>> tiles = new ArrayList<>();
    final Map<String, Object> player = leagueDataService.getPlayer(slug);
    if (player == null || !(player.get("season") instanceof Map)) {
      return tiles;
    }
    final Map<?, ?> season = (Map<?, ?>) player.get("season");
    final String[][] tileDefs = "GK".equals(str(player.get("pos"))) ? GK_STAT_TILES : STAT_TILES;
    for (final String[] tile : tileDefs) {
      final Map<String, String> t = new LinkedHashMap<>();
      final Object figure = season.get(tile[0]);
      final String value = figure instanceof Number
          ? String.format(Locale.US, "%,d", ((Number) figure).intValue()) : str(figure);
      t.put("value", value);
      t.put("label", "1".equals(value) && tile[1].endsWith("s")
          ? tile[1].substring(0, tile[1].length() - 1) : tile[1]);
      tiles.add(t);
    }
    return tiles;
  }

  @SuppressWarnings("unchecked")
  @Nonnull
  @Override
  public List<Map<String, String>> getLast5Rows(final String slug, final String contextPath) {
    final List<Map<String, String>> rows = new ArrayList<>();
    final Object l5 = leagueDataService.getPlayer(slug).get("last5");
    if (!(l5 instanceof List)) {
      return rows;
    }
    final String base = siteRoot(contextPath);
    for (final Map<String, Object> m : (List<Map<String, Object>>) l5) {
      final Map<String, String> row = new LinkedHashMap<>();
      row.put("mw", "MW" + str(m.get("mw")));
      row.put("opp", leagueDataService.getClubName(str(m.get("opp"))));
      row.put("oppSlug", linkedClub(leagueDataService, str(m.get("opp"))));
      row.put("venue", str(m.get("venue")));
      row.put("res", str(m.get("res")));
      row.put("g", str(m.get("g")));
      row.put("a", str(m.get("a")));
      row.put("rating", str(m.get("rating")));
      row.put("href", matchHref(leagueDataService, str(m.get("id")), contextPath));
      row.put("base", base);
      // newest first — source data is oldest-to-newest
      rows.add(0, row);
    }
    return rows;
  }

  @Nonnull
  @Override
  public List<Map<String, String>> getCareerRows(final String slug, final String contextPath) {
    final List<Map<String, String>> rows = new ArrayList<>();
    final Map<String, Object> player = leagueDataService.getPlayer(slug);
    if (player == null) {
      return rows;
    }
    final String club = str(player.get("club"));
    addCareerRow(rows, "2025–26", club, player.get("season"), contextPath);
    addCareerRow(rows, "Career", "", player.get("career"), contextPath);
    return rows;
  }

  private void addCareerRow(final List<Map<String, String>> rows, final String season,
      final String club, final Object figures, final String contextPath) {
    if (!(figures instanceof Map)) {
      return;
    }
    final Map<String, String> row = new LinkedHashMap<>();
    row.put("season", season);
    row.put("clubSlug", linkedClub(leagueDataService, club));
    row.put("club", club.isEmpty() ? "" : leagueDataService.getClubName(club));
    for (final String stat : new String[] {"apps", "goals", "assists"}) {
      row.put(stat, str(((Map<?, ?>) figures).get(stat)));
    }
    row.put("base", siteRoot(contextPath));
    rows.add(row);
  }

  @SuppressWarnings("unchecked")
  @Nonnull
  @Override
  public List<Map<String, String>> getLeagueLeaders(final String stat, final int limit,
      final String contextPath) {
    final List<Map<String, String>> rows = new ArrayList<>();
    final String base = siteRoot(contextPath);
    final List<Map<String, Object>> players = new ArrayList<>(leagueDataService.getPlayers());
    players.sort((a, b) -> Integer.compare(seasonStat(b, stat), seasonStat(a, stat)));
    for (final Map<String, Object> p : players) {
      if (rows.size() >= limit || seasonStat(p, stat) <= 0) {
        break;
      }
      final Map<String, String> row = new LinkedHashMap<>();
      final String club = str(p.get("club"));
      row.put("name", str(p.get("name")));
      row.put("club", leagueDataService.getClubName(club));
      row.put("clubSlug", linkedClub(leagueDataService, club));
      row.put("value", String.valueOf(seasonStat(p, stat)));
      row.put("href", playerHref(leagueDataService, str(p.get("slug")), contextPath));
      row.put("clubHref", clubHref(leagueDataService, club, contextPath));
      row.put("base", base);
      rows.add(row);
    }
    return rows;
  }

  private int seasonStat(final Map<String, Object> player, final String stat) {
    final Object season = player.get("season");
    if (!(season instanceof Map)) {
      return 0;
    }
    return asInt(((Map<?, ?>) season).get(stat));
  }
}
