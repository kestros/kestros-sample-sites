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
 * Dynamic-page filter for player detail pages: {@code /content/sites/<site>/players/<slug>.html} with
 * no real child page routes to the shared {@code player} template, with the player slug exposed as the
 * {@code player} request attribute (read by the player datasources). Modeled on {@link AcplTeamPageFilter}.
 */
@Component(service = {Filter.class, DynamicPageFilter.class})
@SlingServletFilter(scope = SlingServletFilterScope.REQUEST,
    pattern = AcplSitePaths.SITES + "/.*/players/(.*\\.html|[^.]*)",
    methods = "GET")
public class AcplPlayerPageFilter extends AbstractDynamicPageFilter {

  @Reference(cardinality = ReferenceCardinality.OPTIONAL, policyOption = ReferencePolicyOption.GREEDY)
  private LeagueDataService leagueDataService;

  @Nonnull
  @Override
  public String getDisplayName() {
    return "ACPL Player Detail";
  }

  @Nonnull
  @Override
  public String getFilterType() {
    return "acpl-player";
  }

  @Nullable
  @Override
  public Map<String, String> extractParameters(final String requestPath, final BaseSite site,
      final SlingHttpServletRequest request) {
    final String suffix = requestPath.substring(site.getResource().getPath().length());
    if (!suffix.startsWith("/players/")) {
      return null;
    }
    final String slug = suffix.substring("/players/".length()).replace(".", "").replace("/", "");
    if (leagueDataService == null) {
      return null;
    }
    final Map<String, Object> player = leagueDataService.getPlayer(slug);
    if (player == null || player.isEmpty()) {
      return null;
    }
    final Map<String, String> params = new HashMap<>();
    params.put("player", slug);
    // the player's club powers the sidebar modules (form, next fixture)
    if (player.get("club") != null) {
      params.put("team", String.valueOf(player.get("club")));
    }
    params.put("dynamicPageTitle", String.valueOf(player.getOrDefault("name", slug)));
    params.put("dynamicPageDescription",
        String.valueOf(leagueDataService.getClubName(String.valueOf(player.get("club")))));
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
