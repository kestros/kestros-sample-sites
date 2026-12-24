package io.kestros.samples.acpl.application.datasources;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;

/**
 * The player a page is about: the {@code player} of a player page's address, else the {@code player}
 * set on the component.
 */
final class PagePlayer {

  private static final String DEFAULT_PLAYER = "mateo-reyes";

  private PagePlayer() {
  }

  @Nonnull
  static String of(@Nullable final SlingHttpServletRequest request,
      @Nonnull final Resource resource) {
    final Object player = request == null ? null : request.getAttribute("player");
    if (player != null && StringUtils.isNotBlank(String.valueOf(player))) {
      return String.valueOf(player);
    }
    return StringUtils.defaultIfBlank(resource.getValueMap().get("player", String.class),
        DEFAULT_PLAYER);
  }
}
