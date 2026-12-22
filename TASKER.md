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
