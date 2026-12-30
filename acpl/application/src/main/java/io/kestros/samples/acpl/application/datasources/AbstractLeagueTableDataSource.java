package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.table.KestrosTable;
import io.kestros.cms.components.basic.core.BaseContainerSlingModelDataSource;
import javax.annotation.Nonnull;

/**
 * A basic table filled with league data. Its rows, cells and headings share one lookup of the marks
 * the site's framework knows, so a long table asks for each mark once.
 */
public abstract class AbstractLeagueTableDataSource extends BaseContainerSlingModelDataSource
    implements KestrosTable {

  private final OfferedVariations offeredVariations = new OfferedVariations();

  /** The table's marks lookup. Not a getter, so it is never written out with the table's data. */
  @Nonnull
  final OfferedVariations offeredVariations() {
    return offeredVariations;
  }
}
