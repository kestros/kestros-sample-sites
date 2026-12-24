package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.table.KestrosTable;
import io.kestros.cms.components.basic.api.table.KestrosTableCell;
import io.kestros.cms.components.basic.api.table.KestrosTableHeader;
import io.kestros.cms.components.basic.api.table.KestrosTableRow;
import io.kestros.cms.components.basic.core.BaseContainerSlingModelDataSource;
import io.kestros.samples.acpl.api.services.ScheduleService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.Optional;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * One matchweek's results or fixtures as a basic table: home club, score or kick-off, away club.
 * Which of the two it shows is the {@code mode} of the data source the author picked, not a setting
 * on the table (D-CMS-096); {@code limit} caps the rows. Results name clubs by their short code and
 * fixtures by their full name.
 */
@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class MatchTableDataSource extends BaseContainerSlingModelDataSource
    implements KestrosTable {

  private static final Logger LOG = LoggerFactory.getLogger(MatchTableDataSource.class);

  @OSGiService
  @Optional
  private ScheduleService scheduleService;

  private boolean isFixtures() {
    return "fixtures".equals(DataSourceSettings.get(getResource(), "mode", "results"));
  }

  /**
   * Column headings of a match table.
   *
   * @param fixtures whether the table shows fixtures rather than results
   * @return the three headings
   */
  static String[] headingsFor(final boolean fixtures) {
    return new String[] {"Home", fixtures ? "Kick-off" : "Score", "Away"};
  }

  @Nonnull
  @Override
  public List<KestrosTableHeader> getHeaderElements() {
    final List<KestrosTableHeader> headers = new ArrayList<>();
    final String[] headings = headingsFor(isFixtures());
    for (int i = 0; i < headings.length; i++) {
      try {
        headers.add(new SyntheticTableHeader(headings[i], this, "tableHeader", "h-" + i));
      } catch (final Exception e) {
        LOG.error("header cell {} failed; the table will misalign: {}", i, e.getMessage(), e);
      }
    }
    return headers;
  }

  @Nonnull
  @Override
  public List<KestrosTableRow> getRowElements() {
    final List<KestrosTableRow> rows = new ArrayList<>();
    if (scheduleService == null) {
      return rows;
    }
    final boolean fixtures = isFixtures();
    final int limit = getResource().getValueMap().get("limit", 0);
    final String path = getResource().getPath();
    final List<Map<String, String>> matches = fixtures
        ? scheduleService.getUpcomingFixtureRows(path, limit)
        : scheduleService.getRecentResultRows(path, limit);
    final String clubLabel = fixtures ? "Name" : "Code";
    int i = 0;
    for (final Map<String, String> m : matches) {
      try {
        final List<KestrosTableCell> cells = new ArrayList<>();
        cells.add(LeagueTableCells.club(m.get("homeSlug"), m.get("home" + clubLabel),
            m.get("base"), false, this, "c-" + i + "-0"));
        cells.add(LeagueTableCells.link(fixtures ? "vs" : m.get("mid"), m.get("href"),
            fixtures ? m.get("time") : null, this, "c-" + i + "-1"));
        cells.add(LeagueTableCells.club(m.get("awaySlug"), m.get("away" + clubLabel),
            m.get("base"), !fixtures, this, "c-" + i + "-2"));
        rows.add(new SyntheticTableRow(cells, this, "tableRow", "r-" + i));
        i++;
      } catch (final Exception e) {
        LOG.error("match skipped: {}", e.getMessage(), e);
      }
    }
    return rows;
  }

  @Nonnull
  @Override
  public List<KestrosBasicComponentElement> getChildElements() {
    return new ArrayList<>(getRowElements());
  }
}
