package io.kestros.samples.acpl.application.components;

import javax.annotation.Nonnull;

/** One of the two clubs of a match header. */
public final class MatchHeaderClub {

  private final String name;
  private final String crest;
  private final String page;
  private final String record;
  private final String place;

  /**
   * A club as the header shows it.
   *
   * @param name club name
   * @param crest path of the club's crest, empty for a club without a page
   * @param page address of the club's page, empty when it has none
   * @param record wins, draws and losses, empty when the header does not show them
   * @param place place in the league table, empty when the match is played
   */
  public MatchHeaderClub(@Nonnull final String name, @Nonnull final String crest,
      @Nonnull final String page, @Nonnull final String record, @Nonnull final String place) {
    this.name = name;
    this.crest = crest;
    this.page = page;
    this.record = record;
    this.place = place;
  }

  /** Name of the club. */
  @Nonnull
  public String getName() {
    return name;
  }

  /** Path of the club's crest; empty for a club without a page. */
  @Nonnull
  public String getCrest() {
    return crest;
  }

  /** Address of the club's page; empty when it has none. */
  @Nonnull
  public String getPage() {
    return page;
  }

  /** Wins, draws and losses; empty when the header does not show them. */
  @Nonnull
  public String getRecord() {
    return record;
  }

  /** Place in the league table, such as "3rd"; empty when the match is played. */
  @Nonnull
  public String getPlace() {
    return place;
  }
}
