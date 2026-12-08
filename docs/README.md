Message Counter Website
=======================
The Message Counter website, available at https://midhunhk.com/message-counter/.

The pages are generated: edit [`website/template.html`](../website/template.html) and the
text in [`website/i18n/`](../website/i18n/), then run `python website/build.py`. Don't edit
`index.html` (or `<lang>/index.html`) here directly. The stylesheet (`css/site.css`), the
script that shows the latest release (`js/release.js`) and the images are edited here.

Changes to `docs/` or `website/` on the `master` branch are built and published
automatically by [`.github/workflows/pages.yml`](../.github/workflows/pages.yml).

To preview locally, run `python -m http.server` in this folder and open http://localhost:8000.

Translations
------------
Each language is a JSON file in `website/i18n/` named after its language code (`de.json`,
`es.json` …). Adding the file publishes the page at `/<code>/` and adds it to the language
switcher. Any text missing from a translation is shown in English;
`python website/build.py --missing` lists what is left to translate.

Drafts waiting for review are in `website/i18n/drafts/` (see its README). They are only
built with `--drafts`, for local previews.
