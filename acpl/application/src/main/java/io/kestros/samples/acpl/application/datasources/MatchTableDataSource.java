package io.kestros.samples.acpl.application.datasources;

import io.kestros.cms.components.basic.api.KestrosBasicComponentElement;
import io.kestros.cms.components.basic.api.table.KestrosTableCell;
import io.kestros.cms.components.basic.api.table.KestrosTableHeader;
import io.kestros.cms.components.basic.api.table.KestrosTableRow;
import io.kestros.cms.components.basic.api.exceptions.ComponentConfigurationException;
import io.kestros.samples.acpl.api.services.MatchService;
import io.kestros.samples.acpl.api.services.ScheduleService;
import io.kestros.samples.acpl.api.sites.AcplSitePaths;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import javax.annotation.Nonnull;
import org.apache.sling.api.SlingHttpServletRequest;
import org.apache.sling.api.resource.Resource;
import org.apache.sling.models.annotations.Model;
import org.apache.sling.models.annotations.Optional;
import org.apache.sling.models.annotations.injectorspecific.OSGiService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * One matchweek's results or fixtures as a basic table: home club, score or kick-off, away club.
 * Which of the two it shows is the {@code mode} of the data source the author picked, not a setting
 * on the table (D-CMS-096); {@code limit} caps the rows. Results name clubs by their short code and
 * fixtures by their full name.
 */
@Model(adaptables = {SlingHttpServletRequest.class, Resource.class})
public class MatchTableDataSource extends AbstractLeagueTableDataSource {

  private static final Logger LOG = LoggerFactory.getLogger(MatchTableDataSource.class);

  /** A path below a site's root, which is its first group. */
  private static final String BELOW_SITE = "^(" + AcplSitePaths.SITES + "/[^/]+).*$";

  @OSGiService
  @Optional
  private ScheduleService scheduleService;

  @OSGiService
  @Optional
  private MatchService matchService;

  private boolean isFixtures() {
    return "fixtures".equals(DataSourceSettings.get(getResource(), "mode", "results"));
  }

  /** Whether the author picked the Full rows, with records, dates and a preview button. */
  private boolean isFull() {
    return "full".equals(getResource().getValueMap().get("rowDetail", "short"));
  }

  /**
   * Whether the table lists the matches of one club, in place of a whole matchweek.
   *
   * @return whether only one club counts.
   */
  private boolean isOneClubOnly() {
    return !"all".equals(getResource().getValueMap().get("clubs", "all"));
  }

  /** The club whose matches are listed: the page's own, or one of the two of the page's match. */
  @Nonnull
  private String getClub() {
    final String clubs = getResource().getValueMap().get("clubs", "all");
    if ("home".equals(clubs) || "away".equals(clubs)) {
      return PageMatch.club(PageMatch.of(getRequest(), getResource()), "away".equals(clubs),
          matchService);
    }
    return PageClub.of(getRequest(), getResource());
  }

  /**
   * The matches one club plays in, in the order of the matchweeks.
   *
   * @param weeks matches by matchweek.
   * @param club club slug.
   * @param limit most matches to return; 0 returns them all.
   * @return the club's matches.
   */
  @SuppressWarnings("unchecked")
  @Nonnull
  static List<Map<String, String>> clubMatches(@Nonnull final List<Map<String, Object>> weeks,
      @Nonnull final String club, final int limit) {
    final List<Map<String, String>> matches = new ArrayList<>();
    for (final Map<String, Object> week : weeks) {
      for (final Map<String, String> match : (List<Map<String, String>>) week.get("matches")) {
        if (limit > 0 && matches.size() >= limit) {
          return matches;
        }
        if (club.equals(match.get("homeSlug")) || club.equals(match.get("awaySlug"))) {
          matches.add(match);
        }
      }
    }
    return matches;
  }

  /**
   * Column headings of a match table.
   *
   * @param fixtures whether the table shows fixtures rather than results
   * @param full whether the rows are the full ones
   * @return the headings
   */
  static String[] headingsFor(final boolean fixtures, final boolean full) {
    if (fixtures && full) {
      return new String[] {"Home", "", "Away", "Kick-off", "Preview"};
    }
    return new String[] {"Home", fixtures ? "Kick-off" : "Score", "Away"};
  }

  /**
   * Matches of one matchweek.
   *
   * @param weeks matchweek groups, each with a "matchweek" title and its "matches"
   * @param matchweek number of the matchweek, or blank for the first group: the newest results or
   *     the next fixtures
   * @return the matches; empty when there is no such matchweek
   */
  @SuppressWarnings("unchecked")
  @Nonnull
  static List<Map<String, String>> matchesOf(@Nonnull final List<Map<String, Object>> weeks,
      @Nonnull final String matchweek) {
    for (final Map<String, Object> week : weeks) {
      if (matchweek.isBlank()
          || ("Matchweek " + matchweek.trim()).equals(week.get("matchweek"))) {
        return (List<Map<String, String>>) week.get("matches");
      }
    }
    return new ArrayList<>();
  }

  @Nonnull
  @Override
  public List<KestrosTableHeader> getHeaderElements() {
    final List<KestrosTableHeader> headers = new ArrayList<>();
    final String[] headings = headingsFor(isFixtures(), isFull());
    for (int i = 0; i < headings.length; i++) {
      try {
        headers.add(new SyntheticTableHeader(headings[i], this, "tableHeader", "h-" + i));
      } catch (final Exception e) {
        LOG.error("header cell {} failed; the table will misalign: {}", i, e.getMessage(), e);
      }
    }
    return headers;
  }

  @Nonnull
  @Override
  public List<KestrosTableRow> getRowElements() {
    final List<KestrosTableRow> rows = new ArrayList<>();
    if (scheduleService == null) {
      return rows;
    }
    final boolean fixtures = isFixtures();
    final boolean full = isFull();
    int i = 0;
    for (final Map<String, String> m : matches(fixtures, full)) {
      try {
        rows.add(new SyntheticTableRow(full ? fullCells(m, fixtures, i) : shortCells(m, fixtures, i),
            this, "tableRow", "r-" + i));
        i++;
      } catch (final Exception e) {
        LOG.error("match skipped: {}", e.getMessage(), e);
      }
    }
    return rows;
  }

  /**
   * The season's fixtures or results by matchweek. A page can hold a table for each matchweek, so
   * they are worked out once and kept on the request for the page's other tables. The rows name
   * their links from the site's root, so each site has its own.
   */
  @SuppressWarnings("unchecked")
  @Nonnull
  private List<Map<String, Object>> weeks(final boolean fixtures, @Nonnull final String path) {
    final SlingHttpServletRequest request = getRequest();
    final String name = MatchTableDataSource.class.getName()
        + (fixtures ? ".fixtures:" : ".results:") + path.replaceFirst(BELOW_SITE, "$1");
    final Object kept = request == null ? null : request.getAttribute(name);
    if (kept != null) {
      return (List<Map<String, Object>>) kept;
    }
    final List<Map<String, Object>> weeks = fixtures ? scheduleService.getFixturesByMatchweek(path)
        : scheduleService.getResultsByMatchweek(path);
    if (request != null) {
      request.setAttribute(name, weeks);
    }
    return weeks;
  }

  @Nonnull
  private List<Map<String, String>> matches(final boolean fixtures, final boolean full) {
    final int limit = getResource().getValueMap().get("limit", 0);
    final String matchweek = getResource().getValueMap().get("matchweek", "");
    final String path = getResource().getPath();
    if (isOneClubOnly()) {
      return clubMatches(weeks(fixtures, path), getClub(), limit);
    }
    if (!full && matchweek.isBlank()) {
      return fixtures ? scheduleService.getUpcomingFixtureRows(path, limit)
          : scheduleService.getRecentResultRows(path, limit);
    }
    final List<Map<String, String>> matches = matchesOf(weeks(fixtures, path), matchweek);
    return limit > 0 && limit < matches.size() ? matches.subList(0, limit) : matches;
  }

  @Nonnull
  private List<KestrosTableCell> shortCells(@Nonnull final Map<String, String> m,
      final boolean fixtures, final int row) throws ComponentConfigurationException {
    final boolean oneClub = isOneClubOnly();
    final String clubLabel = clubLabel(fixtures
        || "page".equals(getResource().getValueMap().get("clubs", "all")) ? "Name" : "Code");
    final List<KestrosTableCell> cells = new ArrayList<>();
    cells.add(LeagueTableCells.club(m.get("homeSlug"), m.get("home" + clubLabel), m.get("homeName"),
        null, m.get("base"), false, this, "c-" + row + "-0"));
    cells.add(LeagueTableCells.link(fixtures ? "vs" : score(m), m.get("href"),
        oneClub ? m.get("shortDate") : fixtures ? m.get("mid") : null, this, "c-" + row + "-1"));
    cells.add(LeagueTableCells.club(m.get("awaySlug"), m.get("away" + clubLabel), m.get("awayName"),
        null, m.get("base"), !fixtures, this, "c-" + row + "-2"));
    return cells;
  }

  @Nonnull
  private List<KestrosTableCell> fullCells(@Nonnull final Map<String, String> m,
      final boolean fixtures, final int row) throws ComponentConfigurationException {
    final String clubLabel = clubLabel("Name");
    final List<KestrosTableCell> cells = new ArrayList<>();
    cells.add(LeagueTableCells.club(m.get("homeSlug"), m.get("home" + clubLabel), m.get("homeName"),
        m.get("homeRecord"), m.get("base"), false, this, "c-" + row + "-0"));
    cells.add(LeagueTableCells.link(fixtures ? "vs" : score(m), m.get("href"), m.get("date"), this,
        "c-" + row + "-1"));
    cells.add(LeagueTableCells.club(m.get("awaySlug"), m.get("away" + clubLabel), m.get("awayName"),
        m.get("awayRecord"), m.get("base"), true, this, "c-" + row + "-2"));
    if (fixtures) {
      cells.add(LeagueTableCells.lines(m.get("time"), "KO", this, "c-" + row + "-3"));
      cells.add(LeagueTableCells.labelledLink("Preview", m.get("href"),
          "Preview " + m.get("homeName") + " v " + m.get("awayName"), this, "c-" + row + "-4"));
    }
    return cells;
  }

  /**
   * Which of a club's names the author picked for the table: the end of its key in a match.
   *
   * @param none what a table without a choice shows.
   * @return Name, Short or Code.
   */
  @Nonnull
  private String clubLabel(@Nonnull final String none) {
    switch (getResource().getValueMap().get("clubNames", "")) {
      case "full":
        return "Name";
      case "short":
        return "Short";
      case "code":
        return "Code";
      default:
        return none;
    }
  }

  /** The score, under either name the schedule service gives it. */
  @Nonnull
  private static String score(@Nonnull final Map<String, String> m) {
    return m.containsKey("mid") ? m.get("mid") : m.get("score");
  }

  @Nonnull
  @Override
  public List<KestrosBasicComponentElement> getChildElements() {
    return new ArrayList<>(getRowElements());
  }
}
