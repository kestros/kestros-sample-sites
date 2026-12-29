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

  /** The words on the button are the source's; the look prints them as they are. */
  @Test
  public void testTheButtonNamesTheFullStoryInTheHeroLook() throws Exception {
    assertEquals("Read the full story →", button("0.2.12", Map.of("cardLayout", "hero")));
    assertEquals("Read the full story →", button("0.2.11", Map.of("cardLayout", "story-hero")));
    assertEquals("Read story →", button("0.1.4", Map.of("cardLayout", "hero")));
    assertEquals("Read story →", button("0.2.12", Map.of("cardLayout", "horizontal")));
  }

  /** Without a pick the button keeps the hero's words, on a framework that has that look. */
  @Test
  public void testTheButtonIsTheSameWithoutAPickedLook() throws Exception {
    assertEquals("Read the full story →", button("0.2.12", Map.of()));
    assertEquals("Read story →", button("0.0.1", Map.of()));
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
