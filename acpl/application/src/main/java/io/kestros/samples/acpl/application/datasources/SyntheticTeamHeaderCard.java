package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.content.KestrosButtonGroup;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.commons.lang3.StringUtils;

/**
 * Header card for a team-detail page: the crest is its image, the club its title, the line on its
 * place, ground, manager and founding year its description. In the club's own look,
 * {@code team-header}, the buttons go to its results and fixtures; in any other it has none.
 */
public class SyntheticTeamHeaderCard extends AbstractLeagueCard {

  /** Its first name; framework 0.3.0 has it as {@code banner-header}. */
  private static final String OWN_LOOK = "team-header";

  private final String slug;
  private final String name;
  private final String place;
  private final String meta;
  private final String base;
  private String color = "";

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
  protected String getOwnLayout() {
    return OWN_LOOK;
  }

  @Nullable
  @Override
  protected String getCardTitleText() {
    return name;
  }

  @Nullable
  @Override
  public String getDescription() {
    return LeagueCardElements.line(place, meta);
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
  protected String getCardImageAlt() {
    return name + " crest";
  }

  @Nullable
  @Override
  protected String getCardImageSrc() {
    return crestOf(slug);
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
