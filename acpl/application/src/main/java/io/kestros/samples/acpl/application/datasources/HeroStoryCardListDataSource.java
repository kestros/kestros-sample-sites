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
 * One story as a hero: the featured one, or with {@code story="page"} the story of the page the list
 * sits on. The featured story links to its page and, when it is about a match, to the match. A page's
 * own story has no link, because it would point at the page being read. The list's card layout
 * decides how it looks.
 */
@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class HeroStoryCardListDataSource extends AbstractLeagueCardListDataSource {

  private static final Logger LOG = LoggerFactory.getLogger(HeroStoryCardListDataSource.class);

  /** Its first name; framework 0.3.0 has it as {@code hero}. */
  private static final String LOOK = "story-hero";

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
    final boolean ownStory =
        "page".equals(getResource().getValueMap().get("story", String.class));
    final Map<String, String> s = ownStory
        ? storyService.getStoryCard(currentStory(), contextPath())
        : storyService.getFeaturedStoryCard(contextPath());
    if (s.isEmpty()) {
      return cards;
    }
    try {
      final SyntheticStoryCard card = new SyntheticStoryCard(s.get("headline"), s.get("excerpt"),
          storyImage(s.get("image")),
          ownStory ? "" : s.get("href"), s.get("category"), s.get("byline"), this, "card",
          LOOK).withSecondButton("Full match stats", s.get("matchHref")).withOwnLayout(LOOK);
      if (LeagueCardElements.isShownIn(card, this, LOOK) && offeredVariations().hasLayout(card, LOOK)) {
        card.withButton("Read the full story →");
      }
      cards.add(card);
    } catch (final Exception e) {
      LOG.error("element could not be built: {}", e.getMessage(), e);
      // null-safe
    }
    return cards;
  }
}
