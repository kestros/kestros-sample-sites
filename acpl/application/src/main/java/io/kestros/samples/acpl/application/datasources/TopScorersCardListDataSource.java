package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.content.KestrosCard;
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
 * Top-scorers list: the page's own club ({@link TeamService#getTopScorerRows}), or the whole league
 * when {@code clubs} is "all" ({@link PlayerService#getLeagueLeaders}). Each scorer is a
 * {@link SyntheticScorerCard}.
 */
@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class TopScorersCardListDataSource extends AbstractLeagueCardListDataSource {

  private static final Logger LOG = LoggerFactory.getLogger(TopScorersCardListDataSource.class);

  @OSGiService
  @Optional
  private TeamService teamService;

  @OSGiService
  @Optional
  private PlayerService playerService;

  @Nonnull
  @Override
  public List<KestrosCard> getCardElements() {
    final List<KestrosCard> cards = new ArrayList<>();
    final boolean league = "all".equals(getResource().getValueMap().get("clubs", String.class));
    if (league ? playerService == null : teamService == null) {
      return cards;
    }
    final int limit = getResource().getValueMap().get("limit", 0);
    List<Map<String, String>> rows = league
        ? playerService.getLeagueLeaders("goals", limit > 0 ? limit : Integer.MAX_VALUE,
            contextPath())
        : teamService.getTopScorerRows(getTeam(), contextPath());
    if (limit > 0 && limit < rows.size()) {
      rows = rows.subList(0, limit);
    }
    int i = 0;
    for (final Map<String, String> row : rows) {
      try {
        cards.add(new SyntheticScorerCard(row.get("name"), row.get(league ? "value" : "goals"), row.get("href"),
            this, "card", "scorer-" + i));
        i++;
      } catch (final Exception e) {
        LOG.error("row skipped: {}", e.getMessage(), e);
        // null-safe
      }
    }
    return cards;
  }
}
