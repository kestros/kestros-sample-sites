package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.content.KestrosButtonGroup;
import io.kestros.cms.components.basic.api.content.KestrosCard;
import io.kestros.cms.components.basic.api.content.KestrosHeading;
import io.kestros.cms.components.basic.api.content.KestrosImage;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.core.BaseContainerSyntheticResource;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * A news story as a basic card: headline, linked image, one line that starts with its category and
 * byline and goes on with the excerpt, and a button to the story, plus a second button when the
 * story has another page to point at.
 *
 * <p>Which card layout shows it is the author's choice on the list ({@code cardLayout}), never this
 * card's (D-CMS-146). The plain string getters below exist for the ACPL framework versions up to
 * 0.1.3 and 0.2.11, whose card layouts read them as {@code properties.*}.
 */
public class SyntheticStoryCard extends BaseContainerSyntheticResource implements KestrosCard {

  private final String title;
  private final String excerpt;
  private final String image;
  private final String href;
  private final String category;
  private final String byline;
  private final BaseSlingModelDataSource cardDataSource;

  public SyntheticStoryCard(@Nonnull String title, @Nonnull String excerpt, @Nonnull String image,
      @Nonnull String href, @Nonnull String category, @Nonnull String byline,
      @Nonnull BaseSlingModelDataSource dataSource,
      @Nonnull String resourcePrefix,
      @Nullable String forcedResourceName) throws ComponentConfigurationException {
    super(dataSource, resourcePrefix, forcedResourceName);
    this.title = title;
    this.excerpt = excerpt;
    this.image = image;
    this.href = href;
    this.category = category;
    this.byline = byline;
    this.cardDataSource = dataSource;
  }

  private String buttonText = "Read story →";
  private String secondText;
  private String secondHref;

  private String ownLayout = "story-card";

  /** Names the layout made for this story in the framework versions up to 0.2.11. */
  SyntheticStoryCard withOwnLayout(@Nonnull final String layout) {
    this.ownLayout = layout;
    return this;
  }

  /** The layout picked on the list; else the story's own where the site's framework has it. */
  @Override
  public String getLayout() {
    return LeagueCardElements.layout(this, cardDataSource, ownLayout, super.getLayout());
  }

  /** Names the button to the story. */
  public SyntheticStoryCard withButton(@Nonnull final String text) {
    this.buttonText = text;
    return this;
  }

  /** Adds a second button; a blank target adds none. */
  public SyntheticStoryCard withSecondButton(@Nullable final String text,
      @Nullable final String target) {
    this.secondText = text;
    this.secondHref = target;
    return this;
  }

  public String getHeadline() {
    return title;
  }

  public String getExcerpt() {
    return excerpt;
  }

  public String getImageSrc() {
    return image;
  }

  public String getHref() {
    return href;
  }

  public String getCategory() {
    return category;
  }

  public String getByline() {
    return byline;
  }

  @Nullable
  @Override
  public KestrosHeading getTitleElement() {
    return LeagueCardElements.heading(title, cardDataSource);
  }

  @Nullable
  @Override
  public String getDescription() {
    return LeagueCardElements.line(category, byline, excerpt);
  }

  @Nullable
  @Override
  public KestrosImage getImageElement() {
    return LeagueCardElements.image(image, title, href, cardDataSource);
  }

  @Nullable
  @Override
  public KestrosButtonGroup getButtonGroupElement() {
    return LeagueCardElements.buttonGroup(buttonText, href, secondText, secondHref,
        cardDataSource);
  }

  /**
   * Title, image and button group, so they become child resources of the synthetic card.
   *
   * <p>Same gap {@link AbstractLeagueCard#getChildElements()} closed for the league cards: an empty
   * list meant the stock card on a framework with no story layout showed only the excerpt and an
   * unlabelled button, with no headline or image (#253).
   */
  @Nonnull
  @Override
  public List<KestrosBasicComponentElement> getChildElements() {
    final List<KestrosBasicComponentElement> children = new ArrayList<>();
    final KestrosHeading heading = getTitleElement();
    if (heading != null) {
      children.add(heading);
    }
    final KestrosImage cardImage = getImageElement();
    if (cardImage != null) {
      children.add(cardImage);
    }
    final KestrosButtonGroup buttonGroup = getButtonGroupElement();
    if (buttonGroup != null) {
      children.add(buttonGroup);
    }
    return children;
  }
}
