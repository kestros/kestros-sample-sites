package io.kestros.samples.acpl.application.datasources;

import static org.junit.Assert.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.kestros.cms.components.basic.api.content.KestrosCard;
import io.kestros.samples.acpl.api.services.MatchService;
import java.util.List;
import java.util.Map;
import org.apache.sling.testing.mock.sling.junit.SlingContext;
import org.junit.Rule;
import org.junit.Test;

/** The players to watch of a match. */
public class MatchPlayersCardListDataSourceTest {

  @Rule
  public SlingContext context = new SlingContext();

  /** A player's number and position are the first words of the text, not part of the name (#2756). */
  @Test
  public void testNumberAndPositionStartTheText() throws Exception {
    final MatchService matchService = mock(MatchService.class);
    when(matchService.getPlayersToWatch(any(), any())).thenReturn(List.of(
        Map.of("name", "A. Reid", "number", "9", "pos", "FWD", "detail",
            "Harborside · 8 goals, 1 assist this season", "href", "/reid.html")));

    final List<KestrosCard> cards = FrameworkSite.prepare(context,
        new MatchPlayersCardListDataSource(), "matchService", matchService, "0.3.0", Map.of())
        .getCardElements();

    assertEquals(1, cards.size());
    assertEquals("A. Reid", cards.get(0).getTitleElement().getHeadingText());
    assertEquals("#9 · FWD · Harborside · 8 goals, 1 assist this season",
        cards.get(0).getDescription());
  }
}
