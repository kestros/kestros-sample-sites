package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.content.KestrosButtonGroup;
import io.kestros.cms.components.basic.api.content.KestrosCard;
import io.kestros.cms.components.basic.api.content.KestrosHeading;
import io.kestros.cms.components.basic.api.content.KestrosImage;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.core.BaseContainerSyntheticResource;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import io.kestros.samples.acpl.api.assets.AcplAssetPaths;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * A single match row (result or fixture), rendered through the {@code result-row} / {@code fixture-row}
 * card layout. Home/away slug, short code, full name, the middle box (score or kickoff) and links are
 * plain strings serialized into the synthetic resource value map, read by the layout as
 * {@code properties.homeSlug} etc. The {@link KestrosCard} element getters give the match-up line
 * as the title and a button to the match, for a layout that reads only those; there is no image.
 */
public class SyntheticMatchCard extends BaseContainerSyntheticResource implements KestrosCard {

  /** Path of the data source rendering this card; decides its image root. */
  private final String renderPath;

  private final String layoutName;
  private final String base;
  private final String matchHref;
  private final String homeSlug;
  private final String homeShort;
  private final String homeName;
  private final String awaySlug;
  private final String awayShort;
  private final String awayName;
  private final String mid;
  private String subText = "";
  private String homeGoals = "";
  private String awayGoals = "";
  private final BaseSlingModelDataSource cardDataSource;

  public SyntheticMatchCard(@Nonnull String layoutName, @Nonnull String base,
      @Nonnull String matchHref, @Nonnull String homeSlug, @Nonnull String homeShort,
      @Nonnull String homeName, @Nonnull String awaySlug, @Nonnull String awayShort,
      @Nonnull String awayName, @Nonnull String mid,
      @Nonnull BaseSlingModelDataSource dataSource,
      @Nonnull String resourcePrefix,
      @Nullable String forcedResourceName) throws ComponentConfigurationException {
    super(dataSource, resourcePrefix, forcedResourceName);
    this.renderPath = dataSource.getResource().getPath();
    this.layoutName = layoutName;
    this.base = base;
    this.matchHref = matchHref;
    this.homeSlug = homeSlug;
    this.homeShort = homeShort;
    this.homeName = homeName;
    this.awaySlug = awaySlug;
    this.awayShort = awayShort;
    this.awayName = awayName;
    this.mid = mid;
    this.cardDataSource = dataSource;
  }

  /**
   * Match-up line the stock card layout renders as the card heading, with the score when the match
   * has been played.
   *
   * @return Card title text.
   */
  @Nonnull
  private String getCardTitleText() {
    if (!homeGoals.isEmpty() && !awayGoals.isEmpty()) {
      return homeName + " " + homeGoals + " - " + awayGoals + " " + awayName;
    }
    return homeName + " v " + awayName;
  }

  @Override
  public String getLayout() {
    return LeagueCardElements.layout(cardDataSource, layoutName);
  }

  public String getBase() {
    return base;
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

  public String getMatchHref() {
    return matchHref;
  }

  public String getHomeSlug() {
    return homeSlug;
  }

  public String getHomeShort() {
    return homeShort;
  }

  public String getHomeName() {
    return homeName;
  }

  public String getAwaySlug() {
    return awaySlug;
  }

  public String getAwayShort() {
    return awayShort;
  }

  public String getAwayName() {
    return awayName;
  }

  public String getMid() {
    return mid;
  }

  @Nullable
  @Override
  public KestrosHeading getTitleElement() {
    return LeagueCardElements.heading(getCardTitleText(), cardDataSource);
  }

  @Nullable
  @Override
  public String getDescription() {
    return subText.isEmpty() ? null : subText;
  }

  @Nullable
  @Override
  public KestrosImage getImageElement() {
    return null;
  }

  @Nullable
  @Override
  public KestrosButtonGroup getButtonGroupElement() {
    return LeagueCardElements.buttonGroup("Match centre", matchHref, cardDataSource);
  }

  @Nonnull
  @Override
  public List<KestrosBasicComponentElement> getChildElements() {
    // Title and button group have to become child resources of the synthetic card: the stock card
    // layout reads them back through CardStaticDataSource, which looks for children named
    // titleElement and buttonGroup. Returning an empty list rendered an empty card-body on any
    // framework without a match-row layout of its own.
    final List<KestrosBasicComponentElement> children = new ArrayList<>();
    final KestrosHeading title = getTitleElement();
    if (title != null) {
      children.add(title);
    }
    final KestrosButtonGroup buttonGroup = getButtonGroupElement();
    if (buttonGroup != null) {
      children.add(buttonGroup);
    }
    return children;
  }
  /** Optional context line under the score box (e.g. "MW8 · 2025-26" on head-to-head rows). */
  public SyntheticMatchCard withSubText(@Nullable final String subText) {
    this.subText = subText == null ? "" : subText;
    return this;
  }

  public String getSubText() {
    return subText;
  }

  /** Per-side goals for chip-style rendering. */
  public SyntheticMatchCard withGoals(final String hg, final String ag) {
    this.homeGoals = hg == null ? "" : hg;
    this.awayGoals = ag == null ? "" : ag;
    return this;
  }

  public String getHomeGoals() {
    return homeGoals;
  }

  public String getAwayGoals() {
    return awayGoals;
  }
}