package io.kestros.samples.acpl.application.datasources;

import java.util.List;
import javax.annotation.Nonnull;

/**
 * Looks the league tables give the pictures, links and texts in their own cells (D-CMS-107). Each
 * is a list of variation names per part; {@link OfferedVariations} leaves out the ones the site's
 * framework version doesn't offer.
 */
enum LeagueLook {

  /** A club in a standings table: small crest, quiet semibold name. */
  STANDINGS(List.of("crest-sm", "me-2"), List.of("club-link", "fw-semibold"), List.of()),

  /** A club in the four-column standings of a side panel, whose own look sets the name's weight. */
  MINI_STANDINGS(List.of("crest-sm"), List.of("club-link"), List.of()),

  /** A player and a club in a leaders table. */
  LEADERS(List.of("crest-sm", "me-2"), List.of("club-link"), List.of()),

  /** The opponent, venue and result of one of a player's last matches. */
  LAST_MATCHES(List.of("crest-sm"), List.of("club-link"), List.of("mb-0")),

  /** A squad player: small round portrait, semibold name and the position as a badge. */
  SQUAD(List.of("squad-portrait"), List.of("squad-name", "fw-semibold"),
      List.of("badge", "bg-light", "border", "mb-0"));

  private final List<String> image;
  private final List<String> link;
  private final List<String> text;

  LeagueLook(@Nonnull final List<String> image, @Nonnull final List<String> link,
      @Nonnull final List<String> text) {
    this.image = image;
    this.link = link;
    this.text = text;
  }

  /** Variation names for a picture. */
  @Nonnull
  List<String> forImage() {
    return image;
  }

  /** Variation names for a link. */
  @Nonnull
  List<String> forLink() {
    return link;
  }

  /** Variation names for a text. */
  @Nonnull
  List<String> forText() {
    return text;
  }
}
