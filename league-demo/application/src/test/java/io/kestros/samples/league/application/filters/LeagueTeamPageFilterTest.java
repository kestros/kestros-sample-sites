package io.kestros.samples.league.application.filters;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.kestros.cms.sitebuilding.api.models.BaseSite;
import io.kestros.samples.league.api.models.Team;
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
public class LeagueTeamPageFilterTest {

  @Mock
  private LeagueDataService leagueDataService;

  @InjectMocks
  private LeagueTeamPageFilter filter;

  @Test
  public void testGetItemPaths() {
    final List<Team> teams = Arrays.asList(team("a"), team("b"));
    when(leagueDataService.getTeams()).thenReturn(teams);

    assertEquals(Arrays.asList("teams/a", "teams/b"),
        filter.getItemPaths(mock(BaseSite.class), mock(Resource.class)));
  }

  @Test
  public void testGetItemPathsWhenThereIsNoLeagueData() {
    assertEquals(Collections.emptyList(),
        new LeagueTeamPageFilter().getItemPaths(mock(BaseSite.class), mock(Resource.class)));
  }

  private static Team team(final String id) {
    final Team team = mock(Team.class);
    when(team.getId()).thenReturn(id);
    return team;
  }
}
