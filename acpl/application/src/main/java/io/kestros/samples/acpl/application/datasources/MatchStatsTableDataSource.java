package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.api.table.KestrosTableCell;
import io.kestros.samples.acpl.api.services.MatchService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;

/**
 * Statistics of a match: home club's figure, what it counts, away club's figure. Each figure is
 * marked with its club and with its share of the two, so a framework can draw them as bars.
 */
@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class MatchStatsTableDataSource extends AbstractMatchDetailTableDataSource {

  /** Shares are marked in steps of this many percent. */
  private static final int STEP = 5;

  private List<Map<String, String>> clubs;

  private List<Map<String, String>> stats;

  @Nonnull
  @Override
  protected String[] getHeadings(@Nonnull final MatchService service,
      @Nonnull final String matchId) {
    final List<Map<String, String>> both = clubs(service, matchId);
    return both.size() == 2
        ? new String[] {both.get(0).get("name"), "Stat", both.get(1).get("name")}
        : new String[] {"Home", "Stat", "Away"};
  }

  @Nullable
  @Override
  protected String getHeadingClass(@Nonnull final MatchService service,
      @Nonnull final String matchId, final int column) {
    final List<Map<String, String>> rows = getRows(service, matchId);
    if (column == 1 || rows.isEmpty()) {
      return null;
    }
    return rows.get(0).get(column == 0 ? "homeClass" : "awayClass");
  }

  @Nonnull
  @Override
  protected List<Map<String, String>> getRows(@Nonnull final MatchService service,
      @Nonnull final String matchId) {
    if (stats == null) {
      final List<Map<String, String>> both = clubs(service, matchId);
      stats = new ArrayList<>();
      for (final Map<String, String> row : service.getMatchStatRows(matchId)) {
        final Map<String, String> stat = new HashMap<>(row);
        if (both.size() == 2) {
          stat.put("homeClass", clubClass(both.get(0), row.get("homeColor")));
          stat.put("awayClass", clubClass(both.get(1), row.get("awayColor")));
        }
        stats.add(stat);
      }
    }
    return new ArrayList<>(stats);
  }

  @Nonnull
  @Override
  protected List<KestrosTableCell> getCells(@Nonnull final Map<String, String> row,
      @Nonnull final String name) throws ComponentConfigurationException {
    final int home = share(row.get("hPct"));
    return Arrays.asList(
        figure(row.get("h"), home, row.get("homeClass"), name + "0"),
        new SyntheticTableCell(row.get("label"), this, "tableCell", name + "1"),
        figure(row.get("a"), home < 0 ? home : 100 - home, row.get("awayClass"), name + "2"));
  }

  @Nonnull
  private SyntheticTableCell figure(@Nonnull final String text, final int share,
      @Nullable final String clubClass, @Nonnull final String name)
      throws ComponentConfigurationException {
    final SyntheticTableCell cell = new SyntheticTableCell(text, this, "tableCell", name);
    if (share >= 0) {
      cell.marked("bar-" + share);
    }
    return clubClass == null ? cell : cell.marked(clubClass);
  }

  @Nonnull
  private List<Map<String, String>> clubs(@Nonnull final MatchService service,
      @Nonnull final String matchId) {
    if (clubs == null) {
      clubs = service.getMatchClubs(matchId, "");
    }
    return clubs;
  }

  /** The class of a club's colour; none when the match data leaves the colour to the framework. */
  @Nullable
  private static String clubClass(@Nonnull final Map<String, String> club,
      @Nullable final String color) {
    return color == null || color.isEmpty() ? null : ClubClass.of(club.get("slug"));
  }

  /** A percentage in steps of five. A side with something is never 0, and 100 is all of it. */
  private static int share(@Nullable final String percent) {
    if (percent == null || !percent.matches("\\d{1,3}")) {
      return -1;
    }
    final int exact = Integer.parseInt(percent);
    if (exact <= 0 || exact >= 100) {
      return exact <= 0 ? 0 : 100;
    }
    return Math.max(STEP, Math.min(100 - STEP, Math.round(exact / (float) STEP) * STEP));
  }
}
