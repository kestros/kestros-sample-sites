package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.api.table.KestrosTableCell;
import io.kestros.cms.components.basic.api.table.KestrosTableRow;
import io.kestros.cms.components.basic.core.BaseContainerSyntheticResource;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class SyntheticTableRow extends BaseContainerSyntheticResource implements KestrosTableRow {

  private final List<KestrosTableCell> cells;
  private final String rowClass;

  public SyntheticTableRow(@Nonnull List<KestrosTableCell> cells,
      @Nonnull BaseSlingModelDataSource dataSource,
      @Nonnull String resourcePrefix,
      @Nullable String forcedResourceName) throws ComponentConfigurationException {
    this(cells, dataSource, resourcePrefix, forcedResourceName, null);
  }

  /**
   * Row the data source marks with a fixed class of its own (e.g. {@code league-qualify}). The
   * ACPL framework's row layout renders it next to the row's variations; only the framework's
   * League table variation styles it (D-CMS-107).
   */
  public SyntheticTableRow(@Nonnull List<KestrosTableCell> cells,
      @Nonnull BaseSlingModelDataSource dataSource,
      @Nonnull String resourcePrefix,
      @Nullable String forcedResourceName,
      @Nullable String rowClass) throws ComponentConfigurationException {
    super(dataSource, resourcePrefix, forcedResourceName);
    this.cells = cells;
    this.rowClass = rowClass;
  }

  /** The fixed class the data source marks this row with, or null. */
  @Nullable
  public String getRowClass() {
    return rowClass;
  }

  @Nonnull
  @Override
  public List<KestrosTableCell> getCellElements() {
    return new ArrayList<>(cells);
  }

  @Nonnull
  @Override
  public List<KestrosBasicComponentElement> getChildElements() {
    return new ArrayList<>(cells);
  }
}
