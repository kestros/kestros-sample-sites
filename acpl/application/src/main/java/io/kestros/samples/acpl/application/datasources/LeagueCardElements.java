package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.content.AnchorTarget;
import io.kestros.cms.components.basic.api.content.KestrosButton;
import io.kestros.cms.components.basic.api.content.KestrosButtonGroup;
import io.kestros.cms.components.basic.api.content.KestrosHeading;
import io.kestros.cms.components.basic.api.content.KestrosImage;
import io.kestros.cms.components.basic.api.content.KestrosText;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import io.kestros.cms.components.basic.core.content.button.KestrosButtonImpl;
import io.kestros.cms.components.basic.core.content.buttongroup.KestrosButtonGroupImpl;
import io.kestros.cms.components.basic.core.content.heading.KestrosHeadingImpl;
import io.kestros.cms.components.basic.core.content.image.KestrosImageImpl;
import io.kestros.cms.components.basic.core.content.text.KestrosTextImpl;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.commons.lang3.StringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Builds the title / image / button-group elements that the stock card layout renders.
 *
 * <p>The ACPL cards carry their data as plain strings, because the ACPL card layouts read them as
 * {@code properties.*}. A UI framework that ships no card layout of its own - ACPL Framework 0.0.1,
 * which the p3 home page uses - falls through to the stock card layout instead, and that layout
 * renders {@code getTitle()}, {@code getImage()} and {@code getButtonGroup()}. Those bridge to the
 * three element getters, so a card with the string data but no elements renders as an empty box.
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
}
