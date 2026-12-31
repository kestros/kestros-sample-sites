// Match filter on the Results and Schedule pages. Every match is on the page already; this hides the
// rows and matchweeks that were not asked for. A matchweek is a "Matchweek N" heading and the table
// after it. A row belongs to a club when it links to the club's page.
(function () {
  var filter = document.querySelector('[data-acpl-match-filter]');
  if (!filter) {
    return;
  }
  var week = document.getElementById('acpl-filter-mw');
  var club = document.getElementById('acpl-filter-club');
  var clear = document.getElementById('acpl-filter-clear');

  function weeks() {
    var found = [];
    document.querySelectorAll('h1, h2, h3, h4, h5, h6, table').forEach(function (element) {
      if (!(filter.compareDocumentPosition(element) & Node.DOCUMENT_POSITION_FOLLOWING)) {
        return;
      }
      var last = found[found.length - 1];
      if (element.tagName === 'TABLE') {
        if (last && !last.table) {
          last.table = element;
        }
        return;
      }
      var number = element.textContent.trim().match(/^Matchweek (\d+)$/);
      if (number) {
        found.push({number: number[1], heading: element, table: null});
      }
    });
    return found.filter(function (entry) { return entry.table; });
  }

  function apply() {
    weeks().forEach(function (entry) {
      var visible = 0;
      entry.table.querySelectorAll('tbody tr').forEach(function (row) {
        row.hidden = Boolean(club.value)
          && !row.querySelector('a[href$="/teams/' + club.value + '.html"]');
        visible += row.hidden ? 0 : 1;
      });
      var hidden = visible === 0 || Boolean(week.value) && week.value !== entry.number;
      entry.heading.hidden = hidden;
      (entry.table.closest('.panel') || entry.table).hidden = hidden;
    });
  }

  // Offer only the matchweeks this page shows; the results are split over several pages.
  var shown = weeks().map(function (entry) { return entry.number; });
  Array.prototype.slice.call(week.options).forEach(function (option) {
    if (option.value && shown.indexOf(option.value) === -1) {
      option.remove();
    }
  });

  // Deep links: ?club=<slug> and ?mw=<number> preselect the filters.
  var asked = new URLSearchParams(window.location.search);
  [[week, 'mw'], [club, 'club']].forEach(function (pair) {
    var value = asked.get(pair[1]);
    var known = Array.prototype.some.call(pair[0].options, function (option) {
      return option.value === value;
    });
    if (value && known) {
      pair[0].value = value;
    }
    pair[0].addEventListener('change', apply);
  });
  clear.addEventListener('click', function () {
    week.value = '';
    club.value = '';
    apply();
  });
  if (week.value || club.value) {
    apply();
  }
})();
