package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.api.table.KestrosTableCell;
import io.kestros.samples.acpl.api.services.MatchService;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;

/** Earlier meetings of the two clubs of a match: home club, score with date, away club. */
@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class MatchMeetingsTableDataSource extends AbstractMatchDetailTableDataSource {

  @Nonnull
  @Override
  protected String[] getHeadings(@Nonnull final MatchService service,
      @Nonnull final String matchId) {
    return new String[] {"Home", "Score", "Away"};
  }

  @Nonnull
  @Override
  protected List<Map<String, String>> getRows(@Nonnull final MatchService service,
      @Nonnull final String matchId) {
    return service.getHeadToHeadRows(matchId, getResource().getPath());
  }

  @Nonnull
  @Override
  protected List<KestrosTableCell> getCells(@Nonnull final Map<String, String> row,
      @Nonnull final String name) throws ComponentConfigurationException {
    final String href = row.get("href");
    return Arrays.asList(
        LeagueTableCells.club(row.get("homeSlug"), row.get("homeName"), row.get("base"), false,
            this, name + "0"),
        href == null || href.isEmpty()
            ? LeagueTableCells.lines(row.get("mid"), row.get("subText"), this, name + "1")
            : LeagueTableCells.link(row.get("mid"), href, row.get("subText"), this, name + "1"),
        LeagueTableCells.club(row.get("awaySlug"), row.get("awayName"), row.get("base"), true,
            this, name + "2"));
  }
}
