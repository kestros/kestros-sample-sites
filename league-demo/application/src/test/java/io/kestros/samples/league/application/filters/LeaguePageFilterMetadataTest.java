/*
 *      Copyright (C) 2020  Kestros, Inc.
 *
 *     This program is free software: you can redistribute it and/or modify
 *     it under the terms of the GNU General Public License as published by
 *     the Free Software Foundation, either version 3 of the License, or
 *     (at your option) any later version.
 *
 *     This program is distributed in the hope that it will be useful,
 *     but WITHOUT ANY WARRANTY; without even the implied warranty of
 *     MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 *     GNU General Public License for more details.
 *
 *     You should have received a copy of the GNU General Public License
 *     along with this program.  If not, see <https://www.gnu.org/licenses/>.
 *
 */

package io.kestros.samples.league.application.filters;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.kestros.cms.sitebuilding.api.filters.DynamicPageFilter;
import io.kestros.cms.sitebuilding.api.models.BaseSite;
import io.kestros.samples.league.api.models.Match;
import io.kestros.samples.league.api.models.Player;
import io.kestros.samples.league.api.models.Season;
import io.kestros.samples.league.api.models.Team;
import io.kestros.samples.league.api.services.LeagueDataService;
import java.util.HashMap;
import java.util.Map;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.testing.mock.sling.junit.SlingContext;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

/**
 * What each league filter tells the page head: the item's own name and description.
 */
public class LeaguePageFilterMetadataTest {

  private static final String SITE_PATH = "/content/sites/league-demo";

  @Rule
  public SlingContext context = new SlingContext();

  private LeagueDataService leagueDataService;

  private BaseSite site;

  @Before
  public void setUp() {
    leagueDataService = mock(LeagueDataService.class);
    givenTeam("bridgeport", "Bridgeport FC");
    givenTeam("city", "Central City");
    context.registerService(LeagueDataService.class, leagueDataService);

    final Resource siteResource = context.create().resource(SITE_PATH);
    site = mock(BaseSite.class);
    when(site.getResource()).thenReturn(siteResource);
  }

  private void givenTeam(final String id, final String name) {
    final Team team = mock(Team.class);
    when(team.getName()).thenReturn(name);
    when(team.getCity()).thenReturn("Bridgeport");
    when(team.getStadium()).thenReturn("Harbour Lane");
    when(leagueDataService.getTeam(id)).thenReturn(team);
  }

  private void givenMatch(final boolean played) {
    final Match match = mock(Match.class);
    when(match.isPlayed()).thenReturn(played);
    when(match.getHomeTeamId()).thenReturn("bridgeport");
    when(match.getAwayTeamId()).thenReturn("city");
    when(match.getHomeScore()).thenReturn(2);
    when(match.getAwayScore()).thenReturn(1);
    when(match.getMatchday()).thenReturn(4);
    when(match.getDate()).thenReturn("2026-09-12");
    when(match.getVenue()).thenReturn("Harbour Lane");
    when(leagueDataService.getMatch("1369")).thenReturn(match);
  }

  private void assertMetadata(final DynamicPageFilter filter, final String path,
      final String title, final String description) {
    final Map<String, String> parameters = filter.extractParameters(SITE_PATH + path, site,
        context.request());
    assertEquals(title, filter.getMetadataTitle(parameters, site, context.request()));
    assertEquals(description, filter.getMetadataDescription(parameters, site, context.request()));
    assertNull(filter.getMetadataImage(parameters, site, context.request()));
    assertNull(filter.getMetadataLastModified(parameters, site, context.request()));
    assertFalse(filter.isMetadataNoIndex(parameters, site, context.request()));
    assertTrue(filter.getAdditionalMetadata(parameters, site, context.request()).isEmpty());
  }

  @Test
  public void testTeam() {
    assertMetadata(context.registerInjectActivateService(new LeagueTeamPageFilter()),
        "/teams/bridgeport", "Bridgeport FC", "Bridgeport - Harbour Lane");
  }

  @Test
  public void testPlayer() {
    final Player player = mock(Player.class);
    when(player.getFirstName()).thenReturn("Sam");
    when(player.getLastName()).thenReturn("Keeper");
    when(player.getPosition()).thenReturn("Goalkeeper");
    when(player.getNumber()).thenReturn(1);
    when(player.getTeamId()).thenReturn("bridgeport");
    when(leagueDataService.getPlayer("sam-keeper")).thenReturn(player);

    assertMetadata(context.registerInjectActivateService(new LeaguePlayerPageFilter()),
        "/players/sam-keeper", "Sam Keeper", "Goalkeeper #1 for Bridgeport FC");
  }

  @Test
  public void testSeason() {
    final Season season = mock(Season.class);
    when(season.getName()).thenReturn("2026-27");
    when(leagueDataService.getSeason("2026")).thenReturn(season);

    assertMetadata(context.registerInjectActivateService(new LeagueSeasonPageFilter()),
        "/seasons/2026", "2026-27 Season", "Meridian Premier League 2026-27 season");
  }

  @Test
  public void testPlayedMatch() {
    givenMatch(true);

    assertMetadata(context.registerInjectActivateService(new LeagueMatchPageFilter()),
        "/matches/1369", "Bridgeport FC 2 - 1 Central City",
        "Matchday 4 - 2026-09-12 - Harbour Lane");
  }

  @Test
  public void testUnplayedMatch() {
    givenMatch(false);

    assertMetadata(context.registerInjectActivateService(new LeagueMatchPageFilter()),
        "/matches/1369", "Bridgeport FC vs Central City",
        "Matchday 4 - 2026-09-12 - Harbour Lane");
  }

  @Test
  public void testTitleIsEmptyWhenTheItemHasNoName() {
    final Map<String, String> noName = new HashMap<>();
    noName.put("dynamicPageTitle", null);
    for (final DynamicPageFilter filter : new DynamicPageFilter[]{new LeagueTeamPageFilter(),
        new LeaguePlayerPageFilter(),
        new LeagueSeasonPageFilter(),
        new LeagueMatchPageFilter()}) {
      assertEquals(filter.getFilterType(), "",
          filter.getMetadataTitle(new HashMap<>(), site, context.request()));
      assertEquals(filter.getFilterType(), "",
          filter.getMetadataTitle(noName, site, context.request()));
    }
  }
}
