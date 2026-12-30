package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.api.table.KestrosTableCell;
import io.kestros.cms.components.basic.api.table.KestrosTableRow;
import io.kestros.cms.components.basic.core.BaseContainerSyntheticResource;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import io.kestros.cms.componenttypes.api.models.ComponentVariation;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class SyntheticTableRow extends BaseContainerSyntheticResource implements KestrosTableRow {

  private final List<KestrosTableCell> cells;
  private final String rowClass;
  private final OfferedVariations offeredVariations;

  public SyntheticTableRow(@Nonnull List<KestrosTableCell> cells,
      @Nonnull BaseSlingModelDataSource dataSource,
      @Nonnull String resourcePrefix,
      @Nullable String forcedResourceName) throws ComponentConfigurationException {
    this(cells, dataSource, resourcePrefix, forcedResourceName, null);
  }

  /**
   * Row the data source marks with a look of its own (e.g. {@code league-qualify}). A framework
   * version that knows the mark gets it as one of the row's variations; the versions up to 0.2.11 read
   * {@link #getRowClass()} instead (D-CMS-107).
   */
  public SyntheticTableRow(@Nonnull List<KestrosTableCell> cells,
      @Nonnull BaseSlingModelDataSource dataSource,
      @Nonnull String resourcePrefix,
      @Nullable String forcedResourceName,
      @Nullable String rowClass) throws ComponentConfigurationException {
    super(dataSource, resourcePrefix, forcedResourceName);
    this.offeredVariations = OfferedVariations.of(dataSource);
    this.cells = cells;
    this.rowClass = rowClass;
  }

  /** The fixed class the data source marks this row with, or null. */
  @Nullable
  public String getRowClass() {
    return rowClass;
  }

  /** The row's variations, with its mark where the site's framework knows it. */
  @Nonnull
  @Override
  public List<ComponentVariation> getVariations() {
    return offeredVariations.addTo(super.getVariations(), this,
        rowClass == null ? List.of() : List.of(rowClass));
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
