package io.kestros.samples.acpl.application.datasources;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import io.kestros.samples.acpl.api.services.MatchService;
import io.kestros.samples.acpl.application.htl.CardMarkup;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.apache.sling.testing.mock.sling.junit.SlingContext;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

/**
 * The match header is a component of its own (D-CMS-150). A site on a stock framework shows its
 * common view, which has everything a match says; the showpiece has three looks of its own (#2756).
 */
public class MatchHeaderViewTest {

  /** A framework version without a view for the match header, as Bootstrap and Bulma have none. */
  private static final String STOCK = "0.0.1";

  private static final String SHOWPIECE = "0.3.0";

  private static final String PREVIEW = CardMarkup.SITE + "/match-preview.html";

  private static final String REPORT = CardMarkup.SITE + "/stories/report.html";

  @Rule
  public final SlingContext context = new SlingContext();

  private final MatchService matches = mock(MatchService.class);

  @Before
  public void setUp() {
    when(matches.getMatchClubs(any(), any()))
        .thenReturn(Arrays.asList(club("harborside", "Harborside"), club("albion", "Albion FC")));
  }

  private static Map<String, String> club(final String slug, final String name) {
    final Map<String, String> club = new HashMap<>();
    club.put("slug", slug);
    club.put("name", name);
    club.put("record", "9-2-1");
    club.put("crest", CardMarkup.SITE + "/crests/" + slug + ".svg");
    club.put("href", CardMarkup.SITE + "/teams/" + slug + ".html");
    return club;
  }

  private String print() throws Exception {
    final MatchHeaderDataSource header = FrameworkSite.prepare(context,
        new MatchHeaderDataSource(), "matchService", matches, STOCK,
        Collections.singletonMap("headingType", "h1"));
    doReturn(Collections.emptyList()).when(header).getVariations();
    final String html = CardMarkup.printWithoutFramework(header);
    assertFalse(html, html.contains("null"));
    assertFalse(html, html.contains("href=\"\""));
    return html;
  }

  /** The trail is on the page (#2756). The header has the page's main heading, for everyone. */
  @Test
  public void testTheHeadingIsShownAndThereIsNoTrail() throws Exception {
    played(REPORT);
    final String html = print();
    assertHas(html, ">Harborside 3–1 Albion FC</h1>");
    assertFalse(html, html.contains("sr-only") || html.contains("visually-hidden"));
    assertFalse(html, html.contains("crumb") || html.contains(">Home<"));
  }

  /** No framework is there to style it, so it has no framework's classes. */
  @Test
  public void testItNeedsNoFramework() throws Exception {
    played(REPORT);
    final String html = print();
    assertFalse(html, html.contains("class="));
  }

  private static void assertHas(final String html, final String... parts) {
    for (final String part : parts) {
      assertTrue(part + " is missing in " + html, html.contains(part));
    }
  }

  private void played(final String reportHref) {
    final Map<String, Object> summary = new HashMap<>();
    summary.put("label", "Full Time");
    summary.put("homeScore", "3");
    summary.put("awayScore", "1");
    summary.put("title", "Harborside 3–1 Albion FC");
    summary.put("lines", List.of("ACPL Matchweek 17", "Harbor Park"));
    when(matches.getMatchSummary(any())).thenReturn(summary);
    final Map<String, String> header = new HashMap<>();
    header.put("meta", "Matchweek 17 · Harbor Park · Referee: P. Lee");
    header.put("reportHref", reportHref);
    when(matches.getMatchHeader(any(), any())).thenReturn(header);
  }

  @Test
  public void testAPlayedMatch() throws Exception {
    played(REPORT);
    final String html = print();
    assertHas(html, ">Harborside 3–1 Albion FC</h1>", ">3 – 1</strong>", ">Full Time</div>",
        "src=\"" + CardMarkup.SITE + "/crests/harborside.svg\"",
        "src=\"" + CardMarkup.SITE + "/crests/albion.svg\"",
        "href=\"" + CardMarkup.SITE + "/teams/harborside.html\">Harborside</a>",
        "href=\"" + CardMarkup.SITE + "/teams/albion.html\">Albion FC</a>",
        ">Matchweek 17 · Harbor Park · Referee: P. Lee</p>",
        "href=\"" + REPORT + "\">Read the report →</a>");
    assertFalse(html, html.contains("in the table"));
    assertFalse("a record is what a club brings to the match", html.contains("9-2-1"));
    verify(matches, times(1)).getMatchClubs(any(), any());
    verify(matches, times(1)).getMatchHeader(any(), any());
  }

  @Test
  public void testAPlayedMatchWithoutAReport() throws Exception {
    played(null);
    assertFalse(print().contains("Read the report"));
    played("");
    assertFalse(print().contains("Read the report"));
  }

  @Test
  public void testAMatchToCome() throws Exception {
    final Map<String, Object> summary = new HashMap<>();
    summary.put("kickoff", "15:00");
    summary.put("title", "Harborside vs Albion FC");
    summary.put("lines", List.of("Saturday, 14 March 2026", "Harbor Park"));
    when(matches.getMatchSummary(any())).thenReturn(summary);
    final Map<String, String> preview = new HashMap<>();
    preview.put("homePos", "1st");
    preview.put("awayPos", "");
    preview.put("referee", "P. Lee");
    preview.put("previewHref", PREVIEW);
    when(matches.getPreviewInfo(any(), any())).thenReturn(preview);
    final String html = print();
    assertHas(html, ">Harborside vs Albion FC</h1>", ">15:00</strong>",
        ">9-2-1</div>", ">1st in the table</div>", ">Saturday, 14 March 2026 · Harbor Park</p>",
        ">Referee: P. Lee</p>", "href=\"" + PREVIEW + "\">Read the match preview →</a>");
    assertFalse("no place, no words about it", html.contains("> in the table"));
    verify(matches, times(1)).getPreviewInfo(any(), any());
  }

  /** A club without a page has no crest either; it is named, and links nowhere (#2756). */
  @Test
  public void testAClubWithoutAPage() throws Exception {
    final Map<String, String> gone = club("gone-fc", "Gone FC");
    gone.put("href", "");
    gone.put("crest", "");
    when(matches.getMatchClubs(any(), any())).thenReturn(Arrays.asList(gone, gone));
    played(REPORT);
    assertNamedOnly(print());
    final Map<String, Object> summary = new HashMap<>();
    summary.put("kickoff", "15:00");
    summary.put("title", "Gone FC vs Gone FC");
    when(matches.getMatchSummary(any())).thenReturn(summary);
    when(matches.getPreviewInfo(any(), any())).thenReturn(new HashMap<>());
    assertNamedOnly(print());
  }

  /** The showpiece has three looks for the header; none of them links to a missing page. */
  @Test
  public void testAClubWithoutAPageOnTheShowpiece() throws Exception {
    final Map<String, String> gone = club("gone-fc", "Gone FC");
    gone.put("href", "");
    gone.put("crest", "");
    for (final String layout : List.of("default", "compact", "large")) {
      played(REPORT);
      when(matches.getMatchClubs(any(), any())).thenReturn(Arrays.asList(gone, gone));
      assertNamedOnly(print(SHOWPIECE, layout));
      when(matches.getMatchClubs(any(), any()))
          .thenReturn(Arrays.asList(gone, club("albion", "Albion FC")));
      final String html = print(SHOWPIECE, layout);
      assertHas(html, ">Gone FC</span>", ">Albion FC</span>",
          "href=\"" + CardMarkup.SITE + "/teams/albion.html\"");
      assertEquals(layout, 2, html.split("<a ", -1).length);
      assertEquals(layout, 2, html.split("<img ", -1).length);
    }
  }

  private static void assertNamedOnly(final String html) {
    assertHas(html, ">Gone FC</");
    assertFalse(html, html.contains("<img") || html.contains("/teams/") || html.contains("\"\"")
        || html.contains("<a>") || html.contains("<a class=\"h5"));
  }

  private String print(final String framework, final String layout) throws Exception {
    final MatchHeaderDataSource header = FrameworkSite.prepare(context,
        new MatchHeaderDataSource(), "matchService", matches, framework,
        Collections.singletonMap("headingType", "h1"));
    doReturn(Collections.emptyList()).when(header).getVariations();
    return new CardMarkup(framework).print(layout, header);
  }

  @Test
  public void testNoMatch() throws Exception {
    when(matches.getMatchClubs(any(), any())).thenReturn(Collections.emptyList());
    when(matches.getMatchSummary(any())).thenReturn(new HashMap<>());
    final String html = print();
    assertFalse(html, html.contains("<h1") || html.contains("–") || html.contains("in the table"));
  }
}
