package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.content.KestrosImage;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Player-detail header, a basic card: the portrait is its image, the player's name its title, the
 * line about them its description and the club its button. A club without a page is no button; the
 * line starts with its name. In the player's own look,
 * {@code player-header}, the line starts with the shirt number and position; in any other those are
 * two short texts next to the title.
 */
public class SyntheticPlayerHeaderCard extends AbstractLeagueCard {

  /** Its first name; framework 0.2.12 has it as {@code profile-header}. */
  private static final String OWN_LOOK = "player-header";

  private final String name;
  private final String club;
  private final String number;
  private final String pos;
  private final String meta;
  private final String photo;
  private final String base;
  private String clubColor = "";
  private String clubSlug;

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
  protected String getCardTitleText() {
    return name;
  }

  @Nullable
  @Override
  public String getDescription() {
    final String unlinkedClub = clubHref.isBlank() ? club : "";
    return inOwnLook() ? LeagueCardElements.line(unlinkedClub, number, pos, meta)
        : LeagueCardElements.line(unlinkedClub, meta);
  }

  private boolean inOwnLook() {
    return LeagueCardElements.isShownIn(this, getCardDataSource(), OWN_LOOK);
  }

  @Nullable
  @Override
  protected String getCardClub() {
    return clubSlug;
  }

  /**
   * Gives the card its club's colour.
   *
   * @param clubSlug club slug.
   * @return this card.
   */
  public SyntheticPlayerHeaderCard withClub(@Nullable final String clubSlug) {
    this.clubSlug = clubSlug;
    return this;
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

  @Nonnull
  @Override
  public List<KestrosBasicComponentElement> getChildElements() {
    final List<KestrosBasicComponentElement> children = super.getChildElements();
    if (inOwnLook()) {
      return children;
    }
    LeagueCardElements.add(children,
        LeagueCardElements.text(number, "labelElement", getCardDataSource()));
    LeagueCardElements.add(children,
        LeagueCardElements.text(pos, "detailElement", getCardDataSource()));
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
