package io.kestros.samples.acpl.application.components;

import javax.annotation.Nonnull;

/** One of the two clubs of a match header. */
public final class MatchHeaderClub {

  private final String name;
  private final String crest;
  private final String page;
  private final String record;

  public MatchHeaderClub(@Nonnull final String name, @Nonnull final String crest,
      @Nonnull final String page, @Nonnull final String record) {
    this.name = name;
    this.crest = crest;
    this.page = page;
    this.record = record;
  }

  @Nonnull
  public String getName() {
    return name;
  }

  /** Path of the club's crest. */
  @Nonnull
  public String getCrest() {
    return crest;
  }

  /** Address of the club's page. */
  @Nonnull
  public String getPage() {
    return page;
  }

  /** Wins, draws and losses; empty when the header does not show them. */
  @Nonnull
  public String getRecord() {
    return record;
  }
}
