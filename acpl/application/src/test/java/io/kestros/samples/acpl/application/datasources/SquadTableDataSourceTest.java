package io.kestros.samples.acpl.application.datasources;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import io.kestros.cms.components.basic.api.content.KestrosImage;
import io.kestros.cms.components.basic.api.content.KestrosLink;
import io.kestros.cms.components.basic.api.content.KestrosText;
import io.kestros.cms.components.basic.api.table.KestrosTableCell;
import io.kestros.cms.componenttypes.api.models.ComponentVariation;
import io.kestros.cms.componenttypes.api.services.ComponentUiFrameworkViewRetrievalService;
import io.kestros.cms.componenttypes.api.services.ComponentVariationRetrievalService;
import io.kestros.cms.uiframeworks.api.models.UiFramework;
import io.kestros.samples.acpl.api.services.TeamService;
import java.io.File;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.testing.mock.sling.junit.SlingContext;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

/** The squad table's cells are basic elements, and only the shirt number asks for a bold look. */
public class SquadTableDataSourceTest {

  private static final String SITE = "/content/sites/acpl";
  private static final String CELL_VIEWS =
      "src/content/jcr_root/apps/kestros/commons/components/content/table-cell/acpl-framework/";

  @Rule
  public SlingContext context = new SlingContext();

  private SquadTableDataSource table;

  @Before
  public void setUp() throws Exception {
    final Resource resource = context.create().resource(SITE + "/team/jcr:content/main/table");
    final TeamService teams = mock(TeamService.class);
    when(teams.getSquadRows(anyString(), anyString())).thenReturn(List.of(
        Map.of("num", "9", "name", "Jo Reed", "href", SITE + "/players/jo-reed.html", "portrait",
            "/content/assets/acpl/portraits/jo-reed.png", "pos", "FW", "age", "24", "apps", "17",
            "goals", "8", "assists", "3")));

    table = spy(new SquadTableDataSource());
    final Field service = SquadTableDataSource.class.getDeclaredField("teamService");
    service.setAccessible(true);
    service.set(table, teams);
    doReturn(context.resourceResolver()).when(table).getResourceResolver();
    doReturn(resource).when(table).getResource();
    doReturn(null).when(table).getRequest();
    doReturn(mock(UiFramework.class)).when(table).getUiFramework();
    doReturn("default").when(table).getLayout(anyString());
    doReturn(new ArrayList<>()).when(table).getElementVariations(anyString(), anyString());
    doReturn(mock(ComponentVariationRetrievalService.class)).when(table)
        .getComponentVariationRetrievalService();
    doReturn(mock(ComponentUiFrameworkViewRetrievalService.class)).when(table)
        .getComponentUiFrameworkViewRetrievalService();
  }

  private List<? extends KestrosTableCell> cells() {
    return table.getRowElements().get(0).getCellElements();
  }

  @Test
  public void testCellsAreBasicElements() {
    final List<? extends KestrosTableCell> cells = cells();
    assertEquals(8, cells.size());
    assertEquals("9", cells.get(0).getText());
    assertEquals("Jo Reed",
        ((KestrosImage) cells.get(1).getCellContentElements().get(0)).getAltText());
    final KestrosLink name = (KestrosLink) cells.get(2).getCellContentElements().get(0);
    assertEquals("Jo Reed", name.getText());
    assertEquals(SITE + "/players/jo-reed.html", name.getHref());
    assertEquals("FW", ((KestrosText) cells.get(3).getCellContentElements().get(0)).getText());
    assertEquals("3", cells.get(7).getText());
  }

  @Test
  public void testOnlyTheShirtNumberAsksForTheBoldLayout() {
    final List<? extends KestrosTableCell> cells = cells();
    assertEquals("numbold", cells.get(0).getLayout());
    for (int i = 1; i < cells.size(); i++) {
      assertEquals("column " + i, "default", cells.get(i).getLayout());
    }
  }

  @Test
  public void testTheAuthorsCellLayoutWins() {
    doReturn("chosen").when(table).getLayout("tableCell");
    assertEquals("chosen", cells().get(0).getLayout());
  }

  @Test
  public void testTheAuthorsCellVariationsWin() {
    final ComponentVariation centered = mock(ComponentVariation.class);
    doReturn(List.of(centered)).when(table)
        .getElementVariations("tableCellVariations", KestrosTableCell.RESOURCE_TYPE);
    final KestrosTableCell number = cells().get(0);
    assertEquals("the bold layout shows no variations", "default", number.getLayout());
    assertEquals(List.of(centered), number.getVariations());
  }

  /** The Phase 4 framework has no bold number layout, so its cells keep their default one. */
  @Test
  public void testWhichFrameworksHaveTheBoldNumberLayout() {
    assertTrue(new File(CELL_VIEWS + "0.2.11/layouts/numbold/content.html").isFile());
    assertTrue(new File(CELL_VIEWS + "0.1.4/layouts/default/content.html").isFile());
    assertFalse(new File(CELL_VIEWS + "0.1.4/layouts/numbold").exists());
    assertFalse(new File(CELL_VIEWS + "0.0.1").exists());
  }
}
