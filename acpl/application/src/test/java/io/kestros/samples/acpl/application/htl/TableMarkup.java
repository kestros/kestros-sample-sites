package io.kestros.samples.acpl.application.htl;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.table.KestrosTable;
import io.kestros.cms.components.basic.api.table.KestrosTableCell;
import io.kestros.cms.components.basic.api.table.KestrosTableHeader;
import io.kestros.cms.components.basic.api.table.KestrosTableRow;
import java.io.PrintWriter;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.script.Bindings;
import org.apache.sling.scripting.sightly.render.RenderContext;
import org.apache.sling.scripting.sightly.render.RenderUnit;

/** Prints a table with the views of one ACPL framework version. */
public final class TableMarkup {

  private static final Path COMPONENTS = Paths.get(
      "src/content/jcr_root/apps/kestros/commons/components/content");

  private final String version;

  private final CardMarkup parts;

  public TableMarkup(final String version) {
    this.version = version;
    this.parts = new CardMarkup(version);
  }

  /**
   * Prints a table.
   *
   * @param layout table layout.
   * @param table the table.
   * @param variations classes the author chose on the table.
   * @return markup, with the white space between tags as one space.
   */
  public String print(final String layout, final KestrosTable table, final String variations) {
    final Map<String, Object> model = new HashMap<>();
    model.put("inlineVariations", variations);
    model.put("headers", table.getHeaderElements());
    model.put("rows", table.getRowElements());
    return view("table", layout, model, Collections.emptyList()).replaceAll("\\s+", " ").trim();
  }

  private String include(final Object element) {
    final Map<String, Object> model = new HashMap<>();
    model.put("inlineVariations",
        ((KestrosBasicComponentElement) element).getInlineVariations());
    if (element instanceof KestrosTableRow) {
      model.put("cells", ((KestrosTableRow) element).getCellElements());
      return view("table-row", "default", model, Collections.emptyList());
    }
    if (element instanceof KestrosTableHeader) {
      model.put("text", ((KestrosTableHeader) element).getText());
      return view("table-header", "default", model, Collections.emptyList());
    }
    if (element instanceof KestrosTableCell) {
      model.put("text", ((KestrosTableCell) element).getText());
      return view("table-cell", "default", model,
          ((KestrosTableCell) element).getCellContentElements());
    }
    throw new IllegalStateException("No view for " + element);
  }

  private String view(final String component, final String layout, final Map<String, Object> model,
      final List<KestrosBasicComponentElement> content) {
    final Path script = COMPONENTS.resolve(component).resolve("acpl-framework").resolve(version)
        .resolve("layouts").resolve(layout).resolve("content.html");
    return new HtlScript(script, use -> use.endsWith("includes.html")
        ? Collections.singletonMap("contentArea", new ContentArea(content)) : model, this::include)
        .render(new HashMap<>());
  }

  /** The content area of a cell: its parts, one after the other. */
  private final class ContentArea extends RenderUnit {

    private final List<KestrosBasicComponentElement> content;

    private ContentArea(final List<KestrosBasicComponentElement> content) {
      this.content = content;
    }

    @Override
    protected void render(final PrintWriter out, final Bindings bindings, final Bindings arguments,
        final RenderContext renderContext) {
      content.forEach(part -> out.print(parts.include(part)));
    }
  }
}
