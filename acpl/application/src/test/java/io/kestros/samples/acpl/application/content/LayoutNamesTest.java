package io.kestros.samples.acpl.application.content;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.Test;
import org.w3c.dom.Element;

/**
 * An author picks a layout by its title and description, on any card, list or table. So they say how
 * it looks, not what this league shows in it (D-CMS-147, #2756).
 */
public class LayoutNamesTest {

  private static final Path APPS = Paths.get("src/content/jcr_root/apps/kestros");

  private static final Pattern OF_THE_LEAGUE = Pattern.compile(
      "club|team|player|match|stor(?:y|ies)|scorer|fixture|goal|season|league|news",
      Pattern.CASE_INSENSITIVE);

  /** The header of a match page is the league's own component: it can only show a match. */
  private static final String MATCH_HEADER = "/components/match-header/";

  private static List<Path> layoutsOf(final String version) throws Exception {
    try (Stream<Path> files = Files.walk(APPS)) {
      return files.filter(file -> file.endsWith(".content.xml")
          && file.toString().contains("/acpl-framework/" + version + "/layouts/")
          && !file.toString().contains(MATCH_HEADER)).sorted().collect(Collectors.toList());
    }
  }

  @Test
  public void testLayoutsAreNamedAfterTheirLook() throws Exception {
    final Set<String> wrong = new TreeSet<>();
    for (final String version : Arrays.asList("0.3.0")) {
      final List<Path> layouts = layoutsOf(version);
      assertTrue(version, layouts.size() > 20);
      for (final Path layout : layouts) {
        final Element node = SamplePages.nodes(layout).get(0);
        for (final String text : Arrays.asList(layout.getParent().getFileName().toString(),
            node.getAttribute("jcr:title"), node.getAttribute("jcr:description"))) {
          final Matcher word = OF_THE_LEAGUE.matcher(text);
          if (word.find()) {
            wrong.add(version + " " + layout.getParent().getFileName() + " says \"" + word.group()
                + "\": " + text);
          }
        }
      }
    }
    assertEquals(Collections.emptySet(), wrong);
  }

  /** A layout name the framework doesn't have is drawn in the default look, without any error. */
  @Test
  public void testEveryPickedLayoutIsThere() throws Exception {
    final Set<String> missing = new TreeSet<>();
    int picks = 0;
    for (final String[] site : new String[][] {{"acpl-showpiece", "0.3.0"}}) {
      for (final Path page : SamplePages.of(site[0])) {
        for (final Element node : SamplePages.nodes(page)) {
          if (!node.getAttribute("sling:resourceType").endsWith("/lists/card-list")) {
            continue;
          }
          for (final String[] pick : new String[][] {{"cardLayout", "content/card"},
              {"layout", "lists/card-list"}}) {
            final String layout = node.getAttribute(pick[0]);
            picks += layout.isEmpty() ? 0 : 1;
            if (!Files.isDirectory(APPS.resolve("commons/components/" + pick[1]
                + "/acpl-framework/" + site[1] + "/layouts/" + layout))) {
              missing.add(site[1] + " has no " + pick[0] + " " + layout + ": " + page);
            }
          }
        }
      }
    }
    assertTrue("" + picks, picks > 20);
    assertEquals(Collections.emptySet(), missing);
  }

  /** The Bootstrap and Bulma steps use what the two libraries have, and nothing else (#2756). */
  @Test
  public void testTheStockSitesPickOnlyWhatTheirLibraryHas() throws Exception {
    final Set<String> library = new TreeSet<>(
        Files.readAllLines(Paths.get("src/test/resources/library-views/names.txt")));
    final Set<String> missing = new TreeSet<>();
    int picks = 0;
    for (final String[] site : new String[][] {{"acpl-p2-bootstrap", "bootstrap"},
        {"acpl-p3-datasources", "bootstrap"}, {"acpl-p5-bulma-versions", "bulma"}}) {
      for (final Path page : SamplePages.of(site[0])) {
        for (final Element node : SamplePages.nodes(page)) {
          final String theme = node.getAttribute("kes:theme");
          assertTrue(page + " " + theme, theme.isEmpty()
              || theme.startsWith("/etc/ui-frameworks/" + site[1] + "/versions/"));
          final String component = node.getAttribute("sling:resourceType")
              .replaceFirst("^/?(?:(?:apps|libs)/)?kestros/commons/components/", "");
          for (final String[] pick : new String[][] {{"layout", component, "layouts"},
              {"cardLayout", "content/card", "layouts"}, {"variations", component, "variations"}}) {
            for (final String name : node.getAttribute(pick[0]).replaceAll("[\\[\\]]", "")
                .split(",")) {
              picks += name.isEmpty() ? 0 : 1;
              if (!name.isEmpty() && !library.contains(
                  site[1] + "-lib/" + pick[1] + "/" + pick[2] + "/" + name)) {
                missing.add(site[1] + " has no " + pick[1] + " " + pick[2] + " " + name + ": "
                    + page);
              }
            }
          }
        }
      }
    }
    assertTrue("" + picks, picks > 200);
    assertEquals(Collections.emptySet(), missing);
  }
}
