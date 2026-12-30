package io.kestros.samples.acpl.application.datasources;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.kestros.cms.components.basic.api.content.KestrosCard;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import io.kestros.cms.componenttypes.api.services.ComponentUiFrameworkViewRetrievalService;
import io.kestros.cms.componenttypes.api.services.ComponentVariationRetrievalService;
import io.kestros.cms.uiframeworks.api.models.UiFramework;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.testing.mock.sling.junit.SlingContext;
import org.junit.Rule;
import org.junit.Test;

/**
 * Match cards have a look of their own where the site's framework has it, but the card layout an
 * author picks on the list wins, and every card carries a title and text for that layout to show
 * (#2756).
 */
public class MatchCardLayoutTest {

  @Rule
  public SlingContext context = new SlingContext();

  private BaseSlingModelDataSource list(final String name, final String cardLayout)
      throws Exception {
    return list(name, cardLayout, "0.2.11");
  }

  private BaseSlingModelDataSource list(final String name, final String cardLayout,
      final String framework) throws Exception {
    final Map<String, Object> properties = new HashMap<>();
    if (cardLayout != null) {
      properties.put("cardLayout", cardLayout);
    }
    final Resource resource = context.create().resource("/content/" + name, properties);
    final BaseSlingModelDataSource source = mock(BaseSlingModelDataSource.class);
    when(source.getResourceResolver()).thenReturn(context.resourceResolver());
    when(source.getResource()).thenReturn(resource);
    when(source.getUiFramework()).thenReturn(mock(UiFramework.class));
    when(source.getLayout(anyString())).thenReturn(
        cardLayout == null || cardLayout.isEmpty() ? "default" : cardLayout);
    when(source.getElementVariations(anyString(), anyString())).thenReturn(new ArrayList<>());
    when(source.getComponentVariationRetrievalService()).thenReturn(
        mock(ComponentVariationRetrievalService.class));
    final ComponentUiFrameworkViewRetrievalService views =
        FrameworkSite.views(context, framework);
    when(source.getComponentUiFrameworkViewRetrievalService()).thenReturn(views);
    return source;
  }

  /** One card of every kind that has its own look, keyed by that look. */
  private Map<String, KestrosCard> cards(final BaseSlingModelDataSource source) throws Exception {
    final Map<String, String> info = new HashMap<>();
    info.put("homeName", "Harborside");
    info.put("awayName", "Oakvale");
    info.put("date", "Saturday 14 March");
    info.put("kickoff", "15:00");
    info.put("venue", "Harbor Park");
    final Map<String, String> played = new HashMap<>(info);
    played.put("score", "2 – 1");
    final Map<String, KestrosCard> cards = new LinkedHashMap<>();
    cards.put("result-row", new SyntheticMatchCard("result-row", "/s", "/m.html", "harborside",
        "HAR", "Harborside", "oakvale", "OAK", "Oakvale", "2-1", source, "card", "c1"));
    cards.put("match-header", new SyntheticMatchHeaderCard("harborside", "Harborside", "oakvale",
        "Oakvale", "2 – 1", "Matchweek 3", "/s", source, "card", "c2"));
    cards.put("match-preview-info", new SyntheticMatchPreviewCard(info, source, "card", "c3"));
    cards.put("stat-bar",
        new SyntheticStatBarCard("Shots", "12", "7", "63", "37", source, "card", "c4"));
    cards.put("stat-legend",
        new SyntheticStatLegendCard("Harborside", "Oakvale", source, "card", "c5"));
    cards.put("goal-row", new SyntheticGoalCard("23", "A. Reid", "/p.html", "harborside",
        "B. Cole", "/s", "home", source, "card", "c6"));
    cards.put("results-group", new SyntheticMatchweekGroup("results-group", "Matchweek 3", "/s",
        "", Arrays.asList(played, info), source, "card", "c7"));
    return cards;
  }

  @Test
  public void testCardsKeepTheirOwnLookWhenTheAuthorPickedNone() throws Exception {
    for (final Map.Entry<String, KestrosCard> card : cards(list("none", null)).entrySet()) {
      assertEquals(card.getKey(), card.getValue().getLayout());
    }
    assertEquals("result-row", cards(list("blank", "")).get("result-row").getLayout());
  }

  /** Framework 0.3.0, Bootstrap and Bulma have no layout for one kind of league card. */
  @Test
  public void testCardsAreInTheDefaultLookWithoutALookOfTheirOwn() throws Exception {
    for (final KestrosCard card : cards(list("showpiece", null, "0.3.0")).values()) {
      assertEquals("default", card.getLayout());
    }
  }

  @Test
  public void testTheLayoutPickedOnTheListWins() throws Exception {
    for (final Map.Entry<String, KestrosCard> card
        : cards(list("picked", "image-card")).entrySet()) {
      assertEquals(card.getKey(), "image-card", card.getValue().getLayout());
    }
  }

  @Test
  public void testEveryCardHasATitleAndText() throws Exception {
    final Map<String, KestrosCard> cards = cards(list("text", null));
    final List<String> titles = new ArrayList<>();
    for (final KestrosCard card : cards.values()) {
      titles.add(card.getTitleElement().getHeadingText());
    }
    assertEquals(Arrays.asList("Harborside v Oakvale", "Harborside 2 – 1 Oakvale",
        "Harborside v Oakvale", "Shots", "Harborside v Oakvale", "A. Reid", "Matchweek 3"),
        titles);
    assertEquals("Matchweek 3", cards.get("match-header").getDescription());
    assertEquals("Saturday 14 March · 15:00 · Harbor Park",
        cards.get("match-preview-info").getDescription());
    assertEquals("12 – 7", cards.get("stat-bar").getDescription());
    assertEquals("23' · Assist: B. Cole", cards.get("goal-row").getDescription());
    assertEquals("Harborside 2 – 1 Oakvale, Harborside v Oakvale",
        cards.get("results-group").getDescription());
  }

  @Test
  public void testAGoalWithNoAssistAndACardWithNoLink() throws Exception {
    final BaseSlingModelDataSource source = list("bare", null);
    for (final String assist : new String[] {"", null}) {
      assertEquals("23'", new SyntheticGoalCard("23", "A. Reid", "", "harborside", assist, "/s",
          "home", source, "card", "c1").getDescription());
    }
    final KestrosCard preview = new SyntheticMatchPreviewCard(
        Collections.singletonMap("venue", "Harbor Park"), source, "card", "c2");
    assertNull(preview.getButtonGroupElement());
    assertEquals("Harbor Park", preview.getDescription());
  }
}
