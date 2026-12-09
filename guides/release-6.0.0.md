# Releasing 6.0.0 on GitHub

The steps for the first GitHub release of 6.0. Steps 1–2 need the signing key, so only the
developer can do them. The release notes to paste are at the end.

## 1. Choose the signing key

| Question | Why it matters |
|---|---|
| Is it the key that signed the old 4.x GitHub APKs (v4.1.2)? | Then people who sideloaded 4.x can install 6.0 over it and keep their counts. Any other key forces them to uninstall first |
| Is it registered for Android developer verification? | Apps on Play were registered with their **Play** signing key. If the GitHub key is different, register it in the Play Console by uploading an APK signed with it (see [website plan](website-plan.md#developer-verification)). Otherwise the site's "registered" line is not true for the GitHub APK |

Keep using the same key for every later release, or users can't update in place.

## 2. Build the signed APK

Create `keystore.properties` in the project root (it is git-ignored):

```
storeFile=C:/path/to/release.jks
storePassword=...
keyAlias=...
keyPassword=...
```

Then build, and copy the APK to a stable name:

```powershell
./gradlew clean :app:assembleRelease
```

```powershell
Copy-Item app/build/outputs/apk/release/messageCounter-release-6.0.0-build-600.apk MessageCounter-6.0.0.apk
```

## 3. Get the checksum and certificate fingerprint

```powershell
(Get-FileHash MessageCounter-6.0.0.apk -Algorithm SHA256).Hash.ToLower()
```

```powershell
& "$env:LOCALAPPDATA\Android\Sdk\build-tools\37.0.0\apksigner.bat" verify --print-certs MessageCounter-6.0.0.apk
```

`apksigner` must print `Verifies`. Use the `certificate SHA-256 digest` line for the notes. (Change
`37.0.0` to the build-tools version you have.)

## 4. Install it once

Install `MessageCounter-6.0.0.apk` on a real phone, ideally over an old 4.x install, and check the
counter, widget and limit notification.

## 5. Tag and publish

Tag the commit the APK was built from: `zaratan`, or `master` if `zaratan` was merged first (as in
pull request #78). The notes link to `VersionHistory.md` on `master`, so merge before or soon after.

```powershell
git tag -a v6.0.0 -m "Message Counter 6.0.0 (Zaratan)"
```

```powershell
git push origin v6.0.0
```

```powershell
gh release create v6.0.0 MessageCounter-6.0.0.apk --title "Zaratan 6.0.0" --notes-file guides/release-6.0.0-notes.md --latest
```

Fill in the two values in `release-6.0.0-notes.md` first. The website picks up the new release by
itself: it reads the latest release from the GitHub API and links its `.apk` asset.

## 6. After release

- Check the website's download button and version line.
- Update the wiki: *FAQ* and *Alternate Sources*.
- Set the repository's "About" link to the website.
- Submit to IzzyOnDroid, then F-Droid (Phase 3 in [v6-plan.md](v6-plan.md)).
