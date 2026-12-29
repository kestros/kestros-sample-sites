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

/** Statistics of a match: home club's figure, what it counts, away club's figure. */
@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class MatchStatsTableDataSource extends AbstractMatchDetailTableDataSource {

  @Nonnull
  @Override
  protected String[] getHeadings(@Nonnull final MatchService service,
      @Nonnull final String matchId) {
    final List<Map<String, String>> clubs = service.getMatchClubs(matchId, "");
    return clubs.size() == 2
        ? new String[] {clubs.get(0).get("name"), "Stat", clubs.get(1).get("name")}
        : new String[] {"Home", "Stat", "Away"};
  }

  @Nonnull
  @Override
  protected List<Map<String, String>> getRows(@Nonnull final MatchService service,
      @Nonnull final String matchId) {
    return service.getMatchStatRows(matchId);
  }

  @Nonnull
  @Override
  protected List<KestrosTableCell> getCells(@Nonnull final Map<String, String> row,
      @Nonnull final String name) throws ComponentConfigurationException {
    return Arrays.asList(
        new SyntheticTableCell(row.get("h"), this, "tableCell", name + "0"),
        new SyntheticTableCell(row.get("label"), this, "tableCell", name + "1"),
        new SyntheticTableCell(row.get("a"), this, "tableCell", name + "2"));
  }
}
