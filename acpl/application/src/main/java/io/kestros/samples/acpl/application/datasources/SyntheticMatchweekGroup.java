package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.cms.components.basic.core.BaseSlingModelDataSource;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * One matchweek's worth of results or fixtures: a "Matchweek N" heading plus a card of match rows,
 * rendered by the {@code results-group} / {@code fixtures-group} card layout. Each match is a card
 * inside this one, a full-width {@link SyntheticMatchCard}. The list of string maps is for the
 * released framework versions, whose layouts read it as {@code properties.matches}.
 */
public class SyntheticMatchweekGroup extends AbstractLeagueCard {

  private static final Logger LOG = LoggerFactory.getLogger(SyntheticMatchweekGroup.class);

  private final String layoutName;
  private final String matchweek;
  private final String base;
  private final String matchHref;
  private final List<Map<String, String>> matches;

  public SyntheticMatchweekGroup(@Nonnull String layoutName, @Nonnull String matchweek,
      @Nonnull String base, @Nonnull String matchHref,
      @Nonnull List<Map<String, String>> matches,
      @Nonnull BaseSlingModelDataSource dataSource,
      @Nonnull String resourcePrefix,
      @Nullable String forcedResourceName) throws ComponentConfigurationException {
    super(dataSource, resourcePrefix, forcedResourceName);
    this.layoutName = layoutName;
    this.matchweek = matchweek;
    this.base = base;
    this.matchHref = matchHref;
    this.matches = matches;
  }

  @Override
  public String getLayout() {
    return LeagueCardElements.layout(getCardDataSource(), layoutName);
  }

  @Nullable
  @Override
  protected String getCardTitleText() {
    return matchweek;
  }

  @Nullable
  @Override
  public String getDescription() {
    return matches.stream()
        .map(match -> match.get("homeName") + " " + match.getOrDefault("score", "v") + " "
            + match.get("awayName"))
        .collect(Collectors.joining(", "));
  }

  /** The card, with one card per match. */
  @Nonnull
  @Override
  public List<KestrosBasicComponentElement> getChildElements() {
    final List<KestrosBasicComponentElement> children = super.getChildElements();
    for (int row = 0; row < matches.size(); row++) {
      LeagueCardElements.add(children, matchRow(matches.get(row), "match-" + row));
    }
    return children;
  }

  @Nullable
  private SyntheticMatchCard matchRow(@Nonnull final Map<String, String> match,
      @Nonnull final String name) {
    final boolean fixture = "fixtures-group".equals(layoutName);
    try {
      return new SyntheticMatchCard(fixture ? "fixture-row" : "result-row", base,
          match.getOrDefault("href", ""), match.getOrDefault("homeSlug", ""),
          match.getOrDefault("homeShort", ""), match.getOrDefault("homeName", ""),
          match.getOrDefault("awaySlug", ""), match.getOrDefault("awayShort", ""),
          match.getOrDefault("awayName", ""), match.getOrDefault(fixture ? "time" : "score", ""),
          getCardDataSource(), "card", name)
          .withSubText(fixture ? null : match.get("date"))
          .asWideRow(match.get("homeRec"), match.get("awayRec"), fixture ? "Preview" : "Report");
    } catch (final ComponentConfigurationException e) {
      LOG.error("match row skipped: {}", e.getMessage(), e);
      return null;
    }
  }

  public String getMatchweek() {
    return matchweek;
  }

  public String getBase() {
    return base;
  }

  public String getMatchHref() {
    return matchHref;
  }

  public List<Map<String, String>> getMatches() {
    return matches;
  }
}
