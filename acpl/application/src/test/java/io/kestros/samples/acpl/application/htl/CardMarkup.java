package io.kestros.samples.acpl.application.htl;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.content.KestrosButton;
import io.kestros.cms.components.basic.api.content.KestrosButtonGroup;
import io.kestros.cms.components.basic.api.content.KestrosCard;
import io.kestros.cms.components.basic.api.content.KestrosImage;
import io.kestros.cms.components.basic.api.content.KestrosLink;
import io.kestros.cms.components.basic.api.content.KestrosText;
import io.kestros.samples.acpl.application.components.MatchHeader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * The markup a card layout of one framework version prints for a card, with the texts, images,
 * links and cards inside it printed by that version's own views.
 */
public final class CardMarkup {

  /** Page of the site the cards are on. */
  public static final String SITE = "/content/sites/acpl";

  private static final Path COMPONENTS = Paths.get(
      "src/content/jcr_root/apps/kestros/commons/components/content");

  private final String version;

  public CardMarkup(final String version) {
    this.version = version;
  }

  /** Folder of the version's card layouts. */
  public Path layouts() {
    return COMPONENTS.resolve("card/acpl-framework").resolve(version).resolve("layouts");
  }

  /**
   * Prints a card.
   *
   * @param layout card layout.
   * @param card the card.
   * @return markup, with the white space between tags as one space.
   */
  public String print(final String layout, final KestrosCard card) {
    final List<Map<String, Object>> children = new ArrayList<>();
    for (final KestrosBasicComponentElement element : card.getChildElements()) {
      final Map<String, Object> child = new HashMap<>();
      child.put("name", element.getForcedResourceName());
      child.put("resourceType", element.getComponentResourceType());
      child.put("element", element);
      children.add(child);
    }
    final Map<String, Object> bindings = new HashMap<>();
    bindings.put("resource", Collections.singletonMap("children", children));
    return new HtlScript(layouts().resolve(layout).resolve("content.html"),
        use -> use.endsWith("ComponentRequestContext") ? context() : model(card), this::include)
        .render(bindings).replaceAll("\\s+", " ").trim();
  }

  /** Prints the header of a match page on a site whose framework has no view for it. */
  public static String printWithoutFramework(final MatchHeader header) {
    return new CardMarkup("0.3.0").printView("common/content.html", header);
  }

  /** Prints the header of a match page in one of its layouts. */
  public String print(final String layout, final MatchHeader header) {
    return printView("acpl-framework/" + version + "/layouts/" + layout + "/content.html", header);
  }

  private String printView(final String view, final MatchHeader header) {
    final Map<String, Object> model = model(header);
    model.put("homeClub", header.getHomeClub());
    model.put("awayClub", header.getAwayClub());
    model.put("homeScore", header.getHomeScore());
    model.put("awayScore", header.getAwayScore());
    model.put("label", header.getLabel());
    model.put("kickoff", header.getKickoff());
    model.put("details", header.getDetails());
    model.put("referee", header.getReferee());
    return new HtlScript(Paths.get("src/content/jcr_root/apps/kestros/samples/acpl/components",
        "match-header", view),
        use -> use.endsWith("ComponentRequestContext") ? context() : model, this::include)
        .render(new HashMap<>()).replaceAll("\\s+", " ").trim();
  }

  /** Prints a component that sits in a card or in a table cell. */
  String include(final Object included) {
    final Object element = included instanceof Map ? ((Map<?, ?>) included).get("element")
        : included;
    if (element instanceof KestrosCard) {
      return print(((KestrosCard) element).getLayout(), (KestrosCard) element);
    }
    if (element instanceof KestrosButtonGroup) {
      return ((KestrosButtonGroup) element).getButtonsElements().stream()
          .map(button -> "<a href=\"" + button.getHref() + "\">" + button.getText() + "</a>")
          .collect(Collectors.joining());
    }
    if (element instanceof KestrosText) {
      final String folder = "text/acpl-framework/" + version;
      final String layout = folder + "/layouts/default/content.html";
      return view(Files.exists(COMPONENTS.resolve(layout)) ? layout : folder + "/content.html",
          element);
    }
    if (element instanceof KestrosImage) {
      return view("image/acpl-framework/" + version + "/layouts/default/content.html", element);
    }
    if (element instanceof KestrosLink) {
      return view("link/acpl-framework/" + version + "/layouts/default/content.html", element);
    }
    throw new IllegalStateException("No view for " + element);
  }

  private String view(final String path, final Object element) {
    final Map<String, Object> model = new HashMap<>();
    if (element instanceof KestrosText) {
      model.put("text", ((KestrosText) element).getText());
    } else if (element instanceof KestrosImage) {
      model.put("imagePath", ((KestrosImage) element).getImagePath());
      model.put("altText", ((KestrosImage) element).getAltText());
      model.put("href", ((KestrosImage) element).getHref());
    } else {
      model.put("text", ((KestrosLink) element).getText());
      model.put("href", ((KestrosLink) element).getHref());
    }
    return new HtlScript(COMPONENTS.resolve(path), use -> model, this::include)
        .render(new HashMap<>());
  }

  private static Map<String, Object> model(final KestrosCard card) {
    final KestrosButtonGroup buttons = card.getButtonGroupElement();
    final List<KestrosButton> all = buttons == null ? Collections.emptyList()
        : buttons.getButtonsElements();
    final Map<String, Object> model = new HashMap<>();
    model.put("titleElement", card.getTitleElement());
    model.put("description", card.getDescription());
    model.put("imageElement", card.getImageElement());
    model.put("buttonGroup", buttons);
    model.put("buttonGroupElement", buttons);
    model.put("inlineVariations", card.getInlineVariations());
    model.put("primaryButton", all.isEmpty() ? null : all.get(0));
    model.put("linkHref", all.isEmpty() ? null : all.get(0).getHref());
    return model;
  }

  private static Map<String, Object> context() {
    return Collections.singletonMap("currentPage", Collections.singletonMap("site",
        Collections.singletonMap("path", SITE)));
  }
}
