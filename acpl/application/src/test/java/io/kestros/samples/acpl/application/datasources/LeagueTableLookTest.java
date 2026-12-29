package io.kestros.samples.acpl.application.datasources;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.content.KestrosImage;
import io.kestros.cms.components.basic.api.content.KestrosLink;
import io.kestros.cms.components.basic.api.content.KestrosText;
import io.kestros.cms.components.basic.api.table.KestrosTable;
import io.kestros.cms.components.basic.api.table.KestrosTableCell;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import io.kestros.cms.componenttypes.api.models.ComponentUiFrameworkView;
import io.kestros.cms.componenttypes.api.models.ComponentVariation;
import io.kestros.cms.componenttypes.api.services.ComponentUiFrameworkViewRetrievalService;
import io.kestros.cms.componenttypes.api.services.ComponentVariationRetrievalService;
import io.kestros.cms.uiframeworks.api.models.UiFramework;
import io.kestros.samples.acpl.api.services.PlayerService;
import io.kestros.samples.acpl.api.services.StandingsService;
import io.kestros.samples.acpl.api.services.TeamService;
import java.io.File;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.xml.parsers.DocumentBuilderFactory;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.testing.mock.sling.junit.SlingContext;
import org.junit.Rule;
import org.junit.Test;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 * The league tables give their own crests, names and badges a look, so a page sets none for them
 * (D-CMS-107). What a framework offers is read from its own variation folders.
 */
public class LeagueTableLookTest {

  private static final String SITE = "/content/sites/acpl";
  private static final String VIEWS =
      "src/content/jcr_root/apps/kestros/commons/components/content/";
  private static final String BULMA = "0.2.11";
  private static final String BOOTSTRAP = "0.1.4";
  private static final String NO_VARIATIONS = "0.0.1";

  @Rule
  public SlingContext context = new SlingContext();

  @Test
  public void testStandings() throws Exception {
    final List<String> look = List.of("img: crest-sm me-2", "a: club-link fw-semibold");
    assertEquals("the standings page", look, club(standings(BULMA, Map.of())));
    assertEquals("the match preview", look, club(standings(BULMA, Map.of("columns", "compact"))));
  }

  @Test
  public void testMiniStandingsLeaveTheWeightAndSpacingToTheTable() throws Exception {
    assertEquals(List.of("img: crest-sm", "a: club-link"),
        club(standings(BULMA, Map.of("columns", "mini"))));
  }

  @Test
  public void testLeaders() throws Exception {
    final List<List<String>> cells = cells(leaders(BULMA));
    assertEquals(List.of("a: club-link"), cells.get(1));
    assertEquals(List.of("img: crest-sm me-2", "a: club-link"), cells.get(2));
  }

  @Test
  public void testLastMatches() throws Exception {
    final List<List<String>> cells = cells(lastMatches(BULMA));
    assertEquals(List.of("img: crest-sm", "a: club-link"), cells.get(1));
    assertEquals(List.of("p: mb-0"), cells.get(2));
    assertEquals(List.of("a: club-link"), cells.get(3));
  }

  @Test
  public void testSquad() throws Exception {
    final List<List<String>> cells = cells(squad(BULMA, Map.of()));
    assertEquals(List.of("img: squad-portrait"), cells.get(1));
    assertEquals(List.of("a: squad-name fw-semibold"), cells.get(2));
    assertEquals(List.of("p: badge bg-light border mb-0"), cells.get(3));
  }

  /** Only names the Phase 4 framework offers itself; its table styles already say the same. */
  @Test
  public void testBootstrapFramework() throws Exception {
    assertEquals(List.of("img: ", "a: club-link fw-semibold"),
        club(standings(BOOTSTRAP, Map.of())));
    assertEquals(List.of("img: ", "a: club-link"),
        club(standings(BOOTSTRAP, Map.of("columns", "mini"))));
    assertEquals(List.of("a: club-link"), cells(leaders(BOOTSTRAP)).get(1));
    assertEquals(List.of("p: mb-0"), cells(lastMatches(BOOTSTRAP)).get(2));
    final List<List<String>> squad = cells(squad(BOOTSTRAP, Map.of()));
    assertEquals(List.of("img: "), squad.get(1));
    assertEquals(List.of("a: fw-semibold"), squad.get(2));
    assertEquals(List.of("p: mb-0"), squad.get(3));
  }

  @Test
  public void testFrameworkWithoutVariationsStaysPlain() throws Exception {
    assertEquals(List.of("img: ", "a: "), club(standings(NO_VARIATIONS, Map.of())));
    assertEquals(List.of("p: "), cells(squad(NO_VARIATIONS, Map.of())).get(3));
  }

  /** The basic element's own setting decides alone; the source only fills in where there is none. */
  @Test
  public void testVariationsSetInContentWin() throws Exception {
    final List<List<String>> cells = cells(squad(BULMA,
        Map.of("linkVariations", new String[] {"club-link"})));
    assertEquals(List.of("a: club-link"), cells.get(2));
    assertEquals("the others keep the look", List.of("img: squad-portrait"), cells.get(1));
  }

  private static List<String> club(final KestrosTable table) {
    return cells(table).get(1);
  }

  /** Each cell of the first row, as its parts' tags with the classes the views print on them. */
  private static List<List<String>> cells(final KestrosTable table) {
    final List<List<String>> cells = new ArrayList<>();
    for (final KestrosTableCell cell : table.getRowElements().get(0).getCellElements()) {
      cells.add(cell.getCellContentElements().stream()
          .map(part -> tag(part) + ": " + part.getInlineVariations())
          .collect(Collectors.toList()));
    }
    return cells;
  }

  private static String tag(final KestrosBasicComponentElement part) {
    return part instanceof KestrosImage ? "img" : part instanceof KestrosLink ? "a"
        : part instanceof KestrosText ? "p" : part.getClass().getSimpleName();
  }

  private KestrosTable standings(final String framework, final Map<String, Object> settings)
      throws Exception {
    final StandingsService service = mock(StandingsService.class);
    when(service.getStandingsRows(anyInt())).thenReturn(
        List.of(Map.of("pos", "1", "club", "riverside", "p", "17", "pts", "40")));
    when(service.getClubCell(anyString(), anyString(), anyString())).thenReturn(
        Map.of("slug", "riverside", "label", "Riverside Town", "base", SITE));
    final Map<String, Object> all = new HashMap<>(settings);
    all.put("clubDisplay", "rich-name");
    return prepare(new StandingsTableDataSource(), "standingsService", service, framework, all);
  }

  private KestrosTable leaders(final String framework) throws Exception {
    final PlayerService service = mock(PlayerService.class);
    when(service.getLeagueLeaders(anyString(), anyInt(), anyString())).thenReturn(List.of(
        Map.of("name", "Jo Reed", "href", "/jo-reed.html", "clubSlug", "riverside", "club",
            "Riverside Town", "base", SITE, "value", "12")));
    return prepare(new LeagueLeadersTableDataSource(), "playerService", service, framework,
        Map.of());
  }

  private KestrosTable lastMatches(final String framework) throws Exception {
    final PlayerService service = mock(PlayerService.class);
    when(service.getLast5Rows(any(), anyString())).thenReturn(List.of(
        Map.of("mw", "17", "oppSlug", "riverside", "opp", "Riverside Town", "base", SITE, "venue",
            "Home", "res", "W 2 – 1", "href", "/1.html", "g", "1", "a", "0", "rating", "7.8")));
    return prepare(new PlayerLast5TableDataSource(), "playerService", service, framework,
        Map.of("player", "jo-reed"));
  }

  private KestrosTable squad(final String framework, final Map<String, Object> settings)
      throws Exception {
    final TeamService service = mock(TeamService.class);
    when(service.getSquadRows(anyString(), anyString())).thenReturn(List.of(
        Map.of("num", "9", "name", "Jo Reed", "href", "/jo-reed.html", "portrait", "/jo-reed.png",
            "pos", "FW", "age", "24", "apps", "17", "goals", "8", "assists", "3")));
    return prepare(new SquadTableDataSource(), "teamService", service, framework, settings);
  }

  private <T extends BaseSlingModelDataSource> T prepare(final T source, final String field,
      final Object service, final String framework, final Map<String, Object> settings)
      throws Exception {
    final Resource resource = context.create()
        .resource(SITE + "/page-" + System.nanoTime() + "/jcr:content/main/table", settings);
    final T table = spy(source);
    final Field target = source.getClass().getDeclaredField(field);
    target.setAccessible(true);
    target.set(table, service);
    doReturn(context.resourceResolver()).when(table).getResourceResolver();
    doReturn(resource).when(table).getResource();
    doReturn(null).when(table).getRequest();
    doReturn(mock(UiFramework.class)).when(table).getUiFramework();
    doReturn("default").when(table).getLayout(anyString());

    final Map<ComponentUiFrameworkView, List<ComponentVariation>> offers = new HashMap<>();
    final ComponentUiFrameworkViewRetrievalService views =
        mock(ComponentUiFrameworkViewRetrievalService.class);
    when(views.getResolvedComponentUiFrameworkView(anyString(), any(), any()))
        .thenAnswer(call -> {
          final ComponentUiFrameworkView view = mock(ComponentUiFrameworkView.class);
          offers.put(view, offered(call.getArgument(0), framework));
          return view;
        });
    final ComponentVariationRetrievalService variations =
        mock(ComponentVariationRetrievalService.class);
    when(variations.getComponentVariations(any()))
        .thenAnswer(call -> offers.get(call.<ComponentUiFrameworkView>getArgument(0)));
    doReturn(views).when(table).getComponentUiFrameworkViewRetrievalService();
    doReturn(variations).when(table).getComponentVariationRetrievalService();
    doAnswer(call -> {
      final List<String> set = Arrays.asList(
          resource.getValueMap().get(call.<String>getArgument(0), new String[0]));
      return offered(call.getArgument(1), framework).stream()
          .filter(variation -> set.contains(variation.getName())).collect(Collectors.toList());
    }).when(table).getElementVariations(anyString(), anyString());
    return table;
  }

  /** The variations in a component's folder of one framework version; none without the folder. */
  private static List<ComponentVariation> offered(final String resourceType,
      final String framework) throws Exception {
    final List<ComponentVariation> found = new ArrayList<>();
    final File[] groups = new File(VIEWS + resourceType.substring(resourceType.lastIndexOf('/') + 1)
        + "/acpl-framework/" + framework + "/variations").listFiles(File::isDirectory);
    if (groups == null) {
      return found;
    }
    for (final File group : groups) {
      final File content = new File(group, ".content.xml");
      if (!content.isFile()) {
        continue;
      }
      final NodeList nodes = DocumentBuilderFactory.newInstance().newDocumentBuilder()
          .parse(content).getElementsByTagName("*");
      for (int i = 0; i < nodes.getLength(); i++) {
        final Element node = (Element) nodes.item(i);
        if ("kes:ComponentVariation".equals(node.getAttribute("jcr:primaryType"))) {
          final ComponentVariation variation = mock(ComponentVariation.class);
          when(variation.getName()).thenReturn(node.getTagName());
          when(variation.isInlineVariation()).thenReturn(
              node.getAttribute("inline").endsWith("true"));
          found.add(variation);
        }
      }
    }
    return found;
  }
}
