package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.core.BaseSyntheticResource;
import io.kestros.cms.componenttypes.api.exceptions.ComponentViewRetrievalException;
import io.kestros.cms.componenttypes.api.models.ComponentVariation;
import io.kestros.commons.structuredslingmodels.exceptions.ModelAdaptionException;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nonnull;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Looks a league data source gives its own rows and cells (D-CMS-107). A look is used only where
 * the site's framework version offers it as a variation of that component, so a framework that
 * doesn't know it renders the plain row or cell.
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
    final List<ComponentVariation> found = new ArrayList<>();
    try {
      final List<ComponentVariation> offered = element.getComponentVariationRetrievalService()
          .getComponentVariations(element.getComponentUiFrameworkViewRetrievalService()
              .getResolvedComponentUiFrameworkView(element.getComponentResourceType(),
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
