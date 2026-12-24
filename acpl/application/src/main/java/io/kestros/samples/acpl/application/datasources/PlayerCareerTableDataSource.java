package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.api.table.KestrosTable;
import io.kestros.cms.components.basic.api.table.KestrosTableCell;
import io.kestros.cms.components.basic.api.table.KestrosTableHeader;
import io.kestros.cms.components.basic.api.table.KestrosTableRow;
import io.kestros.cms.components.basic.core.BaseContainerSlingModelDataSource;
import io.kestros.samples.acpl.api.services.PlayerService;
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
 * A player's appearances, goals and assists by season. Thin adapter over
 * {@link PlayerService#getCareerRows}; the player comes from the {@code player} route param on the
 * dynamic route, else the node's {@code player} property.
 */
@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class PlayerCareerTableDataSource extends BaseContainerSlingModelDataSource
    implements KestrosTable {

  private static final Logger LOG = LoggerFactory.getLogger(PlayerCareerTableDataSource.class);

  @OSGiService
  @Optional
  private PlayerService playerService;

  private String getPlayerSlug() {
    if (getRequest() != null && getRequest().getAttribute("player") != null) {
      final String player = String.valueOf(getRequest().getAttribute("player"));
      if (!player.isEmpty()) {
        return player;
      }
    }
    return getResource().getValueMap().get("player", "harborside-mateo-reyes");
  }

  @Nonnull
  @Override
  public List<KestrosTableHeader> getHeaderElements() {
    final List<KestrosTableHeader> headers = new ArrayList<>();
    final String[] labels = {"Season", "Club", "Apps", "Goals", "Assists"};
    for (int i = 0; i < labels.length; i++) {
      try {
        final SyntheticTableHeader h = new SyntheticTableHeader(labels[i], this, "tableHeader", "h-" + i);
        if (i >= 2) {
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
    if (playerService == null) {
      return rows;
    }
    int i = 0;
    for (final Map<String, String> m
        : playerService.getCareerRows(getPlayerSlug(), getResource().getPath())) {
      try {
        final List<KestrosTableCell> cells = Arrays.asList(
            cell(m.get("season"), i, 0),
            m.get("clubSlug").isEmpty() ? cell("", i, 1)
                : LeagueTableCells.club(m.get("clubSlug"), m.get("club"), m.get("base"), false,
                    this, "c-" + i + "-1"),
            cell(m.get("apps"), i, 2).asNumeric(),
            cell(m.get("goals"), i, 3).asNumeric(),
            cell(m.get("assists"), i, 4).asNumeric());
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
