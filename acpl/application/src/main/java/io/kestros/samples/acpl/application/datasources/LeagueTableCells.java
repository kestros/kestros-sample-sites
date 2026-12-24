package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.content.AnchorTarget;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import io.kestros.cms.components.basic.core.content.image.KestrosImageImpl;
import io.kestros.cms.components.basic.core.content.link.KestrosLinkImpl;
import io.kestros.cms.components.basic.core.content.text.KestrosTextImpl;
import io.kestros.samples.acpl.api.assets.AcplAssetPaths;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Builds table cells out of the basic image, link and text elements, so every table view can render
 * them: plain Bootstrap or Bulma, the ACPL framework, or a view written for another data source
 * (D-CMS-146). The cells hold no field of their own that a view would have to know about.
 *
 * <p>How the parts look is authored on the table: {@code imageVariations}, {@code linkVariations}
 * and {@code textVariations} apply to them, as they do for any other table.
 */
final class LeagueTableCells {

  private LeagueTableCells() {
  }

  /**
   * A cell showing a club: its crest and its name, both linking to the club's page.
   *
   * @param slug club slug; names the crest and the club page
   * @param label the club's name or short code
   * @param siteRoot root of the site the club page is on
   * @param crestLast whether the crest follows the name instead of leading it
   * @param dataSource data source building the table
   * @param name resource name of the cell
   * @return the cell
   * @throws ComponentConfigurationException the cell or one of its parts could not be built
   */
  @Nonnull
  static SyntheticTableCell club(@Nonnull final String slug, @Nonnull final String label,
      @Nonnull final String siteRoot, final boolean crestLast,
      @Nonnull final BaseSlingModelDataSource dataSource, @Nonnull final String name)
      throws ComponentConfigurationException {
    return club(slug, label, null, siteRoot, crestLast, dataSource, name);
  }

  /**
   * A cell showing a club and its record: crest, name, record; or record, name, crest when the
   * crest comes last.
   *
   * @param slug club slug; names the crest and the club page
   * @param label the club's name or short code
   * @param record the club's record, such as "(10-2-5)", or null for none
   * @param siteRoot root of the site the club page is on
   * @param crestLast whether the crest follows the name instead of leading it
   * @param dataSource data source building the table
   * @param name resource name of the cell
   * @return the cell
   * @throws ComponentConfigurationException the cell or one of its parts could not be built
   */
  @Nonnull
  static SyntheticTableCell club(@Nonnull final String slug, @Nonnull final String label,
      @Nullable final String record, @Nonnull final String siteRoot, final boolean crestLast,
      @Nonnull final BaseSlingModelDataSource dataSource, @Nonnull final String name)
      throws ComponentConfigurationException {
    final String href = siteRoot + "/teams/" + slug + ".html";
    final String crest =
        AcplAssetPaths.root(dataSource.getResource().getPath()) + "/crests/" + slug + ".svg";
    final List<KestrosBasicComponentElement> content = new ArrayList<>();
    content.add(new KestrosImageImpl(crest, label + " crest", null, null, href, null, null,
        AnchorTarget.SAME_WINDOW, dataSource, "image", "imageElement", null));
    content.add(crestLast ? 0 : 1, link(label, href, dataSource));
    if (record != null && !record.isEmpty()) {
      content.add(crestLast ? 0 : 2, textElement(record, dataSource, "recordElement"));
    }
    return new SyntheticTableCell("", content, dataSource, "tableCell", name);
  }

  /**
   * A cell showing one link, with an optional line of text under it.
   *
   * @param text link text
   * @param href link target
   * @param detail line under the link, or null for none
   * @param dataSource data source building the table
   * @param name resource name of the cell
   * @return the cell
   * @throws ComponentConfigurationException the cell or one of its parts could not be built
   */
  @Nonnull
  static SyntheticTableCell link(@Nonnull final String text, @Nonnull final String href,
      @Nullable final String detail, @Nonnull final BaseSlingModelDataSource dataSource,
      @Nonnull final String name) throws ComponentConfigurationException {
    final List<KestrosBasicComponentElement> content = new ArrayList<>();
    content.add(link(text, href, dataSource));
    if (detail != null && !detail.isEmpty()) {
      content.add(textElement(detail, dataSource, "textElement"));
    }
    return new SyntheticTableCell("", content, dataSource, "tableCell", name);
  }

  /**
   * A cell showing one line of text with a smaller line under it.
   *
   * @param text first line
   * @param detail second line
   * @param dataSource data source building the table
   * @param name resource name of the cell
   * @return the cell
   * @throws ComponentConfigurationException the cell or one of its parts could not be built
   */
  @Nonnull
  static SyntheticTableCell lines(@Nonnull final String text, @Nonnull final String detail,
      @Nonnull final BaseSlingModelDataSource dataSource, @Nonnull final String name)
      throws ComponentConfigurationException {
    final List<KestrosBasicComponentElement> content = new ArrayList<>();
    content.add(textElement(text, dataSource, "textElement"));
    content.add(textElement(detail, dataSource, "detailElement"));
    return new SyntheticTableCell("", content, dataSource, "tableCell", name);
  }

  /**
   * A linked picture.
   *
   * @param imagePath image path.
   * @param alt alternative text.
   * @param href link target.
   * @param dataSource table data source.
   * @param name resource name of the cell.
   * @return the cell.
   * @throws ComponentConfigurationException when an element cannot be built.
   */
  @Nonnull
  static SyntheticTableCell image(@Nonnull final String imagePath, @Nonnull final String alt,
      @Nonnull final String href, @Nonnull final BaseSlingModelDataSource dataSource,
      @Nonnull final String name) throws ComponentConfigurationException {
    final List<KestrosBasicComponentElement> content = new ArrayList<>();
    content.add(new KestrosImageImpl(imagePath, alt, null, null, href, null, null,
        AnchorTarget.SAME_WINDOW, dataSource, "image", "imageElement", null));
    return new SyntheticTableCell("", content, dataSource, "tableCell", name);
  }

  /**
   * A cell showing one text element.
   *
   * @param text text.
   * @param dataSource table data source.
   * @param name resource name of the cell.
   * @return the cell.
   * @throws ComponentConfigurationException when an element cannot be built.
   */
  @Nonnull
  static SyntheticTableCell text(@Nullable final String text,
      @Nonnull final BaseSlingModelDataSource dataSource, @Nonnull final String name)
      throws ComponentConfigurationException {
    final List<KestrosBasicComponentElement> content = new ArrayList<>();
    if (text != null && !text.isEmpty()) {
      content.add(textElement(text, dataSource, "textElement"));
    }
    return new SyntheticTableCell("", content, dataSource, "tableCell", name);
  }

  @Nonnull
  private static KestrosTextImpl textElement(@Nonnull final String text,
      @Nonnull final BaseSlingModelDataSource dataSource, @Nonnull final String name)
      throws ComponentConfigurationException {
    return new KestrosTextImpl(text, dataSource, "text", name);
  }

  /**
   * A cell showing one link whose text says too little on its own.
   *
   * @param text link text.
   * @param href link target.
   * @param ariaLabel what the link leads to, for a screen reader.
   * @param dataSource table data source.
   * @param name resource name of the cell.
   * @return the cell.
   * @throws ComponentConfigurationException when an element cannot be built.
   */
  @Nonnull
  static SyntheticTableCell labelledLink(@Nonnull final String text, @Nonnull final String href,
      @Nonnull final String ariaLabel, @Nonnull final BaseSlingModelDataSource dataSource,
      @Nonnull final String name) throws ComponentConfigurationException {
    final List<KestrosBasicComponentElement> content = new ArrayList<>();
    content.add(linkElement(text, href, ariaLabel, dataSource));
    return new SyntheticTableCell("", content, dataSource, "tableCell", name);
  }

  @Nonnull
  private static KestrosLinkImpl link(@Nonnull final String text, @Nonnull final String href,
      @Nonnull final BaseSlingModelDataSource dataSource) throws ComponentConfigurationException {
    return linkElement(text, href, null, dataSource);
  }

  @Nonnull
  private static KestrosLinkImpl linkElement(@Nonnull final String text,
      @Nonnull final String href, @Nullable final String ariaLabel,
      @Nonnull final BaseSlingModelDataSource dataSource) throws ComponentConfigurationException {
    return new KestrosLinkImpl(text, href, null, AnchorTarget.SAME_WINDOW, null, ariaLabel, null,
        null, dataSource, "link", "linkElement");
  }
}
