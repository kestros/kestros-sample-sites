package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.api.table.KestrosTable;
import io.kestros.cms.components.basic.api.table.KestrosTableCell;
import io.kestros.cms.components.basic.api.table.KestrosTableHeader;
import io.kestros.cms.components.basic.api.table.KestrosTableRow;
import io.kestros.cms.components.basic.core.BaseContainerSlingModelDataSource;
import io.kestros.samples.acpl.api.services.TeamService;
import java.util.ArrayList;
import java.util.Arrays;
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
 * Club squad table (#, photo, Name, Pos, Age, Apps, G, A). Thin adapter over
 * {@link TeamService#getSquadRows}; the club comes from the {@code team} route param on the dynamic
 * route, else the node's {@code club} property.
 */
@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class SquadTableDataSource extends BaseContainerSlingModelDataSource
    implements KestrosTable {

  private static final Logger LOG = LoggerFactory.getLogger(SquadTableDataSource.class);

  @OSGiService
  @Optional
  private TeamService teamService;

  private String getClub() {
    return PageClub.of(getRequest(), getResource());
  }

  @Nonnull
  @Override
  public List<KestrosTableHeader> getHeaderElements() {
    final List<KestrosTableHeader> headers = new ArrayList<>();
    final String[] labels = {"#", "", "Name", "Pos", "Age", "Apps", "G", "A"};
    for (int i = 0; i < labels.length; i++) {
      try {
        final SyntheticTableHeader h = new SyntheticTableHeader(labels[i], this, "tableHeader", "h-" + i);
        if (i >= 4) {
          h.asNumeric();
        }
        headers.add(h);
      } catch (final Exception e) {
        LOG.error("header cell {} failed; the table will misalign: {}", i, e.getMessage(), e);
        // null-safe
      }
    }
    return headers;
  }

  @Nonnull
  @Override
  public List<KestrosTableRow> getRowElements() {
    final List<KestrosTableRow> rows = new ArrayList<>();
    if (teamService == null) {
      return rows;
    }
    int i = 0;
    for (final Map<String, String> p
        : teamService.getSquadRows(getClub(), getResource().getPath())) {
      try {
        final List<KestrosTableCell> cells = Arrays.asList(
            cell(p.get("num"), i, 0).marked("league-number"),
            LeagueTableCells.image(p.get("portrait"), p.get("name"), p.get("href"), this,
                "c-" + i + "-1").marked("league-portrait"),
            LeagueTableCells.link(p.get("name"), p.get("href"), null, this, "c-" + i + "-2")
                .marked("league-player"),
            LeagueTableCells.text(p.get("pos"), this, "c-" + i + "-3")
                .marked("league-position"),
            cell(p.get("age"), i, 4).asNumeric(),
            cell(p.get("apps"), i, 5).asNumeric(),
            cell(p.get("goals"), i, 6).asNumeric(),
            cell(p.get("assists"), i, 7).asNumeric());
        rows.add(new SyntheticTableRow(cells, this, "tableRow", "r-" + i));
        i++;
      } catch (final Exception e) {
        LOG.error("row skipped: {}", e.getMessage(), e);
        // null-safe
      }
    }
    return rows;
  }

  @Nonnull
  @Override
  public List<KestrosBasicComponentElement> getChildElements() {
    return new ArrayList<>(getRowElements());
  }

  private SyntheticTableCell cell(final String text, final int row, final int col)
      throws ComponentConfigurationException {
    return new SyntheticTableCell(text == null ? "" : text, this, "tableCell",
        "c-" + row + "-" + col);
  }
}
