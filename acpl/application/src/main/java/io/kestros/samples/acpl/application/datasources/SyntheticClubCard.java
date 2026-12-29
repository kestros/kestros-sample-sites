package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * A club in the club directory: crest, name, one line on its season and ground, and a link to the
 * club's page. Which card layout shows it is the author's choice on the list ({@code cardLayout}).
 *
 * <p>The separate club values ({@code clubName}, {@code city} and the rest) stay in the resource for
 * the card layouts of the released framework versions; the later ones show the basic texts.
 */
public class SyntheticClubCard extends AbstractLeagueCard {

  private final String slug;
  private final String clubName;
  private final String city;
  private final String stadium;
  private final String mgr;
  private final String pos;
  private final String record;
  private final String base;
  private final String href;

  public SyntheticClubCard(@Nonnull final String slug, @Nonnull final String clubName,
      @Nonnull final String city, @Nonnull final String stadium, @Nonnull final String mgr,
      @Nonnull final String pos, @Nonnull final String record, @Nonnull final String base,
      @Nonnull final String href, @Nonnull final BaseSlingModelDataSource dataSource,
      @Nonnull final String resourcePrefix, @Nullable final String forcedResourceName)
      throws ComponentConfigurationException {
    super(dataSource, resourcePrefix, forcedResourceName);
    this.slug = slug;
    this.clubName = clubName;
    this.city = city;
    this.stadium = stadium;
    this.mgr = mgr;
    this.pos = pos;
    this.record = record;
    this.base = base;
    this.href = href;
  }

  /** The card, with the club's city, league place, record, ground and manager as its own texts. */
  @Nonnull
  @Override
  public List<KestrosBasicComponentElement> getChildElements() {
    final List<KestrosBasicComponentElement> children = super.getChildElements();
    LeagueCardElements.add(children,
        LeagueCardElements.text(city, "cityElement", getCardDataSource()));
    LeagueCardElements.add(children,
        LeagueCardElements.text(pos, "positionElement", getCardDataSource()));
    LeagueCardElements.add(children,
        LeagueCardElements.text(record, "recordElement", getCardDataSource()));
    LeagueCardElements.add(children,
        LeagueCardElements.text(stadium, "stadiumElement", getCardDataSource()));
    LeagueCardElements.add(children,
        LeagueCardElements.text(mgr, "managerElement", getCardDataSource()));
    return children;
  }

  public String getSlug() {
    return slug;
  }

  public String getClubName() {
    return clubName;
  }

  public String getCity() {
    return city;
  }

  public String getStadium() {
    return stadium;
  }

  public String getMgr() {
    return mgr;
  }

  public String getPos() {
    return pos;
  }

  public String getRecord() {
    return record;
  }

  public String getBase() {
    return base;
  }

  public String getHref() {
    return href;
  }

  @Nullable
  @Override
  protected String getCardTitleText() {
    return clubName;
  }

  @Nullable
  @Override
  public String getDescription() {
    return pos + " (" + record + ") · " + stadium;
  }

  @Nullable
  @Override
  protected String getCardImageSrc() {
    return getAssetRoot() + "/crests/" + slug + ".svg";
  }

  @Nullable
  @Override
  protected String getCardHref() {
    return href;
  }

  @Nullable
  @Override
  protected String getCardLinkText() {
    return "Club page";
  }
}
