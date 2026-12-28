package io.kestros.samples.league.application.filters;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.kestros.cms.sitebuilding.api.models.BaseSite;
import io.kestros.samples.league.api.models.Match;
import io.kestros.samples.league.api.services.LeagueDataService;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import org.apache.sling.api.resource.Resource;
import org.junit.Test;
import org.junit.runner.RunWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.MockitoJUnitRunner;

@RunWith(MockitoJUnitRunner.class)
public class LeagueMatchPageFilterTest {

  @Mock
  private LeagueDataService leagueDataService;

  @InjectMocks
  private LeagueMatchPageFilter filter;

  @Test
  public void testGetItemPaths() {
    final List<Match> matches = Arrays.asList(match("week-1-a-vs-b"), match("week-2-b-vs-a"));
    when(leagueDataService.getMatches()).thenReturn(matches);

    assertEquals(Arrays.asList("matches/week-1-a-vs-b", "matches/week-2-b-vs-a"),
        filter.getItemPaths(mock(BaseSite.class), mock(Resource.class)));
  }

  @Test
  public void testGetItemPathsWhenThereIsNoLeagueData() {
    assertEquals(Collections.emptyList(),
        new LeagueMatchPageFilter().getItemPaths(mock(BaseSite.class), mock(Resource.class)));
  }

  private static Match match(final String id) {
    final Match match = mock(Match.class);
    when(match.getId()).thenReturn(id);
    return match;
  }
}
