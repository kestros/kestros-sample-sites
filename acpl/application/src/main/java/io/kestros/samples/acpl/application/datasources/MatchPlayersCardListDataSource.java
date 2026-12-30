package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.content.KestrosCard;
import io.kestros.samples.acpl.api.services.MatchService;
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

/** The top scorer of each club of a match, as basic cards. */
@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class MatchPlayersCardListDataSource extends AbstractLeagueCardListDataSource {

  private static final Logger LOG = LoggerFactory.getLogger(MatchPlayersCardListDataSource.class);

  @OSGiService
  @Optional
  private MatchService matchService;

  @Nonnull
  @Override
  public List<KestrosCard> getCardElements() {
    final List<KestrosCard> cards = new ArrayList<>();
    if (matchService == null) {
      return cards;
    }
    final int limit = getResource().getValueMap().get("limit", 2);
    for (final Map<String, String> row : matchService.getPlayersToWatch(
        PageMatch.of(getRequest(), getResource()), contextPath())) {
      if (cards.size() >= limit) {
        break;
      }
      try {
        cards.add(new SyntheticDetailCard(row.get("name"),
            LeagueCardElements.line("#" + row.get("number"), row.get("pos"), row.get("detail")),
            row.get("portrait"), row.get("href"), "Full profile", this, "card", "player-" + cards.size()));
      } catch (final Exception e) {
        LOG.error("player skipped: {}", e.getMessage(), e);
      }
    }
    return cards;
  }
}
