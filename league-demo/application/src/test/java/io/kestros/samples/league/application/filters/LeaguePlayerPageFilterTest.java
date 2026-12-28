package io.kestros.samples.league.application.filters;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.kestros.cms.sitebuilding.api.models.BaseSite;
import io.kestros.samples.league.api.models.Player;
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
public class LeaguePlayerPageFilterTest {

  @Mock
  private LeagueDataService leagueDataService;

  @InjectMocks
  private LeaguePlayerPageFilter filter;

  @Test
  public void testGetItemPaths() {
    final List<Player> players = Arrays.asList(player("a"), player("b"));
    when(leagueDataService.getPlayers()).thenReturn(players);

    assertEquals(Arrays.asList("players/a", "players/b"),
        filter.getItemPaths(mock(BaseSite.class), mock(Resource.class)));
  }

  @Test
  public void testGetItemPathsWhenThereIsNoLeagueData() {
    assertEquals(Collections.emptyList(),
        new LeaguePlayerPageFilter().getItemPaths(mock(BaseSite.class), mock(Resource.class)));
  }

  private static Player player(final String id) {
    final Player player = mock(Player.class);
    when(player.getId()).thenReturn(id);
    return player;
  }
}
