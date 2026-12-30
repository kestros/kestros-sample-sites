package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.api.table.KestrosTableCell;
import io.kestros.cms.components.basic.core.BaseContainerSyntheticResource;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import io.kestros.cms.componenttypes.api.models.ComponentVariation;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * A cell of a league table: plain text, or basic elements every table view can show. The framework
 * versions up to 0.2.11 have layouts of their own for a club, a player and a link, which read plain
 * values; a cell can carry those as well, see {@link #withOwnLayout}.
 */
public class SyntheticTableCell extends BaseContainerSyntheticResource implements KestrosTableCell {

  private final String text;
  private final List<KestrosBasicComponentElement> content;
  private final List<String> marks = new ArrayList<>();
  private final OfferedVariations offeredVariations;
  private final Map<String, String> ownValues = new HashMap<>();
  private String ownLayout;
  private boolean numeric;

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
    this.offeredVariations = OfferedVariations.of(dataSource);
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

  /**
   * Names what the cell holds with a fixed class. It is added to the variations the author chose,
   * where the site's framework knows it, and only the framework gives it a look (D-CMS-107).
   */
  SyntheticTableCell marked(@Nonnull final String mark) {
    marks.add(mark);
    return this;
  }

  /**
   * Names the layout made for this kind of cell in the framework versions up to 0.2.11 and gives the
   * values it reads as {@code properties.*}. Any other framework draws the cell's own content.
   *
   * @param layout layout name.
   * @param values {@code href}, {@code imageSrc}, {@code label}, {@code slug}, {@code base},
   *     {@code linkClass} and {@code cellClass}, those the layout reads.
   * @return this cell.
   */
  SyntheticTableCell withOwnLayout(@Nonnull final String layout,
      @Nonnull final Map<String, String> values) {
    this.ownLayout = layout;
    this.ownValues.putAll(values);
    return this;
  }

  /** The cell's own layout where the site's framework has it, else the table's. */
  @Override
  public String getLayout() {
    return ownLayout != null && offeredVariations.hasLayoutNamed(this, ownLayout) ? ownLayout
        : super.getLayout();
  }

  @Nullable
  public String getHref() {
    return ownValues.get("href");
  }

  @Nullable
  public String getImageSrc() {
    return ownValues.get("imageSrc");
  }

  @Nullable
  public String getLabel() {
    return ownValues.get("label");
  }

  @Nullable
  public String getSlug() {
    return ownValues.get("slug");
  }

  @Nullable
  public String getBase() {
    return ownValues.get("base");
  }

  @Nullable
  public String getLinkClass() {
    return ownValues.get("linkClass");
  }

  @Nullable
  public String getCellClass() {
    return ownValues.get("cellClass");
  }

  /** Says the cell holds a figure. */
  public SyntheticTableCell asNumeric() {
    this.numeric = true;
    return this;
  }

  /** Whether the cell holds a figure; read by the ACPL framework versions up to 0.2.11. */
  public boolean getNumeric() {
    return numeric;
  }

  /** The cell's variations, with its marks where the site's framework knows them. */
  @Nonnull
  @Override
  public List<ComponentVariation> getVariations() {
    return offeredVariations.addTo(super.getVariations(), this, marks);
  }
}
