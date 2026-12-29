package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.api.table.KestrosTableCell;
import io.kestros.cms.components.basic.core.BaseContainerSyntheticResource;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import io.kestros.cms.componenttypes.api.models.ComponentVariation;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

public class SyntheticTableCell extends BaseContainerSyntheticResource implements KestrosTableCell {

  /** Crest and name side by side, lined up on their middle. */
  private static final List<String> CLUB_LOOK = List.of("d-flex", "align-items-center", "gap-2");

  private static final String DEFAULT_LAYOUT = "default";

  /** ACPL Framework cell layout that shows the cell's text in bold. */
  private static final String BOLD_NUMBER_LAYOUT = "numbold";

  private final String text;
  private final List<KestrosBasicComponentElement> content;

  public SyntheticTableCell(@Nonnull String text,
      @Nonnull BaseSlingModelDataSource dataSource,
      @Nonnull String resourcePrefix,
      @Nullable String forcedResourceName) throws ComponentConfigurationException {
    this(text, new ArrayList<>(), dataSource, resourcePrefix, forcedResourceName);
  }

  /**
   * Cell whose visible content is a set of nested component elements (e.g. a linked crest image plus
   * an abbreviation link) rendered through the cell's content area, instead of plain text.
   */
  public SyntheticTableCell(@Nonnull String text,
      @Nonnull List<KestrosBasicComponentElement> content,
      @Nonnull BaseSlingModelDataSource dataSource,
      @Nonnull String resourcePrefix,
      @Nullable String forcedResourceName) throws ComponentConfigurationException {
    super(dataSource, resourcePrefix, forcedResourceName);
    this.text = text;
    this.content = content;
  }

  @Nullable
  public String getText() {
    return text;
  }

  @Nonnull
  @Override
  public List<KestrosBasicComponentElement> getCellContentElements() {
    return new ArrayList<>(content);
  }

  @Nonnull
  @Override
  public List<KestrosBasicComponentElement> getChildElements() {
    return new ArrayList<>(content);
  }

  private boolean numeric;

  /** Numeric cells right-align in the table system. */
  public SyntheticTableCell asNumeric() {
    this.numeric = true;
    return this;
  }

  public boolean getNumeric() {
    return numeric;
  }

  private boolean club;

  /** A league table's club cell: the crest lines up with the name (D-CMS-107). */
  SyntheticTableCell asClub() {
    this.club = true;
    return this;
  }

  /** Gives the picture, link and text in the cell the league's own look (D-CMS-107). */
  SyntheticTableCell withLook(@Nonnull final LeagueLook look) {
    for (final KestrosBasicComponentElement part : content) {
      if (part instanceof LeagueParts.Part) {
        ((LeagueParts.Part) part).wear(look);
      }
    }
    return this;
  }

  private boolean boldNumber;

  /** A squad table's shirt number: bold where the site's framework has a layout for it. */
  SyntheticTableCell asBoldNumber() {
    this.boldNumber = true;
    return this;
  }

  /**
   * The cell's layout. A layout or variations the author set for the table's cells win over the
   * bold number. A framework without the bold number layout renders its default one.
   */
  @Override
  public String getLayout() {
    final String chosen = super.getLayout();
    return boldNumber && DEFAULT_LAYOUT.equals(chosen) && super.getVariations().isEmpty()
        ? BOLD_NUMBER_LAYOUT : chosen;
  }

  /** The cell's variations, with the club look where the site's framework offers it. */
  @Nonnull
  @Override
  public List<ComponentVariation> getVariations() {
    final List<ComponentVariation> variations = super.getVariations();
    if (club) {
      variations.addAll(OfferedVariations.of(this, CLUB_LOOK));
    }
    return variations;
  }
}
