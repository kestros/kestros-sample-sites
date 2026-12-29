package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.content.KestrosCard;
import io.kestros.samples.acpl.api.services.PlayerService;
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
 * Player-detail header, keyed on the {@code player} route param. Thin adapter over
 * {@link PlayerService#getPlayerHeader}; one {@link SyntheticPlayerHeaderCard} in the
 * card layout chosen on the list.
 */
@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class PlayerHeaderCardListDataSource extends AbstractLeagueCardListDataSource {

  private static final Logger LOG = LoggerFactory.getLogger(PlayerHeaderCardListDataSource.class);

  @OSGiService
  @Optional
  private PlayerService playerService;

  @Nonnull
  @Override
  public List<KestrosCard> getCardElements() {
    final List<KestrosCard> cards = new ArrayList<>();
    if (playerService == null) {
      return cards;
    }
    final Map<String, String> header =
        playerService.getPlayerHeader(PagePlayer.of(getRequest(), getResource()), contextPath());
    if (header.isEmpty()) {
      return cards;
    }
    try {
      cards.add(new SyntheticPlayerHeaderCard(header.get("name"), header.get("club"),
          header.get("clubHref"), header.get("number"), header.get("pos"), header.get("meta"),
          header.get("photo"), header.get("base"), this, "card", "player-header")
          .withClubColor(header.get("clubColor")).withClub(header.get("clubSlug")));
    } catch (final Exception e) {
      LOG.error("element could not be built: {}", e.getMessage(), e);
      // null-safe
    }
    return cards;
  }
}
