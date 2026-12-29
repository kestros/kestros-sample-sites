package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.api.table.KestrosTableCell;
import io.kestros.cms.components.basic.api.table.KestrosTableHeader;
import io.kestros.cms.components.basic.api.table.KestrosTableRow;
import io.kestros.samples.acpl.api.services.MatchService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.Optional;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** A basic table about one match, the one {@link PageMatch} names. */
@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public abstract class AbstractMatchDetailTableDataSource extends AbstractLeagueTableDataSource {

  private static final Logger LOG =
      LoggerFactory.getLogger(AbstractMatchDetailTableDataSource.class);

  @OSGiService
  @Optional
  private MatchService matchService;

  /**
   * Column headings.
   *
   * @param service match data.
   * @param matchId the match.
   * @return the headings, one per cell of a row.
   */
  @Nonnull
  protected abstract String[] getHeadings(@Nonnull MatchService service, @Nonnull String matchId);

  /**
   * Fixed class the heading of a column is marked with, which a framework may style (D-CMS-107).
   *
   * @param service match data.
   * @param matchId the match.
   * @param column the column, counted from 0.
   * @return the class, or null for none.
   */
  @Nullable
  protected String getHeadingClass(@Nonnull final MatchService service,
      @Nonnull final String matchId, final int column) {
    return null;
  }

  /**
   * What the rows show.
   *
   * @param service match data.
   * @param matchId the match.
   * @return one map per row.
   */
  @Nonnull
  protected abstract List<Map<String, String>> getRows(@Nonnull MatchService service,
      @Nonnull String matchId);

  /**
   * The cells of one row.
   *
   * @param row the row, as {@link #getRows} gives it.
   * @param name start of the cells' resource names.
   * @return the cells.
   * @throws ComponentConfigurationException when a cell cannot be built.
   */
  @Nonnull
  protected abstract List<KestrosTableCell> getCells(@Nonnull Map<String, String> row,
      @Nonnull String name) throws ComponentConfigurationException;

  /**
   * Fixed class the row is marked with, which a framework may style (D-CMS-107).
   *
   * @param row the row.
   * @return the class, or null for none.
   */
  @Nullable
  protected String getRowClass(@Nonnull final Map<String, String> row) {
    return null;
  }

  @Nonnull
  @Override
  public List<KestrosTableHeader> getHeaderElements() {
    final List<KestrosTableHeader> headers = new ArrayList<>();
    if (matchService == null) {
      return headers;
    }
    final String matchId = PageMatch.of(getRequest(), getResource());
    final String[] headings = getHeadings(matchService, matchId);
    for (int i = 0; i < headings.length; i++) {
      try {
        final SyntheticTableHeader header =
            new SyntheticTableHeader(headings[i], this, "tableHeader", "h-" + i);
        final String mark = getHeadingClass(matchService, matchId, i);
        headers.add(mark == null ? header : header.marked(mark));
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
    if (matchService == null) {
      return rows;
    }
    int i = 0;
    for (final Map<String, String> row
        : getRows(matchService, PageMatch.of(getRequest(), getResource()))) {
      try {
        rows.add(new SyntheticTableRow(getCells(row, "c-" + i + "-"), this, "tableRow", "r-" + i,
            getRowClass(row)));
        i++;
      } catch (final Exception e) {
        LOG.error("row skipped: {}", e.getMessage(), e);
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
