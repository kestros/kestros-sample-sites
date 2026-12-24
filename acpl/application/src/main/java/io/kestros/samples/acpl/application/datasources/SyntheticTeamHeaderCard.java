package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.content.KestrosText;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Header card for a team-detail page. Serializes crest slug, club name, standings-position line and
 * stadium/manager/founded line into the value map for the {@code team-header} card layout.
 */
public class SyntheticTeamHeaderCard extends AbstractLeagueCard {

  private final String slug;
  private final String name;
  private final String place;
  private final String meta;
  private final String base;
  private String color = "";
  private String league;
  private String rank;

  public SyntheticTeamHeaderCard(@Nonnull final String slug, @Nonnull final String name,
      @Nonnull final String place, @Nonnull final String meta, @Nonnull final String base,
      @Nonnull final BaseSlingModelDataSource dataSource, @Nonnull final String resourcePrefix,
      @Nullable final String forcedResourceName) throws ComponentConfigurationException {
    super(dataSource, resourcePrefix, forcedResourceName);
    this.slug = slug;
    this.name = name;
    this.place = place;
    this.meta = meta;
    this.base = base;
  }

  @Nullable
  @Override
  protected String getCardTitleText() {
    return name;
  }

  @Nullable
  @Override
  public String getDescription() {
    return meta;
  }

  @Nullable
  @Override
  protected String getCardImageSrc() {
    return getAssetRoot() + "/crests/" + slug + ".svg";
  }

  /**
   * Adds the two short texts beside the title: the league and the club's place in it.
   *
   * @param league league name.
   * @param rank place in the table.
   * @return this card.
   */
  public SyntheticTeamHeaderCard withLeague(@Nullable final String league,
      @Nullable final String rank) {
    this.league = league;
    this.rank = rank;
    return this;
  }

  @Nonnull
  @Override
  public List<KestrosBasicComponentElement> getChildElements() {
    final List<KestrosBasicComponentElement> children = super.getChildElements();
    final KestrosText label = LeagueCardElements.text(league, "labelElement", getCardDataSource());
    if (label != null) {
      children.add(label);
    }
    final KestrosText detail = LeagueCardElements.text(rank, "detailElement", getCardDataSource());
    if (detail != null) {
      children.add(detail);
    }
    return children;
  }

  public String getSlug() {
    return slug;
  }

  public String getClubName() {
    return name;
  }

  public String getPlace() {
    return place;
  }

  public String getMeta() {
    return meta;
  }

  public String getBase() {
    return base;
  }

  /** Contrast-gated club brand color for the hero keyline. */
  public SyntheticTeamHeaderCard withColor(final String color) {
    this.color = color == null ? "" : color;
    return this;
  }

  public String getColor() {
    return color;
  }
}