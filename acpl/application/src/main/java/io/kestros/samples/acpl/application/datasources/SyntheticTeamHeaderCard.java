package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.commons.lang3.StringUtils;

/**
 * Header card for a team-detail page: the crest is its image, the club its title, the line on its
 * ground, manager and founding year its description. The league, the club's place in it and the links
 * to the club's results and fixtures are basic elements next to those.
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
    LeagueCardElements.add(children,
        LeagueCardElements.text(league, "labelElement", getCardDataSource()));
    LeagueCardElements.add(children,
        LeagueCardElements.text(rank, "detailElement", getCardDataSource()));
    if (StringUtils.isNotBlank(slug)) {
      LeagueCardElements.add(children, LeagueCardElements.link("All results →",
          base + "/results.html?club=" + slug, "resultsElement", getCardDataSource()));
      LeagueCardElements.add(children, LeagueCardElements.link("Fixtures →",
          base + "/schedule.html?club=" + slug, "fixturesElement", getCardDataSource()));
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
