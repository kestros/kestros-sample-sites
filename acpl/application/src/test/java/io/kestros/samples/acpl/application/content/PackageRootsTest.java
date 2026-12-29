package io.kestros.samples.acpl.application.content;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.Test;

/**
 * Installing the content package puts no site on an instance: the sample sites are the checkpoints
 * package's. What a package installs, replaces and removes is what its filter names.
 */
public class PackageRootsTest {

  private static final Path CONTENT = Paths.get("..", "content", "src", "content");

  private static final Path CHECKPOINTS = Paths.get("..", "checkpoints", "src", "content");

  @Test
  public void testContentPackageBringsNoSite() {
    assertEquals(Set.of("/apps/kestros-acpl", "/content/samples/acpl/data", "/content/assets/acpl",
        "/etc/tags/acpl"), roots(CONTENT));
  }

  @Test
  public void testCheckpointsPackageBringsTheSevenSites() {
    assertEquals(Set.of("/content/sites/acpl", "/content/sites/acpl-static",
        "/content/sites/acpl-p1-structure", "/content/sites/acpl-p2-bootstrap",
        "/content/sites/acpl-p3-datasources", "/content/sites/acpl-p4-bootstrap-versions",
        "/content/sites/acpl-p5-bulma-versions"), roots(CHECKPOINTS));
  }

  /** A site outside the filter is left out of the package, and the build only warns. */
  @Test
  public void testEverySiteIsInsideTheFilter() throws IOException {
    try (Stream<Path> sites = Files.list(CHECKPOINTS.resolve("jcr_root/content/sites"))) {
      assertEquals(roots(CHECKPOINTS),
          sites.map(site -> "/content/sites/" + site.getFileName()).collect(Collectors.toSet()));
    }
  }

  @Test
  public void testLeagueDataIsTheSameAsTheSites() throws IOException {
    final Path copy = CONTENT.resolve("jcr_root/content/samples/acpl/data");
    final Path original = CHECKPOINTS.resolve("jcr_root/content/sites/acpl/data");
    final List<Path> files = files(original);
    assertEquals(files, files(copy));
    for (final Path file : files) {
      assertArrayEquals(file.toString(), Files.readAllBytes(original.resolve(file)),
          Files.readAllBytes(copy.resolve(file)));
    }
  }

  private static Set<String> roots(final Path module) {
    return SamplePages.nodes(module.resolve("META-INF/vault/filter.xml")).stream()
        .filter(node -> "filter".equals(node.getTagName())).map(node -> node.getAttribute("root"))
        .collect(Collectors.toCollection(TreeSet::new));
  }

  private static List<Path> files(final Path folder) throws IOException {
    try (Stream<Path> files = Files.walk(folder)) {
      return files.filter(Files::isRegularFile).map(folder::relativize).sorted()
          .collect(Collectors.toList());
    }
  }
}
