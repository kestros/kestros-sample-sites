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

/** Facts of a match: competition, date, venue and so on, one per row. */
@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class MatchInfoTableDataSource extends AbstractMatchDetailTableDataSource {

  @Nonnull
  @Override
  protected String[] getHeadings(@Nonnull final MatchService service,
      @Nonnull final String matchId) {
    return new String[] {"Fact", "Value"};
  }

  @Nonnull
  @Override
  protected List<Map<String, String>> getRows(@Nonnull final MatchService service,
      @Nonnull final String matchId) {
    return service.getMatchInfoRows(matchId);
  }

  @Nonnull
  @Override
  protected List<KestrosTableCell> getCells(@Nonnull final Map<String, String> row,
      @Nonnull final String name) throws ComponentConfigurationException {
    return Arrays.asList(
        new SyntheticTableCell(row.get("label"), this, "tableCell", name + "0"),
        new SyntheticTableCell(row.get("value"), this, "tableCell", name + "1"));
  }
}
