package io.kestros.samples.acpl.application.datasources;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.content.KestrosImage;
import io.kestros.cms.components.basic.api.content.KestrosLink;
import io.kestros.cms.components.basic.api.table.KestrosTableCell;
import io.kestros.cms.components.basic.api.table.KestrosTableRow;
import io.kestros.cms.componenttypes.api.services.ComponentUiFrameworkViewRetrievalService;
import io.kestros.cms.componenttypes.api.services.ComponentVariationRetrievalService;
import io.kestros.cms.uiframeworks.api.models.UiFramework;
import io.kestros.samples.acpl.api.services.PlayerService;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.testing.mock.sling.junit.SlingContext;
import org.junit.Rule;
import org.junit.Test;

/**
 * Player and club are readable in any framework, one without league cell layouts included (#1715).
 */
public class LeagueLeadersTableDataSourceTest {

  private static final String SITE = "/content/sites/acpl";

  @Rule
  public SlingContext context = new SlingContext();

  @Test
  public void testPlayerAndClubCellsAreBasicElements() throws Exception {
    final Resource resource = context.create().resource(SITE + "/jcr:content/main/table");
    final PlayerService players = mock(PlayerService.class);
    when(players.getLeagueLeaders(anyString(), anyInt(), anyString())).thenReturn(List.of(
        Map.of("name", "Jo Reed", "href", SITE + "/players/jo-reed.html", "clubSlug", "riverside",
            "club", "Riverside Town", "base", SITE, "value", "12")));

    final LeagueLeadersTableDataSource table = spy(new LeagueLeadersTableDataSource());
    final Field service = LeagueLeadersTableDataSource.class.getDeclaredField("playerService");
    service.setAccessible(true);
    service.set(table, players);
    doReturn(context.resourceResolver()).when(table).getResourceResolver();
    doReturn(resource).when(table).getResource();
    doReturn(mock(UiFramework.class)).when(table).getUiFramework();
    doReturn("default").when(table).getLayout(anyString());
    doReturn(new ArrayList<>()).when(table).getElementVariations(anyString(), anyString());
    doReturn(mock(ComponentVariationRetrievalService.class)).when(table)
        .getComponentVariationRetrievalService();
    doReturn(mock(ComponentUiFrameworkViewRetrievalService.class)).when(table)
        .getComponentUiFrameworkViewRetrievalService();

    final List<KestrosTableRow> rows = table.getRowElements();
    assertEquals(1, rows.size());
    final List<? extends KestrosTableCell> cells = rows.get(0).getCellElements();
    assertEquals(4, cells.size());

    final List<KestrosBasicComponentElement> player = cells.get(1).getCellContentElements();
    assertEquals("Jo Reed", ((KestrosLink) player.get(0)).getText());
    assertEquals(SITE + "/players/jo-reed.html", ((KestrosLink) player.get(0)).getHref());

    final List<KestrosBasicComponentElement> club = cells.get(2).getCellContentElements();
    assertEquals("Riverside Town crest", ((KestrosImage) club.get(0)).getAltText());
    assertEquals("Riverside Town", ((KestrosLink) club.get(1)).getText());
    assertEquals("12", cells.get(3).getText());
  }
}
