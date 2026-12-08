#!/usr/bin/env python3
"""Builds the website pages in docs/ from website/template.html and website/i18n/*.json.

English is written to docs/index.html and every other language to docs/<lang>/index.html.
A language is published when its JSON file is in website/i18n/. Keys missing from a
translation fall back to English, and are listed so they can be translated.

Usage: python website/build.py [--check] [--missing]
  --check  only report whether the pages in docs/ are up to date (exit code 1 if not)
  --missing  list the keys each translation is missing
"""
import html
import json
import re
import sys
from pathlib import Path

ROOT = Path(__file__).resolve().parent
DOCS = ROOT.parent / "docs"
SITE = "https://www.midhunhk.com/message-counter/"
DEFAULT = "en"
PLACEHOLDER = re.compile(r"\{\{([a-z0-9_.]+)\}\}")


def load_locales():
    locales = {}
    for path in sorted((ROOT / "i18n").glob("*.json")):
        locales[path.stem] = json.loads(path.read_text(encoding="utf-8"))
    if DEFAULT not in locales:
        sys.exit(f"Missing website/i18n/{DEFAULT}.json")
    # English first, then the others in alphabetical order
    return dict(sorted(locales.items(), key=lambda kv: (kv[0] != DEFAULT, kv[0])))


def page_url(lang):
    return SITE if lang == DEFAULT else f"{SITE}{lang}/"


def render(template, lang, locales):
    strings = {**locales[DEFAULT], **locales[lang]}
    root = "" if lang == DEFAULT else "../"
    alternates = [f'  <link rel="alternate" hreflang="{code}" href="{page_url(code)}">' for code in locales]
    alternates.append(f'  <link rel="alternate" hreflang="x-default" href="{page_url(DEFAULT)}">')
    links = []
    for code, data in locales.items():
        current = ' aria-current="page"' if code == lang else ""
        href = f"{root}{'' if code == DEFAULT else code + '/'}"
        links.append(f'<a href="{href or "./"}" hreflang="{code}" lang="{code}"{current}>{data["language.name"]}</a>')
    languages = (
        f'      <nav class="lang" aria-label="{html.escape(strings["language.label"])}">'
        + " ".join(links) + "</nav>"
    ) if len(locales) > 1 else ""

    values = {
        **strings,
        "lang": lang,
        "root": root,
        "site": SITE,
        "canonical": page_url(lang),
        "alternates": "\n".join(alternates) if len(locales) > 1 else "",
        "languages": languages,
    }

    def substitute(match):
        key = match.group(1)
        if key not in values:
            sys.exit(f"Unknown key {{{{{key}}}}} in template.html")
        value = values[key]
        # Inside an attribute value: escape quotes and strip markup
        if match.start() > 0 and template[match.start() - 1] in "\"=":
            value = html.escape(re.sub(r"<[^>]+>", "", value), quote=True)
        return value

    return PLACEHOLDER.sub(substitute, template)


def main():
    check = "--check" in sys.argv[1:]
    template = (ROOT / "template.html").read_text(encoding="utf-8")
    locales = load_locales()
    stale = []
    for lang in locales:
        missing = sorted(set(locales[DEFAULT]) - set(locales[lang]))
        if missing:
            print(f"{lang}: {len(missing)} of {len(locales[DEFAULT])} strings not translated yet, using English"
                  + (": " + ", ".join(missing) if "--missing" in sys.argv[1:] else " (list them with --missing)"))
        out = DOCS / ("index.html" if lang == DEFAULT else f"{lang}/index.html")
        page = render(template, lang, locales)
        if check:
            if not out.exists() or out.read_text(encoding="utf-8") != page:
                stale.append(str(out.relative_to(DOCS.parent)))
            continue
        out.parent.mkdir(parents=True, exist_ok=True)
        out.write_text(page, encoding="utf-8", newline="\n")
        print(f"Wrote {out.relative_to(DOCS.parent)}")
    if check:
        if stale:
            sys.exit("Out of date, run python website/build.py: " + ", ".join(stale))
        print("Website pages are up to date.")


if __name__ == "__main__":
    main()
