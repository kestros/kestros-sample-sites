package io.kestros.samples.acpl.application.datasources;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.content.KestrosButtonGroup;
import io.kestros.cms.components.basic.api.content.KestrosImage;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import io.kestros.cms.componenttypes.api.services.ComponentUiFrameworkViewRetrievalService;
import io.kestros.cms.componenttypes.api.services.ComponentVariationRetrievalService;
import io.kestros.cms.uiframeworks.api.models.UiFramework;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.testing.mock.sling.junit.SlingContext;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

/**
 * The matchweek groups and club cards must say something on a framework with no ACPL card layout of
 * its own (#1262), where the stock card layout draws only the description and the elements it finds
 * as child resources.
 */
public class StockCardFallbackTest {

  private static final String BASE = "/content/sites/acpl-p3-datasources";

  @Rule
  public SlingContext context = new SlingContext();

  private BaseSlingModelDataSource dataSource;

  @Before
  public void setUp() throws Exception {
    final Resource resource = context.create().resource("/content/acpl/jcr:content/cards");
    dataSource = mock(BaseSlingModelDataSource.class);
    when(dataSource.getResourceResolver()).thenReturn(context.resourceResolver());
    when(dataSource.getResource()).thenReturn(resource);
    when(dataSource.getUiFramework()).thenReturn(mock(UiFramework.class));
    when(dataSource.getLayout(anyString())).thenReturn("default");
    when(dataSource.getElementVariations(anyString(), anyString())).thenReturn(new ArrayList<>());
    when(dataSource.getComponentVariationRetrievalService()).thenReturn(
        mock(ComponentVariationRetrievalService.class));
    when(dataSource.getComponentUiFrameworkViewRetrievalService()).thenReturn(
        mock(ComponentUiFrameworkViewRetrievalService.class));
  }

  private static Map<String, String> row(final String home, final String away, final String key,
      final String value, final String id) {
    final Map<String, String> m = new LinkedHashMap<>();
    m.put("homeName", home);
    m.put("awayName", away);
    m.put(key, value);
    m.put("href", BASE + "/matches/" + id + ".html");
    return m;
  }

  @Test
  public void testMatchweekGroupHasItsTitleAndNamesEveryMatch() throws Exception {
    final List<Map<String, String>> matches = Arrays.asList(
        row("Harborside FC", "Oakvale Town", "score", "2 – 1", "1337"),
        row("Riverside", "Bayview", "time", "15:00", "1380"));
    final SyntheticMatchweekGroup group = new SyntheticMatchweekGroup("results-group",
        "Matchweek 17", BASE, "", matches, dataSource, "card", "mw-0");

    assertEquals("Matchweek 17", group.getTitleElement().getHeadingText());
    assertEquals("Harborside FC 2 – 1 Oakvale Town, Riverside v Bayview", group.getDescription());
    final List<KestrosBasicComponentElement> children = group.getChildElements();
    assertEquals("the title is a child", 1, children.size());
  }

  @Test
  public void testClubCardHasNameTitleCrestAndClubPageButton() throws Exception {
    final SyntheticClubCard club = new SyntheticClubCard("harborside", "Harborside FC",
        "Harborside", "Quay Park", "A Manager", "1", "12-3-2", BASE,
        BASE + "/teams/harborside.html", dataSource, "card", "club-0");

    assertEquals("Harborside FC", club.getTitleElement().getHeadingText());
    assertEquals(BASE + "/teams/harborside.html",
        club.getButtonGroupElement().getButtonsElements().get(0).getHref());
    final List<KestrosBasicComponentElement> children = club.getChildElements();
    assertEquals("title, crest and button group are children", 3, children.size());
    assertTrue("crest second", children.get(1) instanceof KestrosImage);
    assertTrue("button group third", children.get(2) instanceof KestrosButtonGroup);
  }
}
