<img src="fastlane/metadata/android/en-US/images/icon.png" alt="Supernova logo" width="96" height="96" align="right">

Supernova is now
# Super Launcher

### How to Use with Tasker (`%variables`)

#### 1. Bind a Shortcut on Your Home Screen
1. Long-press any pinned shortcut on your home screen or dock and tap **Edit**.
2. Set its custom label to `%<slotname>` (for example: `%weather`, `%fit`, `%bank`, or `%alarm`).
- *Why `%slotname`?* Naming the slot via `%` decouples it from the app's package name, so you can target any shortcut—or even multiple shortcuts for the same app—with simple, readable names.

#### 2. Send an Intent from Tasker
Add a **System → Send Intent** action in Tasker:
- **Action:** `com.supernova.launcher.UPDATE_SLOT`
- **Cat:** `None`
- **Package:** `com.supernova.launcher.debug`
- **Target:** `Broadcast Receiver`
- **Extra 1:** `slot:weather` *(matches `%weather` on your home screen, without the `%`)*
- **Extra 2:** `label:%temp° %condition` *(any Tasker `%variable` or static text)*
- **Extra 3 (Optional):** `icon:file:/storage/emulated/0/Pictures/weather/%ICON.png`

#### 3. Supported `icon` Formats
| Prefix | Example | Behavior |
| :--- | :--- | :--- |
| `file:` | `file:/storage/emulated/0/Pictures/icons/%VAR.png` | Loads a local PNG/image and shapes it to match your Supernova icon grid. |
| `content://` | `content://...` | Reads an image from a content URI and shapes it to your icon grid. |
| `pkg:` | `pkg:com.other.app` | Swaps the shortcut icon to another installed app's themed icon. |

#### 4. Example Tasker Use Cases
- **Weather (`%weather`):** `slot:weather` + `label:%temp°` + `icon:file:/storage/emulated/0/Pictures/weather/%weather_code.png`
- **Fitness (`%fit`):** `slot:fit` + `label:%steps steps`
- **Calendar (`%cal`):** `slot:cal` + `icon:file:/storage/emulated/0/Pictures/calendar/cal_%DAYM.png`
- **Next Alarm (`%alarm`):** `slot:alarm` + `label:Alarm %next_alarm`
- **VPN Status (`%vpn`):** `slot:vpn` + `label:%VPN_LOCATION` + `icon:file:/storage/emulated/0/Pictures/vpn/%vpn_state.png`

#### 5. Quick Test via ADB
```bash
adb shell am broadcast \
  -a com.supernova.launcher.UPDATE_SLOT \
  -p com.supernova.launcher.debug \
  --es slot "weather" \
  --es label "72° Sunny"

#### Infinitely Customizable Android Homescreen.

All the features you love from other launchers, without the things you hate. No ads. No tracking. Free and open source.

You can import your settings from Lawnchair, Nova or Smart Launcher to get started quickly.

[<img src="https://fdroid.gitlab.io/artwork/badge/get-it-on.png"
    alt="Get it on F-Droid"
    height="80" align="middle">](https://f-droid.org/packages/com.supernova.launcher)
[<img src="https://play.google.com/intl/en_us/badges/static/images/badges/en_badge_web_generic.png"
    alt="Get it on Google Play"
    height="80" align="middle">](https://play.google.com/store/apps/details?id=com.supernova.launcher)

### Install
* [F-Droid](https://f-droid.org/packages/com.supernova.launcher)
* [Play Store](https://play.google.com/store/apps/details?id=com.supernova.launcher)
* [Download APK](https://github.com/tanujnotes/Supernova/releases)

### Translate
* Help translate Super Launcher: see [TRANSLATING.md](TRANSLATING.md).

### Follow
* X/Twitter [Super Launcher](https://x.com/superlauncherhq)

### License
* AGPL-3.0
* See [LICENSE](LICENSE).

### Developer
* X/Twitter [@tanujnotes](https://x.com/tanujnotes)
* Website [tanujnotes.com](https://tanujnotes.github.io)

##

Please ⭐️ if you can. Help us get to 1k stars before the year ends.

Thank you!

##

*P.S. Xiaomi doesn't allow navigation gestures with third-party launchers. To fix that, try our free and [open-source](https://github.com/tanujnotes/Ogesture) app called [Ogesture](https://play.google.com/store/apps/details?id=com.ogesture).*
