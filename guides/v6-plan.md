# Message Counter 6.0 — Revival Plan

Branch: `zaratan` · Target version: **6.0.0** · Status: Phases 1 and 2 done, Phase 3 next

## Why

Message Counter had 100,000+ installs on Google Play. To stay on Play, the `READ_SMS`
permission had to be removed. Since then the Play build (`app-legacy`) only shows a screen
telling users to install the app from somewhere else. Users install an app that does nothing,
so ratings and reviews have dropped sharply. The project and its GitHub page still get
traffic, and Message Counter is the only app with a donations feature that has received
real donations.

## Where things stand (before 6.0)

| Area | State |
|---|---|
| Play build | `app-legacy`: a single `MigrateFragment` screen, same application ID `com.ae.apps.messagecounter` |
| Full app | `:app` is excluded in `settings.gradle`. `READ_SMS`, `SMSObserverService`, `CounterJobService`, the boot/package receivers and the widget are commented out in its manifest |
| Last real code change in `:app` | 2020 |
| Build | `app/build.gradle` references `deps.material` and `deps.billingclient`, which `dependencies.gradle` no longer defines, so `:app` will not configure as is |
| Async | `lib-anko-async` (`doAsync`), which is unmaintained |
| Donations | `DonationsBaseFragment` uses the removed `SkuDetails` Play Billing API. Its core calls are already commented out |
| Analytics | Firebase (`core` → `firebase-core`, `AppAnalytics`, `google-services` plugin in `app` and `app-legacy`) |
| GitHub releases | v5.x releases have no APK attached. The newest downloadable APK is v4.1.2 (2019, targetSdk 28) |

## Can it be saved on Google Play?

**No, not with its core feature.** Under the Play SMS and Call Log policy, `READ_SMS` is
allowed only for the default SMS, Phone or Assistant handler, plus a few narrow exceptions
(such as corporate device management). Counting sent messages is not one of the allowed uses.

Options considered:

| Option | Verdict |
|---|---|
| Apply for a Play permission exception | Rejected. No exception covers usage counting |
| Become a full SMS app (default SMS handler) | Rejected. It means building full SMS/MMS messaging, and few users would switch from Google Messages |
| Keep the Play app as an info screen only | Rejected. It keeps collecting 1-star reviews, and Play's minimum-functionality policy may treat it as an app with no real purpose |
| Make the Play app useful without `READ_SMS` (manual counter, etc.) | Rejected. Not useful enough to justify the effort |
| **Unpublish from Play and distribute elsewhere** | **Chosen** |

## Decisions

1. **Unpublish from Google Play.** Done on 2026-12-08.
   Unpublishing stops new installs but does not remove the app from existing users' devices.
   The listing stays in the Play Console, so it can be published again later if the policy
   changes.
2. **Ship the full app off Play** (see [Distribution channels](#distribution-channels)).
3. **Remove Firebase for now.** It has no value off Play, and F-Droid does not accept it.
4. **Remove donations for now.** Play Billing does not work outside Play. Donation links
   (Ko-fi / Liberapay / GitHub Sponsors) can come back later as a plain link, with no SDK.

## Distribution channels

| Channel | Requirements | Notes |
|---|---|---|
| **GitHub Releases** | Signed release APK attached to every release | Start here. The GitHub page already gets traffic |
| **IzzyOnDroid** (F-Droid compatible repo) | APK on GitHub releases, open-source license | Fast to get listed. Flags trackers, so removing Firebase helps |
| **F-Droid** (main repo) | Builds from source, no proprietary dependencies | Only possible after Firebase and Play Billing are removed. The review is slower |
| Other stores (Samsung Galaxy Store, Amazon, etc.) | Check each store's SMS policy | Optional. A Galaxy Store build was made in the past (see the commented-out Samsung permission in the manifest) |

## Work plan

### Phase 1 — Clean up and build again ✅ (done on `zaratan`)
- [x] Re-enable `:app` in `settings.gradle`. `app-legacy` stays (Firebase removed) until Play is unpublished, then it gets deleted
- [x] Fix `app/build.gradle`: replace the missing `deps.*` references and update the toolchain and libraries
  - AGP 9.5.2, Gradle 9.6.0, Kotlin 2.4.21, KSP 2.3.14, compile/target SDK 37 (lib-aeapps v5.1.0 needs compileSdk 37)
  - Room 2.8.5 (KSP only), Lifecycle 2.9.4, WorkManager 2.10.1, AndroidX test libraries instead of the old support test libraries
  - Version set to 6.0.0 (versionCode 600)
  - `android.builtInKotlin=false` and `android.newDsl=false` keep the current Groovy build scripts working on AGP 9. Remove them when the scripts move to built-in Kotlin and the new DSL
  - Removed `android.enableJetifier` and `android.nonFinalResIds=false` (the R8 resource shrinker in AGP 9 needs non-final IDs)
- [x] Remove Firebase: `google-services` and `oss-licenses` classpaths, the `google-services` plugin, `firebase-core`, `AppAnalytics` and its strings, and the local `google-services.json` files
- [x] Remove donations: `DonationsBaseFragment`, `DonationsFragment`, `fragment_donations.xml`, `ic_donate`, the menu item, the `PREF_KEY_DONATIONS_MADE` preference helpers, the donation strings in all five locales, and the `BILLING` permission
- [x] Update lib-aeapps from `v5.0.0-alpha.14` to `v5.1.0`, and depend only on the modules used (`core`, `utilities`, `contacts-api`, `runtime-permissions`; `sms-api` was dropped later as unused). The aggregate `aeapps` artifact pulls in Play Billing
- [x] Exclude `com.google.android.play` from all configurations: lib-aeapps `core` brings in Play In-App Review, which this app does not use. The release dependency tree now has no Firebase, Play Billing or Play services libraries
- Checked: `assembleDebug` (both apps), `:app:assembleRelease` with R8, and `:app:testDebugUnitTest` (4 tests) all pass from a clean build. The app was not run on a device: the counter is still disabled in the manifest until Phase 2

Follow-up in lib-aeapps: move Play In-App Review out of the `core` module so apps don't need the exclude.

### Phase 2 — Bring the counter back ✅ (done on `zaratan`)
- [x] Restore `READ_SMS` and the optional telephony `uses-feature`. `READ_CONTACTS` is now asked only when Top Senders is opened, so the counter needs SMS access alone
- [x] Replace `doAsync` with coroutines (`viewModelScope`, `withContext(Dispatchers.IO)`, `goAsync` in the widget) and remove `lib-anko-async`
- [x] Replace `SMSObserverService` and `CounterJobService` with `SentMessagesWorker`, a WorkManager job triggered by changes to `content://sms`. Each run queues the next one. WorkManager keeps it across reboots, so `BootCompletedReceiver` and `RECEIVE_BOOT_COMPLETED` are gone. `PackageReplacedReceiver` now listens for `MY_PACKAGE_REPLACED`, which manifest receivers still get on Android 8+
- [x] Indexing reads the sent box (`content://sms/sent`) instead of all messages, so drafts and failed messages are no longer counted. A mutex replaces the "index in process" preference, which could get stuck if the app was killed mid-index. Progress is saved even if a pass stops part way
- [x] Restore the widget and the limit notification. The notification now fires once, when the limit is reached, rather than for every message after it. Turning it on in Settings asks for `POST_NOTIFICATIONS` on Android 13+
- [x] Permission flow: the explanation screen comes first. If the user has said no twice, the button opens the app's system settings, and the counter appears as soon as access is granted there
- [x] Port every screen from the removed Kotlin synthetic views to view binding: counter, ignore list and its dialog, Top Senders, About, Settings (now `PreferenceFragmentCompat`), and the bottom navigation and menu in `MainActivity`
- [x] Fixed on the way: `PendingIntent` without `FLAG_IMMUTABLE` (crashes on Android 12+), the ignore-list view-model factory crash, a cycle start day of 29–31 rolling into the next month, and the stale "Version 4.2.0 (Yeti)" in About
- [x] Removed the unfinished SMS backup feature (`SmsBackupFragment`, `data/smsbackup`, its strings and icon). It never shipped and is still in git history
- [x] The Share menu now links to the latest GitHub release instead of Google Play
- Tested on an Android 13 emulator, debug build and the R8-minified release build: permission deny, allow and re-ask; counting existing messages on first run; counting in the background when the app is not open; a 2-part message counted as 2; ignored numbers skipped; Settings saved; limit notification shown once; Top Senders with a saved contact; About and Back
- [x] Edge-to-edge (enforced on Android 15+ for apps targeting SDK 35+): the app now opts in on every version and pads its content for the status bar. Checked on the Android 13 emulator with edge-to-edge on: counter, ignore list, Top Senders, Settings, About and the permission screen (2026-12-09)
- [ ] Not tested yet: Android 10 and Android 14–16 (no emulator images installed for those), and the home screen widget on a launcher
- [x] Translations (de, es, fr, pt): the permission text now asks for SMS only, and the contacts prompt for Top Senders is translated (needs a native-speaker check, like the website drafts)
- [x] Unit tests (2026-12-09): cycle dates for every start day across 2023–2025, message parts, counting with ignored numbers and repeated passes, the limit check, and settings (20 JVM tests, Robolectric for the Android parts). Writing them found that cycles starting on the 29th–31st left days between cycles and could start in the wrong month on a short month's last day; fixed. The date formatters are no longer shared between threads
- Note: when Android reports the app as force-stopped, WorkManager reschedules instead of running, so a message sent right after is counted on the next SMS or when the app is opened. Nothing is lost

### Phase 3 — Release
- [x] Register `com.ae.apps.messagecounter` for Android developer verification: Registered and Verified in the Play Console (2026-12-08)
- [ ] Confirm the GitHub release signing key is one of the registered keys; if not, register it by uploading an APK signed with it (see [website plan](website-plan.md#developer-verification))
- [ ] Signed release APK attached to the v6.0.0 GitHub release (keep the same signing key so existing sideload users can update)
- [ ] Update `README.md`, the wiki FAQ and *Alternate Sources*, and the gh-pages site with direct download links
- [ ] Submit to IzzyOnDroid, then F-Droid
- [x] Unpublished from Google Play (2026-12-08)

### Project cleanup ✅ (done on `zaratan`)
- [x] One module: `:app`. `app-legacy` (the Play info-screen build) is removed now that the app is off Play. The resources-only `core` module (theme, colours, fonts, URLs) is merged into `app`
- [x] Gradle: plugin versions in the root `build.gradle`, everything else in `app/build.gradle`. `android_common.gradle` and `dependencies.gradle` are gone, as are the unused `dev` build type and the old `android.arch` ProGuard rules
- [x] `gradle.properties` is now committed. It was gitignored, so a fresh clone would miss the settings AGP 9 needs
- [x] Removed `upload-apk.sh`, a Travis CI script that is no longer used
- Play Console statistics are kept locally in `guides/stats` (gitignored)

### Later
- [ ] Bring donations back as a plain external link (no SDK)
- [ ] Look into a privacy-friendly, opt-in crash reporter if one is needed

## Known risks

- **RCS:** chats sent over RCS in Google Messages are not stored in the SMS provider, so counts
  may come out low for users whose messages go over RCS. Document this in the FAQ.
- **Sideloading on newer Android:** expect warnings from Play Protect and extra steps for
  installing from unknown sources. Clear install instructions matter.
- **Signing key:** the Play build may use Play App Signing. Sideloaded 6.0 APKs signed with a
  different key cannot install over the Play version. Users will need to uninstall it first,
  so the release notes must say this.

## References

- [Use of SMS or Call Log permission groups](https://support.google.com/googleplay/android-developer/answer/10208820?hl=en)
- [Permissions and APIs that access sensitive information](https://support.google.com/googleplay/android-developer/answer/9888170)
- [Project wiki: Permissions — Removal from Google Play](https://github.com/midhunhk/message-counter/wiki/Permissions#removal-from-google-play)
- [IzzyOnDroid repo](https://apt.izzysoft.de/fdroid/)
- [F-Droid inclusion policy](https://f-droid.org/docs/Inclusion_Policy/)
