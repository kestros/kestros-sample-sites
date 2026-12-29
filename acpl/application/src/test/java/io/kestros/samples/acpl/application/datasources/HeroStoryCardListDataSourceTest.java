package io.kestros.samples.acpl.application.datasources;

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
import java.util.LinkedHashMap;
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
}
