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

package io.kestros.samples.acpl.application.filters;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import io.kestros.cms.sitebuilding.api.filters.DynamicPageFilter;
import io.kestros.cms.sitebuilding.api.models.BaseSite;
import io.kestros.samples.acpl.api.services.LeagueDataService;
import java.util.HashMap;
import java.util.Map;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.testing.mock.sling.junit.SlingContext;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

/**
 * What each ACPL filter tells the page head: the item's own name and description.
 */
public class AcplPageFilterMetadataTest {

  private static final String SITE_PATH = "/content/sites/acpl";

  @Rule
  public SlingContext context = new SlingContext();

  private LeagueDataService leagueDataService;

  private BaseSite site;

  @Before
  public void setUp() {
    leagueDataService = mock(LeagueDataService.class);
    when(leagueDataService.getClubName("bridgeport")).thenReturn("Bridgeport FC");
    when(leagueDataService.getClubName("city")).thenReturn("Central City");
    context.registerService(LeagueDataService.class, leagueDataService);

    final Resource siteResource = context.create().resource(SITE_PATH);
    site = mock(BaseSite.class);
    when(site.getResource()).thenReturn(siteResource);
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

  private void givenMatch(final boolean played) {
    final Map<String, Object> match = new HashMap<>();
    match.put("played", played);
    match.put("home", "bridgeport");
    match.put("away", "city");
    match.put("hg", 2);
    match.put("ag", 1);
    match.put("venue", "Harbour Lane");
    when(leagueDataService.getMatch("1369")).thenReturn(match);
  }

  @Test
  public void testTeam() {
    final Map<String, Object> club = new HashMap<>();
    club.put("name", "Bridgeport FC");
    club.put("stadium", "Harbour Lane");
    when(leagueDataService.getClub("bridgeport")).thenReturn(club);

    assertMetadata(context.registerInjectActivateService(new AcplTeamPageFilter()),
        "/teams/bridgeport", "Bridgeport FC", "Harbour Lane");
  }

  @Test
  public void testPlayer() {
    final Map<String, Object> player = new HashMap<>();
    player.put("name", "Sam Keeper");
    player.put("club", "bridgeport");
    when(leagueDataService.getPlayer("sam-keeper")).thenReturn(player);

    assertMetadata(context.registerInjectActivateService(new AcplPlayerPageFilter()),
        "/players/sam-keeper", "Sam Keeper", "Bridgeport FC");
  }

  @Test
  public void testMatch() {
    givenMatch(true);

    assertMetadata(context.registerInjectActivateService(new AcplMatchPageFilter()),
        "/matches/1369", "Bridgeport FC 2–1 Central City", "Harbour Lane");
  }

  @Test
  public void testMatchPreview() {
    givenMatch(false);

    assertMetadata(context.registerInjectActivateService(new AcplMatchPreviewPageFilter()),
        "/matches/1369", "Bridgeport FC vs Central City", "Harbour Lane");
  }

  @Test
  public void testTitleIsEmptyWhenTheItemHasNoName() {
    final Map<String, String> noName = new HashMap<>();
    noName.put("dynamicPageTitle", null);
    for (final DynamicPageFilter filter : new DynamicPageFilter[]{new AcplTeamPageFilter(),
        new AcplPlayerPageFilter(),
        new AcplMatchPageFilter(),
        new AcplMatchPreviewPageFilter()}) {
      assertEquals(filter.getFilterType(), "",
          filter.getMetadataTitle(new HashMap<>(), site, context.request()));
      assertEquals(filter.getFilterType(), "",
          filter.getMetadataTitle(noName, site, context.request()));
    }
  }
}
