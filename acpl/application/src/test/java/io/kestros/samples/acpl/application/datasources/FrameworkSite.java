package io.kestros.samples.acpl.application.datasources;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.spy;
import static org.mockito.Mockito.when;

import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import io.kestros.cms.componenttypes.api.exceptions.ComponentVariationRetrievalException;
import io.kestros.cms.componenttypes.api.models.ComponentUiFrameworkView;
import io.kestros.cms.componenttypes.api.models.ComponentTypeDataSource;
import io.kestros.cms.componenttypes.api.models.ComponentVariation;
import io.kestros.cms.componenttypes.api.services.ComponentUiFrameworkViewRetrievalService;
import io.kestros.cms.componenttypes.api.services.ComponentVariationRetrievalService;
import io.kestros.cms.sitebuilding.api.models.BaseComponent;
import io.kestros.cms.uiframeworks.api.models.UiFramework;
import java.io.File;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import javax.xml.parsers.DocumentBuilderFactory;
import org.apache.sling.api.adapter.AdapterFactory;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.testing.mock.sling.junit.SlingContext;
import org.w3c.dom.Element;
import org.w3c.dom.NodeList;

/** Real data sources on a site whose framework looks are read from this package. */
final class FrameworkSite {

  private static final String VIEWS =
      "src/content/jcr_root/apps/kestros/commons/components/content/";

  private FrameworkSite() {
  }

  /**
   * A real data source on a page of a site with one framework version.
   *
   * @param context the test's Sling.
   * @param source the data source.
   * @param field the service field to fill.
   * @param service what to fill it with.
   * @param framework ACPL framework version of the site.
   * @param settings what the author set on the component.
   * @param <T> the data source.
   * @return the data source, ready to be asked for its elements.
   */
  static <T extends BaseSlingModelDataSource> T prepare(final SlingContext context, final T source,
      final String field, final Object service, final String framework,
      final Map<String, Object> settings)
      throws Exception {
    final Resource resource = context.create()
        .resource("/content/sites/acpl/page-" + System.nanoTime() + "/jcr:content/main/table",
            settings);
    picked(context, resource);
    final T table = spy(source);
    set(table, source.getClass(), field, service);
    doReturn(context.resourceResolver()).when(table).getResourceResolver();
    doReturn(resource).when(table).getResource();
    doReturn(null).when(table).getRequest();
    doReturn(mock(UiFramework.class)).when(table).getUiFramework();
    doReturn("default").when(table).getLayout(anyString());

    final ComponentUiFrameworkViewRetrievalService views = views(context, framework);
    final ComponentVariationRetrievalService variations =
        mock(ComponentVariationRetrievalService.class);
    when(variations.getComponentVariation(anyString(), any())).thenAnswer(call -> {
      final String[] path = call.<String>getArgument(0).split("/acpl-framework/[^/]*/marks/");
      return marksOf(path[0], framework).stream()
          .filter(mark -> mark.getName().equals(path[1])).findFirst().orElseThrow(
              () -> new ComponentVariationRetrievalException(call.getArgument(0), "not there"));
    });
    doReturn(views).when(table).getComponentUiFrameworkViewRetrievalService();
    doReturn(variations).when(table).getComponentVariationRetrievalService();
    doAnswer(call -> {
      final List<String> set = Arrays.asList(
          resource.getValueMap().get(call.<String>getArgument(0), new String[0]));
      return offered(call.getArgument(1), framework).stream()
          .filter(variation -> set.contains(variation.getName())).collect(Collectors.toList());
    }).when(table).getElementVariations(anyString(), anyString());
    return table;
  }

  /** The views of one framework version, with the layouts it has. */
  static ComponentUiFrameworkViewRetrievalService views(final SlingContext context,
      final String framework) throws Exception {
    final ComponentUiFrameworkViewRetrievalService views =
        mock(ComponentUiFrameworkViewRetrievalService.class);
    when(views.getResolvedComponentUiFrameworkView(anyString(), any(), any()))
        .thenAnswer(call -> {
          final ComponentUiFrameworkView view = mock(ComponentUiFrameworkView.class);
          final String path = call.getArgument(0) + "/acpl-framework/" + framework;
          when(view.getPath()).thenReturn(path);
          final File[] layouts = view(call.getArgument(0), framework, "layouts")
              .listFiles(File::isDirectory);
          for (final File layout : layouts == null ? new File[0] : layouts) {
            final String layoutPath = path + "/layouts/" + layout.getName();
            if (context.resourceResolver().getResource(layoutPath) == null) {
              context.create().resource(layoutPath, replaces(layout));
            }
          }
          return view;
        });
    return views;
  }

  /** The first name of a layout's look, where the layout has one. */
  private static Map<String, Object> replaces(final File layout) throws Exception {
    final File content = new File(layout, ".content.xml");
    final String first = !content.isFile() ? "" : DocumentBuilderFactory.newInstance()
        .newDocumentBuilder().parse(content).getDocumentElement().getAttribute("replaces");
    return first.isEmpty() ? Collections.emptyMap() : Collections.singletonMap("replaces", first);
  }

  /** The data source definition the author picked, which says whether it lists results or fixtures. */
  private static void picked(final SlingContext context, final Resource component) {
    final String mode = component.getValueMap().get("mode", String.class);
    if (mode == null) {
      return;
    }
    final String path = "/apps/test/datasources/" + mode;
    if (context.resourceResolver().getResource(path) != null) {
      return;
    }
    context.create().resource(path, "mode", mode);
    context.registerService(AdapterFactory.class, new AdapterFactory() {
      @Override
      public <T> T getAdapter(final Object adapted, final Class<T> type) {
        if (!mode.equals(((Resource) adapted).getValueMap().get("mode", String.class))) {
          return null;
        }
        final ComponentTypeDataSource definition = mock(ComponentTypeDataSource.class);
        when(definition.getPath()).thenReturn(path);
        final BaseComponent base = mock(BaseComponent.class);
        when(base.getDataSource()).thenReturn(definition);
        return type.cast(base);
      }
    }, AdapterFactory.ADAPTABLE_CLASSES, new String[] {Resource.class.getName()},
        AdapterFactory.ADAPTER_CLASSES, new String[] {BaseComponent.class.getName()});
  }

  /** Fills a field the data source or a class above it declares. */
  static void set(final Object target, final Class<?> declaring, final String name,
      final Object value) throws IllegalAccessException {
    for (Class<?> type = declaring; type != null; type = type.getSuperclass()) {
      for (final Field field : type.getDeclaredFields()) {
        if (field.getName().equals(name)) {
          field.setAccessible(true);
          field.set(target, value);
          return;
        }
      }
    }
    throw new IllegalArgumentException(declaring + " has no " + name);
  }

  /** The variations in a component's folder of one framework version; none without the folder. */
  static List<ComponentVariation> offered(final String resourceType,
      final String framework) throws Exception {
    final List<ComponentVariation> found = new ArrayList<>();
    final File[] groups = view(resourceType, framework, "variations").listFiles(File::isDirectory);
    if (groups != null) {
      for (final File group : groups) {
        found.addAll(variationsIn(group));
      }
    }
    return found;
  }

  /** The marks a component's view knows. */
  static List<ComponentVariation> marksOf(final String resourceType,
      final String framework) throws Exception {
    return variationsIn(view(resourceType, framework, "marks"));
  }

  static File view(final String resourceType, final String framework, final String folder) {
    return new File(VIEWS + resourceType.substring(resourceType.lastIndexOf('/') + 1)
        + "/acpl-framework/" + framework + "/" + folder);
  }

  static Set<String> names(final List<ComponentVariation> variations) {
    return variations.stream().map(ComponentVariation::getName)
        .collect(Collectors.toCollection(TreeSet::new));
  }

  static List<ComponentVariation> variationsIn(final File folder) throws Exception {
    final List<ComponentVariation> found = new ArrayList<>();
    final File content = new File(folder, ".content.xml");
    if (!content.isFile()) {
      return found;
    }
    final NodeList nodes = DocumentBuilderFactory.newInstance().newDocumentBuilder()
        .parse(content).getElementsByTagName("*");
    for (int i = 0; i < nodes.getLength(); i++) {
      final Element node = (Element) nodes.item(i);
      if ("kes:ComponentVariation".equals(node.getAttribute("jcr:primaryType"))) {
        final ComponentVariation variation = mock(ComponentVariation.class);
        when(variation.getName()).thenReturn(node.getTagName());
        when(variation.isInlineVariation())
            .thenReturn(node.getAttribute("inline").endsWith("true"));
        found.add(variation);
      }
    }
    return found;
  }
}
