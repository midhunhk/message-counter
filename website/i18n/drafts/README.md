Draft translations
==================
Machine-assisted drafts of the website in German (`de`), Spanish (`es`), French (`fr`) and
Brazilian Portuguese (`pt`), written in December 2026. They are **not published**: the build
only uses the files one folder up.

To publish a language:

1. Have a native speaker review the file against [`../en.json`](../en.json). Check in particular:
   - the Android and Chrome labels in the install steps (`install.step1`, `install.step3`,
     `install.step6`, `install.play_text`), which should match what phones show in that
     language
   - the tone: `de` and `es` use the informal *du* / *tú*, `fr` uses *vous*, `pt` is
     Brazilian Portuguese with *você*
2. Move the file to `website/i18n/`.
3. Run `python website/build.py` and commit the new `docs/<code>/` page with it.

To preview the drafts locally, run `python website/build.py --drafts` and serve `docs/`.
Run `python website/build.py` again afterwards: it removes the draft pages, which must not
be committed.
