package io.kestros.samples.acpl.application.datasources;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;

/**
 * The club a page is about: the {@code team} of a team page's address, else the {@code club} set on
 * the component.
 */
final class PageClub {

  private static final String DEFAULT_CLUB = "harborside";

  private PageClub() {
  }

  @Nonnull
  static String of(@Nullable final SlingHttpServletRequest request,
      @Nonnull final Resource resource) {
    final Object team = request == null ? null : request.getAttribute("team");
    if (team != null && StringUtils.isNotBlank(String.valueOf(team))) {
      return String.valueOf(team);
    }
    return StringUtils.defaultIfBlank(resource.getValueMap().get("club", String.class),
        DEFAULT_CLUB);
  }
}
