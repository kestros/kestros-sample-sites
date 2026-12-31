package io.kestros.samples.acpl.application.datasources;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.kestros.cms.componenttypes.api.services.ComponentUiFrameworkViewRetrievalService;
import io.kestros.cms.componenttypes.api.services.ComponentVariationRetrievalService;
import io.kestros.samples.acpl.api.services.StoryService;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.sling.testing.mock.sling.junit.SlingContext;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

/** Which story the hero asks for: the featured one, or the story of the page it sits on. */
public class HeroStoryCardListDataSourceTest {

  @Rule
  public SlingContext context = new SlingContext();

  private StoryService storyService;

  @Before
  public void setUp() {
    context.addModelsForPackage("io.kestros.samples.acpl.application.datasources");
    storyService = mock(StoryService.class);
    when(storyService.getFeaturedStoryCard(anyString())).thenReturn(new LinkedHashMap<>());
    when(storyService.getStoryCard(anyString(), anyString())).thenReturn(new LinkedHashMap<>());
    context.registerService(StoryService.class, storyService);
    context.registerService(ComponentVariationRetrievalService.class,
        mock(ComponentVariationRetrievalService.class));
    context.registerService(ComponentUiFrameworkViewRetrievalService.class,
        mock(ComponentUiFrameworkViewRetrievalService.class));
  }

  private HeroStoryCardListDataSource hero(final Object... properties) {
    final HeroStoryCardListDataSource dataSource =
        context.create().resource("/content/acpl/jcr:content/hero", properties)
            .adaptTo(HeroStoryCardListDataSource.class);
    assertNotNull(dataSource);
    return dataSource;
  }

  @Test
  public void testTheFeaturedStoryIsTheDefault() {
    assertTrue(hero().getCardElements().isEmpty());

    verify(storyService).getFeaturedStoryCard("/content/acpl/jcr:content/hero");
    verify(storyService, never()).getStoryCard(anyString(), anyString());
  }

  @Test
  public void testAStoryPageShowsItsOwnStory() {
    assertTrue(hero("story", "page").getCardElements().isEmpty());

    verify(storyService).getStoryCard(anyString(), anyString());
    verify(storyService, never()).getFeaturedStoryCard(anyString());
  }

  /** The button says the same in every layout (#2756). */
  @Test
  public void testTheButtonSaysTheSameInEveryLayout() throws Exception {
    for (final String framework : List.of("0.3.0", "0.2.11", "0.0.1")) {
      for (final Map<String, Object> settings : List.of(Map.<String, Object>of(),
          Map.<String, Object>of("cardLayout", "hero"),
          Map.<String, Object>of("cardLayout", "horizontal"))) {
        assertEquals("Read story →", button(framework, settings));
      }
    }
  }

  private String button(final String framework, final Map<String, Object> settings)
      throws Exception {
    when(storyService.getFeaturedStoryCard(anyString())).thenReturn(new HashMap<>(Map.of(
        "headline", "Late winner", "excerpt", "It was close.", "image", "/late.jpg", "category",
        "Match report", "byline", "By J. Pell", "href", "/content/sites/acpl/stories/late.html")));
    return FrameworkSite.prepare(context, new HeroStoryCardListDataSource(), "storyService",
        storyService, framework, settings).getCardElements().get(0).getPrimaryButton().getText();
  }
}
