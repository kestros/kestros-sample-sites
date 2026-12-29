package io.kestros.samples.acpl.application.content;

import static org.junit.Assert.assertEquals;

import java.util.Arrays;
import java.util.List;
import org.junit.Test;
import org.w3c.dom.Element;

/**
 * One page shows every player, so its own trail ends in "Player" and links to a page that does not
 * open. The league's trail names the club and the player.
 */
public class PlayerTrailPagesTest {

  private static final List<String> SITES = Arrays.asList("acpl", "acpl-p3-datasources",
      "acpl-p4-bootstrap-versions", "acpl-p5-bulma-versions");

  @Test
  public void testThePlayerPageNamesThePlayerInItsTrail() {
    for (final String site : SITES) {
      final List<Element> trails =
          SamplePages.components(SamplePages.page(site, "player"), "breadcrumbs");
      assertEquals(site, 1, trails.size());
      assertEquals(site, "player-breadcrumbs", trails.get(0).getAttribute("kes:datasource"));
    }
  }
}
