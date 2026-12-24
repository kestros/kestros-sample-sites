package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.api.table.KestrosTableCell;
import io.kestros.cms.components.basic.api.table.KestrosTableRow;
import io.kestros.cms.components.basic.core.BaseContainerSyntheticResource;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import io.kestros.cms.componenttypes.api.exceptions.ComponentViewRetrievalException;
import io.kestros.cms.componenttypes.api.models.ComponentVariation;
import io.kestros.commons.structuredslingmodels.exceptions.ModelAdaptionException;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class SyntheticTableRow extends BaseContainerSyntheticResource implements KestrosTableRow {

  private static final Logger LOG = LoggerFactory.getLogger(SyntheticTableRow.class);

  private final List<KestrosTableCell> cells;
  private final String rowClass;

  public SyntheticTableRow(@Nonnull List<KestrosTableCell> cells,
      @Nonnull BaseSlingModelDataSource dataSource,
      @Nonnull String resourcePrefix,
      @Nullable String forcedResourceName) throws ComponentConfigurationException {
    this(cells, dataSource, resourcePrefix, forcedResourceName, null);
  }

  /**
   * Row the data source marks with a look of its own (e.g. {@code league-qualify}). A framework
   * version that offers the look as a table row variation gets it as one of the row's variations;
   * versions before 0.1.4 read {@link #getRowClass()} instead (D-CMS-107).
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

  /** The row's variations, with the one the data source marked it with when the site offers it. */
  @Nonnull
  @Override
  public List<ComponentVariation> getVariations() {
    final List<ComponentVariation> variations = super.getVariations();
    if (rowClass == null) {
      return variations;
    }
    try {
      for (final ComponentVariation offered : getComponentVariationRetrievalService()
          .getComponentVariations(getComponentUiFrameworkViewRetrievalService()
              .getResolvedComponentUiFrameworkView(getComponentResourceType(), getUiFramework(),
                  getResourceResolver()))) {
        if (rowClass.equals(offered.getName())) {
          variations.add(offered);
        }
      }
    } catch (final ModelAdaptionException | ComponentViewRetrievalException exception) {
      LOG.debug("No table row variations for {}: {}", getParentPath(), exception.getMessage());
    }
    return variations;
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
