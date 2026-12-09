package io.kestros.samples.acpl.application.components;

import io.kestros.samples.acpl.api.services.ScheduleService;
import io.kestros.samples.acpl.application.datasources.DataSourceSettings;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.Optional;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;
import org.apache.sling.models.annotations.injectorspecific.Self;

/**
 * Backing model for the ACPL {@code match-filter} component — dropdown options for the client-side
 * results/schedule filter. Thin adapter over {@link ScheduleService}. The matchweeks offered follow
 * the data source the author picks: "ACPL Played Matchweeks" (the {@code default} data source) or
 * "ACPL Upcoming Matchweeks", each naming its {@code mode}. It is also each of those data sources'
 * class, so it adapts from the request as well as the resource.
 */
@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class MatchFilterComponent {

  @Self
  @Optional
  private Resource resource;

  @Self
  @Optional
  private SlingHttpServletRequest request;

  @OSGiService
  @Optional
  private ScheduleService scheduleService;

  /** Clubs for the club dropdown: each entry has {@code slug} + {@code name}. */
  @Nonnull
  public List<Map<String, String>> getClubs() {
    return scheduleService == null ? new ArrayList<>() : scheduleService.getClubOptions();
  }

  /** Matchweek options scoped by the picked data source's {@code mode}. */
  @Nonnull
  public List<String> getMatchweeks() {
    if (scheduleService == null) {
      return new ArrayList<>();
    }
    return scheduleService.getMatchweekOptions(
        DataSourceSettings.get(getResource(), "mode", "results"));
  }

  @Nullable
  private Resource getResource() {
    if (resource == null && request != null) {
      return request.getResource();
    }
    return resource;
  }
}
