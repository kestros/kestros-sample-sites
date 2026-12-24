package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.api.table.KestrosTableCell;
import io.kestros.samples.acpl.api.services.MatchService;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;

/** Bookings of a match: minute, the card shown, and player with club. */
@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class MatchBookingsTableDataSource extends AbstractMatchDetailTableDataSource {

  @Nonnull
  @Override
  protected String[] getHeadings(@Nonnull final MatchService service,
      @Nonnull final String matchId) {
    return new String[] {"Minute", "Card", "Player"};
  }

  @Nonnull
  @Override
  protected List<Map<String, String>> getRows(@Nonnull final MatchService service,
      @Nonnull final String matchId) {
    return service.getBookingRows(matchId, getResource().getPath());
  }

  @Nonnull
  @Override
  protected List<KestrosTableCell> getCells(@Nonnull final Map<String, String> row,
      @Nonnull final String name) throws ComponentConfigurationException {
    return Arrays.asList(
        new SyntheticTableCell(row.get("minute") + "'", this, "tableCell", name + "0"),
        LeagueTableCells.text(row.get("card"), this, name + "1"),
        LeagueTableCells.lines(row.get("player"), row.get("teamName"), this, name + "2"));
  }

  @Nullable
  @Override
  protected String getRowClass(@Nonnull final Map<String, String> row) {
    return "Red".equals(row.get("card")) ? "booking-red" : "booking-yellow";
  }
}
