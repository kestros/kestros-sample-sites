package io.kestros.samples.acpl.application.content;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;
import org.junit.Test;
import org.w3c.dom.Element;

/**
 * The trail above a club's, a player's and a match's header is the basic Breadcrumbs component on
 * the page, not part of the header's look (#2756).
 */
public class ClubTrailPagesTest {

  @Test
  public void testTheTrailIsAComponentAboveTheHeader() {
    for (final String site : Arrays.asList("acpl", "acpl-p5-bulma-versions")) {
      for (final String page : Arrays.asList("team", "player")) {
        final List<String> filled = SamplePages.nodes(SamplePages.page(site, page)).stream()
            .map(node -> node.getAttribute("kes:datasource")).filter(source -> !source.isEmpty())
            .collect(Collectors.toList());
        assertEquals(site + " " + page, Arrays.asList(page + "-breadcrumbs", page + "-header"),
            filled.subList(0, 2));
        final List<Element> trails =
            SamplePages.components(SamplePages.page(site, page), "breadcrumbs");
        assertEquals(site + " " + page, 1, trails.size());
      }
    }
  }

  @Test
  public void testTheTrailIsAComponentAboveTheMatchHeader() {
    for (final String site : Arrays.asList("acpl", "acpl-p5-bulma-versions")) {
      for (final String page : Arrays.asList("match", "match-preview")) {
        final List<Element> parts = SamplePages.nodes(SamplePages.page(site, page)).stream()
            .filter(node -> node.getAttribute("sling:resourceType")
                .matches(".*/(breadcrumbs|match-header)")).collect(Collectors.toList());
        assertEquals(site + " " + page, 2, parts.size());
        assertEquals("match-breadcrumbs", parts.get(0).getAttribute("kes:datasource"));
        assertEquals("both are about the same match", parts.get(1).getAttribute("match"),
            parts.get(0).getAttribute("match"));
        final Element band = (Element) parts.get(0).getParentNode().getParentNode();
        assertEquals("main", band.getParentNode().getNodeName());
        assertTrue(band.getAttribute("variations").startsWith("[bg-primary,text-white,py-3"));
      }
    }
  }

  @Test
  public void testTheHeadersPrintNoTrail() throws Exception {
    for (final String look : Arrays.asList("banner-header", "profile-header")) {
      final String html = new String(Files.readAllBytes(Path.of("src/content/jcr_root/apps/kestros"
          + "/commons/components/content/card/acpl-framework/0.2.12/layouts", look,
          "content.html")));
      assertFalse(look, html.contains("breadcrumb"));
      assertFalse(look, html.contains("ComponentRequestContext"));
    }
  }
}
