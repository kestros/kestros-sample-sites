package io.kestros.samples.acpl.application.datasources;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import org.junit.Test;

/**
 * The Standings data source's Columns dropdown picks one of three column sets (#1178, D-CMS-096);
 * the author no longer types a column list. Its zone rows carry fixed classes that only the ACPL
 * League table variation styles (D-CMS-107).
 */
public class StandingsTableDataSourceTest {

  private static final String[] FULL = {"pos", "club", "p", "w", "d", "l", "gf", "ga", "gd", "pts"};

  @Test
  public void testFullTable() {
    assertArrayEquals(FULL, StandingsTableDataSource.columnsFor("full"));
  }

  @Test
  public void testCompactDropsGoalsForAndAgainst() {
    assertArrayEquals(new String[]{"pos", "club", "p", "w", "d", "l", "gd", "pts"},
        StandingsTableDataSource.columnsFor("compact"));
  }

  @Test
  public void testMiniKeepsPositionClubPlayedPoints() {
    assertArrayEquals(new String[]{"pos", "club", "p", "pts"},
        StandingsTableDataSource.columnsFor("mini"));
  }

  @Test
  public void testNoPresetIsTheFullTable() {
    assertArrayEquals(FULL, StandingsTableDataSource.columnsFor(""));
    assertArrayEquals(FULL, StandingsTableDataSource.columnsFor("pos,club"));
  }

  @Test
  public void testZoneRowsCarryFixedClasses() {
    assertEquals("league-qualify", StandingsTableDataSource.classForZone("qualify"));
    assertEquals("league-relegation", StandingsTableDataSource.classForZone("relegation"));
  }

  @Test
  public void testOtherRowsCarryNoClass() {
    assertNull(StandingsTableDataSource.classForZone(""));
    assertNull(StandingsTableDataSource.classForZone(null));
  }
}
