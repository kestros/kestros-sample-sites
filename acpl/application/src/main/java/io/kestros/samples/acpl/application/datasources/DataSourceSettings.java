package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.componenttypes.api.models.ComponentTypeDataSource;
import io.kestros.cms.sitebuilding.api.models.BaseComponent;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.sling.api.resource.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Reads a setting off the data source an author picked for a component, rather than off the
 * component. Which list a component shows (results or fixtures, played or upcoming matchweeks) is
 * decided by picking a data source, so it is a property of the data source definition
 * ({@code datasources/<name>}), not a field the author fills in (D-CMS-096, #1178).
 */
public final class DataSourceSettings {

  private static final Logger LOG = LoggerFactory.getLogger(DataSourceSettings.class);

  private DataSourceSettings() {
  }

  /**
   * The {@code name} property of the data source picked for {@code component}.
   *
   * @param component the authored component node
   * @param name property on the data source definition
   * @param defaultValue returned when the component has no data source, or the data source does not
   *     set the property
   * @return the data source's value, else {@code defaultValue}
   */
  @Nonnull
  public static String get(@Nullable final Resource component, @Nonnull final String name,
      @Nonnull final String defaultValue) {
    final Resource definition = definition(component);
    if (definition == null) {
      return defaultValue;
    }
    return definition.getValueMap().get(name, defaultValue);
  }

  @Nullable
  private static Resource definition(@Nullable final Resource component) {
    if (component == null) {
      return null;
    }
    try {
      final BaseComponent base = component.adaptTo(BaseComponent.class);
      if (base == null) {
        return null;
      }
      final ComponentTypeDataSource dataSource = base.getDataSource();
      if (dataSource == null) {
        return null;
      }
      return component.getResourceResolver().getResource(dataSource.getPath());
    } catch (final RuntimeException e) {
      LOG.error("data source of {} could not be read; its default applies: {}",
          component.getPath().replaceAll("[\r\n]", ""),
          String.valueOf(e.getMessage()).replaceAll("[\r\n]", ""), e);
      return null;
    }
  }
}
