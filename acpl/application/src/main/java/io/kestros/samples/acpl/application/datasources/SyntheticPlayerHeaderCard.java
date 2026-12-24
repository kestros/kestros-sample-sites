package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.content.KestrosImage;
import io.kestros.cms.components.basic.api.content.KestrosText;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Player-detail header, a basic card: the portrait is its image, the player's name its title, the
 * line about them its description, the club its button, and the shirt number and position the two
 * short texts beside the title.
 */
public class SyntheticPlayerHeaderCard extends AbstractLeagueCard {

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
      @Nonnull final String meta, @Nonnull final String photo, @Nullable final String base,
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
    return photo;
  }

  /** The portrait links nowhere: its page is the one it is on. */
  @Nullable
  @Override
  public KestrosImage getImageElement() {
    return LeagueCardElements.image(photo, name, null, getCardDataSource());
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

  @Nonnull
  @Override
  public List<KestrosBasicComponentElement> getChildElements() {
    final List<KestrosBasicComponentElement> children = super.getChildElements();
    final KestrosText label = LeagueCardElements.text(number, "labelElement", getCardDataSource());
    if (label != null) {
      children.add(label);
    }
    final KestrosText detail = LeagueCardElements.text(pos, "detailElement", getCardDataSource());
    if (detail != null) {
      children.add(detail);
    }
    return children;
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