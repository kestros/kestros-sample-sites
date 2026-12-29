package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.api.table.KestrosTableHeader;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import io.kestros.cms.components.basic.core.BaseSyntheticResource;
import io.kestros.cms.componenttypes.api.models.ComponentVariation;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class SyntheticTableHeader extends BaseSyntheticResource implements KestrosTableHeader {

  private final String text;
  private final OfferedVariations offeredVariations;
  private final List<String> marks = new ArrayList<>();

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

  /**
   * Names what the heading stands over with a fixed class, where the site's framework knows it. Only
   * the framework gives it a look (D-CMS-107).
   */
  SyntheticTableHeader marked(@Nonnull final String mark) {
    marks.add(mark);
    return this;
  }

  /** Marks the heading as standing over figures, so it lines up with them. */
  public SyntheticTableHeader asNumeric() {
    return marked(SyntheticTableCell.NUMERIC_CLASS);
  }

  /** Whether figures stand under it; read by the ACPL framework versions up to 0.2.11. */
  public boolean getNumeric() {
    return marks.contains(SyntheticTableCell.NUMERIC_CLASS);
  }

  /** The heading's variations, with its marks where the site's framework knows them. */
  @Nonnull
  @Override
  public List<ComponentVariation> getVariations() {
    return offeredVariations.addTo(super.getVariations(), this, marks);
  }
}
