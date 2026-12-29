package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.api.table.KestrosTableHeader;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import io.kestros.cms.components.basic.core.BaseSyntheticResource;
import io.kestros.cms.componenttypes.api.models.ComponentVariation;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class SyntheticTableHeader extends BaseSyntheticResource implements KestrosTableHeader {

  private final String text;
  private final OfferedVariations offeredVariations;
  private boolean numeric;

  public SyntheticTableHeader(@Nonnull String text,
      @Nonnull BaseSlingModelDataSource dataSource,
      @Nonnull String resourcePrefix,
      @Nullable String forcedResourceName) throws ComponentConfigurationException {
    super(dataSource, resourcePrefix, forcedResourceName);
    this.offeredVariations = OfferedVariations.of(dataSource);
    this.text = text;
  }

  @Nullable
  @Override
  public String getText() {
    return text;
  }

  /** Marks the heading as standing over figures, so it lines up with them. */
  public SyntheticTableHeader asNumeric() {
    this.numeric = true;
    return this;
  }

  /** Whether figures stand under it; read by the ACPL framework versions up to 0.2.11. */
  public boolean getNumeric() {
    return numeric;
  }

  /** The heading's variations, with the figures mark where the site's framework knows it. */
  @Nonnull
  @Override
  public List<ComponentVariation> getVariations() {
    return offeredVariations.addTo(super.getVariations(), this,
        numeric ? List.of(SyntheticTableCell.NUMERIC_CLASS) : List.of());
  }
}
