package io.kestros.samples.acpl.application.datasources;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.endsWith;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.content.KestrosImage;
import io.kestros.cms.components.basic.api.content.KestrosLink;
import io.kestros.cms.components.basic.api.content.KestrosText;
import io.kestros.cms.components.basic.api.table.KestrosTable;
import io.kestros.cms.components.basic.api.table.KestrosTableCell;
import io.kestros.cms.components.basic.api.table.KestrosTableRow;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import io.kestros.cms.componenttypes.api.exceptions.ComponentVariationRetrievalException;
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
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import javax.xml.parsers.DocumentBuilderFactory;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.testing.mock.sling.junit.SlingContext;
import org.junit.Rule;
import org.junit.Test;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/**
 * The league data sources mark their own rows and cells with fixed classes and set nothing on the
 * pictures, links and texts in them; the ACPL framework's League table variation does the rest
 * (D-CMS-107). The marks a framework knows are read from the {@code marks} folder of its views; an
 * author never sees them, because the editor lists only what is in {@code variations}.
 */
public class LeagueTableLookTest {

  private static final String SITE = "/content/sites/acpl";
  private static final String VIEWS =
      "src/content/jcr_root/apps/kestros/commons/components/content/";
  private static final String FRAMEWORKS =
      "src/content/jcr_root/etc/ui-frameworks/acpl-framework/versions/";
  private static final String BULMA = "0.2.12";
  private static final String BULMA_BEFORE = "0.2.11";
  private static final String BOOTSTRAP = "0.1.4";
  private static final String NO_VARIATIONS = "0.0.1";
  private static final String NUM = "is-numeric";

  private static final Map<String, String> LEADER = Map.of("name", "Jo Reed", "href",
      "/jo-reed.html", "clubSlug", "riverside", "club", "Riverside Town", "base", SITE, "value",
      "12");
  private static final Map<String, String> LAST_MATCH = Map.of("mw", "17", "oppSlug", "riverside",
      "opp", "Riverside Town", "base", SITE, "venue", "Home", "res", "W 2 – 1", "href", "/1.html",
      "g", "1", "a", "0", "rating", "7.8");
  private static final Map<String, String> PLAYER = Map.of("num", "9", "name", "Jo Reed", "href",
      "/jo-reed.html", "portrait", "/jo-reed.png", "pos", "FW", "age", "24", "apps", "17", "goals",
      "8", "assists", "3");

  private static final Pattern MARK = Pattern.compile(
      "league-(club|number|portrait|player|position|qualify|relegation)|is-numeric|booking-.*");

  @Rule
  public SlingContext context = new SlingContext();

  @Test
  public void testStandingsMarkTheClubAndTheFigures() throws Exception {
    assertEquals(List.of("", "league-club", NUM, NUM, NUM, NUM, NUM, NUM, NUM, NUM),
        marks(standings(BULMA, Map.of())));
    assertEquals("the match preview", List.of("", "league-club", NUM, NUM, NUM, NUM, NUM, NUM),
        marks(standings(BULMA, Map.of("columns", "compact"))));
    assertEquals("the home page", List.of("", "league-club", NUM, NUM),
        marks(standings(BULMA, Map.of("columns", "mini"))));
  }

  @Test
  public void testStandingsMarkTheZoneRows() throws Exception {
    assertEquals("league-qualify", standings(BULMA, Map.of("zones", "true")).getRowElements()
        .get(0).getInlineVariations());
    assertEquals("", standings(BULMA, Map.of()).getRowElements().get(0).getInlineVariations());
  }

  @Test
  public void testLeadersMarkTheClubAndTheFigures() throws Exception {
    assertEquals(List.of(NUM, "", "league-club", NUM), marks(leaders(BULMA, LEADER)));
  }

  @Test
  public void testLastMatchesMarkOnlyTheFigures() throws Exception {
    assertEquals(List.of("", "", "", "", NUM, NUM, NUM), marks(lastMatches(BULMA, LAST_MATCH)));
  }

  @Test
  public void testSquadMarksItsOwnCells() throws Exception {
    assertEquals(List.of("league-number", "league-portrait", "league-player", "league-position",
        NUM, NUM, NUM, NUM), marks(squad(BULMA, Map.of(), PLAYER)));
  }

  @Test
  public void testFiguresLineUpWithTheirHeadings() throws Exception {
    for (final KestrosTable table : List.of(standings(BULMA, Map.of()), leaders(BULMA, LEADER),
        lastMatches(BULMA, LAST_MATCH), squad(BULMA, Map.of(), PLAYER))) {
      final List<String> headings = table.getHeaderElements().stream()
          .map(KestrosBasicComponentElement::getInlineVariations).collect(Collectors.toList());
      assertEquals(marks(table).stream().map(mark -> NUM.equals(mark) ? NUM : "")
          .collect(Collectors.toList()), headings);
    }
  }

  @Test
  public void testNoPictureLinkOrTextIsGivenALook() throws Exception {
    for (final String framework : List.of(BULMA, BULMA_BEFORE, BOOTSTRAP, NO_VARIATIONS)) {
      for (final KestrosTable table : List.of(standings(framework, Map.of()),
          standings(framework, Map.of("columns", "mini")), leaders(framework, LEADER),
          lastMatches(framework, LAST_MATCH), squad(framework, Map.of(), PLAYER))) {
        for (final List<String> parts : cells(table)) {
          for (final String part : parts) {
            assertTrue(framework + " " + part, part.endsWith(": "));
          }
        }
      }
    }
  }

  /** The table's own styles say it all there, so the cells ask for nothing. */
  @Test
  public void testFrameworksThatOfferNoMarksStayPlain() throws Exception {
    for (final String framework : List.of(BULMA_BEFORE, BOOTSTRAP, NO_VARIATIONS)) {
      for (final KestrosTable table : List.of(standings(framework, Map.of()),
          leaders(framework, LEADER), lastMatches(framework, LAST_MATCH),
          squad(framework, Map.of(), PLAYER))) {
        for (final String mark : marks(table)) {
          assertEquals(framework, "", mark);
        }
        for (final KestrosTableCell cell : table.getRowElements().get(0).getCellElements()) {
          assertEquals("no layout of its own", "default", cell.getLayout());
        }
      }
    }
  }

  @Test
  public void testAnAuthorsVariationsAreKept() throws Exception {
    final KestrosTable table = squad(BULMA,
        Map.of("linkVariations", new String[] {"club-link"}, "imageVariations",
            new String[] {"crest-sm"}, "textVariations", new String[] {"mb-0"},
            "tableCellVariations", new String[] {"text-center"}), PLAYER);
    final List<List<String>> cells = cells(table);
    assertEquals(List.of("img: crest-sm"), cells.get(1));
    assertEquals(List.of("a: club-link"), cells.get(2));
    assertEquals(List.of("p: mb-0"), cells.get(3));
    assertEquals("the marks come on top", List.of("text-center league-number",
        "text-center league-portrait", "text-center league-player",
        "text-center league-position", "text-center is-numeric", "text-center is-numeric",
        "text-center is-numeric", "text-center is-numeric"), marks(table));
  }

  /** A player without a portrait keeps the row and its place in every column. */
  @Test
  public void testAPlayerWithoutAPortraitKeepsTheRow() throws Exception {
    for (final String none : new String[] {null, ""}) {
      final KestrosTable table = squad(BULMA, Map.of(), with(PLAYER, "portrait", none));
      assertEquals(1, table.getRowElements().size());
      assertEquals(8, marks(table).size());
      assertEquals(List.of(), cells(table).get(1));
      assertEquals(List.of("a: "), cells(table).get(2));
    }
  }

  /** A row whose player, club or figures are unknown keeps its place in every column. */
  @Test
  public void testRowsWithNothingButAPositionKeepTheirCells() throws Exception {
    final Map<String, String> nothing = new HashMap<>();
    final Map<KestrosTable, Integer> columns = Map.of(squad(BULMA, Map.of(), nothing), 8,
        leaders(BULMA, nothing), 4, lastMatches(BULMA, nothing), 7);
    for (final Map.Entry<KestrosTable, Integer> table : columns.entrySet()) {
      final String name = table.getKey().getClass().getSimpleName();
      assertEquals(name, 1, table.getKey().getRowElements().size());
      assertEquals(name, (int) table.getValue(), cells(table.getKey()).size());
      for (final List<String> parts : cells(table.getKey())) {
        assertEquals(name + " shows no broken picture or empty link", List.of(), parts);
      }
    }
  }

  @Test
  public void testAClubWithoutACrestShowsItsNameOnly() throws Exception {
    for (final String none : new String[] {null, ""}) {
      final KestrosTableCell club = leaders(BULMA, with(LEADER, "clubSlug", none))
          .getRowElements().get(0).getCellElements().get(2);
      assertEquals(1, club.getCellContentElements().size());
      assertEquals("Riverside Town",
          ((KestrosText) club.getCellContentElements().get(0)).getText());
    }
  }

  /** No editor change (D-CMS-107): what the author can pick is what 0.2.11 and 0.1.3 offered. */
  @Test
  public void testTheEditorOffersNoMark() throws Exception {
    for (final String framework : List.of(BULMA, BOOTSTRAP)) {
      for (final String part : List.of("table", "table-header", "table-row", "table-cell")) {
        for (final ComponentVariation variation : offered(part, framework)) {
          assertFalse(framework + " " + part + " " + variation.getName(),
              MARK.matcher(variation.getName()).matches());
        }
      }
    }
    for (final String part : List.of("table-header", "table-row", "table-cell")) {
      assertEquals(part, names(offered(part, BULMA_BEFORE)), names(offered(part, BULMA)));
    }
  }

  @Test
  public void testRowsKeepTheirMarksOnBootstrap() throws Exception {
    assertEquals("league-qualify", standings(BOOTSTRAP, Map.of("zones", "true")).getRowElements()
        .get(0).getInlineVariations());
    assertEquals(new TreeSet<>(List.of("booking-red", "booking-yellow", "league-qualify",
        "league-relegation")), names(marksOf("table-row", BOOTSTRAP)));
  }

  /** Pages stay quick: one look at the framework for a whole table, however many rows it has. */
  @Test
  public void testEachMarkIsLookedUpOncePerTable() throws Exception {
    final StandingsTableDataSource table = (StandingsTableDataSource) standings(BULMA,
        Map.of("zones", "true"));
    for (int i = 0; i < 2; i++) {
      table.getHeaderElements().forEach(KestrosBasicComponentElement::getInlineVariations);
      for (final KestrosTableRow row : table.getRowElements()) {
        row.getInlineVariations();
        row.getCellElements().forEach(KestrosBasicComponentElement::getInlineVariations);
      }
    }
    final ComponentUiFrameworkViewRetrievalService views =
        table.getComponentUiFrameworkViewRetrievalService();
    final ComponentVariationRetrievalService variations =
        table.getComponentVariationRetrievalService();
    for (final Map.Entry<String, List<String>> marks : Map.of("table-header", List.of(NUM),
        "table-row", List.of("league-qualify"), "table-cell", List.of(NUM, "league-club"))
        .entrySet()) {
      verify(views, times(1)).getResolvedComponentUiFrameworkView(
          endsWith("/" + marks.getKey()), any(), any());
      for (final String mark : marks.getValue()) {
        verify(variations, times(1)).getComponentVariation(
            endsWith("/" + marks.getKey() + "/acpl-framework/" + BULMA + "/marks/" + mark), any());
      }
    }
    verify(variations, never()).getComponentVariations(any());
  }

  /** A row the league has no club for shows no name, crest or link, and keeps its columns. */
  @Test
  public void testAStandingsRowWithoutAClub() throws Exception {
    for (final String none : new String[] {null, "", " "}) {
      for (final String display : List.of("", "name", "rich", "rich-name")) {
        final Map<String, Object> row = new HashMap<>(Map.of("pos", "1", "p", "17", "pts", "40"));
        row.put("club", none);
        final StandingsService service = mock(StandingsService.class);
        when(service.getStandingsRows(anyInt())).thenReturn(List.of(row));
        when(service.getClubCell(any(), anyString(), anyString())).thenAnswer(
            call -> Map.of("slug", String.valueOf(call.<String>getArgument(0)), "label",
                String.valueOf(call.<String>getArgument(0)), "base", SITE));
        final KestrosTable table = prepare(new StandingsTableDataSource(), "standingsService",
            service, BULMA, Map.of("clubDisplay", display));
        assertEquals(10, table.getRowElements().get(0).getCellElements().size());
        final KestrosTableCell club = table.getRowElements().get(0).getCellElements().get(1);
        assertEquals(display, List.of(), club.getCellContentElements());
        assertEquals(display, "", club.getText());
      }
    }
  }

  @Test
  public void testHeadingsSayTheyHeadAColumn() throws Exception {
    for (final String framework : List.of(BULMA, BOOTSTRAP)) {
      assertTrue(framework, Files.readString(Path.of(VIEWS + "table-header/acpl-framework/"
          + framework + "/layouts/default/content.html")).contains("scope=\"col\""));
    }
  }

  /** An author's picture in any other table keeps its size. */
  @Test
  public void testOnlyLeagueTablesSizeTheirPictures() throws Exception {
    final Matcher rules = Pattern.compile("\\.img-fluid[^{]*td[^{]*\\{").matcher(
        Files.readString(Path.of(FRAMEWORKS + BULMA + "/css/main.css")));
    int found = 0;
    while (rules.find()) {
      assertTrue(rules.group(), rules.group().contains(".league-table"));
      found++;
    }
    assertTrue("league crests have a size", found > 0);
  }

  /** Taking League table off a table takes the whole league look with it. */
  @Test
  public void testOnlyTheLeagueTableVariationStylesTheMarks() throws Exception {
    final String css = Files.readString(Path.of(FRAMEWORKS + BULMA + "/css/main.css"))
        .replaceAll("(?s)/\\*.*?\\*/", "");
    final Set<String> styled = new TreeSet<>();
    final Matcher rules = Pattern.compile("([^{}]+)\\{[^{}]*\\}").matcher(css);
    while (rules.find()) {
      for (final String selector : rules.group(1).split(",(?![^(]*\\))")) {
        final Matcher mark = Pattern.compile("\\.league-(?!table\\b)[a-z]+").matcher(selector);
        while (mark.find()) {
          assertTrue(selector.trim(), selector.contains(".league-table"));
          styled.add(mark.group().substring(1));
        }
      }
    }
    assertEquals("every mark has a look", new TreeSet<>(List.of("league-club", "league-number",
        "league-player", "league-portrait", "league-position", "league-qualify",
        "league-relegation")), styled);
  }

  /** Every layout renders any table's data, not only the league's (D-CMS-146, D-CMS-147). */
  @Test
  public void testLayoutsReadOnlyTheBasicTable() throws Exception {
    for (final String part : List.of("table", "table-header", "table-row", "table-cell")) {
      final File[] layouts = new File(VIEWS + part + "/acpl-framework/" + BULMA + "/layouts")
          .listFiles(File::isDirectory);
      assertEquals(part, List.of("default"),
          Arrays.stream(layouts).map(File::getName).collect(Collectors.toList()));
      final String html = Files.readString(new File(layouts[0], "content.html").toPath());
      assertFalse(part + " reads a property of its own", html.contains("properties."));
    }
  }

  /** The classes on each cell of the first row. */
  private static List<String> marks(final KestrosTable table) {
    return table.getRowElements().get(0).getCellElements().stream()
        .map(KestrosBasicComponentElement::getInlineVariations).collect(Collectors.toList());
  }

  private static Map<String, String> with(final Map<String, String> row, final String key,
      final String value) {
    final Map<String, String> changed = new HashMap<>(row);
    changed.put(key, value);
    return changed;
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
    when(service.getZone(anyInt())).thenReturn("qualify");
    when(service.getClubCell(anyString(), anyString(), anyString())).thenReturn(
        Map.of("slug", "riverside", "label", "Riverside Town", "base", SITE));
    final Map<String, Object> all = new HashMap<>(settings);
    all.put("clubDisplay", "rich-name");
    return prepare(new StandingsTableDataSource(), "standingsService", service, framework, all);
  }

  private KestrosTable leaders(final String framework, final Map<String, String> leader)
      throws Exception {
    final PlayerService service = mock(PlayerService.class);
    when(service.getLeagueLeaders(anyString(), anyInt(), anyString())).thenReturn(
        List.of(leader));
    return prepare(new LeagueLeadersTableDataSource(), "playerService", service, framework,
        Map.of());
  }

  private KestrosTable lastMatches(final String framework, final Map<String, String> match)
      throws Exception {
    final PlayerService service = mock(PlayerService.class);
    when(service.getLast5Rows(any(), anyString())).thenReturn(List.of(match));
    return prepare(new PlayerLast5TableDataSource(), "playerService", service, framework,
        Map.of("player", "jo-reed"));
  }

  private KestrosTable squad(final String framework, final Map<String, Object> settings,
      final Map<String, String> player) throws Exception {
    final TeamService service = mock(TeamService.class);
    when(service.getSquadRows(anyString(), anyString())).thenReturn(List.of(player));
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

    final ComponentUiFrameworkViewRetrievalService views =
        mock(ComponentUiFrameworkViewRetrievalService.class);
    when(views.getResolvedComponentUiFrameworkView(anyString(), any(), any()))
        .thenAnswer(call -> {
          final ComponentUiFrameworkView view = mock(ComponentUiFrameworkView.class);
          when(view.getPath()).thenReturn(call.getArgument(0) + "/acpl-framework/" + framework);
          return view;
        });
    final ComponentVariationRetrievalService variations =
        mock(ComponentVariationRetrievalService.class);
    when(variations.getComponentVariation(anyString(), any())).thenAnswer(call -> {
      final String[] path = call.<String>getArgument(0).split("/acpl-framework/[^/]*/marks/");
      return marksOf(path[0], framework).stream()
          .filter(mark -> mark.getName().equals(path[1])).findFirst().orElseThrow(
              () -> new ComponentVariationRetrievalException(call.getArgument(0), "not there"));
    });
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
    final File[] groups = view(resourceType, framework, "variations").listFiles(File::isDirectory);
    if (groups != null) {
      for (final File group : groups) {
        found.addAll(variationsIn(group));
      }
    }
    return found;
  }

  /** The marks a component's view knows. */
  private static List<ComponentVariation> marksOf(final String resourceType,
      final String framework) throws Exception {
    return variationsIn(view(resourceType, framework, "marks"));
  }

  private static File view(final String resourceType, final String framework, final String folder) {
    return new File(VIEWS + resourceType.substring(resourceType.lastIndexOf('/') + 1)
        + "/acpl-framework/" + framework + "/" + folder);
  }

  private static Set<String> names(final List<ComponentVariation> variations) {
    return variations.stream().map(ComponentVariation::getName)
        .collect(Collectors.toCollection(TreeSet::new));
  }

  private static List<ComponentVariation> variationsIn(final File folder) throws Exception {
    final List<ComponentVariation> found = new ArrayList<>();
    final File content = new File(folder, ".content.xml");
    if (!content.isFile()) {
      return found;
    }
    final NodeList nodes = DocumentBuilderFactory.newInstance().newDocumentBuilder()
        .parse(content).getElementsByTagName("*");
    for (int i = 0; i < nodes.getLength(); i++) {
      final Element node = (Element) nodes.item(i);
      if ("kes:ComponentVariation".equals(node.getAttribute("jcr:primaryType"))) {
        final ComponentVariation variation = mock(ComponentVariation.class);
        when(variation.getName()).thenReturn(node.getTagName());
        when(variation.isInlineVariation()).thenReturn(node.getAttribute("inline").endsWith("true"));
        found.add(variation);
      }
    }
    return found;
  }
}
