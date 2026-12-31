package io.kestros.samples.acpl.application.components;

import io.kestros.cms.components.basic.api.content.KestrosCard;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Header of a match page: two clubs and the score, or the kick-off time of a match not played yet.
 *
 * <p>It is a card with a second club and a score, which a basic card has no place for. That is why
 * it is a component of its own, extending card (D-CMS-150). Its title and description are filled
 * too, so a card view shows the match as well.
 */
public interface MatchHeader extends KestrosCard {

  String RESOURCE_TYPE = "/apps/kestros/samples/acpl/components/match-header";

  @Nonnull
  @Override
  default String getComponentResourceType() {
    return RESOURCE_TYPE;
  }

  /** Line above the score, such as "Full Time". */
  @Nullable
  String getLabel();

  /** Club playing at home, or null when the page's match is not found. */
  @Nullable
  MatchHeaderClub getHomeClub();

  /** Visiting club, or null when the page's match is not found. */
  @Nullable
  MatchHeaderClub getAwayClub();

  /** Goals of the home club, or null when the match is not played yet. */
  @Nullable
  String getHomeScore();

  /** Goals of the away club, or null when the match is not played yet. */
  @Nullable
  String getAwayScore();

  /** Kick-off time, or null when the match is played. */
  @Nullable
  String getKickoff();

  /** Lines under the score: date, venue and so on. */
  @Nonnull
  List<String> getDetails();

  /** Referee of a match not played yet, or null when none is named or the match is played. */
  @Nullable
  String getReferee();
}
