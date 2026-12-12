package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.content.KestrosCard;
import io.kestros.cms.sitebuilding.api.models.BaseComponent;
import io.kestros.commons.structuredslingmodels.exceptions.NoValidAncestorException;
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
 * Related-stories card list for a story page (stories sharing a club, backfilled with other recent
 * stories). Thin adapter over {@link StoryService#getRelatedStoryCards}; the current story is the
 * story page the list sits on (its page name is the story's slug), count from {@code limit}
 * (default 3).
 */
@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class RelatedStoriesDataSource extends AbstractLeagueCardListDataSource {

  private static final Logger LOG = LoggerFactory.getLogger(RelatedStoriesDataSource.class);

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
    final String story = currentStory();
    final int limit = getResource().getValueMap().get("limit", 3);
    int i = 0;
    for (final Map<String, String> s
        : storyService.getRelatedStoryCards(story, contextPath(), limit)) {
      try {
        cards.add(new SyntheticStoryCard(s.get("headline"), s.get("excerpt"), s.get("image"),
            s.get("href"), s.get("category"), s.get("byline"), this, "card", "rel-" + i));
        i++;
      } catch (final Exception e) {
        LOG.error("row skipped: {}", e.getMessage(), e);
        // null-safe
      }
    }
    return cards;
  }

  /**
   * Slug of the story page this list sits on: the containing page's name, which is how story pages
   * are named. Empty when the list is not on a page, so no story is left out.
   */
  @Nonnull
  String currentStory() {
    try {
      final BaseComponent component = getResource().adaptTo(BaseComponent.class);
      if (component != null) {
        return component.getContainingPage().getName();
      }
    } catch (final NoValidAncestorException e) {
      LOG.error("{} is on no page; no story is left out of its related stories: {}",
          getResource().getPath().replaceAll("[\r\n]", ""),
          String.valueOf(e.getMessage()).replaceAll("[\r\n]", ""), e);
    }
    return "";
  }
}
