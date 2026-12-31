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
import org.apache.commons.lang3.StringUtils;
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

  private Map<String, String> more;

  private List<MatchHeaderClub> clubs;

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

  /** What the summary does not have: the links and, before the match, the places and referee. */
  @Nonnull
  private Map<String, String> getMore() {
    if (more == null) {
      final String match = PageMatch.of(getRequest(), getResource());
      final String path = getResource().getPath();
      more = matchService == null ? new LinkedHashMap<>()
          : getKickoff() == null ? matchService.getMatchHeader(match, path)
              : matchService.getPreviewInfo(match, path);
    }
    return more;
  }

  /** Both clubs, home first. Asked for once, however often a view reads them. */
  @Nonnull
  private List<MatchHeaderClub> readClubs() {
    if (clubs == null) {
      clubs = new ArrayList<>();
      if (matchService != null) {
        for (final Map<String, String> club : matchService.getMatchClubs(
            PageMatch.of(getRequest(), getResource()), getResource().getPath())) {
          final boolean played = getKickoff() == null;
          clubs.add(new MatchHeaderClub(club.get("name"), club.get("crest"), club.get("href"),
              played ? "" : club.get("record"), played ? ""
                  : getMore().getOrDefault(clubs.isEmpty() ? "homePos" : "awayPos", "")));
        }
      }
    }
    return clubs;
  }

  @Nullable
  private MatchHeaderClub club(final int index) {
    return readClubs().size() > index ? readClubs().get(index) : null;
  }

  @Nullable
  @Override
  public KestrosHeading getTitleElement() {
    return LeagueCardElements.heading(fact("title"), this);
  }

  @Nullable
  @Override
  public String getDescription() {
    if (getKickoff() == null && StringUtils.isNotBlank(getMore().get("meta"))) {
      return getMore().get("meta");
    }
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
    return getKickoff() == null
        ? LeagueCardElements.buttonGroup("Read the report →", getMore().get("reportHref"), this)
        : LeagueCardElements.buttonGroup("Read the match preview →",
            getMore().get("previewHref"), this);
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

  @Nullable
  @Override
  public String getReferee() {
    return getKickoff() == null ? null : StringUtils.trimToNull(getMore().get("referee"));
  }
}
