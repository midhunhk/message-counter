# Message Counter Website — Modernization Plan

Site: https://midhunhk.com/message-counter/ · Source: `docs/` on `master`, deployed by `.github/workflows/pages.yml` · Status: new page built (English), translations next

## Why

The website is often the first place people land when looking for the app. It still says
"Version 4.0 is now available from the Google Play Store" and sends people to the app on
Samsung, Amazon and Uptodown, even though the app is no longer on Play and Amazon's Android store has closed.

When earlier posts told people to download the app from somewhere other than Play, many
pushed back. The likely reasons:

- **APK files feel risky.** Most people only know "download an APK" from piracy and malware sites.
- **Mirror sites look untrustworthy.** Links to Uptodown or similar sites look like ads, and nothing showed that the file came from the developer.
- **The reason wasn't clear.** "Install it from somewhere else" without a clear explanation sounds like a scam.
- **Android warns them.** The "install unknown apps" prompts tell users this is dangerous, and the page didn't prepare them for that.

The new site has to make installing from outside Play feel **safe, simple and honest**.

## What the current site has (last changed Nov 2021)

| Area | State |
|---|---|
| Tech | Single `index.html` with Bootstrap 4 alpha, MDB 4.3, jQuery 3.1, Bootstrap 3.3 JS, Font Awesome 4.6, WOW.js animations, all from public CDNs, plus Google Fonts |
| Content | Play policy notice, "Version 4.0 is on Google Play", 100,000+ downloads, features, screenshots (v4), contribute |
| Download sources | GitHub releases, Samsung Galaxy Store, Amazon Appstore, Uptodown, wiki "Alternate Sources" |
| Extras | `oldsite/` (previous site), `resources/v3`, `resources/v4` images, favicons |
| Privacy | Every visit loads code from Google, Cloudflare and MaxCDN |

## Facts the site must get right (checked December 2026)

- **No internet access.** The 6.0 app has no `INTERNET` permission, so it cannot send messages or data anywhere. Its merged manifest lists only `READ_SMS`, `READ_CONTACTS`, `POST_NOTIFICATIONS`, and the `WAKE_LOCK`, `ACCESS_NETWORK_STATE`, `RECEIVE_BOOT_COMPLETED` and `FOREGROUND_SERVICE` permissions that WorkManager adds. None of them gives internet access. This is the strongest trust point we have. Re-check it for every release.
- **No ads, analytics or trackers.** Firebase and Play Billing were removed in 6.0.
- **Why it's not on Play.** Google Play only allows `READ_SMS` for default SMS, Phone or Assistant apps (see the [Play policy](https://support.google.com/googleplay/android-developer/answer/10208820)). Counting messages is not an allowed use. The app was unpublished from Play on 2026-12-08.
- **Android developer verification.** Google is starting to require that apps installed on certified Android devices come from a verified developer, including apps installed from outside Play.
  - **Where:** enforcement began on 30 September 2026 in Brazil, Indonesia, Singapore and Thailand. A worldwide rollout is planned for 2027.
  - **Unverified apps:** they will need an "advanced flow" (developer options, a restart, a 24-hour wait), and that flow is still rolling out.
  - **F-Droid:** it opposes the requirement and advises developers not to register.
  - **Our decision:** register (decided 2026-12-08). The Play Console shows the package as registered and verified. The install guide can then promise the normal install flow after 2027. See [Developer verification](#developer-verification).
- **Stores.** Amazon Appstore on Android phones and tablets closed in August 2025. Samsung Galaxy Store and Uptodown: check whether the old 4.x listings are still up. Uptodown is a mirror, not an official channel.
- **Upgrading from the Play version.** If the Play build was signed by Play App Signing, the 6.0 APK cannot install over it. Users must uninstall first, which deletes their counts and ignore list. Confirm the signing key and say this plainly.

## Principles

1. **Only official sources.** List only channels the developer controls or publishes to directly. At launch that is **GitHub Releases only** (decided 2026-12-08), plus Obtainium, which installs from those same releases. IzzyOnDroid and F-Droid may be added later. Say clearly: "Don't download Message Counter from any other site."
2. **Explain before asking.** First what the app does, then why it isn't on Play, then why it is safe, then how to install.
3. **Show, don't just claim.** Link to the source code, show the permission list, publish the signing certificate fingerprint, and link to independent checks (IzzyOnDroid's scanner, VirusTotal).
4. **Prepare people for Android's warnings.** Show each install screen they will see and what to tap.
5. **The site should respect privacy too.** No CDNs, no Google Fonts and no analytics. Use GitHub release download counts to measure interest.
   - Decided 2026-12-15: no analytics for now. GitHub counts each download of a release asset (`gh api repos/midhunhk/message-counter/releases --jq '.[] | {tag_name, downloads: [.assets[].download_count]}'`), and the repository's **Insights › Traffic** page lists midhunhk.com among the referring sites. If page visits are ever needed, use a cookie-less counter such as GoatCounter and change the site's FAQ answer about tracking at the same time.
6. **Hard to get out of date.** Download links that always point to the latest release, and version numbers filled in at release time.

## Page structure

1. **Hero**: name, one line ("Counts the text messages you send, so you stay within your plan's limit"), a phone screenshot, a **Download** button, and "Free · Open source · No ads · No internet access" right under it.
2. **Why isn't it on Google Play?** Three or four plain sentences with a link to the policy. Avoid blaming anyone. The goal is to explain, not complain.
3. **Is it safe?** A short checklist:
   - Open source: link to the code
   - No internet permission: the full permission list, each with a one-line reason
   - No ads, analytics or trackers
   - Signed by the developer: SHA-256 certificate fingerprint, and how to check it
   - Independent checks: IzzyOnDroid scan, VirusTotal link for each release
4. **Get the app**: cards in this order:
   - **GitHub (direct download)**: the latest APK, version and date, file size, SHA-256 of the file
   - **IzzyOnDroid** (once listed): for F-Droid-compatible store apps such as Droid-ify, Neo Store and F-Droid
   - **Obtainium**: automatic updates straight from GitHub releases
   - **F-Droid** (if accepted)
   - A note: "These are the only official sources."
5. **How to install**: a step-by-step guide with screenshots:
   - Steps for Android 8–16
   - The "Allow from this source" prompt, and turning it off again afterwards
   - What happens on a phone that still has the Play version (uninstall first, because data is lost)
   - The 2027 developer verification change
6. **Features**: counter, cycles and limits, notification, widget, ignore list, Top Senders, 5 languages.
7. **Screenshots**: new 6.0 screenshots in light mode, and dark mode if the app gets it.
8. **FAQ**:
   - Does it count RCS chats? (No, only SMS.)
   - Does it read my messages? (It only reads when and to whom messages were sent, and the length, to count parts.)
   - Will it come back to Play?
   - How do I update?
   - How do I report a bug?
9. **Support the project**: a link to Ko-fi ([ko-fi.com/midhunhk](https://ko-fi.com/midhunhk)), planned for 6.1 (see the [6.1 plan](v6.1-plan.md#donations)).
10. **Footer**: source, issues, privacy policy, licence, "Google Play is a trademark of Google LLC".

## Technical approach

- **One static page per language.** Hand-written HTML and CSS, no framework, and no JavaScript beyond small extras.
  - System fonts, so there are no font files to host or download.
  - Light and dark mode through `prefers-color-scheme`.
  - Responsive, accessible (WCAG AA contrast, real headings, alt text), and under 300 KB on first load.
- **Links that stay current.**
  - Release APK assets get a stable name, e.g. `message-counter.apk`, alongside the versioned one.
  - The Download button points to `https://github.com/midhunhk/message-counter/releases/latest/download/message-counter.apk`.
  - Version, date, size and checksums are filled in by the release workflow, or as a fallback by a small script reading the GitHub API, which degrades gracefully.
- **Languages** (decided): one generated page per language, built by `website/build.py` from `website/template.html` and the strings in `website/i18n/<code>.json`. English is at `/`, other languages at `/<code>/` (for example `/de/`), with `hreflang` links for search engines and a language switcher in the header. No automatic redirect: visitors pick their language. Missing strings fall back to English, and `build.py --missing` lists them. The Pages workflow runs the build before publishing.
- **Where the site lives** (decided): the `docs/` folder on `master`, published by the GitHub Actions workflow `.github/workflows/pages.yml` whenever `docs/` changes. The site, the app and the release can change in one pull request, and the release workflow can update the version numbers.
- **Clean up.** Remove `oldsite/`, `resources/v3`, unused images and the old favicon set. Keep one favicon set from the app icon.
- **Metadata.** Open Graph and Twitter card tags with a preview image, a proper `<title>` and description, and `SoftwareApplication` structured data so search results show the app correctly.

## Related updates outside the site

- **README**:
  - Replace the "on hold" banner with "Download" and "Is it safe?" sections that match the site.
  - Add IzzyOnDroid, F-Droid and Obtainium badges once they apply.
- **Wiki**:
  - Update *FAQ*, *Alternate Sources* (rename to *Download*, official sources only) and *Permissions*.
  - Rewrite *Privacy Policy*: no Firebase, no data leaves the device.
- **Release notes for 6.0.0**: install steps, the uninstall warning for people coming from the Play version, the certificate fingerprint and the file checksum.
- **Social posts**: link to the site's download section, not straight to an APK, so people see the explanation and safety section first.

## Work plan

### Before building (needs decisions or Phase 3)
- [x] Decide on developer verification: register (see below)
- [ ] Confirm the signing key for GitHub releases and whether it matches the old Play key
- [ ] Phase 3: signed 6.0.0 release with a stable APK asset name and published checksums
- [ ] Submit to IzzyOnDroid (and F-Droid), so the site can list them on launch day if accepted

### Build
- [x] Hosting: current site copied from `gh-pages` into `docs/` (without `oldsite/` and the v2/v3 images), Pages workflow added, README images now load from `docs/`
- [x] New page following the structure above. Its only outside request is to the GitHub API for the latest release (version, date, size, APK link), and it falls back to the releases page
- [x] New 6.0 screenshots (counter, ignore list, settings) from the Android 13 emulator
- [ ] A social preview image for 6.0 (the page still uses the 4.x banner)
- [x] Draft translations for `de`, `es`, `fr` and `pt` in `website/i18n/drafts/` (2026-12-08)
- [ ] Native-speaker review of each draft, then move it to `website/i18n/` to publish it (see `website/i18n/drafts/README.md`)
- [ ] Install guide screenshots on a current Android version
- [ ] Release workflow fills in version, date, size, SHA-256 and the certificate fingerprint

### Launch
- [ ] Remove old pages and assets, and redirect `oldsite/` to the new page
- [ ] Update the README, wiki pages and the GitHub repository's "About" link
- [ ] Check on a phone: download, install from the browser, open
- [ ] Watch GitHub release download counts for the first weeks

## Switching Pages to the workflow

The live site is still built from the `gh-pages` branch ("Deploy from a branch"). To switch without downtime:

1. Merge `zaratan` into `master`. The workflow runs, but Pages ignores it while the source is still the branch.
2. In the repository's **Settings → Pages → Build and deployment → Source**, choose **GitHub Actions**.
3. Run the **Deploy website** workflow once from the Actions tab (it has a manual trigger), and check https://midhunhk.com/message-counter/.
4. Keep the `gh-pages` branch until the wiki and any other links that point at files on it are updated, then delete it.
   - Done 2026-12-15: the v3 codename icons were copied to `docs/resources/v3/`, the wiki and blog links now point at `master`, and `gh-pages` was deleted.

## Developer verification

Decided: register Message Counter, so installs from GitHub keep the normal flow on certified devices when verification goes worldwide in 2027. This has to be done by the developer in the Play Console. It can't be automated from the repository.

- **Status (2026-12-08):** `com.ae.apps.messagecounter` is **Registered** and **Verified** in the Play Console, through the automatic registration that apps from Play get.
- Apps that were on Google Play are registered automatically with their **Play** signing key. Check the status of `com.ae.apps.messagecounter` on the [Android developer verification](https://play.google.com/console/u/0/developers/android-developer-verification) page in the Play Console.
- If GitHub releases are signed with a different key (for example, if Play App Signing was used, Play's key is held by Google), register that key too. A package can have several signing keys. Registration proves ownership by uploading an APK signed with the key.
- Keep the release signing key safe and backed up: a package can't be registered without its key.
- Android Studio (Panda 4 or later) shows the registration status when building a signed APK.
- This does not limit where the app is distributed. GitHub, IzzyOnDroid and F-Droid remain fine.

## Open questions

1. **Signing key**: is the key for GitHub releases the same one the old 4.x GitHub APKs used? Then those users can update in place. It also decides whether the page's "registered with developer verification" line holds for the GitHub APK.

Decided on 2026-12-08: no social links on the site; GitHub Releases is the only download source at launch; the site supports other languages through generated per-language pages.

## References

- [Use of SMS or Call Log permission groups (Google Play)](https://support.google.com/googleplay/android-developer/answer/10208820)
- [Android developer verification rolling out (Android Developers Blog, March 2026)](https://android-developers.googleblog.com/2026/03/android-developer-verification-rolling-out-to-all-developers.html)
- [Google gradually rolling out the advanced sideloading flow (9to5Google, August 2026)](https://9to5google.com/2026/08/18/google-gradually-rolling-out-androids-advanced-sideloading-ahead-of-developer-verification/)
- [What We Talk About When We Talk About Sideloading (F-Droid, October 2025)](https://f-droid.org/en/2025/10/28/sideloading.html)
- [Amazon Appstore for Android devices closing (Amazon, February 2025)](https://developer.amazon.com/apps-and-games/blogs/2025/02/upcoming-changes-to-amazon-appstore-for-android-devices-and-coins-program)
- [Keep Android Open (Wikipedia)](https://en.wikipedia.org/wiki/Keep_Android_Open)
- [Android developer verification](https://developer.android.com/developer-verification) and its [Play Console guide](https://developer.android.com/developer-verification/guides/google-play-console) and [FAQ](https://developer.android.com/developer-verification/guides/faq)
