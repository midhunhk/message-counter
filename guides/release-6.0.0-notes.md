Message Counter is back. 6.0 is the full app, counting the SMS you send, installed from here instead of Google Play. Google Play only lets default SMS, phone and assistant apps read SMS history, so the Play listing was unpublished.

**Download:** `MessageCounter-6.0.0.apk` below. Requires Android 7.0 or later. Install steps: https://midhunhk.github.io/message-counter/#install

### What's new
- The counter, cycles and limits, the limit notification and the home screen widget all work again
- Counts only messages that were actually sent, not drafts or failed ones; a 2-part message counts as 2
- Background counting uses WorkManager and keeps working after a restart
- Asks only for SMS access; contacts are asked for only when you open Top Senders
- The limit notification is shown once, when you reach the limit
- Works with Android 15 and later
- Fixed a crash on Android 12+, a crash in the ignore list, and cycle start days 29–31
- No ads, no analytics and no internet access. Firebase, Play donations and the unfinished SMS backup feature are removed

### Coming from the Google Play version?
If Android says the app can't be installed over the existing one, uninstall the Play version first. That deletes its counts and ignore list.

### Verify the download
- SHA-256 of `MessageCounter-6.0.0.apk`: `FILL_IN_SHA256`
- Signing certificate SHA-256: `FILL_IN_CERT_SHA256`

Full history: [VersionHistory.md](https://github.com/midhunhk/message-counter/blob/master/VersionHistory.md)
