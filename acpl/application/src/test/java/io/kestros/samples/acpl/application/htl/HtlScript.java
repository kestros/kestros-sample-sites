package io.kestros.samples.acpl.application.htl;

import java.io.PrintWriter;
import java.io.StringReader;
import java.io.StringWriter;
import java.net.URI;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Function;
import javax.script.Bindings;
import javax.script.SimpleBindings;
import javax.tools.JavaCompiler;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.ToolProvider;
import org.apache.sling.scripting.sightly.Record;
import org.apache.sling.scripting.sightly.compiler.CompilationResult;
import org.apache.sling.scripting.sightly.compiler.CompilationUnit;
import org.apache.sling.scripting.sightly.compiler.SightlyCompiler;
import org.apache.sling.scripting.sightly.java.compiler.ClassInfo;
import org.apache.sling.scripting.sightly.java.compiler.JavaClassBackendCompiler;
import org.apache.sling.scripting.sightly.render.AbstractRuntimeObjectModel;
import org.apache.sling.scripting.sightly.render.RenderContext;
import org.apache.sling.scripting.sightly.render.RenderUnit;
import org.apache.sling.scripting.sightly.render.RuntimeObjectModel;

/**
 * Renders one HTL script of this package with the HTL compiler the instances run, so that a test can
 * read the markup a layout prints. What a script asks its surroundings for (a model, another
 * component) is answered by the test.
 */
public final class HtlScript {

  private static final Map<String, Class<?>> CLASSES = new ConcurrentHashMap<>();

  private final Path path;

  /** What the script gets for {@code data-sly-use}, by class name. */
  private final Function<String, Object> models;

  /** What the script prints for {@code data-sly-resource}, by the value it includes. */
  private final Function<Object, String> resources;

  public HtlScript(final Path path, final Function<String, Object> models,
      final Function<Object, String> resources) {
    this.path = path;
    this.models = models;
    this.resources = resources;
  }

  /**
   * Prints the script.
   *
   * @param bindings objects the script sees by name, such as {@code resource}.
   * @return the markup.
   */
  public String render(final Map<String, Object> bindings) {
    try {
      final String script = new String(Files.readAllBytes(path), StandardCharsets.UTF_8);
      final RenderUnit unit = (RenderUnit) CLASSES.computeIfAbsent(path + "\n" + script,
          key -> compile(script)).getDeclaredConstructor().newInstance();
      final StringWriter out = new StringWriter();
      final PrintWriter writer = new PrintWriter(out);
      unit.render(writer, new Context(new SimpleBindings(bindings)), new SimpleBindings());
      writer.flush();
      return out.toString();
    } catch (final ReflectiveOperationException | java.io.IOException e) {
      throw new IllegalStateException(path.toString(), e);
    }
  }

  private Class<?> compile(final String script) {
    final JavaClassBackendCompiler backend = new JavaClassBackendCompiler();
    final CompilationResult result = new SightlyCompiler().compile(new CompilationUnit() {
      @Override
      public String getScriptName() {
        return path.toString();
      }

      @Override
      public java.io.Reader getScriptReader() {
        return new StringReader(script);
      }
    }, backend);
    if (!result.getErrors().isEmpty()) {
      throw new IllegalStateException(path + ": " + result.getErrors().get(0).getMessage());
    }
    // The use-classes of basic components are not on the class path: their names are enough.
    final String source = backend.build(new ClassInfo() {
      @Override
      public String getSimpleClassName() {
        return "Script";
      }

      @Override
      public String getPackageName() {
        return "script";
      }

      @Override
      public String getFullyQualifiedClassName() {
        return "script.Script";
      }
    }).replaceAll("([\\w.]+)\\.class\\.getName\\(\\)", "\"$1\"");
    try {
      final Path classes = Files.createTempDirectory("htl");
      final JavaCompiler compiler = ToolProvider.getSystemJavaCompiler();
      final StringWriter messages = new StringWriter();
      final JavaFileObject file = new SimpleJavaFileObject(
          URI.create("string:///script/Script.java"),
          JavaFileObject.Kind.SOURCE) {
        @Override
        public CharSequence getCharContent(final boolean ignoreEncodingErrors) {
          return source;
        }
      };
      final List<String> options = new ArrayList<>();
      Collections.addAll(options, "-proc:none", "-nowarn", "-d", classes.toString(), "-cp",
          classPath(RenderUnit.class, Record.class, ClassInfo.class,
          SightlyCompiler.class));
      if (!compiler.getTask(messages, null, null, options, null, Collections.singleton(file))
          .call()) {
        throw new IllegalStateException(path + ": " + messages);
      }
      return new URLClassLoader(new URL[]{classes.toUri().toURL()},
          HtlScript.class.getClassLoader()).loadClass("script.Script");
    } catch (final ReflectiveOperationException | java.io.IOException e) {
      throw new IllegalStateException(path.toString(), e);
    }
  }

  private static String classPath(final Class<?>... types) {
    final Set<String> jars = new LinkedHashSet<>();
    for (final Class<?> type : types) {
      try {
        jars.add(Paths.get(type.getProtectionDomain().getCodeSource().getLocation().toURI())
            .toString());
      } catch (final java.net.URISyntaxException e) {
        throw new IllegalStateException(e);
      }
    }
    return String.join(java.io.File.pathSeparator, jars);
  }

  /** The object model of the instances, for plain Java objects and maps. */
  private static final class Model extends AbstractRuntimeObjectModel {

  }

  private final class Context implements RenderContext {

    private final Bindings bindings;

    private final RuntimeObjectModel model = new Model();

    private Context(final Bindings bindings) {
      this.bindings = bindings;
    }

    @Override
    public RuntimeObjectModel getObjectModel() {
      return model;
    }

    @Override
    public Bindings getBindings() {
      return bindings;
    }

    @Override
    public Object call(final String name, final Object... arguments) {
      switch (name) {
        case "use":
          return models.apply(model.toString(arguments[0]));
        case "includeResource":
          return resources.apply(arguments[0]);
        case "xss":
          return escape(model.toString(arguments[0]), model.toString(arguments[1]));
        case "join":
          return join(model.toCollection(arguments[0]), model.toString(arguments[1]));
        case "format":
          return format(model.toString(arguments[0]), arguments[1]);
        default:
          throw new IllegalStateException(path + " asks for " + name);
      }
    }

    /**
     * What Sling's XSS protection makes of a value, as far as a view can notice: an address or a
     * tag name it does not trust is dropped, and a style or script value is not for a view at all.
     */
    private String escape(final String text, final String context) {
      if (context.startsWith("style") || context.startsWith("script")) {
        throw new IllegalStateException(path + " prints " + text + " as " + context);
      }
      if ("elementName".equals(context) && !text.matches("(?i)h[1-6]|a|div|span|p|section")) {
        return "";
      }
      if ("uri".equals(context) && !text.matches("(?i)(https?:/|/|#|\\?|mailto:|tel:|[\\w.-]*(/|$)).*")) {
        return "";
      }
      return "unsafe".equals(context) ? text
          : text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
              .replace("\"", "&#34;");
    }

    private String join(final Collection<Object> values, final String separator) {
      final List<String> texts = new ArrayList<>();
      values.forEach(value -> texts.add(model.toString(value)));
      return String.join(separator, texts);
    }

    @SuppressWarnings("unchecked")
    private String format(final String pattern, final Object options) {
      String text = pattern;
      int index = 0;
      for (final Object value : model.toCollection(((Map<String, Object>) options).get("format"))) {
        text = text.replace("{" + index + "}", model.toString(value));
        index++;
      }
      return text;
    }
  }
}
