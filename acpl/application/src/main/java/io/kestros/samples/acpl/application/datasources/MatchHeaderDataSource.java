package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.content.KestrosButtonGroup;
import io.kestros.cms.components.basic.api.content.KestrosHeading;
import io.kestros.cms.components.basic.api.content.KestrosImage;
import io.kestros.cms.components.basic.core.BaseContainerSlingModelDataSource;
import io.kestros.samples.acpl.api.services.MatchService;
import io.kestros.samples.acpl.application.components.MatchHeader;
import io.kestros.samples.acpl.application.components.MatchHeaderClub;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.Optional;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;

/** The header of the page's match, as {@link PageMatch} names it. */
@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class MatchHeaderDataSource extends BaseContainerSlingModelDataSource
    implements MatchHeader {

  @OSGiService
  @Optional
  private MatchService matchService;

  private Map<String, Object> summary;

  @Nonnull
  @Override
  public String getComponentResourceType() {
    return MatchHeader.RESOURCE_TYPE;
  }

  @Nonnull
  private Map<String, Object> getSummary() {
    if (summary == null) {
      summary = matchService == null ? new LinkedHashMap<>()
          : matchService.getMatchSummary(PageMatch.of(getRequest(), getResource()));
    }
    return summary;
  }

  @Nullable
  private String fact(final String name) {
    return (String) getSummary().get(name);
  }

  @Nullable
  private MatchHeaderClub club(final int index) {
    if (matchService == null) {
      return null;
    }
    final List<Map<String, String>> clubs = matchService.getMatchClubs(
        PageMatch.of(getRequest(), getResource()), getResource().getPath());
    if (clubs.size() <= index) {
      return null;
    }
    final Map<String, String> club = clubs.get(index);
    return new MatchHeaderClub(club.get("name"), club.get("crest"), club.get("href"),
        getKickoff() == null ? "" : club.get("record"));
  }

  @Nullable
  @Override
  public KestrosHeading getTitleElement() {
    return LeagueCardElements.heading(fact("title"), this);
  }

  @Nullable
  @Override
  public String getDescription() {
    return getDetails().isEmpty() ? null : String.join(" · ", getDetails());
  }

  @Nullable
  @Override
  public KestrosImage getImageElement() {
    return null;
  }

  @Nullable
  @Override
  public KestrosButtonGroup getButtonGroupElement() {
    return null;
  }

  @Nullable
  @Override
  public String getLabel() {
    return fact("label");
  }

  @Nullable
  @Override
  public MatchHeaderClub getHomeClub() {
    return club(0);
  }

  @Nullable
  @Override
  public MatchHeaderClub getAwayClub() {
    return club(1);
  }

  @Nullable
  @Override
  public String getHomeScore() {
    return fact("homeScore");
  }

  @Nullable
  @Override
  public String getAwayScore() {
    return fact("awayScore");
  }

  @Nullable
  @Override
  public String getKickoff() {
    return fact("kickoff");
  }

  @SuppressWarnings("unchecked")
  @Nonnull
  @Override
  public List<String> getDetails() {
    final Object lines = getSummary().get("lines");
    return lines == null ? new ArrayList<>() : new ArrayList<>((List<String>) lines);
  }
}
