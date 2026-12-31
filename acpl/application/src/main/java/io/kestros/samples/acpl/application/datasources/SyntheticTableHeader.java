package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.api.table.KestrosTableHeader;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import io.kestros.cms.components.basic.core.BaseSyntheticResource;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class SyntheticTableHeader extends BaseSyntheticResource implements KestrosTableHeader {

  private final String text;
  private boolean numeric;

  public SyntheticTableHeader(@Nonnull String text,
      @Nonnull BaseSlingModelDataSource dataSource,
      @Nonnull String resourcePrefix,
      @Nullable String forcedResourceName) throws ComponentConfigurationException {
    super(dataSource, resourcePrefix, forcedResourceName);
    this.text = text;
  }

  @Nullable
  @Override
  public String getText() {
    return text;
  }

  /** Says the heading stands over figures. */
  public SyntheticTableHeader asNumeric() {
    this.numeric = true;
    return this;
  }

  /** Whether figures stand under it; read by the ACPL framework versions up to 0.2.11. */
  public boolean getNumeric() {
    return numeric;
  }
}
