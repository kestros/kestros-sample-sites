package io.kestros.samples.acpl.application.components;

import io.kestros.cms.components.basic.core.content.card.CardDataSourceComponent;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;

/** The match header a view renders: a card, with the parts its data source adds to one. */
@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class MatchHeaderComponent extends CardDataSourceComponent implements MatchHeader {

  /** Every data source of the match header component is one. */
  private MatchHeader getMatchHeader() {
    return (MatchHeader) getComponentData();
  }

  @Nonnull
  @Override
  public String getComponentResourceType() {
    return MatchHeader.RESOURCE_TYPE;
  }

  @Nullable
  @Override
  public String getLabel() {
    return getMatchHeader().getLabel();
  }

  @Nullable
  @Override
  public MatchHeaderClub getHomeClub() {
    return getMatchHeader().getHomeClub();
  }

  @Nullable
  @Override
  public MatchHeaderClub getAwayClub() {
    return getMatchHeader().getAwayClub();
  }

  @Nullable
  @Override
  public String getHomeScore() {
    return getMatchHeader().getHomeScore();
  }

  @Nullable
  @Override
  public String getAwayScore() {
    return getMatchHeader().getAwayScore();
  }

  @Nullable
  @Override
  public String getKickoff() {
    return getMatchHeader().getKickoff();
  }

  @Nonnull
  @Override
  public List<String> getDetails() {
    return getMatchHeader().getDetails();
  }

  @Nullable
  @Override
  public String getReferee() {
    return getMatchHeader().getReferee();
  }
}
