package io.kestros.samples.acpl.application.datasources;

import javax.annotation.Nullable;

/**
 * The fixed class that names a club, such as {@code club-harborside}. The framework holds the club's
 * colour under it, so no page carries a colour value (D-CMS-107).
 */
final class ClubClass {

  private ClubClass() {
  }

  /**
   * The class of a club.
   *
   * @param slug club slug.
   * @return the class, or null when there is no club.
   */
  @Nullable
  static String of(@Nullable final String slug) {
    return slug == null || slug.trim().isEmpty() ? null : "club-" + slug.trim();
  }
}
