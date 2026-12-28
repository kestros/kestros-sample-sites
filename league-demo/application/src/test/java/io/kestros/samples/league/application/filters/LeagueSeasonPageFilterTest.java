package io.kestros.samples.league.application.filters;

import static org.junit.Assert.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.kestros.cms.sitebuilding.api.models.BaseSite;
import io.kestros.samples.league.api.models.Season;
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
public class LeagueSeasonPageFilterTest {

  @Mock
  private LeagueDataService leagueDataService;

  @InjectMocks
  private LeagueSeasonPageFilter filter;

  @Test
  public void testGetItemPaths() {
    final List<Season> seasons = Arrays.asList(season("2024-25"), season("2025-26"));
    when(leagueDataService.getSeasons()).thenReturn(seasons);

    assertEquals(Arrays.asList("seasons/2024-25", "seasons/2025-26"),
        filter.getItemPaths(mock(BaseSite.class), mock(Resource.class)));
  }

  @Test
  public void testGetItemPathsWhenThereIsNoLeagueData() {
    assertEquals(Collections.emptyList(),
        new LeagueSeasonPageFilter().getItemPaths(mock(BaseSite.class), mock(Resource.class)));
  }

  private static Season season(final String id) {
    final Season season = mock(Season.class);
    when(season.getId()).thenReturn(id);
    return season;
  }
}
