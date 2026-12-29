package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.content.AnchorTarget;
import io.kestros.cms.components.basic.api.navigation.KestrosBreadCrumb;
import io.kestros.cms.components.basic.api.navigation.KestrosBreadCrumbs;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import io.kestros.cms.components.basic.core.content.link.KestrosLinkImpl;
import io.kestros.cms.components.basic.core.navigation.breadcrumbs.KestrosBreadCrumbImpl;
import io.kestros.samples.acpl.api.services.PlayerService;
import io.kestros.samples.acpl.api.services.TeamService;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;
import org.apache.commons.lang3.StringUtils;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.Optional;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Where a team or player page is on the site: Home, Clubs, the club and, on a player's page, the
 * player. One page serves every club or player, so its own ancestors do not name them. The data
 * source's {@code mode} says which of the two it is.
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

  @Nonnull
  @Override
  public List<KestrosBreadCrumb> getLinkElements() {
    final List<String[]> steps =
        "player".equals(DataSourceSettings.get(getResource(), "mode", "team")) ? toPlayer()
            : toTeam();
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

  @Nonnull
  private List<String[]> toTeam() {
    final Map<String, String> team = teamService == null ? Map.of()
        : teamService.getTeamHeader(PageClub.of(getRequest(), getResource()),
            getResource().getPath());
    return toClub(team.get("base"), team.get("name"),
        team.get("base") + "/teams/" + team.get("slug") + ".html");
  }

  @Nonnull
  private List<String[]> toPlayer() {
    final String slug = PagePlayer.of(getRequest(), getResource());
    final Map<String, String> player = playerService == null ? Map.of()
        : playerService.getPlayerHeader(slug, getResource().getPath());
    final List<String[]> steps =
        toClub(player.get("base"), player.get("club"), player.get("clubHref"));
    if (!steps.isEmpty()) {
      steps.add(new String[] {player.get("name"),
          player.get("base") + "/players/" + slug + ".html"});
    }
    return steps;
  }

  /** The steps down to a club; none when the league does not know it. */
  @Nonnull
  private static List<String[]> toClub(final String base, final String club, final String href) {
    final List<String[]> steps = new ArrayList<>();
    if (StringUtils.isNotBlank(club)) {
      steps.add(new String[] {"Home", base + ".html"});
      steps.add(new String[] {"Clubs", base + "/teams.html"});
      steps.add(new String[] {club, href});
    }
    return steps;
  }

  /** The steps come from the league data; there are none below the component. */
  @Nonnull
  @Override
  public List<Resource> getChildren() {
    return new ArrayList<>();
  }
}
