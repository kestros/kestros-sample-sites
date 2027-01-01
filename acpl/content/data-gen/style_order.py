#!/usr/bin/env python3
"""Puts the style lists of the ACPL sites in the order the editor saves them, or checks that order.

The editor's Variations window sends its fields from top to bottom, and the component stores the
names in that order:

  1. the groups with radio buttons (mutually exclusive, two or more choices), A to Z by title
  2. the groups with checkboxes (every other group), A to Z by title,
     and inside a group the choices A to Z by title

The groups come from the vendor library that each site's own UI framework names, so this needs a
checkout of kestros-ui-frameworks on the same release line:

    python3 acpl/content/data-gen/style_order.py --check <kestros-ui-frameworks>
    python3 acpl/content/data-gen/style_order.py --write <kestros-ui-frameworks>

Exit code 1: a list is out of order (--check), or a name that the window does not offer.
"""
import re
import sys
import xml.etree.ElementTree as ET
from pathlib import Path

SITES = Path(__file__).resolve().parents[1] / "src/content/jcr_root/content/sites"
CHECKED = ("acpl-p2-bootstrap", "acpl-p3-datasources", "acpl-p5-bulma-versions")

JCR = "{http://www.jcp.org/jcr/1.0}"
KES = "{http://kestros.io/kes/1.0}"
RESOURCE_TYPE = "{http://sling.apache.org/jcr/sling/1.0}resourceType"

# The component whose styles a part's window lists ("nested" in the component types).
CONTENT = "/libs/kestros/commons/components/content/"
PARTS = {
    "cardVariations": CONTENT + "card",
    "buttonVariations": CONTENT + "button",
    "imageVariations": CONTENT + "image",
}

# A tag that holds the resource type and the style list; attributes never hold a raw ">" here.
TAG = re.compile(r"<[A-Za-z][^<>]*>")
LIST = re.compile(r'(?<=\s)(\w*[vV]ariations)="\[([^"\]]*)]"')
TYPE = re.compile(r'(?<=\s)sling:resourceType="([^"]*)"')


def only(paths, what):
    paths = list(paths)
    if len(paths) != 1:
        sys.exit(f"Expected one {what}, found {len(paths)}")
    return paths[0]


def multi(value):
    return [item for item in value.strip("[]").split(",") if item]


class Framework:
    """The styles a site's framework offers, per component type."""

    def __init__(self, checkout, site):
        theme = ET.parse(SITES / site / ".content.xml").getroot().find(f"{JCR}content")
        version = theme.get(f"{KES}theme").split("/themes/")[0].lstrip("/")
        root = "src/content/jcr_root"
        framework = ET.parse(only(
            checkout.glob(f"ui-frameworks/*/{root}/{version}/.content.xml"), version)).getroot()
        library, number = only(
            multi(framework.get(f"{KES}vendorLibraries")), f"vendor library in {version}").split("/")
        self.apps = checkout / "vendor-libraries" / library / root / "apps"
        code = ET.parse(checkout / "vendor-libraries" / library / root / "etc/vendor-libraries"
                        / library / "versions" / number / ".content.xml").getroot()
        self.view = f"{code.get(f'{KES}libraryCode')}/{number}"
        self.orders = {}

    def order(self, component):
        """Every style name of a component, in the order the window sends them."""
        if component not in self.orders:
            pick_one, tick_any = [], []
            folder = self.apps / component.replace("/libs/", "", 1) / self.view / "variations"
            for file in folder.glob("*/.content.xml"):
                group = ET.parse(file).getroot()
                styles = sorted((style.get(f"{JCR}title"), style.tag) for style in group)
                exclusive = group.get("mutuallyExclusive", "").endswith("true")
                (pick_one if exclusive and len(styles) > 1 else tick_any).append(
                    (group.get(f"{JCR}title").lower(), [name for _, name in styles]))
            self.orders[component] = [
                name for groups in (pick_one, tick_any) for _, names in sorted(groups)
                for name in names]
        return self.orders[component]


def process(site, framework, write):
    lists = changed = unknown = 0
    for page in sorted((SITES / site).rglob(".content.xml")):
        xml = page.read_text(encoding="utf-8")

        def tag(match):
            component = TYPE.search(match.group(0))

            def sort(found):
                nonlocal lists, changed, unknown
                names = multi(found.group(2))
                order = framework.order(PARTS.get(found.group(1)) or component.group(1))
                lists += 1
                missing = [name for name in names if name not in order]
                where = f"{page.relative_to(SITES)}: {match.group(0).split()[0][1:]}"
                if missing:
                    unknown += 1
                    print(f"{where}: {found.group(1)} is not offered: {','.join(missing)}")
                    return found.group(0)
                ordered = sorted(names, key=order.index)
                if ordered != names:
                    changed += 1
                    print(f"{where}: {found.group(1)} {','.join(names)} -> {','.join(ordered)}")
                return f'{found.group(1)}="[{",".join(ordered)}]"'

            return LIST.sub(sort, match.group(0)) if component else match.group(0)

        ordered_xml = TAG.sub(tag, xml)
        if write and ordered_xml != xml:
            page.write_text(ordered_xml, encoding="utf-8")
    print(f"{site}: {lists} style lists, {changed} {'put in' if write else 'out of'} order,"
          f" {unknown} with a name the editor does not offer")
    return unknown or (changed and not write)


def main(arguments):
    if len(arguments) != 2 or arguments[0] not in ("--check", "--write"):
        sys.exit(__doc__)
    checkout = Path(arguments[1])
    failed = [process(site, Framework(checkout, site), arguments[0] == "--write")
              for site in CHECKED]
    sys.exit(1 if any(failed) else 0)


if __name__ == "__main__":
    main(sys.argv[1:])
