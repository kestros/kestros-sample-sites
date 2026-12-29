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

  /** Fixed class on a figure and its heading. */
  static final String NUMERIC_CLASS = "is-numeric";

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

  private final List<String> marks = new ArrayList<>();

  /**
   * Names what the cell holds with a fixed class. It is added to the variations the author chose,
   * where the site's framework offers it, and only the framework gives it a look (D-CMS-107).
   */
  SyntheticTableCell marked(@Nonnull final String mark) {
    marks.add(mark);
    return this;
  }

  /** Marks the cell as holding a figure. */
  public SyntheticTableCell asNumeric() {
    return marked(NUMERIC_CLASS);
  }

  /** Whether the cell holds a figure; read by the ACPL framework versions up to 0.2.11. */
  public boolean getNumeric() {
    return marks.contains(NUMERIC_CLASS);
  }

  /** The cell's variations, with its marks where the site's framework offers them. */
  @Nonnull
  @Override
  public List<ComponentVariation> getVariations() {
    return OfferedVariations.addTo(super.getVariations(), this, marks);
  }
}
