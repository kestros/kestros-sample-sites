package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.content.AnchorTarget;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import io.kestros.cms.components.basic.core.content.image.KestrosImageImpl;
import io.kestros.cms.components.basic.core.content.link.KestrosLinkImpl;
import io.kestros.cms.components.basic.core.content.text.KestrosTextImpl;
import io.kestros.cms.componenttypes.api.models.ComponentVariation;
import java.util.ArrayList;
import java.util.List;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/**
 * The basic picture, link and text a league table cell holds. They are the standard elements; the
 * one thing they add is that the data source can give them a {@link LeagueLook}. Variations set in
 * content for that part win over the look.
 */
final class LeagueParts {

  private LeagueParts() {
  }

  /** A cell part that can take a look from the data source. */
  interface Part {

    /**
     * Gives the part its share of the look.
     *
     * @param look look of the table's cells.
     */
    void wear(@Nonnull LeagueLook look);
  }

  /** A linked picture. */
  static final class Image extends KestrosImageImpl implements Part {

    private final BaseSlingModelDataSource source;
    private List<ComponentVariation> look = List.of();

    Image(@Nonnull final String imagePath, @Nonnull final String alt, @Nonnull final String href,
        @Nonnull final BaseSlingModelDataSource dataSource) throws ComponentConfigurationException {
      super(imagePath, alt, null, null, href, null, null, AnchorTarget.SAME_WINDOW, dataSource,
          "image", "imageElement", null);
      this.source = dataSource;
    }

    @Override
    public void wear(@Nonnull final LeagueLook newLook) {
      this.look = OfferedVariations.of(this, source, newLook.forImage());
    }

    @Nonnull
    @Override
    public List<ComponentVariation> getVariations() {
      return authoredOr(super.getVariations(), look);
    }
  }

  /** A link. */
  static final class Link extends KestrosLinkImpl implements Part {

    private final BaseSlingModelDataSource source;
    private List<ComponentVariation> look = List.of();

    Link(@Nonnull final String text, @Nonnull final String href, @Nullable final String ariaLabel,
        @Nonnull final BaseSlingModelDataSource dataSource) throws ComponentConfigurationException {
      super(text, href, null, AnchorTarget.SAME_WINDOW, null, ariaLabel, null, null, dataSource,
          "link", "linkElement");
      this.source = dataSource;
    }

    @Override
    public void wear(@Nonnull final LeagueLook newLook) {
      this.look = OfferedVariations.of(this, source, newLook.forLink());
    }

    @Nonnull
    @Override
    public List<ComponentVariation> getVariations() {
      return authoredOr(super.getVariations(), look);
    }
  }

  /** A line of text. */
  static final class Text extends KestrosTextImpl implements Part {

    private final BaseSlingModelDataSource source;
    private List<ComponentVariation> look = List.of();

    Text(@Nonnull final String text, @Nonnull final BaseSlingModelDataSource dataSource,
        @Nonnull final String name) throws ComponentConfigurationException {
      super(text, dataSource, "text", name);
      this.source = dataSource;
    }

    @Override
    public void wear(@Nonnull final LeagueLook newLook) {
      this.look = OfferedVariations.of(this, source, newLook.forText());
    }

    @Nonnull
    @Override
    public List<ComponentVariation> getVariations() {
      return authoredOr(super.getVariations(), look);
    }
  }

  @Nonnull
  private static List<ComponentVariation> authoredOr(
      @Nonnull final List<ComponentVariation> authored,
      @Nonnull final List<ComponentVariation> look) {
    return authored.isEmpty() ? new ArrayList<>(look) : authored;
  }
}
