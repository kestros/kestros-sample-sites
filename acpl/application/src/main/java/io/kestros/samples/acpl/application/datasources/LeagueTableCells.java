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
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * Builds table cells out of the basic image, link and text elements, so every table view can render
 * them: plain Bootstrap or Bulma, the ACPL framework, or a view written for another data source
 * (D-CMS-146). The cells of the released framework versions' own layouts are named here too
 * ({@link #asClub}, {@link #asLink}).
 *
 * <p>The parts come plain, and a part there is no data for is left out. A data source names what a
 * cell holds with {@link SyntheticTableCell#marked}; the site's framework styles it (D-CMS-107).
 */
final class LeagueTableCells {

  private LeagueTableCells() {
  }

  /**
   * A cell showing a club: its crest and its name, both linking to the club's page.
   *
   * @param slug club slug; names the crest and the club page. Blank for a club without a page
   * @param label the club's name or short code
   * @param siteRoot root of the site the club page is on
   * @param crestLast whether the crest follows the name instead of leading it
   * @param dataSource data source building the table
   * @param name resource name of the cell
   * @return the cell
   * @throws ComponentConfigurationException the cell or one of its parts could not be built
   */
  @Nonnull
  static SyntheticTableCell club(@Nullable final String slug, @Nullable final String label,
      @Nonnull final String siteRoot, final boolean crestLast,
      @Nonnull final BaseSlingModelDataSource dataSource, @Nonnull final String name)
      throws ComponentConfigurationException {
    return club(slug, label, label, null, siteRoot, crestLast, dataSource, name);
  }

  /**
   * A cell showing a club and its record: crest, name, record; or record, name, crest when the
   * crest comes last.
   *
   * @param slug club slug; names the crest and the club page. Blank for a club without a page
   * @param label the club's name or short code
   * @param clubName the club's name, which says whose crest it is
   * @param record the club's record, such as "(10-2-5)", or null for none
   * @param siteRoot root of the site the club page is on
   * @param crestLast whether the crest follows the name instead of leading it
   * @param dataSource data source building the table
   * @param name resource name of the cell
   * @return the cell
   * @throws ComponentConfigurationException the cell or one of its parts could not be built
   */
  @Nonnull
  static SyntheticTableCell club(@Nullable final String slug, @Nullable final String label,
      @Nullable final String clubName, @Nullable final String record,
      @Nonnull final String siteRoot, final boolean crestLast,
      @Nonnull final BaseSlingModelDataSource dataSource, @Nonnull final String name)
      throws ComponentConfigurationException {
    final String href = isBlank(slug) ? null : siteRoot + "/teams/" + slug + ".html";
    final List<KestrosBasicComponentElement> content = new ArrayList<>();
    if (href != null) {
      content.add(imageElement(
          AcplAssetPaths.root(dataSource.getResource().getPath()) + "/crests/" + slug + ".svg",
          isBlank(clubName) ? "Club crest" : clubName + " crest", href, dataSource));
    }
    if (!isBlank(label)) {
      content.add(crestLast ? 0 : content.size(), linkOrText(label, href, dataSource));
    }
    if (!isBlank(record)) {
      content.add(crestLast ? 0 : content.size(),
          textElement(record, dataSource, "recordElement"));
    }
    return new SyntheticTableCell("", content, dataSource, "tableCell", name);
  }

  /**
   * A cell showing one link, with an optional line of text under it. Without a target it is text.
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
  static SyntheticTableCell link(@Nullable final String text, @Nullable final String href,
      @Nullable final String detail, @Nonnull final BaseSlingModelDataSource dataSource,
      @Nonnull final String name) throws ComponentConfigurationException {
    final List<KestrosBasicComponentElement> content = new ArrayList<>();
    if (!isBlank(text)) {
      content.add(linkOrText(text, href, dataSource));
    }
    if (!isBlank(detail)) {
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
  static SyntheticTableCell lines(@Nullable final String text, @Nullable final String detail,
      @Nonnull final BaseSlingModelDataSource dataSource, @Nonnull final String name)
      throws ComponentConfigurationException {
    final List<KestrosBasicComponentElement> content = new ArrayList<>();
    if (!isBlank(text)) {
      content.add(textElement(text, dataSource, "textElement"));
    }
    if (!isBlank(detail)) {
      content.add(textElement(detail, dataSource, "secondLineElement"));
    }
    return new SyntheticTableCell("", content, dataSource, "tableCell", name);
  }

  /**
   * A cell showing a linked picture, or nothing when there is no picture.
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
  static SyntheticTableCell image(@Nullable final String imagePath, @Nullable final String alt,
      @Nullable final String href, @Nonnull final BaseSlingModelDataSource dataSource,
      @Nonnull final String name) throws ComponentConfigurationException {
    final List<KestrosBasicComponentElement> content = new ArrayList<>();
    if (!isBlank(imagePath)) {
      content.add(imageElement(imagePath, alt, href, dataSource));
    }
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
    if (!isBlank(text)) {
      content.add(textElement(text, dataSource, "textElement"));
    }
    return new SyntheticTableCell("", content, dataSource, "tableCell", name);
  }

  /**
   * Has the framework versions up to 0.2.11 show a club cell in their {@code club} layout.
   *
   * @param cell the cell.
   * @param slug club slug.
   * @param label the club's name or short code.
   * @param siteRoot root of the site the club page is on.
   * @param linkClass classes those versions give the club's link.
   * @return the cell.
   */
  @Nonnull
  static SyntheticTableCell asClub(@Nonnull final SyntheticTableCell cell,
      @Nullable final String slug, @Nullable final String label, @Nullable final String siteRoot,
      @Nonnull final String linkClass) {
    if (isBlank(slug)) {
      return cell;
    }
    final Map<String, String> values = new HashMap<>();
    values.put("slug", slug);
    values.put("label", label);
    values.put("base", siteRoot);
    values.put("linkClass", linkClass);
    values.put("cellClass", StandingsTableDataSource.CLUB_CLASS);
    return cell.withOwnLayout("club", values);
  }

  /**
   * Has the framework versions up to 0.2.11 show a cell in one of their layouts for a link.
   *
   * @param cell the cell.
   * @param layout {@code link}, {@code playerlink} or {@code portrait}.
   * @param label link text, or what the linked picture shows.
   * @param href link target.
   * @param imageSrc the linked picture's path, null for none.
   * @return the cell.
   */
  @Nonnull
  static SyntheticTableCell asLink(@Nonnull final SyntheticTableCell cell,
      @Nonnull final String layout, @Nullable final String label, @Nullable final String href,
      @Nullable final String imageSrc) {
    final Map<String, String> values = new HashMap<>();
    values.put("label", label);
    values.put("href", href);
    values.put("imageSrc", imageSrc);
    return cell.withOwnLayout(layout, values);
  }

  private static boolean isBlank(@Nullable final String value) {
    return value == null || value.isBlank();
  }

  @Nonnull
  private static KestrosBasicComponentElement imageElement(@Nonnull final String imagePath,
      @Nullable final String alt, @Nullable final String href,
      @Nonnull final BaseSlingModelDataSource dataSource) throws ComponentConfigurationException {
    return new KestrosImageImpl(imagePath, alt, null, null, href, null, null,
        AnchorTarget.SAME_WINDOW, dataSource, "image", "imageElement", null);
  }

  @Nonnull
  private static KestrosBasicComponentElement textElement(@Nonnull final String text,
      @Nonnull final BaseSlingModelDataSource dataSource, @Nonnull final String name)
      throws ComponentConfigurationException {
    return new KestrosTextImpl(text, dataSource, "text", name);
  }

  /**
   * A cell showing one link whose text says too little on its own, or nothing without a target.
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
  static SyntheticTableCell labelledLink(@Nonnull final String text, @Nullable final String href,
      @Nonnull final String ariaLabel, @Nonnull final BaseSlingModelDataSource dataSource,
      @Nonnull final String name) throws ComponentConfigurationException {
    final List<KestrosBasicComponentElement> content = new ArrayList<>();
    if (!isBlank(href)) {
      content.add(linkElement(text, href, ariaLabel, dataSource));
    }
    return new SyntheticTableCell("", content, dataSource, "tableCell", name);
  }

  @Nonnull
  private static KestrosBasicComponentElement linkOrText(@Nonnull final String text,
      @Nullable final String href, @Nonnull final BaseSlingModelDataSource dataSource)
      throws ComponentConfigurationException {
    return isBlank(href) ? textElement(text, dataSource, "textElement")
        : linkElement(text, href, null, dataSource);
  }

  @Nonnull
  private static KestrosBasicComponentElement linkElement(@Nonnull final String text,
      @Nonnull final String href, @Nullable final String ariaLabel,
      @Nonnull final BaseSlingModelDataSource dataSource) throws ComponentConfigurationException {
    return new KestrosLinkImpl(text, href, null, AnchorTarget.SAME_WINDOW, null, ariaLabel, null,
        null, dataSource, "link", "linkElement");
  }
}
