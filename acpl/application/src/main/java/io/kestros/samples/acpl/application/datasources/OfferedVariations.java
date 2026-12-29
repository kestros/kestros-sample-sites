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
 * The fixed classes a league data source marks its own rows, cells and headings with (D-CMS-107). A
 * mark is used only where the site's framework version offers it as a variation of that component,
 * so a framework that doesn't know it renders the plain element.
 */
final class OfferedVariations {

  private static final Logger LOG = LoggerFactory.getLogger(OfferedVariations.class);

  private OfferedVariations() {
  }

  /**
   * The author's variations followed by the marks the site offers for the element. One the author
   * chose already is not repeated.
   *
   * @param chosen variations the element has already.
   * @param element row, cell or heading the marks are for.
   * @param marks variation names, in the order they are wanted.
   * @return a new list.
   */
  @Nonnull
  static List<ComponentVariation> addTo(@Nonnull final List<ComponentVariation> chosen,
      @Nonnull final BaseSyntheticResource element, @Nonnull final List<String> marks) {
    final List<ComponentVariation> all = new ArrayList<>(chosen);
    if (marks.isEmpty()) {
      return all;
    }
    try {
      final List<ComponentVariation> offered =
          element.getComponentVariationRetrievalService().getComponentVariations(
              element.getComponentUiFrameworkViewRetrievalService()
                  .getResolvedComponentUiFrameworkView(element.getComponentResourceType(),
                      element.getUiFramework(), element.getResourceResolver()));
      for (final String mark : marks) {
        if (all.stream().noneMatch(variation -> mark.equals(variation.getName()))) {
          offered.stream().filter(variation -> mark.equals(variation.getName())).findFirst()
              .ifPresent(all::add);
        }
      }
    } catch (final ModelAdaptionException | ComponentViewRetrievalException exception) {
      LOG.debug("No variations offered for {}: {}", element.getParentPath(),
          exception.getMessage());
    }
    return all;
  }
}
