package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.content.KestrosImage;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Player-detail header, a basic card: the portrait is its image, the player's name its title, the
 * line about them its description and the club its button. The line starts with the shirt number and
 * position. A club without a page is no button; the line starts with its name.
 */
public class SyntheticPlayerHeaderCard extends AbstractLeagueCard {

  /** Its layout in the framework versions up to 0.2.11. */
  private static final String OWN_LOOK = "player-header";

  private final String name;
  private final String club;
  private final String number;
  private final String pos;
  private final String meta;
  private final String photo;
  private final String base;
  private String clubColor = "";

  private final String clubHref;

  public SyntheticPlayerHeaderCard(@Nonnull final String name, @Nonnull final String club,
      @Nullable final String clubHref, @Nonnull final String number, @Nonnull final String pos,
      @Nonnull final String meta, @Nullable final String photo, @Nullable final String base,
      @Nonnull final BaseSlingModelDataSource dataSource,
      @Nonnull final String resourcePrefix, @Nullable final String forcedResourceName)
      throws ComponentConfigurationException {
    super(dataSource, resourcePrefix, forcedResourceName);
    this.name = name;
    this.club = club;
    this.clubHref = clubHref == null ? "" : clubHref;
    this.base = base == null ? "" : base;
    this.number = number;
    this.pos = pos;
    this.meta = meta;
    this.photo = photo;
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
    final String unlinkedClub = clubHref.isBlank() ? club : "";
    return LeagueCardElements.line(unlinkedClub, number, pos, meta);
  }

  @Nullable
  @Override
  protected String getCardImageSrc() {
    return photo;
  }

  /** The portrait links nowhere: its page is the one it is on. */
  @Nullable
  @Override
  public KestrosImage getImageElement() {
    return LeagueCardElements.image(photo, getCardImageAlt(), null, getCardDataSource());
  }

  @Nullable
  @Override
  protected String getCardHref() {
    return clubHref;
  }

  @Nullable
  @Override
  protected String getCardLinkText() {
    return club;
  }

  public String getPlayerName() {
    return name;
  }

  public String getClubHref() {
    return clubHref;
  }

  public String getClubName() {
    return club;
  }

  public String getNumber() {
    return number;
  }

  public String getPos() {
    return pos;
  }

  public String getMeta() {
    return meta;
  }

  public String getBase() {
    return base;
  }

  public String getPhoto() {
    return photo;
  }

  /** Contrast-gated club brand color for the hero keyline. */
  public SyntheticPlayerHeaderCard withClubColor(final String clubColor) {
    this.clubColor = clubColor == null ? "" : clubColor;
    return this;
  }

  public String getClubColor() {
    return clubColor;
  }
}
