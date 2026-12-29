package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import io.kestros.cms.components.basic.core.BaseSyntheticResource;
import io.kestros.cms.componenttypes.api.exceptions.ComponentViewRetrievalException;
import io.kestros.cms.componenttypes.api.models.ComponentVariation;
import io.kestros.cms.componenttypes.api.services.ComponentUiFrameworkViewRetrievalService;
import io.kestros.cms.componenttypes.api.services.ComponentVariationRetrievalService;
import io.kestros.commons.structuredslingmodels.exceptions.ModelAdaptionException;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nonnull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Looks a league data source gives its own rows, cells and cell parts (D-CMS-107). A look is used
 * only where the site's framework version offers it as a variation of that component, so a
 * framework that doesn't know it renders the plain element.
 */
final class OfferedVariations {

  private static final Logger LOG = LoggerFactory.getLogger(OfferedVariations.class);

  private OfferedVariations() {
  }

  /**
   * The named variations the element's site offers for it.
   *
   * @param element row or cell the look is for.
   * @param names variation names, in the order they are wanted.
   * @return the offered ones, in that order; empty when there are none.
   */
  @Nonnull
  static List<ComponentVariation> of(@Nonnull final BaseSyntheticResource element,
      @Nonnull final List<String> names) {
    return of(element, element.getComponentVariationRetrievalService(),
        element.getComponentUiFrameworkViewRetrievalService(), names);
  }

  /**
   * The named variations the site offers for a part of a cell. The services come from the data
   * source, because the basic image element has none of its own when a data source builds it.
   *
   * @param element picture, link or text the look is for.
   * @param dataSource data source building the element.
   * @param names variation names, in the order they are wanted.
   * @return the offered ones, in that order; empty when there are none.
   */
  @Nonnull
  static List<ComponentVariation> of(@Nonnull final BaseSyntheticResource element,
      @Nonnull final BaseSlingModelDataSource dataSource, @Nonnull final List<String> names) {
    return of(element, dataSource.getComponentVariationRetrievalService(),
        dataSource.getComponentUiFrameworkViewRetrievalService(), names);
  }

  @Nonnull
  private static List<ComponentVariation> of(@Nonnull final BaseSyntheticResource element,
      @Nonnull final ComponentVariationRetrievalService variations,
      @Nonnull final ComponentUiFrameworkViewRetrievalService views,
      @Nonnull final List<String> names) {
    final List<ComponentVariation> found = new ArrayList<>();
    try {
      final List<ComponentVariation> offered = variations.getComponentVariations(
          views.getResolvedComponentUiFrameworkView(element.getComponentResourceType(),
              element.getUiFramework(), element.getResourceResolver()));
      for (final String name : names) {
        offered.stream().filter(variation -> name.equals(variation.getName())).findFirst()
            .ifPresent(found::add);
      }
    } catch (final ModelAdaptionException | ComponentViewRetrievalException exception) {
      LOG.debug("No variations offered for {}: {}", element.getParentPath(),
          exception.getMessage());
    }
    return found;
  }
}
