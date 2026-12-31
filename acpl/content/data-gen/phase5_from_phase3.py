#!/usr/bin/env python3
"""Writes the Phase 5 site (Bulma) from the Phase 3 site (Bootstrap).

Both sites hold the same pages, content and data sources. Only the framework and the layout and
variation names differ, and every name is one the library itself ships. Change Phase 3, then run:

    python3 acpl/content/data-gen/phase5_from_phase3.py
"""
import re
from pathlib import Path

SITES = Path(__file__).resolve().parents[2] / "checkpoints/src/content/jcr_root/content/sites"
FROM = SITES / "acpl-p3-datasources"
TO = SITES / "acpl-p5-bulma-versions"

SECTION = "/libs/kestros/commons/components/structure/section"

TEXTS = [
    ("acpl-p3-datasources", "acpl-p5-bulma-versions"),
    ("ACPL — P3 Bootstrap + datasources", "ACPL — P5 Bulma version walk"),
    ("bootstrap-classic sample site", "Bulma sample site"),
    ("/etc/ui-frameworks/bootstrap/versions/0.0.2/themes/default",
     "/etc/ui-frameworks/bulma/versions/0.0.1/themes/default"),
]

# Bootstrap name -> Bulma name. None: Bulma has no such name, and its default is used.
LAYOUTS = {
    "33-33-33": None, "66-33": "50-50", "50-50": "50-50", "horizontal": None, "responsive": None,
    "one-column": "one-column", "four-columns": "four-columns",
}
VARIATIONS = {
    "py-3": None, "py-4": None, "table-hover": "is-hoverable", "table-striped": "is-striped",
    "table-sm": "is-narrow", "table-borderless": None, "btn-primary": "is-primary",
    "btn-outline-primary": "is-link", "btn-sm": "is-small", "sticky-top": None,
    "navbar-dark": None, "bg-dark": "is-dark",
}

# Bulma stretches a picture to the width of its cell or card, so each list that holds crests or
# portraits names one of the library's own picture sizes.
CREST = "is-24x24"
PORTRAIT = "is-32x32"
HEADER = "is-128x128"
IMAGES = {
    "fixtures": CREST, "results": CREST, "standings": CREST, "match-meetings": CREST,
    "match-goals": CREST, "match-bookings": CREST, "player-last5": CREST, "player-career": CREST,
    "squad": PORTRAIT, "league-leaders": PORTRAIT,
    "clubs": HEADER, "team-header": HEADER, "player-header": HEADER, "match-players": HEADER,
}


def layout(match):
    name = LAYOUTS[match.group(2)]
    return f' {match.group(1)}="{name}"' if name else ""


def variations(match):
    names = [VARIATIONS[name] for name in match.group(2).split(",")]
    names = [name for name in names if name]
    return f' {match.group(1)}="[{",".join(names)}]"' if names else ""


def images(match):
    size = IMAGES.get(match.group(2))
    return f'{match.group(1)} imageVariations="[{size}]"' if size else match.group(1)


def section(match):
    """Bulma's container has no side padding of its own: its section gives a page that."""
    inner = re.sub(r"(?m)^(?=[^\n])", "    ", match.group(3).strip("\n"))
    return (f"{match.group(1)}\n            <section jcr:primaryType=\"nt:unstructured\""
            f' sling:resourceType="{SECTION}">\n{inner.rstrip()}\n            </section>\n        '
            f"</{match.group(2)}>")


def convert(xml):
    for before, after in TEXTS:
        xml = xml.replace(before, after)
    xml = re.sub(r'\s+(layout|cardLayout)="([^"]*)"', layout, xml)
    xml = re.sub(r'\s+(variations|buttonVariations)="\[([^"]*)]"', variations, xml)
    xml = re.sub(r'(kes:datasource="([^"]*)")', images, xml)
    return re.sub(r"(<(main|footer) [^>]*[^/]>)(.*?)</\2>", section, xml, flags=re.DOTALL)


def main():
    for page in sorted(FROM.rglob(".content.xml")):
        target = TO / page.relative_to(FROM)
        target.parent.mkdir(parents=True, exist_ok=True)
        target.write_text(convert(page.read_text(encoding="utf-8")), encoding="utf-8")


if __name__ == "__main__":
    main()
