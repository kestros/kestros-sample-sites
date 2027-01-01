package io.kestros.samples.acpl.application.filters;

import io.kestros.cms.sitebuilding.api.filters.DynamicPageFilter;
import io.kestros.cms.sitebuilding.api.models.BaseSite;
import io.kestros.cms.sitebuilding.core.filters.AbstractDynamicPageFilter;
import io.kestros.samples.acpl.api.services.LeagueDataService;
import io.kestros.samples.acpl.api.sites.AcplSitePaths;
import java.util.Calendar;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import javax.servlet.Filter;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.servlets.annotations.SlingServletFilter;
import org.apache.sling.servlets.annotations.SlingServletFilterScope;
import org.osgi.service.component.annotations.Component;
import org.osgi.service.component.annotations.Reference;
import org.osgi.service.component.annotations.ReferenceCardinality;
import org.osgi.service.component.annotations.ReferencePolicyOption;

/**
 * Dynamic-page filter for fixtures that have not been played yet:
 * {@code /content/sites/<site>/matches/<home>-vs-<away>.html} routes to the page claiming
 * {@code acpl-match-preview}, with the match id exposed as the {@code match} request attribute.
 *
 * <p>A played fixture is declined here and handled by {@link AcplMatchPageFilter}. The two used to
 * be one filter choosing its template in Java; a page names its filter now, so a second template is
 * a second filter type rather than a branch inside one.
 */
@Component(service = {Filter.class, DynamicPageFilter.class})
@SlingServletFilter(scope = SlingServletFilterScope.REQUEST,
    pattern = AcplSitePaths.SITES + "/.*/matches/(.*\\.html|[^.]*)",
    methods = "GET")
public class AcplMatchPreviewPageFilter extends AbstractDynamicPageFilter {

  @Reference(cardinality = ReferenceCardinality.OPTIONAL, policyOption = ReferencePolicyOption.GREEDY)
  private LeagueDataService leagueDataService;

  @Nonnull
  @Override
  public String getDisplayName() {
    return "ACPL Match Preview";
  }

  @Nonnull
  @Override
  public String getFilterType() {
    return "acpl-match-preview";
  }

  @Nullable
  @Override
  public Map<String, String> extractParameters(final String requestPath, final BaseSite site,
      final SlingHttpServletRequest request) {
    final String suffix = requestPath.substring(site.getResource().getPath().length());
    if (!suffix.startsWith("/matches/")) {
      return null;
    }
    final String matchId = suffix.substring("/matches/".length()).replace(".", "").replace("/", "");
    if (leagueDataService == null) {
      return null;
    }
    final Map<String, Object> match = leagueDataService.getMatch(matchId);
    if (match == null || match.isEmpty()) {
      return null;
    }
    if (Boolean.TRUE.equals(match.get("played"))) {
      // a played fixture is AcplMatchPageFilter's; declining passes it down the chain
      return null;
    }
    final String title = leagueDataService.getClubName(String.valueOf(match.get("home"))) + " vs "
        + leagueDataService.getClubName(String.valueOf(match.get("away")));
    final Map<String, String> params = new HashMap<>();
    params.put("match", matchId);
    params.put("homeTeam", String.valueOf(match.get("home")));
    params.put("awayTeam", String.valueOf(match.get("away")));
    params.put("dynamicPageTitle", title);
    params.put("dynamicPageDescription", String.valueOf(match.getOrDefault("venue", "")));
    return params;
  }

  @Nonnull
  @Override
  public String getMetadataTitle(@Nonnull final Map<String, String> parameters,
      @Nonnull final BaseSite site, @Nonnull final SlingHttpServletRequest request) {
    // Empty when there is no name: the head then prints the template page's own title
    return Objects.toString(parameters.get("dynamicPageTitle"), "");
  }

  @Nullable
  @Override
  public String getMetadataDescription(@Nonnull final Map<String, String> parameters,
      @Nonnull final BaseSite site, @Nonnull final SlingHttpServletRequest request) {
    return parameters.get("dynamicPageDescription");
  }

  @Nullable
  @Override
  public String getMetadataImage(@Nonnull final Map<String, String> parameters,
      @Nonnull final BaseSite site, @Nonnull final SlingHttpServletRequest request) {
    return null;
  }

  @Nullable
  @Override
  public Calendar getMetadataLastModified(@Nonnull final Map<String, String> parameters,
      @Nonnull final BaseSite site, @Nonnull final SlingHttpServletRequest request) {
    return null;
  }

  @Override
  public boolean isMetadataNoIndex(@Nonnull final Map<String, String> parameters,
      @Nonnull final BaseSite site, @Nonnull final SlingHttpServletRequest request) {
    return false;
  }

  @Nonnull
  @Override
  public Map<String, String> getAdditionalMetadata(@Nonnull final Map<String, String> parameters,
      @Nonnull final BaseSite site, @Nonnull final SlingHttpServletRequest request) {
    return Collections.emptyMap();
  }
}
