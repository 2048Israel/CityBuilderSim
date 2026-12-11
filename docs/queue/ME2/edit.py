#!/usr/bin/env python3
"""ME2's reproducible edition; standard-library Python, UTF-8 and LF only.

Run from any directory:
  python docs/queue/ME2/edit.py INPUT_WRAPPED_HTML OUTPUT_DIRECTORY
  python docs/queue/ME2/edit.py INPUT_WRAPPED_HTML OUTPUT_DIRECTORY --self-test
  python docs/queue/ME2/edit.py INPUT_WRAPPED_HTML OUTPUT_DIRECTORY --verify PAGE

INPUT is ME1 Version 22 passed through ManualToMarkdown --wrap. An unfamiliar
live version is a stop, not a fuzzy patch. No network access or publication.
"""

import argparse
import hashlib
import html
from html.parser import HTMLParser
import json
from pathlib import Path
import re

HERE = Path(__file__).resolve().parent
BASE_SHA256 = "4c9e70845d42ea4a36b718bdb2140d59c7d73b1e2ad315704262eeb95d22aca7"
VOID = set("area base br col embed hr img input link meta param source track wbr".split())
PREFIX = ('<!doctype html>\n<html lang="en">\n<head>\n<meta charset="utf-8">\n'
          '<meta name="viewport" content="width=device-width, initial-scale=1">\n')
BODY = '</head>\n<body>\n'
SUFFIX = '</body>\n</html>\n'


def require(condition, message):
    if not condition:
        raise ValueError(message)


def read(path):
    return Path(path).read_text(encoding="utf-8-sig").replace("\r\n", "\n")


def sha(text):
    return hashlib.sha256(text.encode("utf-8")).hexdigest()


def once(page, anchor, replacement):
    require(page.count(anchor) == 1, f"anchor must occur exactly once: {anchor[:100]!r}")
    return page.replace(anchor, replacement, 1)


class Page(HTMLParser):
    def __init__(self, strict=False):
        super().__init__(convert_charrefs=False)
        self.strict = strict
        self.stack, self.ids, self.links, self.resources = [], [], [], []

    def handle_starttag(self, tag, attrs):
        attrs = dict(attrs)
        if "id" in attrs:
            self.ids.append(attrs["id"])
        if tag == "a" and "href" in attrs:
            self.links.append(attrs["href"])
        for attr in ("href", "src"):
            if tag != "a" and attr in attrs:
                self.resources.append((tag, attr, attrs[attr]))
        require(tag != "script", "scripts are not part of this edition")
        if self.strict and tag not in VOID:
            self.stack.append(tag)

    def handle_startendtag(self, tag, attrs):
        self.handle_starttag(tag, attrs)
        if tag not in VOID and self.strict:
            self.handle_endtag(tag)

    def handle_endtag(self, tag):
        if self.strict:
            require(self.stack and self.stack[-1] == tag,
                    f"unbalanced tag </{tag}>, open: {self.stack[-4:]}")
            self.stack.pop()


def parse(page, strict=False):
    parser = Page(strict)
    parser.feed(page)
    parser.close()
    require(not parser.stack, f"unclosed tags: {parser.stack}")
    return parser


def check(page, baseline, additions):
    parsed, before = parse(page), parse(baseline)
    require(len(parsed.ids) == len(set(parsed.ids)), "duplicate id")
    dead = [link for link in parsed.links if link.startswith("#") and link[1:] not in parsed.ids]
    require(not dead, f"dead internal links: {dead}")
    outside = lambda p: set(link for link in p.links if not link.startswith("#"))
    require(outside(parsed) == outside(before), "external links changed")
    require(parsed.resources == before.resources, "external resources changed")
    require(set(page) <= set(baseline), f"new characters: {set(page) - set(baseline)}")
    require(set(html.unescape(page)) <= set(html.unescape(baseline)), "new decoded characters")
    sections = re.findall(r'<section id="([^"]+)">', page)
    original = re.findall(r'<section id="([^"]+)">', baseline)
    require(sections == original and len(sections) == 26, "sections changed or out of order")
    contents = re.findall(r'<li><a href="#([^"]+)"><span class="navnum">(\d+)</span>', page)
    require(contents == list(zip(sections, map(str, range(1, 27)))), "contents out of order")
    numbered = re.findall(r'<span class="secnum">(\d+)</span>', page)
    require(numbered == [f"{n:02d}" for n in range(1, 27)], "section numbers out of order")
    separators = re.findall(r'<!-- =+ (\d+) -->\s*<section id="([^"]+)">', page)
    require(separators == list(zip(map(str, range(1, 27)), sections)), "separators out of order")
    for addition in additions:
        parse(addition, strict=True)
    # The complete document must retain its original tag grammar too.
    parse(page, strict=True)
    return {"sections": len(sections), "ids": len(parsed.ids),
            "internal_links": sum(link.startswith("#") for link in parsed.links),
            "external_links": len(outside(parsed)), "unchanged_resources": len(parsed.resources),
            "added_fragments": len(additions)}


def build(baseline):
    require(sha(baseline) == BASE_SHA256, "source differs from ME1 Version 22; pull and review it first")
    page, additions = baseline, []
    replacements = json.loads(read(HERE / "replacements.json"))
    for item in replacements:
        page = once(page, item["old"], item["new"])
        additions.append(item["new"])
    for fragment in sorted((HERE / "fragments").glob("*.html")):
        section = fragment.stem
        text = read(fragment).strip() + "\n"
        if section == "footer":
            page = once(page, "</footer>", "  <br>\n" + text + "</footer>")
        else:
            opening = f'<section id="{section}">'
            require(page.count(opening) == 1, f"section anchor must occur exactly once: {opening}")
            start = page.index(opening)
            end = page.index("</section>", start)
            anchor = page[start:end + len("</section>")]
            page = once(page, anchor, anchor[:-len("</section>")] + text + "</section>")
        additions.append(text)
    stats = check(page, baseline, additions)
    return page, stats


def published(page):
    require(page.startswith(PREFIX) and page.endswith(SUFFIX), "unexpected standalone wrapper")
    payload = page[len(PREFIX):-len(SUFFIX)]
    require(payload.count(BODY) == 1, "unexpected head/body boundary")
    payload = payload.replace(BODY, "", 1)
    # This is ManualToMarkdown's known wrapper, not an HTML serializer.
    return payload


def self_test(baseline, page):
    mutations = [
        ("missing anchor", lambda: once(baseline, "ME2-ABSENT-ANCHOR", "")),
        ("duplicate anchor", lambda: once(baseline + "</footer>", "</footer>", "")),
        ("dead link", lambda: check(page + '<a href="#ME2-absent">x</a>', baseline, [])),
        ("unbalanced tags", lambda: check(page, baseline, ["<p><strong>x</p>"])),
        ("new character", lambda: check(page + chr(0x10FFFF), baseline, [])),
        ("contents order", lambda: check(page.replace('class="navnum">1<', 'class="navnum">2<', 1), baseline, [])),
        ("separator order", lambda: check(page.replace('============================================ 1 -->',
                                                         '============================================ 2 -->', 1), baseline, [])),
        ("section order", lambda: check(page.replace('<section id="month">', '<section id="people">', 1), baseline, [])),
        ("changed source", lambda: build(baseline + "\n")),
    ]
    for label, run in mutations:
        try:
            run()
        except ValueError:
            continue
        raise ValueError(f"negative control passed: {label}")
    return len(mutations)


def main():
    cli = argparse.ArgumentParser(description=__doc__)
    cli.add_argument("input", type=Path)
    cli.add_argument("output", type=Path)
    cli.add_argument("--self-test", action="store_true")
    cli.add_argument("--verify", type=Path)
    args = cli.parse_args()
    baseline = read(args.input)
    page, stats = build(baseline)
    if args.verify:
        require(args.verify.read_bytes() == page.encode("utf-8"),
                "page differs byte for byte from the checked ME2 edition")
        print("PASS byte-for-byte edition verification")
        return
    payload = published(page)
    stats.update(source_sha256=sha(baseline), wrapped_bytes=len(page.encode("utf-8")),
                 wrapped_sha256=sha(page), publish_bytes=len(payload.encode("utf-8")),
                 publish_sha256=sha(payload))
    if args.self_test:
        stats["negative_controls"] = self_test(baseline, page)
    args.output.mkdir(parents=True, exist_ok=True)
    for name, text in (("manual.checked.html", page), ("manual.publish.html", payload),
                       ("checks.json", json.dumps(stats, indent=2) + "\n")):
        (args.output / name).write_text(text, encoding="utf-8", newline="\n")
    print(json.dumps(stats, indent=2))


if __name__ == "__main__":
    try:
        main()
    except ValueError as error:
        raise SystemExit(f"ME2 STOP: {error}")
