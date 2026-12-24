package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;

/** A basic card with nothing of its own: title, text, picture and one button. */
public class SyntheticDetailCard extends AbstractLeagueCard {

  private final String title;
  private final String text;
  private final String image;
  private final String link;
  private final String linkText;

  public SyntheticDetailCard(@Nonnull final String title, @Nullable final String text,
      @Nullable final String image, @Nullable final String link, @Nullable final String linkText,
      @Nonnull final BaseSlingModelDataSource dataSource, @Nonnull final String resourcePrefix,
      @Nullable final String forcedResourceName) throws ComponentConfigurationException {
    super(dataSource, resourcePrefix, forcedResourceName);
    this.title = title;
    this.text = text;
    this.image = image;
    this.link = link;
    this.linkText = linkText;
  }

  @Nullable
  @Override
  protected String getCardTitleText() {
    return title;
  }

  @Nullable
  @Override
  public String getDescription() {
    return text;
  }

  @Nullable
  @Override
  protected String getCardImageSrc() {
    return image;
  }

  @Nullable
  @Override
  protected String getCardHref() {
    return link;
  }

  @Nullable
  @Override
  protected String getCardLinkText() {
    return linkText;
  }
}
