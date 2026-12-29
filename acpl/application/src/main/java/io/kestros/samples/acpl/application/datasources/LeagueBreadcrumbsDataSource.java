package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.content.AnchorTarget;
import io.kestros.cms.components.basic.api.navigation.KestrosBreadCrumb;
import io.kestros.cms.components.basic.api.navigation.KestrosBreadCrumbs;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import io.kestros.cms.components.basic.core.content.link.KestrosLinkImpl;
import io.kestros.cms.components.basic.core.navigation.breadcrumbs.KestrosBreadCrumbImpl;
import io.kestros.samples.acpl.api.services.MatchService;
import io.kestros.samples.acpl.api.services.PlayerService;
import io.kestros.samples.acpl.api.services.TeamService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.Optional;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Where a team, player or match page is on the site: Home, Clubs, the club and, on a player's page,
 * the player; or Home, Results (Schedule before the match) and the match. One page serves every one
 * of them, so its own ancestors do not name them. The data source's {@code mode} says which it is.
 */
@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class LeagueBreadcrumbsDataSource extends BaseSlingModelDataSource
    implements KestrosBreadCrumbs {

  private static final Logger LOG = LoggerFactory.getLogger(LeagueBreadcrumbsDataSource.class);

  @OSGiService
  @Optional
  private TeamService teamService;

  @OSGiService
  @Optional
  private PlayerService playerService;

  @OSGiService
  @Optional
  private MatchService matchService;

  @Nonnull
  @Override
  public List<KestrosBreadCrumb> getLinkElements() {
    final String mode = DataSourceSettings.get(getResource(), "mode", "team");
    final List<String[]> steps =
        "player".equals(mode) ? toPlayer() : "match".equals(mode) ? toMatch() : toTeam();
    final List<KestrosBreadCrumb> trail = new ArrayList<>();
    try {
      for (int i = 0; i < steps.size(); i++) {
        final String[] step = steps.get(i);
        trail.add(new KestrosBreadCrumbImpl(
            new KestrosLinkImpl(step[0], step[1], null, AnchorTarget.SAME_WINDOW, null, null, null,
                null, this, "crumb", "crumb-" + i), i == 0, i == steps.size() - 1, this, "crumb",
            "crumb-" + i));
      }
    } catch (final Exception e) {
      LOG.error("breadcrumbs left out: {}", e.getMessage(), e);
      return new ArrayList<>();
    }
    return trail;
  }

  /** The steps down to a club; none when the league does not know it. */
  @Nonnull
  private List<String[]> toTeam() {
    final Map<String, String> team = teamService == null ? Map.of()
        : teamService.getTeamHeader(PageClub.of(getRequest(), getResource()),
            getResource().getPath());
    final List<String[]> steps = new ArrayList<>();
    if (!team.isEmpty()) {
      steps.addAll(toClubs(team.get("base")));
      steps.add(toClub(team));
    }
    return steps;
  }

  /** The steps down to a player; their club is one only when it has a page on the site. */
  @Nonnull
  private List<String[]> toPlayer() {
    final String slug = PagePlayer.of(getRequest(), getResource());
    final Map<String, String> player = playerService == null ? Map.of()
        : playerService.getPlayerHeader(slug, getResource().getPath());
    final List<String[]> steps = new ArrayList<>();
    if (!player.isEmpty()) {
      steps.addAll(toClubs(player.get("base")));
      final Map<String, String> team = teamService == null ? Map.of()
          : teamService.getTeamHeader(player.get("clubSlug"), getResource().getPath());
      if (!team.isEmpty()) {
        steps.add(toClub(team));
      }
      steps.add(new String[] {player.get("name"),
          player.get("base") + "/players/" + slug + ".html"});
    }
    return steps;
  }

  /** The steps down to a match; none when the league does not know it. */
  @Nonnull
  private List<String[]> toMatch() {
    final String match = PageMatch.of(getRequest(), getResource());
    final Map<String, String> header = matchService == null ? Map.of()
        : matchService.getMatchHeader(match, getResource().getPath());
    final List<String[]> steps = new ArrayList<>();
    if (!header.isEmpty()) {
      final String base = header.get("base");
      steps.add(new String[] {"Home", base + ".html"});
      steps.add("true".equals(header.get("played"))
          ? new String[] {"Results", base + "/results.html"}
          : new String[] {"Schedule", base + "/schedule.html"});
      steps.add(new String[] {(String) matchService.getMatchSummary(match).get("title"),
          header.get("href")});
    }
    return steps;
  }

  @Nonnull
  private static List<String[]> toClubs(final String base) {
    return List.of(new String[] {"Home", base + ".html"},
        new String[] {"Clubs", base + "/teams.html"});
  }

  @Nonnull
  private static String[] toClub(final Map<String, String> team) {
    return new String[] {team.get("name"),
        team.get("base") + "/teams/" + team.get("slug") + ".html"};
  }

  /** The steps come from the league data; there are none below the component. */
  @Nonnull
  @Override
  public List<Resource> getChildren() {
    return new ArrayList<>();
  }
}
