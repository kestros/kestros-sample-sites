package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.content.KestrosButtonGroup;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.commons.lang3.StringUtils;

/**
 * Header card for a team-detail page: the crest is its image, the club its title, the line on its
 * ground, manager and founding year its description. In the club's own look, {@code team-header}, the
 * line starts with the club's place and the buttons go to its results and fixtures; in any other the
 * league and the place are two short texts next to the title, as a story's category and byline are.
 */
public class SyntheticTeamHeaderCard extends AbstractLeagueCard {

  /** Its first name; framework 0.2.12 has it as {@code banner-header}. */
  private static final String OWN_LOOK = "team-header";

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
    return inOwnLook() ? LeagueCardElements.line(place, meta) : meta;
  }

  private boolean inOwnLook() {
    return LeagueCardElements.isShownIn(this, getCardDataSource(), OWN_LOOK);
  }

  @Nullable
  @Override
  public KestrosButtonGroup getButtonGroupElement() {
    return StringUtils.isBlank(slug) || !inOwnLook() ? null
        : LeagueCardElements.buttonGroup("All results →", base + "/results.html?club=" + slug,
            "Fixtures →", base + "/schedule.html?club=" + slug, getCardDataSource());
  }

  @Nullable
  @Override
  protected String getCardClub() {
    return slug;
  }

  @Nullable
  @Override
  protected String getCardImageAlt() {
    return name + " crest";
  }

  @Nullable
  @Override
  protected String getCardImageSrc() {
    return crestOf(slug);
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
    if (inOwnLook()) {
      return children;
    }
    LeagueCardElements.add(children,
        LeagueCardElements.text(league, "labelElement", getCardDataSource()));
    LeagueCardElements.add(children,
        LeagueCardElements.text(rank, "detailElement", getCardDataSource()));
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
