package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.content.AnchorTarget;
import io.kestros.cms.components.basic.api.content.KestrosButton;
import io.kestros.cms.components.basic.api.content.KestrosButtonGroup;
import io.kestros.cms.components.basic.api.content.KestrosHeading;
import io.kestros.cms.components.basic.api.content.KestrosImage;
import io.kestros.cms.components.basic.api.content.KestrosLink;
import io.kestros.cms.components.basic.api.content.KestrosText;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import io.kestros.cms.components.basic.core.content.button.KestrosButtonImpl;
import io.kestros.cms.components.basic.core.content.buttongroup.KestrosButtonGroupImpl;
import io.kestros.cms.components.basic.core.content.heading.KestrosHeadingImpl;
import io.kestros.cms.components.basic.core.content.image.KestrosImageImpl;
import io.kestros.cms.components.basic.core.content.link.KestrosLinkImpl;
import io.kestros.cms.components.basic.core.content.text.KestrosTextImpl;
import io.kestros.samples.acpl.api.assets.AcplAssetPaths;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Builds the elements a league card is made of: the title, image and button group every card layout
 * shows, and the basic texts, images and links a league card has besides those.
 *
 * <p>Those others are named children of the card. A card layout that knows a name shows that child
 * where it belongs; every other layout leaves it out. The plain strings the cards also carry are for
 * the released framework versions, whose card layouts read them as {@code properties.*}.
 *
 * <p>Each factory logs and returns null rather than throwing when the element cannot be built, which
 * leaves the card rendering exactly as it did before instead of failing the whole list.
 */
final class LeagueCardElements {

  private static final Logger LOG = LoggerFactory.getLogger(LeagueCardElements.class);

  private LeagueCardElements() {
  }

  /**
   * Card layout for a card that has a look of its own: the one the author picked on the list
   * ({@code cardLayout}), else the card's own.
   *
   * @param dataSource data source the card was built by
   * @param ownLayout layout used when the author picked none
   * @return Layout name.
   */
  @Nonnull
  static String layout(@Nonnull final BaseSlingModelDataSource dataSource,
      @Nonnull final String ownLayout) {
    return StringUtils.defaultIfBlank(
        dataSource.getResource().getValueMap().get("cardLayout", String.class), ownLayout);
  }

  /**
   * Card title heading, or null when the card has no title text. Its level is the one authored on
   * the list ({@code headingType}, as for every other card list data source), else h3.
   *
   * @param text heading text
   * @param dataSource data source the card was built by
   * @return Heading element or null.
   */
  @Nullable
  static KestrosHeading heading(@Nullable final String text,
      @Nonnull final BaseSlingModelDataSource dataSource) {
    if (StringUtils.isBlank(text)) {
      return null;
    }
    try {
      final String level = StringUtils.defaultIfBlank(
          dataSource.getResource().getValueMap().get("headingType", String.class), "h3");
      return new KestrosHeadingImpl(text, level, dataSource, "title", "titleElement");
    } catch (final ComponentConfigurationException e) {
      LOG.error("card heading skipped for text '{}': {}", text, e.getMessage(), e);
      return null;
    }
  }

  /**
   * Card image, or null when the card has no image path.
   *
   * @param imagePath image path or URL
   * @param altText alternative text
   * @param href link the image points at, may be null
   * @param dataSource data source the card was built by
   * @return Image element or null.
   */
  @Nullable
  static KestrosImage image(@Nullable final String imagePath, @Nullable final String altText,
      @Nullable final String href, @Nonnull final BaseSlingModelDataSource dataSource) {
    return image(imagePath, altText, href, "imageElement", dataSource);
  }

  /**
   * An image the card has under a name of its own, or null when there is no image path.
   *
   * @param imagePath image path or URL
   * @param altText alternative text
   * @param href link the image points at, may be null
   * @param name resource name of the element
   * @param dataSource data source the card was built by
   * @return Image element or null.
   */
  @Nullable
  static KestrosImage image(@Nullable final String imagePath, @Nullable final String altText,
      @Nullable final String href, @Nonnull final String name,
      @Nonnull final BaseSlingModelDataSource dataSource) {
    if (StringUtils.isBlank(imagePath)) {
      return null;
    }
    try {
      return new KestrosImageImpl(imagePath, StringUtils.defaultString(altText), null, null, href,
          null, null, AnchorTarget.SAME_WINDOW, dataSource, "image", name, null);
    } catch (final ComponentConfigurationException e) {
      LOG.error("card image skipped for path '{}': {}", imagePath, e.getMessage(), e);
      return null;
    }
  }

  /**
   * Single-button group pointing at the card's target, or null when the card has no link.
   *
   * @param text button text
   * @param href button target
   * @param dataSource data source the card was built by
   * @return Button group element or null.
   */
  @Nullable
  static KestrosButtonGroup buttonGroup(@Nullable final String text, @Nullable final String href,
      @Nonnull final BaseSlingModelDataSource dataSource) {
    return buttonGroup(text, href, null, null, dataSource);
  }

  /**
   * Button group pointing at the card's target and, when there is one, at a second page. Null when
   * the card has no link.
   *
   * @param text button text
   * @param href button target
   * @param secondText second button's text
   * @param secondHref second button's target, null or blank for no second button
   * @param dataSource data source the card was built by
   * @return Button group element or null.
   */
  @Nullable
  static KestrosButtonGroup buttonGroup(@Nullable final String text, @Nullable final String href,
      @Nullable final String secondText, @Nullable final String secondHref,
      @Nonnull final BaseSlingModelDataSource dataSource) {
    if (StringUtils.isBlank(href)) {
      return null;
    }
    try {
      final List<KestrosButton> buttons = new ArrayList<>();
      buttons.add(button(text, href, "buttonElement", dataSource));
      if (StringUtils.isNotBlank(secondHref)) {
        buttons.add(button(secondText, secondHref, "secondButtonElement", dataSource));
      }
      return new KestrosButtonGroupImpl(buttons, dataSource, "buttonGroup", "buttonGroupElement");
    } catch (final ComponentConfigurationException e) {
      LOG.error("card button group skipped for href '{}': {}", href, e.getMessage(), e);
      return null;
    }
  }

  @Nonnull
  private static KestrosButton button(@Nullable final String text, @Nonnull final String href,
      @Nonnull final String name, @Nonnull final BaseSlingModelDataSource dataSource)
      throws ComponentConfigurationException {
    return new KestrosButtonImpl(StringUtils.defaultIfBlank(text, "Read more"), href, null,
        AnchorTarget.SAME_WINDOW, null, null, null, null, false, dataSource, "button", name);
  }

  /**
   * A line of text the card carries besides its title, description, image and buttons, or null when
   * there is none.
   *
   * @param text the text
   * @param name resource name of the element
   * @param dataSource data source the card was built by
   * @return Text element or null.
   */
  @Nullable
  static KestrosText text(@Nullable final String text, @Nonnull final String name,
      @Nonnull final BaseSlingModelDataSource dataSource) {
    if (StringUtils.isBlank(text)) {
      return null;
    }
    try {
      return new KestrosTextImpl(text, dataSource, "text", name);
    } catch (final ComponentConfigurationException e) {
      LOG.error("card text '{}' skipped: {}", text, e.getMessage(), e);
      return null;
    }
  }

  /**
   * A link the card has besides its buttons, or null when it has no text or no target.
   *
   * @param text link text
   * @param href link target
   * @param name resource name of the element
   * @param dataSource data source the card was built by
   * @return Link element or null.
   */
  @Nullable
  static KestrosLink link(@Nullable final String text, @Nullable final String href,
      @Nonnull final String name, @Nonnull final BaseSlingModelDataSource dataSource) {
    if (StringUtils.isAnyBlank(text, href)) {
      return null;
    }
    try {
      return new KestrosLinkImpl(text, href, null, AnchorTarget.SAME_WINDOW, null, null, null, null,
          dataSource, "link", name);
    } catch (final ComponentConfigurationException e) {
      LOG.error("card link '{}' skipped: {}", text, e.getMessage(), e);
      return null;
    }
  }

  /**
   * A club's crest, linked to the club's page, or null when there is no club.
   *
   * @param slug club slug
   * @param altText alternative text
   * @param base path of the site's pages; null for a crest without a link
   * @param name resource name of the element
   * @param dataSource data source the card was built by
   * @return Image element or null.
   */
  @Nullable
  static KestrosImage crest(@Nullable final String slug, @Nullable final String altText,
      @Nullable final String base, @Nonnull final String name,
      @Nonnull final BaseSlingModelDataSource dataSource) {
    if (StringUtils.isBlank(slug)) {
      return null;
    }
    return image(AcplAssetPaths.root(dataSource.getResource().getPath()) + "/crests/" + slug
        + ".svg", altText, base == null ? null : clubPage(slug, base), name, dataSource);
  }

  /**
   * A club's name, linked to the club's page, or null when there is no club.
   *
   * @param text the club's name or short code
   * @param slug club slug
   * @param base path of the site's pages
   * @param name resource name of the element
   * @param dataSource data source the card was built by
   * @return Link element or null.
   */
  @Nullable
  static KestrosLink club(@Nullable final String text, @Nullable final String slug,
      @Nullable final String base, @Nonnull final String name,
      @Nonnull final BaseSlingModelDataSource dataSource) {
    return StringUtils.isBlank(slug) ? null : link(text, clubPage(slug, base), name, dataSource);
  }

  @Nonnull
  private static String clubPage(@Nonnull final String slug, @Nullable final String base) {
    return StringUtils.defaultString(base) + "/teams/" + slug + ".html";
  }

  /**
   * Adds an element to the card's children, unless there is none.
   *
   * @param children the card's children
   * @param element the element, may be null
   */
  static void add(@Nonnull final List<KestrosBasicComponentElement> children,
      @Nullable final KestrosBasicComponentElement element) {
    if (element != null) {
      children.add(element);
    }
  }
}
