package io.kestros.samples.acpl.application.datasources;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.kestros.samples.acpl.api.services.MatchService;
import java.util.List;
import java.util.Map;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.testing.mock.sling.junit.SlingContext;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

/** Which player or match a component on a player or match page is about. */
public class PageSubjectTest {

  @Rule
  public SlingContext context = new SlingContext();

  private SlingHttpServletRequest request;
  private Resource authored;
  private Resource blank;

  @Before
  public void setUp() {
    request = mock(SlingHttpServletRequest.class);
    authored = context.create().resource("/content/authored", "player", "jordan-bex",
        "match", "next");
    blank = context.create().resource("/content/blank");
  }

  @Test
  public void testPlayer() {
    assertEquals("jordan-bex", PagePlayer.of(null, authored));
    assertEquals("a template shows a player in the editor", "mateo-reyes",
        PagePlayer.of(request, blank));
    when(request.getAttribute("player")).thenReturn("aiden-marsh");
    assertEquals("the page's address wins", "aiden-marsh", PagePlayer.of(request, authored));
  }

  @Test
  public void testMatch() {
    assertEquals("next", PageMatch.of(null, authored));
    assertEquals("the service then takes the featured match", "", PageMatch.of(request, blank));
    when(request.getAttribute("match")).thenReturn("1366");
    assertEquals("the page's address wins", "1366", PageMatch.of(request, authored));
  }

  @Test
  public void testClubOfAMatch() {
    final MatchService service = mock(MatchService.class);
    when(service.getMatchClubs(eq("1366"), anyString()))
        .thenReturn(List.of(Map.of("slug", "albion"), Map.of("slug", "marshall")));
    assertEquals("albion", PageMatch.club("1366", false, service));
    assertEquals("marshall", PageMatch.club("1366", true, service));
    assertEquals("unknown match", "", PageMatch.club("0", true, service));
    assertEquals("no service", "", PageMatch.club("1366", true, null));
  }
}
