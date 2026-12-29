package io.kestros.samples.acpl.application.content;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Set;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.Test;
import org.w3c.dom.Element;

/**
 * A view that names a Java class which does not exist breaks the page it is on, and nothing else
 * tells before a browser does. Every class named in a view the sample sites use can be loaded here,
 * those of the library views the pages fall back to included.
 *
 * <p>The libraries are packages of their own and not part of this build, so their class names are
 * the recorded ones of {@code library-views/classes.properties}. What a library installed on an
 * instance names by now, and which version of the basic components runs there, only the instance
 * tells.
 */
public class ViewClassesTest {

  private static final Path APPS = Paths.get("src", "content", "jcr_root", "apps", "kestros");

  private static final String COMPONENTS = "commons/components/";

  private static final Pattern CLASS = Pattern.compile("'(io\\.kestros\\.[\\w.]+)'");

  /** The sample sites, each with its framework version and the library that version builds on. */
  private static final Map<String, String[]> SITES = Map.of(
      "acpl-p3-datasources", new String[] {"0.0.1", "bootstrap-lib"},
      "acpl-p4-bootstrap-versions", new String[] {"0.1.4", "bootstrap-lib"},
      "acpl-p5-bulma-versions", new String[] {"0.2.12", "bulma-lib"},
      "acpl-showpiece", new String[] {"0.3.0", "bootstrap-lib"},
      "acpl", new String[] {"0.2.12", "bulma-lib"});

  /** What a component prints of its data source, each with a view of its own. */
  private static final Map<String, List<String>> PRINTS = Map.of(
      "navigation/breadcrumbs", List.of("navigation/breadcrumb"),
      "navigation/top-navigation", List.of("navigation/top-navigation-item"),
      "content/table", List.of("content/table-header", "content/table-row", "content/table-cell"),
      "lists/card-list", List.of("content/card", "content/heading", "content/text", "content/link",
          "content/button", "content/image"));

  @Test
  public void testEveryClassNamedInAViewOfTheseVersionsExists() {
    final Set<String> missing = new TreeSet<>();
    int views = 0;
    for (final Path view : views(APPS)) {
      if (view.toString().matches(
          ".*/(acpl-framework/(0\\.0\\.1|0\\.1\\.4|0\\.2\\.12|0\\.3\\.0)|common)/.*")) {
        views++;
        classesIn(view).stream().filter(name -> !exists(name))
            .forEach(name -> missing.add(APPS.relativize(view) + " names " + name));
      }
    }
    assertFalse("no views read", views == 0);
    assertEquals(Collections.emptySet(), missing);
  }

  @Test
  public void testEveryComponentOfThePagesHasAViewWhoseClassesExist() {
    final Set<String> wrong = new TreeSet<>();
    SITES.forEach((site, framework) -> {
      final Set<String> components = componentsOf(site);
      assertFalse(site + " has no components", components.isEmpty());
      for (final String component : components) {
        final Collection<String> classes = classesOf(component, framework[0], framework[1]);
        if (classes == null) {
          wrong.add(site + ": " + component + " has no view");
        } else {
          classes.stream().filter(name -> !exists(name))
              .forEach(name -> wrong.add(site + ": " + component + " names " + name));
        }
      }
    });
    assertEquals(Collections.emptySet(), wrong);
  }

  /** Every component with a view on the pages of a site, and what those components print. */
  private static Set<String> componentsOf(final String site) {
    final Set<String> components = new TreeSet<>();
    for (final Path page : SamplePages.of(site)) {
      for (final Element node : SamplePages.nodes(page)) {
        final String type = node.getAttribute("sling:resourceType").replaceFirst("^/(apps|libs)/", "")
            .replaceFirst("^kestros/", "");
        if (type.matches(COMPONENTS + "(content|lists|navigation|structure)/.*")) {
          final String component = type.substring(COMPONENTS.length());
          components.add(component);
          components.addAll(PRINTS.getOrDefault(component, List.of()));
        } else if (type.startsWith("samples/")) {
          components.add(type);
        }
      }
    }
    return components;
  }

  /**
   * The classes of the view a component gets: the framework version's own, that of an earlier
   * version, the library's, then the common one. Null without any.
   */
  private static Collection<String> classesOf(final String component, final String version,
      final String library) {
    final Path folder =
        APPS.resolve(component.startsWith("samples/") ? component : COMPONENTS + component);
    final List<Path> places = new ArrayList<>();
    if (Files.isDirectory(folder.resolve("acpl-framework"))) {
      try (Stream<Path> versions = Files.list(folder.resolve("acpl-framework"))) {
        versions.filter(path -> number(path.getFileName().toString()) <= number(version))
            .sorted((a, b) -> Integer.compare(number(b.getFileName().toString()),
                number(a.getFileName().toString())))
            .forEach(places::add);
      } catch (final IOException e) {
        throw new UncheckedIOException(e);
      }
    }
    for (final Path place : places) {
      if (!views(place).isEmpty()) {
        return views(place).stream().flatMap(view -> classesIn(view).stream())
            .collect(Collectors.toCollection(TreeSet::new));
      }
    }
    final String recorded = recorded().getProperty(library + "/" + component);
    if (recorded != null) {
      return List.of(recorded);
    }
    final List<Path> common = views(folder.resolve("common"));
    return common.isEmpty() ? null : common.stream()
        .flatMap(view -> classesIn(view).stream()).collect(Collectors.toCollection(TreeSet::new));
  }

  /** 0.2.12 as a number that sorts. */
  private static int number(final String version) {
    return Arrays.stream(version.split("\\.")).mapToInt(Integer::parseInt)
        .reduce(0, (sum, part) -> sum * 1000 + part);
  }

  private static Properties recorded() {
    final Properties classes = new Properties();
    try (InputStream file =
        ViewClassesTest.class.getResourceAsStream("/library-views/classes.properties")) {
      classes.load(file);
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
    return classes;
  }

  private static List<Path> views(final Path folder) {
    if (!Files.isDirectory(folder)) {
      return List.of();
    }
    try (Stream<Path> files = Files.walk(folder)) {
      return files.filter(file -> file.toString().endsWith(".html")).sorted()
          .collect(Collectors.toList());
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
  }

  private static Set<String> classesIn(final Path view) {
    final Set<String> names = new TreeSet<>();
    try {
      final Matcher named =
          CLASS.matcher(new String(Files.readAllBytes(view), StandardCharsets.UTF_8));
      while (named.find()) {
        names.add(named.group(1));
      }
    } catch (final IOException e) {
      throw new UncheckedIOException(e);
    }
    return names;
  }

  private static boolean exists(final String name) {
    try {
      Class.forName(name, false, ViewClassesTest.class.getClassLoader());
      return true;
    } catch (final ClassNotFoundException e) {
      return false;
    }
  }
}
