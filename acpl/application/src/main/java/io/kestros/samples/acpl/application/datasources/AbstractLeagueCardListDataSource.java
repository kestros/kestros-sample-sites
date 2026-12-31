package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.lists.KestrosCardList;
import io.kestros.cms.components.basic.core.BaseContainerSlingModelDataSource;
import io.kestros.cms.sitebuilding.api.models.BaseComponent;
import io.kestros.commons.structuredslingmodels.exceptions.NoValidAncestorException;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Shared base for the ACPL card-list datasources. Datasources are thin adapters: they read node
 * properties / route params here, call a domain service for display-ready data, and wrap the result
 * into synthetic resources — no computation of their own.
 */
public abstract class AbstractLeagueCardListDataSource extends BaseContainerSlingModelDataSource
    implements KestrosCardList {

  private static final Logger LOG =
      LoggerFactory.getLogger(AbstractLeagueCardListDataSource.class);

  private final OfferedVariations offeredVariations = new OfferedVariations();

  /** The list's marks lookup. Not a getter, so it is never written out with the list's data. */
  @Nonnull
  final OfferedVariations offeredVariations() {
    return offeredVariations;
  }

  /**
   * Value of a route parameter: the {@code name} request attribute set by a dynamic-page filter, else
   * the same-named node property, else {@code defaultValue}.
   */
  protected String getParam(final String name, final String defaultValue) {
    if (getRequest() != null && getRequest().getAttribute(name) != null) {
      final String value = String.valueOf(getRequest().getAttribute(name));
      if (!value.isEmpty()) {
        return value;
      }
    }
    return getResource().getValueMap().get(name, defaultValue);
  }

  /** Club slug from the {@code team} route param, else the node's {@code club} property. */
  protected String getTeam() {
    return PageClub.of(getRequest(), getResource());
  }

  /** This datasource's content path — passed to services so they can derive the site root. */
  protected String contextPath() {
    return getResource().getPath();
  }

  /**
   * A story's picture. When the list names a photos folder, the picture of the same file name in
   * that folder; otherwise the story's own.
   */
  @Nonnull
  String storyImage(@Nullable final String image) {
    final String own = image == null ? "" : image;
    final String folder = getResource().getValueMap().get("photosFolder", "").trim();
    if (folder.isEmpty() || own.isEmpty()) {
      return own;
    }
    return (folder.endsWith("/") ? folder : folder + "/") + own.substring(own.lastIndexOf('/') + 1);
  }

  /**
   * Slug of the story page this list sits on: the containing page's name, which is how story pages
   * are named. Empty when the list is not on a page.
   */
  @Nonnull
  String currentStory() {
    try {
      final BaseComponent component = getResource().adaptTo(BaseComponent.class);
      if (component != null) {
        return component.getContainingPage().getName();
      }
    } catch (final NoValidAncestorException e) {
      LOG.error("{} is on no page; it has no story of its own: {}",
          getResource().getPath().replaceAll("[\r\n]", ""),
          String.valueOf(e.getMessage()).replaceAll("[\r\n]", ""), e);
    }
    return "";
  }
}
