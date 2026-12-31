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

/** Goals of a match: minute, scorer with club and assist, and how it was scored. */
@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class MatchGoalsTableDataSource extends AbstractMatchDetailTableDataSource {

  @Nonnull
  @Override
  protected String[] getHeadings(@Nonnull final MatchService service,
      @Nonnull final String matchId) {
    return new String[] {"Minute", "Scorer", "Note"};
  }

  @Nonnull
  @Override
  protected List<Map<String, String>> getRows(@Nonnull final MatchService service,
      @Nonnull final String matchId) {
    return service.getGoalRows(matchId, getResource().getPath());
  }

  @Nonnull
  @Override
  protected List<KestrosTableCell> getCells(@Nonnull final Map<String, String> row,
      @Nonnull final String name) throws ComponentConfigurationException {
    final String assist = row.get("assist");
    final String detail = row.get("teamName")
        + (assist == null || assist.isEmpty() ? "" : " · assist " + assist);
    final String scorer = row.get("scorer");
    final String href = row.get("href");
    return Arrays.asList(
        new SyntheticTableCell(row.get("minute") + "'", this, "tableCell", name + "0"),
        href == null || href.isEmpty() ? LeagueTableCells.lines(scorer, detail, this, name + "1")
            : LeagueTableCells.link(scorer, href, detail, this, name + "1"),
        LeagueTableCells.text(row.get("note"), this, name + "2"));
  }
}
