package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import io.kestros.cms.components.basic.core.BaseSyntheticResource;
import io.kestros.cms.componenttypes.api.exceptions.ComponentViewRetrievalException;
import io.kestros.cms.componenttypes.api.models.ComponentUiFrameworkView;
import io.kestros.cms.componenttypes.api.models.ComponentVariation;
import io.kestros.commons.structuredslingmodels.exceptions.ModelAdaptionException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import javax.annotation.Nonnull;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.resource.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The fixed classes a league data source marks its own rows, cells and headings with (D-CMS-107). A
 * framework version keeps the marks it knows in the {@code marks} folder of a component's view, next
 * to {@code variations}: the page finds them there by path, and the editor, which lists only
 * {@code variations}, never offers them to an author. A framework that doesn't know a mark renders
 * the plain element. The looks the league's own cards have are found here as well.
 *
 * <p>One of these serves a whole table or card list, so the framework is asked once for each mark and not once
 * for each cell.
 */
final class OfferedVariations {

  private static final Logger LOG = LoggerFactory.getLogger(OfferedVariations.class);

  private static final String MARKS_FOLDER = "/marks/";

  private static final String LAYOUTS_FOLDER = "/layouts/";

  /** On a layout that took the place of an older one: the name that one had. */
  private static final String REPLACES = "replaces";

  /** Path of the view that renders a component, by the component's resource type. */
  private final Map<String, Optional<String>> viewPaths = new HashMap<>();
  /** Marks looked for so far, by path. */
  private final Map<String, Optional<ComponentVariation>> marksByPath = new HashMap<>();

  /**
   * The marks lookup the elements of a data source share.
   *
   * @param dataSource data source building the table or the card list.
   * @return the table's or list's own, or a new one for a data source that is not the league's.
   */
  @Nonnull
  static OfferedVariations of(@Nonnull final BaseSlingModelDataSource dataSource) {
    if (dataSource instanceof AbstractLeagueTableDataSource) {
      return ((AbstractLeagueTableDataSource) dataSource).offeredVariations();
    }
    if (dataSource instanceof AbstractLeagueCardListDataSource) {
      return ((AbstractLeagueCardListDataSource) dataSource).offeredVariations();
    }
    return new OfferedVariations();
  }

  /**
   * The author's variations followed by the marks the site offers for the element. One the author
   * chose already is not repeated.
   *
   * @param chosen variations the element has already.
   * @param element row, cell or heading the marks are for.
   * @param marks mark names, in the order they are wanted.
   * @return a new list.
   */
  @Nonnull
  List<ComponentVariation> addTo(@Nonnull final List<ComponentVariation> chosen,
      @Nonnull final BaseSyntheticResource element, @Nonnull final List<String> marks) {
    final List<ComponentVariation> all = new ArrayList<>(chosen);
    for (final String mark : marks) {
      if (all.stream().noneMatch(variation -> mark.equals(variation.getName()))) {
        find(element, mark).ifPresent(all::add);
      }
    }
    return all;
  }

  /**
   * Whether the site's framework has a look for an element, under its first name or a later one.
   *
   * @param element card, row, cell or heading the look is for.
   * @param look first name of the look.
   * @return False when the element is drawn in another one.
   */
  boolean hasLayout(@Nonnull final BaseSyntheticResource element, @Nonnull final String look) {
    if (layout(element, look).isPresent()) {
      return true;
    }
    final Resource layouts = layout(element, "").orElse(null);
    if (layouts != null) {
      for (final Resource layout : layouts.getChildren()) {
        if (replaces(layout, look)) {
          return true;
        }
      }
    }
    return false;
  }

  /**
   * Whether the site's framework has a layout of exactly this name for an element. The framework
   * versions up to 0.2.11 have a layout for each kind of league cell and card; later ones, and
   * Bootstrap and Bulma, draw the same content in general ones.
   *
   * @param element card, row, cell or heading the layout is for.
   * @param name layout name.
   * @return False when there is no such layout.
   */
  boolean hasLayoutNamed(@Nonnull final BaseSyntheticResource element, @Nonnull final String name) {
    return layout(element, name).isPresent();
  }

  /**
   * Whether a layout is the later name of a look on the site's framework. The same layout name can
   * be another look on another framework version, so the layout itself says which one it replaces.
   *
   * @param element card, row, cell or heading the look is for.
   * @param layout layout name to check.
   * @param look first name of the look.
   * @return True when the layout took the look's place.
   */
  boolean isLaterNameOf(@Nonnull final BaseSyntheticResource element, @Nonnull final String layout,
      @Nonnull final String look) {
    return layout(element, layout).filter(found -> replaces(found, look)).isPresent();
  }

  @Nonnull
  private Optional<Resource> layout(@Nonnull final BaseSyntheticResource element,
      @Nonnull final String name) {
    return viewPath(element).map(view -> element.getResourceResolver()
        .getResource(StringUtils.removeEnd(view + LAYOUTS_FOLDER + name, "/")));
  }

  private static boolean replaces(@Nonnull final Resource layout, @Nonnull final String look) {
    return look.equals(layout.getValueMap().get(REPLACES, String.class));
  }

  @Nonnull
  private Optional<String> viewPath(@Nonnull final BaseSyntheticResource element) {
    return viewPaths.computeIfAbsent(element.getComponentResourceType(),
        type -> findViewPath(element, type));
  }

  @Nonnull
  private Optional<ComponentVariation> find(@Nonnull final BaseSyntheticResource element,
      @Nonnull final String mark) {
    return viewPath(element).flatMap(
        view -> marksByPath.computeIfAbsent(view + MARKS_FOLDER + mark,
            path -> findMark(element, path)));
  }

  @Nonnull
  private static Optional<String> findViewPath(@Nonnull final BaseSyntheticResource element,
      @Nonnull final String resourceType) {
    try {
      return Optional.ofNullable(element.getComponentUiFrameworkViewRetrievalService()
          .getResolvedComponentUiFrameworkView(resourceType, element.getUiFramework(),
              element.getResourceResolver())).map(ComponentUiFrameworkView::getPath);
    } catch (final ModelAdaptionException | ComponentViewRetrievalException exception) {
      LOG.debug("No view, so no marks, for {}: {}", resourceType, exception.getMessage());
      return Optional.empty();
    }
  }

  @Nonnull
  private static Optional<ComponentVariation> findMark(
      @Nonnull final BaseSyntheticResource element, @Nonnull final String path) {
    try {
      return Optional.ofNullable(element.getComponentVariationRetrievalService()
          .getComponentVariation(path, element.getResourceResolver()));
    } catch (final ModelAdaptionException exception) {
      LOG.debug("The site's framework has no {}: {}", path, exception.getMessage());
      return Optional.empty();
    }
  }
}
