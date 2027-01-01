package io.kestros.samples.league.application.filters;

import io.kestros.cms.sitebuilding.api.filters.DynamicPageFilter;
import io.kestros.cms.sitebuilding.api.models.BaseSite;
import io.kestros.cms.sitebuilding.core.filters.AbstractDynamicPageFilter;
import io.kestros.samples.league.api.services.LeagueDataService;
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

@Component(service = {Filter.class, DynamicPageFilter.class})
@SlingServletFilter(scope = SlingServletFilterScope.REQUEST,
    pattern = "/content/sites/.*/teams/(.*\\.html|[^.]*)",
    methods = "GET")
public class LeagueTeamPageFilter extends AbstractDynamicPageFilter {

  @Reference(cardinality = ReferenceCardinality.OPTIONAL, policyOption = ReferencePolicyOption.GREEDY)
  private LeagueDataService leagueDataService;

  @Nonnull
  @Override
  public String getDisplayName() {
    return "Team Detail";
  }

  @Nonnull
  @Override
  public String getFilterType() {
    return "league-team";
  }

  @Nullable
  @Override
  public Map<String, String> extractParameters(String requestPath, BaseSite site,
      SlingHttpServletRequest request) {
    String sitePath = site.getResource().getPath();
    String suffix = requestPath.substring(sitePath.length());
    if (!suffix.startsWith("/teams/")) {
      return null;
    }
    String slug = suffix.substring("/teams/".length()).replace(".", "").replace("/", "");
    if (leagueDataService == null) {
      return null;
    }
    io.kestros.samples.league.api.models.Team team = leagueDataService.getTeam(slug);
    if (team == null) {
      return null;
    }
    Map<String, String> params = new HashMap<>();
    params.put("team-slug", slug);
    params.put("dynamicPageTitle", team.getName());
    params.put("dynamicPageDescription", team.getCity() + " - " + team.getStadium());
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
