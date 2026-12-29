package io.kestros.samples.acpl.application.datasources;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.kestros.cms.components.basic.api.navigation.KestrosBreadCrumb;
import io.kestros.samples.acpl.api.services.MatchService;
import io.kestros.samples.acpl.api.services.PlayerService;
import io.kestros.samples.acpl.api.services.TeamService;
import io.kestros.samples.acpl.application.htl.HtlScript;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;
import org.apache.sling.testing.mock.sling.junit.SlingContext;
import org.junit.Rule;
import org.junit.Test;

/**
 * A team, player or match page is one page for every one of them, so the site's pages do not say where a
 * visitor is: the league data does (#2756).
 */
public class LeagueBreadcrumbsTest {

  private static final String SITE = "/content/sites/acpl";
  private static final String SOURCES = "/apps/kestros/commons/components/navigation/breadcrumbs"
      + "/datasources";

  @Rule
  public SlingContext context = new SlingContext();

  @Test
  public void testATeamIsBelowTheClubs() throws Exception {
    final List<KestrosBreadCrumb> trail = trail("team");
    assertEquals(List.of("Home " + SITE + ".html", "Clubs " + SITE + "/teams.html",
        "Albion FC " + SITE + "/teams/albion.html"), steps(trail));
    assertEquals(List.of(true, false, false), trail.stream().map(KestrosBreadCrumb::isFirstItem)
        .collect(Collectors.toList()));
    assertEquals(List.of(false, false, true), trail.stream().map(KestrosBreadCrumb::isLastItem)
        .collect(Collectors.toList()));
  }

  @Test
  public void testAPlayerIsBelowTheirClub() throws Exception {
    assertEquals(List.of("Home " + SITE + ".html", "Clubs " + SITE + "/teams.html",
        "Albion FC " + SITE + "/teams/albion.html",
        "A. Reid " + SITE + "/players/a-reid.html"), steps(trail("player")));
  }

  /** A club the league has no page for, or none at all, is no step. */
  @Test
  public void testAPlayerWithoutAClubsPageIsBelowTheClubs() throws Exception {
    context.request().setAttribute("team", "albion");
    for (final String player : List.of("no-club", "lost-club")) {
      context.request().setAttribute("player", player);
      assertEquals(List.of("Home " + SITE + ".html", "Clubs " + SITE + "/teams.html",
          "B. Cole " + SITE + "/players/" + player + ".html"), steps(trail("player")));
    }
  }

  /** The address of the match, though the page asks for the next one or for none. */
  @Test
  public void testAMatchIsBelowTheResultsOrTheSchedule() throws Exception {
    context.request().setAttribute("team", "albion");
    context.request().setAttribute("match", "m1");
    assertEquals(List.of("Home " + SITE + ".html", "Results " + SITE + "/results.html",
        "Harborside 3–1 Albion FC " + SITE + "/matches/m1.html"), steps(trail("match")));
    context.request().setAttribute("match", "next");
    assertEquals(List.of("Home " + SITE + ".html", "Schedule " + SITE + "/schedule.html",
        "Harborside vs Albion FC " + SITE + "/matches/m2.html"), steps(trail("match")));
    context.request().setAttribute("match", "nobody");
    assertTrue(trail("match").isEmpty());
  }

  /** An address of a club or player there is not, and a site without the league data. */
  @Test
  public void testNobodyHasNoTrail() throws Exception {
    context.request().setAttribute("team", "nobody");
    context.request().setAttribute("player", "nobody");
    assertTrue(trail("team").isEmpty());
    assertTrue(trail("player").isEmpty());
    final LeagueBreadcrumbsDataSource source = source("team");
    FrameworkSite.set(source, LeagueBreadcrumbsDataSource.class, "teamService", null);
    FrameworkSite.set(source, LeagueBreadcrumbsDataSource.class, "playerService", null);
    assertTrue(source.getLinkElements().isEmpty());
  }

  /** An author picks it from the component's list of data sources, so it is installed there. */
  @Test
  public void testAllAreOfferedToAuthors() throws Exception {
    for (final String[] offered : new String[][] {{"team", "ACPL Team Breadcrumbs"},
        {"player", "ACPL Player Breadcrumbs"}, {"match", "ACPL Match Breadcrumbs"}}) {
      final JsonNode definition = new ObjectMapper().readTree(new File("src/main/resources"
          + SOURCES + "/" + offered[0] + "-breadcrumbs.json"));
      assertEquals(offered[1], definition.path("jcr:title").asText());
      assertEquals("ACPL", definition.path("group").asText());
      assertEquals(offered[0], definition.path("mode").asText());
      assertEquals(LeagueBreadcrumbsDataSource.class.getName(),
          definition.path("classPath").asText());
    }
    final String pom = Files.readString(new File("pom.xml").toPath());
    assertTrue(pom.contains(SOURCES + ";overwrite:=true;path:=" + SOURCES));
  }

  /** Framework 0.2.12 has views of its own: Bulma 1.0.0's cannot be shown. */
  @Test
  public void testTheViewsPrintTheTrail() throws Exception {
    final String html = print(trail("player"));
    assertTrue(html, html.startsWith("<nav class=\"breadcrumb is-small\" aria-label=\"breadcrumbs\">"));
    assertTrue(html, html.contains("<li class=\" \"><a href=\"" + SITE + ".html\">Home</a></li>"));
    assertTrue(html, html.contains("<li class=\"is-active \"><a href=\"" + SITE
        + "/players/a-reid.html\" aria-current=\"page\">A. Reid</a></li>"));
    assertEquals(4, html.split("<li ", -1).length - 1);
  }

  @Test
  public void testTheViewPrintsNothingWithoutATrail() {
    assertEquals("", print(List.of()));
  }

  /** The page's band is around the trail, so it goes when there is no trail. */
  @Test
  public void testTheBandGoesWithTheTrail() throws Exception {
    assertTrue(Files.readString(Path.of("src/content/jcr_root/etc/ui-frameworks/acpl-framework"
        + "/versions/0.2.12/css/main.css")).contains(".bg-primary:has(.component-breadcrumbs)"
        + ":not(:has(:not(.container, .component-breadcrumbs))) { display: none; }"));
  }

  private static String print(final List<KestrosBreadCrumb> trail) {
    return view("breadcrumbs", Map.of("links", trail, "inlineVariations", "is-small"),
        step -> view("breadcrumb", Map.of("text", ((KestrosBreadCrumb) step).getText(), "href",
            ((KestrosBreadCrumb) step).getHref(), "lastItem",
            ((KestrosBreadCrumb) step).isLastItem(), "inlineVariations", ""), null)).trim();
  }

  private static String view(final String component, final Object model,
      final Function<Object, String> steps) {
    return new HtlScript(Path.of("src/content/jcr_root/apps/kestros/commons/components/navigation",
        component, "acpl-framework/0.2.12/layouts/default/content.html"), name -> model, steps)
        .render(Map.of());
  }

  private static List<String> steps(final List<KestrosBreadCrumb> trail) {
    return trail.stream().map(step -> step.getText() + " " + step.getHref())
        .collect(Collectors.toList());
  }

  private List<KestrosBreadCrumb> trail(final String mode) throws Exception {
    if (context.request().getAttribute("team") == null) {
      context.request().setAttribute("team", "albion");
      context.request().setAttribute("player", "a-reid");
    }
    final LeagueBreadcrumbsDataSource source = source(mode);
    final List<KestrosBreadCrumb> trail = source.getLinkElements();
    assertEquals(trail.size(), source.getChildElements().size());
    assertFalse(trail.stream().anyMatch(step -> step.getResource() == null));
    return trail;
  }

  private LeagueBreadcrumbsDataSource source(final String mode) throws Exception {
    final TeamService teams = mock(TeamService.class);
    when(teams.getTeamHeader(anyString(), anyString())).thenReturn(Map.of());
    when(teams.getTeamHeader(eq("albion"), anyString())).thenReturn(
        new HashMap<>(Map.of("slug", "albion", "name", "Albion FC", "base", SITE)));
    final PlayerService players = mock(PlayerService.class);
    when(players.getPlayerHeader(anyString(), anyString())).thenReturn(Map.of());
    when(players.getPlayerHeader(eq("a-reid"), anyString())).thenReturn(
        new HashMap<>(Map.of("name", "A. Reid", "club", "Albion FC", "clubSlug", "albion",
            "clubHref", SITE + "/teams/albion.html", "base", SITE)));
    when(players.getPlayerHeader(eq("no-club"), anyString())).thenReturn(
        new HashMap<>(Map.of("name", "B. Cole", "club", "", "clubSlug", "", "clubHref",
            SITE + "/teams/.html", "base", SITE)));
    when(players.getPlayerHeader(eq("lost-club"), anyString())).thenReturn(
        new HashMap<>(Map.of("name", "B. Cole", "club", "gone-fc", "clubSlug", "gone-fc",
            "clubHref", SITE + "/teams/gone-fc.html", "base", SITE)));
    final MatchService matches = mock(MatchService.class);
    when(matches.getMatchHeader(eq("m1"), anyString())).thenReturn(new HashMap<>(
        Map.of("base", SITE, "played", "true", "href", SITE + "/matches/m1.html")));
    when(matches.getMatchSummary("m1")).thenReturn(Map.of("title", "Harborside 3–1 Albion FC"));
    when(matches.getMatchHeader(eq("next"), anyString())).thenReturn(new HashMap<>(
        Map.of("base", SITE, "played", "false", "href", SITE + "/matches/m2.html")));
    when(matches.getMatchSummary("next")).thenReturn(Map.of("title", "Harborside vs Albion FC"));
    final LeagueBreadcrumbsDataSource source = FrameworkSite.prepare(context,
        new LeagueBreadcrumbsDataSource(), "teamService", teams, "0.2.12", Map.of("mode", mode));
    FrameworkSite.set(source, LeagueBreadcrumbsDataSource.class, "playerService", players);
    FrameworkSite.set(source, LeagueBreadcrumbsDataSource.class, "matchService", matches);
    doReturn(context.request()).when(source).getRequest();
    return source;
  }

  /** The framework colours every heading navy, so the title in a navy band needs its own colour. */
  @Test
  public void testTheTitleInANavyBandIsWhite() throws Exception {
    final String css = Files.readString(Path.of("src/content/jcr_root/etc/ui-frameworks/acpl-framework"
        + "/versions/0.2.12/css/main.css"));
    assertTrue(css.contains("  color: var(--acpl-navy-deep);\n}\np:not(:last-child)"));
    assertTrue(css.contains(".bg-primary h1, .bg-primary h2, .bg-primary h3 { color: #fff; }"));
  }
}
