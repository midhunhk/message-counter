**Message Counter 6.0 is available from [GitHub Releases](https://github.com/midhunhk/message-counter/releases/latest).** It is no longer on Google Play, whose SMS policy does not allow the app's core feature. See the [website](https://midhunhk.github.io/message-counter/) for install steps.

<img alt="message counter" src="docs/resources/v4/promo_wyvern.png"/>

[![Release](https://img.shields.io/github/release/midhunhk/message-counter.svg)](https://github.com/midhunhk/message-counter/releases) 
[![GitHub commits](https://img.shields.io/github/commits-since/midhunhk/message-counter/latest.svg)](https://github.com/midhunhk/message-counter) 
[![Issues](https://img.shields.io/github/issues/midhunhk/message-counter.svg)](https://github.com/midhunhk/message-counter/issues) 
[![](https://img.shields.io/badge/codename-zaratan-FF9800.svg)](https://github.com/midhunhk/message-counter/wiki/Codenames)

[Project Wiki](https://github.com/midhunhk/message-counter/wiki) | 
[Website](https://midhunhk.github.io/message-counter/) | 
[Contribute](https://github.com/midhunhk/message-counter/wiki/Development#contribute) | 
[Milestones](https://github.com/midhunhk/message-counter/milestones) 

Message Counter is a modern Android app that counts the number of SMSes sent in a cycle. 
It is now entirely rewritten in Kotlin and makes use of Android Architecture Components and Kotlin Extensions.

## Features
- Shows number of SMS sent per each cycle
- Notifies when SMS limit per cycle is reached
- Ignore SMS sent to configurable numbers
- Top message senders
- Material Design
- Widgets!
- No ads, no analytics, and no internet access

## Screenshots
<img alt="Message counter" src="docs/images/v6/screen_large.png" height="450"/> <img alt="Ignore list" src="docs/images/v6/ignore.png" height="450"/> <img alt="Settings" src="docs/images/v6/settings.png" height="450"/>

## Download
Download the APK from the [latest release](https://github.com/midhunhk/message-counter/releases/latest) and open it on your phone. Android asks you to allow installs from your browser the first time; the [website](https://midhunhk.github.io/message-counter/#install) walks through each step.

- **Requires** Android 7.0 or later.
- **Updates:** install the new APK over the old one, or use [Obtainium](https://obtainium.imranr.dev/) to get updates automatically.
- **Coming from the Google Play version?** If Android says the app can't be installed over the existing one, uninstall the Play version first. That deletes its counts and ignore list.
- **Check the download:** each release lists the APK's SHA-256 checksum and the signing certificate's fingerprint.

### Why not Google Play?
Counting sent messages needs permission to read SMS. Google Play allows that permission only for default SMS, phone and assistant apps, so the full app cannot be published there. [More details](https://github.com/midhunhk/message-counter/wiki/Permissions#removal-from-google-play).

### Source Code
Clone this repo and import the project as an existing Android project in Android Studio.

```
git clone https://github.com/midhunhk/message-counter.git  

Open the project in Android Studio  
```
 
## Dependencies
 - [lib-aeapps](https://github.com/midhunhk/lib-aeapps)
 - [AndroidX](https://developer.android.com/jetpack/androidx): Lifecycle, Room, WorkManager, Preference
 - [Kotlin coroutines](https://github.com/Kotlin/kotlinx.coroutines)
 - [Material Components](https://github.com/material-components/material-components-android)

## License
 Licensed under the Apache License, Version 2.0 (the "License");
 you may not use this file except in compliance with the License.
 You may obtain a copy of the License at
  
 http://www.apache.org/licenses/LICENSE-2.0
  
 Unless required by applicable law or agreed to in writing, software
 distributed under the License is distributed on an "AS IS" BASIS,
 WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 See the License for the specific language governing permissions and
 limitations under the License.
