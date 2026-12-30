package io.kestros.samples.acpl.application.content;

import static org.junit.Assert.assertEquals;

import java.nio.file.Path;
import java.util.Arrays;
import org.junit.Test;

/** A page has one main heading, whichever component prints it (#2756). */
public class PageHeadingsTest {

  @Test
  public void testAPageHasOneMainHeading() {
    for (final String site : Arrays.asList("acpl-p3-datasources",
        "acpl-p5-bulma-versions", "acpl-showpiece")) {
      for (final Path page : SamplePages.of(site)) {
        if (page.toString().contains("/data/")) {
          continue;
        }
        assertEquals(page.toString(), 1, SamplePages.nodes(page).stream()
            .filter(node -> "h1".equals(node.getAttribute("headingType"))).count());
      }
    }
  }
}
