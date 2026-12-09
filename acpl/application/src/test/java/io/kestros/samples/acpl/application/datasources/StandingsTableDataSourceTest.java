package io.kestros.samples.acpl.application.datasources;

import static org.junit.Assert.assertArrayEquals;

import org.junit.Test;

/**
 * The Standings data source's Columns dropdown picks one of three column sets (#1178, D-CMS-096);
 * the author no longer types a column list.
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
}
