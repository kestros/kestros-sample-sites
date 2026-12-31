package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.content.KestrosCard;
import io.kestros.samples.acpl.api.services.StoryService;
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
 * The featured (hero) story for the stories landing page. Thin adapter over
 * {@link StoryService#getFeaturedStoryCard}; one {@link SyntheticStoryCard}. The list's card layout
 * decides how it looks.
 */
@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class FeaturedStoryCardListDataSource extends AbstractLeagueCardListDataSource {

  private static final Logger LOG = LoggerFactory.getLogger(FeaturedStoryCardListDataSource.class);

  @OSGiService
  @Optional
  private StoryService storyService;

  @Nonnull
  @Override
  public List<KestrosCard> getCardElements() {
    final List<KestrosCard> cards = new ArrayList<>();
    if (storyService == null) {
      return cards;
    }
    final Map<String, String> s = storyService.getFeaturedStoryCard(contextPath());
    if (s.isEmpty()) {
      return cards;
    }
    try {
      cards.add(new SyntheticStoryCard(s.get("headline"), s.get("excerpt"),
          storyImage(s.get("image")),
          s.get("href"), s.get("category"), s.get("byline"), this, "card", "featured-story")
          .withOwnLayout("featured-story"));
    } catch (final Exception e) {
      LOG.error("element could not be built: {}", e.getMessage(), e);
      // null-safe
    }
    return cards;
  }
}
