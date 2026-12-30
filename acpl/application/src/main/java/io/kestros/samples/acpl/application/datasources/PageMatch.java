package io.kestros.samples.acpl.application.datasources;

import io.kestros.samples.acpl.api.services.MatchService;
import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;

/**
 * The match a page is about: the {@code match} of a match page's address, else the {@code match}
 * set on the component. Blank means the featured match and {@code next} the next one to be played,
 * so the page templates show a match in the editor.
 */
final class PageMatch {

  private PageMatch() {
  }

  @Nonnull
  static String of(@Nullable final SlingHttpServletRequest request,
      @Nonnull final Resource resource) {
    final Object match = request == null ? null : request.getAttribute("match");
    if (match != null && StringUtils.isNotBlank(String.valueOf(match))) {
      return String.valueOf(match);
    }
    return resource.getValueMap().get("match", "");
  }

  /**
   * One of the match's two clubs.
   *
   * @param matchId the match, as {@link #of} gives it.
   * @param away whether the away club is wanted, in place of the home club.
   * @param matchService match data, or null when it is not running.
   * @return the club's slug, or an empty string when the match is unknown.
   */
  @Nonnull
  static String club(@Nonnull final String matchId, final boolean away,
      @Nullable final MatchService matchService) {
    if (matchService == null) {
      return "";
    }
    final List<Map<String, String>> clubs = matchService.getMatchClubs(matchId, "");
    return clubs.size() == 2 ? clubs.get(away ? 1 : 0).get("slug") : "";
  }
}
