package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.content.AnchorTarget;
import io.kestros.cms.components.basic.api.content.KestrosButton;
import io.kestros.cms.components.basic.api.content.KestrosButtonGroup;
import io.kestros.cms.components.basic.api.content.KestrosHeading;
import io.kestros.cms.components.basic.api.content.KestrosImage;
import io.kestros.cms.components.basic.api.content.KestrosText;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import io.kestros.cms.components.basic.core.BaseSyntheticResource;
import io.kestros.cms.components.basic.core.content.button.KestrosButtonImpl;
import io.kestros.cms.components.basic.core.content.buttongroup.KestrosButtonGroupImpl;
import io.kestros.cms.components.basic.core.content.heading.KestrosHeadingImpl;
import io.kestros.cms.components.basic.core.content.image.KestrosImageImpl;
import io.kestros.cms.components.basic.core.content.text.KestrosTextImpl;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Builds the elements a league card is made of: the title, image and button group every card layout
 * shows, and the short texts a story and the two page headers have besides those.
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
   * Whether a card's text is that of its own look: that look is picked on the list, or none is.
   *
   * @param card the card
   * @param dataSource data source the card was built by
   * @param look first name of the card's own layout; a framework version may have it under a later one
   * @return True when the card says what its own look shows.
   */
  static boolean isShownIn(@Nonnull final BaseSyntheticResource card,
      @Nonnull final BaseSlingModelDataSource dataSource, @Nonnull final String look) {
    final String picked = layout(dataSource, look);
    return look.equals(picked)
        || OfferedVariations.of(dataSource).isLaterNameOf(card, picked, look);
  }

  /**
   * The parts there are, in one line.
   *
   * @param parts texts, any of them may be blank
   * @return the line, or null when all of them are.
   */
  @Nullable
  static String line(final String... parts) {
    return StringUtils.trimToNull(Stream.of(parts).filter(StringUtils::isNotBlank)
        .collect(Collectors.joining(" · ")));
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
    if (StringUtils.isBlank(imagePath)) {
      return null;
    }
    try {
      return new KestrosImageImpl(imagePath, StringUtils.defaultString(altText), null, null, href,
          null, null, AnchorTarget.SAME_WINDOW, dataSource, "image", "imageElement", null);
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
