package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.content.KestrosCard;
import io.kestros.samples.acpl.api.services.MatchService;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nonnull;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.Optional;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** The match in a few sentences, as one basic card. */
@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class MatchOutlookCardListDataSource extends AbstractLeagueCardListDataSource {

  private static final Logger LOG = LoggerFactory.getLogger(MatchOutlookCardListDataSource.class);

  @OSGiService
  @Optional
  private MatchService matchService;

  @Nonnull
  @Override
  public List<KestrosCard> getCardElements() {
    final List<KestrosCard> cards = new ArrayList<>();
    final String outlook = matchService == null ? ""
        : matchService.getMatchOutlook(PageMatch.of(getRequest(), getResource()));
    if (outlook.isEmpty()) {
      return cards;
    }
    try {
      cards.add(new SyntheticDetailCard("The Story So Far", outlook, null, null, null, this,
          "card", "outlook"));
    } catch (final Exception e) {
      LOG.error("element could not be built: {}", e.getMessage(), e);
    }
    return cards;
  }
}
