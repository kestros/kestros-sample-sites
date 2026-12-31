package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.api.table.KestrosTableCell;
import io.kestros.cms.components.basic.api.table.KestrosTableHeader;
import io.kestros.cms.components.basic.api.table.KestrosTableRow;
import io.kestros.samples.acpl.api.services.MatchService;
import io.kestros.samples.acpl.api.services.StandingsService;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import javax.annotation.Nonnull;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.Optional;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * League standings table. Thin adapter over {@link StandingsService}; the node configures
 * {@code columns} (a preset: {@code full}, {@code compact} or {@code mini}) / {@code limit} /
 * {@code zones} / {@code clubDisplay}, the service supplies the data (rows, zone classification,
 * club names). Each column always carries its standard heading. A club cell holds a basic image and
 * link, see {@link LeagueTableCells}. The table marks its own zone rows with fixed classes; how they
 * look is the ACPL framework's League table variation (D-CMS-107).
 */
@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class StandingsTableDataSource extends AbstractLeagueTableDataSource {

  private static final Logger LOG = LoggerFactory.getLogger(StandingsTableDataSource.class);

  private static final String[] ALL_COLUMNS =
      {"pos", "club", "p", "w", "d", "l", "gf", "ga", "gd", "pts"};
  private static final String[] ALL_HEADERS =
      {"#", "Club", "P", "W", "D", "L", "GF", "GA", "GD", "Pts"};
  private static final String[] COMPACT_COLUMNS = {"pos", "club", "p", "w", "d", "l", "gd", "pts"};
  private static final String[] MINI_COLUMNS = {"pos", "club", "p", "pts"};

  /** Fixed class on a qualifying-zone row. */
  static final String QUALIFY_CLASS = "league-qualify";
  /** Fixed class on a relegation-zone row. */
  static final String RELEGATION_CLASS = "league-relegation";
  /** Fixed class on a cell holding a club's crest and name. */
  static final String CLUB_CLASS = "league-club";

  @OSGiService
  @Optional
  private StandingsService standingsService;

  @OSGiService
  @Optional
  private MatchService matchService;

  private String getColumnsPreset() {
    return getResource().getValueMap().get("columns", "");
  }

  private String[] getColumnKeys() {
    return columnsFor(getColumnsPreset());
  }

  /**
   * Column keys of a Columns preset: {@code compact} drops goals for and against, {@code mini}
   * keeps position, club, played and points; anything else is the full table.
   */
  static String[] columnsFor(final String preset) {
    if ("compact".equals(preset)) {
      return COMPACT_COLUMNS.clone();
    }
    if ("mini".equals(preset)) {
      return MINI_COLUMNS.clone();
    }
    return ALL_COLUMNS.clone();
  }

  private String[] getHeaderLabels() {
    final String[] cols = getColumnKeys();
    final String[] out = new String[cols.length];
    for (int i = 0; i < cols.length; i++) {
      out[i] = defaultHeaderFor(cols[i]);
    }
    return out;
  }

  private static String defaultHeaderFor(final String col) {
    for (int i = 0; i < ALL_COLUMNS.length; i++) {
      if (ALL_COLUMNS[i].equals(col)) {
        return ALL_HEADERS[i];
      }
    }
    return col;
  }

  @Nonnull
  @Override
  public List<KestrosTableHeader> getHeaderElements() {
    final List<KestrosTableHeader> headers = new ArrayList<>();
    final String[] labels = getHeaderLabels();
    for (int i = 0; i < labels.length; i++) {
      try {
        final SyntheticTableHeader h = new SyntheticTableHeader(labels[i], this, "tableHeader", "h-" + i);
        if (i > 1) {
          h.asNumeric();
        }
        headers.add(h);
      } catch (final Exception e) {
        LOG.error("header cell {} failed; the table will misalign: {}", i, e.getMessage(), e);
        // null-safe: skip a header that fails to build
      }
    }
    return headers;
  }

  @Nonnull
  @Override
  public List<KestrosTableRow> getRowElements() {
    final List<KestrosTableRow> rows = new ArrayList<>();
    if (standingsService == null) {
      return rows;
    }
    final String[] columns = getColumnKeys();
    final boolean zones = "true".equals(getResource().getValueMap().get("zones", ""));
    final int limit = getResource().getValueMap().get("limit", 0);
    final String clubDisplay = getResource().getValueMap().get("clubDisplay", "");
    int i = 0;
    for (final Map<String, Object> row : selectRows(limit)) {
      try {
        final List<KestrosTableCell> cells = new ArrayList<>();
        for (int c = 0; c < columns.length; c++) {
          if ("club".equals(columns[c])) {
            cells.add(clubCell(Objects.toString(row.get("club"), ""), clubDisplay, i, c));
          } else {
            final Object v = row.get(columns[c]);
            final SyntheticTableCell dataCell = cell(v == null ? "" : String.valueOf(v), i, c);
            if (!"pos".equals(columns[c])) {
              // rank is a label column (centered), not a right-aligned stat
              dataCell.asNumeric();
            }
            cells.add(dataCell);
          }
        }
        rows.add(new SyntheticTableRow(cells, this, "tableRow", "r-" + i,
            rowClass(zones, String.valueOf(row.get("pos")))));
        i++;
      } catch (final Exception e) {
        LOG.error("row skipped: {}", e.getMessage(), e);
        // null-safe: skip a row that fails to build
      }
    }
    return rows;
  }

  /**
   * Rows to render: if the node names {@code clubsAttr} (comma-separated request-attribute names,
   * each resolving to a club slug — e.g. "homeTeam,awayTeam" on match routes), render just those
   * clubs' rows as a mini-table slice. {@code clubs="match"} does the same for the two clubs of
   * the page's match. Else the usual position-ordered list.
   */
  private List<Map<String, Object>> selectRows(final int limit) {
    if ("match".equals(getResource().getValueMap().get("clubs", "all"))) {
      final String matchId = PageMatch.of(getRequest(), getResource());
      return standingsService.getStandingsRowsForClubs(
          Arrays.asList(PageMatch.club(matchId, false, matchService),
              PageMatch.club(matchId, true, matchService)));
    }
    final String clubsAttr = getResource().getValueMap().get("clubsAttr", "");
    if (!clubsAttr.isEmpty() && getRequest() != null) {
      final List<String> clubs = new ArrayList<>();
      for (final String attr : clubsAttr.split("\\s*,\\s*")) {
        final Object slug = getRequest().getAttribute(attr);
        if (slug != null && !String.valueOf(slug).isEmpty()) {
          clubs.add(String.valueOf(slug));
        }
      }
      if (!clubs.isEmpty()) {
        return standingsService.getStandingsRowsForClubs(clubs);
      }
    }
    return standingsService.getStandingsRows(limit);
  }

  /**
   * Zone → the fixed class the row is marked with: {@code league-qualify} or
   * {@code league-relegation}, null for any other row. Only the ACPL framework's League table
   * variation styles them (D-CMS-107); there is no per-row style setting on the table.
   */
  private String rowClass(final boolean zones, final String pos) {
    if (!zones || standingsService == null) {
      return null;
    }
    int p;
    try {
      p = Integer.parseInt(pos);
    } catch (final NumberFormatException e) {
      return null;
    }
    return classForZone(standingsService.getZone(p));
  }

  /**
   * The fixed class a row in a standings zone carries.
   *
   * @param zone the zone the standings service gives a position.
   * @return {@code league-qualify}, {@code league-relegation}, or null for any other zone.
   */
  static String classForZone(final String zone) {
    if ("qualify".equals(zone)) {
      return QUALIFY_CLASS;
    }
    if ("relegation".equals(zone)) {
      return RELEGATION_CLASS;
    }
    return null;
  }

  @Nonnull
  @Override
  public List<KestrosBasicComponentElement> getChildElements() {
    return new ArrayList<>(getRowElements());
  }

  private SyntheticTableCell cell(final String text, final int row, final int col)
      throws ComponentConfigurationException {
    return new SyntheticTableCell(text, this, "tableCell", "c-" + row + "-" + col);
  }

  private KestrosTableCell clubCell(final String slug, final String clubDisplay, final int row,
      final int col) throws ComponentConfigurationException {
    if (slug.isBlank()) {
      return cell("", row, col);
    }
    final Map<String, String> cell =
        standingsService.getClubCell(slug, clubDisplay, getResource().getPath());
    if (!clubDisplay.startsWith("rich")) {
      return cell(cell.get("label"), row, col);
    }
    return LeagueTableCells.asClub(
        LeagueTableCells.club(cell.get("slug"), cell.get("label"), cell.get("base"), false, this,
            "c-" + row + "-" + col).marked(CLUB_CLASS),
        cell.get("slug"), cell.get("label"), cell.get("base"), cell.get("linkClass"));
  }
}
