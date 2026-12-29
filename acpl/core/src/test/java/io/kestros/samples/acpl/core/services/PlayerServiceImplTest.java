package io.kestros.samples.acpl.core.services;

import static org.junit.Assert.assertEquals;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import org.junit.Before;
import org.junit.Test;

/** What the player page needs from the bundled {@code /data} resources. */
public class PlayerServiceImplTest {

  private static final String SITE = "/content/sites/acpl-p4-bootstrap-versions";
  private static final String CONTEXT_PATH = SITE + "/jcr:content/main/content/career/table";

  private PlayerServiceImpl playerService;

  @Before
  public void setUp() throws Exception {
    final LeagueDataServiceImpl data = new LeagueDataServiceImpl();
    data.activate();
    playerService = new PlayerServiceImpl();
    final Field field = PlayerServiceImpl.class.getDeclaredField("leagueDataService");
    field.setAccessible(true);
    field.set(playerService, data);
  }

  @Test
  public void testCareerIsThisSeasonThenTheWholeCareer() {
    final List<Map<String, String>> rows =
        playerService.getCareerRows("mateo-reyes", CONTEXT_PATH);
    assertEquals(2, rows.size());
    assertEquals("harborside", rows.get(0).get("clubSlug"));
    assertEquals("16", rows.get(0).get("apps"));
    assertEquals(SITE, rows.get(0).get("base"));
    assertEquals("Career", rows.get(1).get("season"));
    assertEquals("a career can cover several clubs", "", rows.get(1).get("clubSlug"));
    assertEquals("49", rows.get(1).get("apps"));
  }

  @Test
  public void testLargeFiguresAreGrouped() {
    assertEquals("1,166", playerService.getPlayerStatTiles("mateo-reyes").get(3).get("value"));
  }

  @Test
  public void testAnUnknownPlayerHasNoCareer() {
    assertEquals(0, playerService.getCareerRows("nobody", CONTEXT_PATH).size());
  }
}
