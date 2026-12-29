package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.content.KestrosButtonGroup;
import io.kestros.cms.components.basic.api.content.KestrosCard;
import io.kestros.cms.components.basic.api.content.KestrosHeading;
import io.kestros.cms.components.basic.api.content.KestrosImage;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.core.BaseContainerSyntheticResource;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import io.kestros.cms.componenttypes.api.models.ComponentVariation;
import io.kestros.samples.acpl.api.assets.AcplAssetPaths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.commons.lang3.StringUtils;

/**
 * Base for the ACPL league cards. Subclasses say what their title, image and link are through
 * {@link #getCardTitleText()}, {@link #getCardImageSrc()} and {@link #getCardHref()}; those elements
 * are built here, and every card layout can show them.
 *
 * <p>A subclass' plain string getters stay in the resource for the card layouts of the released
 * framework versions, which read them as {@code properties.*}. Later layouts show the card's own
 * fields only.
 */
public abstract class AbstractLeagueCard extends BaseContainerSyntheticResource
    implements KestrosCard {

  /** Path of the data source rendering this card; decides its image root. */
  private final String renderPath;

  private final BaseSlingModelDataSource cardDataSource;

  private final OfferedVariations offeredVariations;

  protected AbstractLeagueCard(@Nonnull final BaseSlingModelDataSource dataSource,
      @Nonnull final String resourcePrefix, @Nullable final String forcedResourceName)
      throws ComponentConfigurationException {
    super(dataSource, resourcePrefix, forcedResourceName);
    this.renderPath = dataSource.getResource().getPath();
    this.cardDataSource = dataSource;
    this.offeredVariations = OfferedVariations.of(dataSource);
  }

  @Nonnull
  protected BaseSlingModelDataSource getCardDataSource() {
    return cardDataSource;
  }

  /**
   * Image root for this card's render, read by the card layouts as {@code properties.assetRoot}:
   * the asset library, or its published copy when the card renders under {@code /public/} (#1623).
   *
   * @return Image root path.
   */
  @Nonnull
  public String getAssetRoot() {
    return AcplAssetPaths.root(renderPath);
  }

  /**
   * Title the stock card layout renders. Null means the card has no heading.
   *
   * @return Title text or null.
   */
  @Nullable
  protected String getCardTitleText() {
    return null;
  }

  /**
   * Image path the stock card layout renders. Null means the card has no image.
   *
   * @return Image path or null.
   */
  @Nullable
  protected String getCardImageSrc() {
    return null;
  }

  /**
   * What the card's image shows, for someone who cannot see it.
   *
   * @return Alternative text or null.
   */
  @Nullable
  protected String getCardImageAlt() {
    return getCardTitleText();
  }

  /**
   * Path of a club's crest.
   *
   * @param club club slug.
   * @return Image path, or null when there is no club.
   */
  @Nullable
  protected String crestOf(@Nullable final String club) {
    return StringUtils.isBlank(club) ? null : getAssetRoot() + "/crests/" + club + ".svg";
  }

  /**
   * The club whose colour the card has. Null means none.
   *
   * @return Club slug or null.
   */
  @Nullable
  protected String getCardClub() {
    return null;
  }

  /** The variations picked on the list and, for a club's card, the club's own fixed class. */
  @Nonnull
  @Override
  public List<ComponentVariation> getVariations() {
    final String club = ClubClass.of(getCardClub());
    return club == null ? super.getVariations()
        : offeredVariations.addTo(super.getVariations(), this, Collections.singletonList(club));
  }

  /**
   * Target the card's button points at. Null means the card has no button.
   *
   * @return Href or null.
   */
  @Nullable
  protected String getCardHref() {
    return null;
  }

  /**
   * Text of the card's button.
   *
   * @return Button text.
   */
  @Nullable
  protected String getCardLinkText() {
    return "Read more";
  }

  @Nullable
  @Override
  public KestrosHeading getTitleElement() {
    return LeagueCardElements.heading(getCardTitleText(), cardDataSource);
  }

  @Nullable
  @Override
  public String getDescription() {
    return null;
  }

  @Nullable
  @Override
  public KestrosImage getImageElement() {
    return LeagueCardElements.image(getCardImageSrc(), getCardImageAlt(), getCardHref(),
        cardDataSource);
  }

  @Nullable
  @Override
  public KestrosButtonGroup getButtonGroupElement() {
    return LeagueCardElements.buttonGroup(getCardLinkText(), getCardHref(), cardDataSource);
  }

  /**
   * Title, image and button group, so they become child resources of the synthetic card.
   *
   * <p>The stock card layout reads them back through {@code CardStaticDataSource}, which looks for
   * child resources named {@code titleElement}, {@code imageElement} and {@code buttonGroup}. An
   * empty list here meant a card on a framework with no layout of its own rendered an empty
   * {@code card-body} — the elements existed on this object and never reached the resource.
   */
  @Nonnull
  @Override
  public List<KestrosBasicComponentElement> getChildElements() {
    final List<KestrosBasicComponentElement> children = new ArrayList<>();
    final KestrosHeading title = getTitleElement();
    if (title != null) {
      children.add(title);
    }
    final KestrosImage image = getImageElement();
    if (image != null) {
      children.add(image);
    }
    final KestrosButtonGroup buttonGroup = getButtonGroupElement();
    if (buttonGroup != null) {
      children.add(buttonGroup);
    }
    return children;
  }
}
