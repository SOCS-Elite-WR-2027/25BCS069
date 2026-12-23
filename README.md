
# SwitchControl

**One Switch. More Independence.**

SwitchControl is an Android accessibility app for people with severe motor limitations who operate a phone with a **single physical switch**. It scans the options on screen, highlights them one at a time, and activates the highlighted option when the switch is pressed.

Built with Kotlin, Jetpack Compose (Material 3), MVVM, Kotlin Coroutines/StateFlow, Android accessibility APIs, DataStore and the Home Assistant REST API.

---

## What is implemented

### Single-switch input
- Any USB / Bluetooth switch, keyboard, gamepad or HID device that Android exposes as key events.
- Configurable switch key with a **Detect key** flow, plus quick Space/Enter choices.
- Configurable **debounce** (150–1500 ms) to prevent accidental double activation.
- Automatic vs. manual scanning semantics.
- Connected input-device list and last-press status.
- Documented `AssistiveInputSource` interface for vendor SDKs (breath / head-tap hardware).

### Scanning
- **In-app scanner** (`SwitchScanner`) shared by every feature screen: automatic advance, sequential and **row-column** strategies, pause/resume, feedback, audio guidance, lifecycle-aware start/stop.
- **Cross-app scanner** (`ScanController` + accessibility service): walks the real accessibility tree of other apps, draws a highlight overlay, performs click/long-click/focus/scroll and global Back/Home/Recents/Notifications.
- Scan intervals: 1 s, 2 s, 3 s, 5 s presets plus a custom 0.5–10 s slider.
- Sound, vibration and spoken-label feedback, all optional.
- A foreground notification with Pause / Select / Stop while scanning other apps.

### Feature screens
| Screen | What works |
|---|---|
| Phone calls | Real contacts, favourites, search, confirmed calling (`CALL_PHONE`, dialer fallback) |
| Messages | Preset and custom messages, recipient picker, confirmed sending with the network's real sent receipt, optional inbox reading |
| Media | Play/pause, next/previous via media keys; hardware volume control |
| Smart home | Home Assistant REST integration (lights, fans, AC, switches) with a clearly-labelled demo mode |
| Emergency | Contact configuration, predefined messages, preview, confirmed call and SMS, practice mode, never triggered by one press |
| Settings | Switch input, scanning, accessibility, appearance, voice, smart home, emergency, reset |
| Profile | Display name, summary of stored preferences, profile reset |
| Text assistance | Word prediction, sentence starters, spelling fix and spoken preview while composing |

### Accessibility & design
- Large targets (≥ 64 dp actions, 88 dp cards), large default type and a user text scale (85–160 %).
- Light, dark and high-contrast themes; brand palette `#2563EB` / `#14B8A6` / `#F8FAFC` / `#0F172A`.
- Highlight uses border **and** fill, never colour alone; labels have content descriptions.
- No timed tasks, no gestures required, confirmations for consequential actions with **Cancel first**.
- Text entry temporarily releases the switch key so Space/Enter can be typed.

---

## Demo walkthrough

1. **First launch** – the onboarding explains scanning and selection, then lets you choose the switch key (Space/Enter) and scan speed. Everything on it is scannable.
2. **Dashboard** – the highlight moves automatically; the hero button starts, pauses or resumes scanning, and a restart control is always available.
3. **Messages** – try *Demo messaging* to explore conversations without SMS permission. Compose with the scannable A–Z keyboard: the first four scan items are suggestions (words, sentences, spelling), followed by letters, Space, Delete, **Speak** (text-to-speech preview) and Done. Sending always asks for confirmation.
4. **Calls** – open the dial pad, enter a number, confirm. If the device has no telephony the call is clearly simulated.
5. **Smart home** – adjust demo lights, fan, climate and plug, or run an automation preset.
6. **Emergency** – preview the message, turn on practice mode to try the flow safely, and confirm before any call or SMS.
7. **Settings / Profile** – change theme, text and button size, contrast, motion, voice speed and volume, and see everything that is stored.

On a tablet or desktop-sized window the top-level screens show a side navigation rail instead of the dashboard hub.

---

## Architecture

```
app/src/main/java/com/switchcontrol/app/
├── accessibility/   AccessibilityService, node scanner, highlight overlay, cross-app scan controller
├── calls/           Contacts provider, call launcher, CallService (system + simulated)
├── data/            DataStore settings repository
├── domain/          Models and repository interfaces
├── input/           Switch key handling, debounce, press interpreter, input router, device monitor, vendor input interface
├── media/           Media keys, volume/mute controller and the demo player
├── messages/        SMS transport, demo transport, phrase bank, word assistance, composer helpers
├── navigation/      Routes, responsive width classes and NavHost
├── scanner/         Reusable scanning engines (sequential, row-column, group), activation guard, Compose controller
├── service/         Scan session bridge, foreground service, notification
├── smarthome/       Smart-device service, simulated transport, Home Assistant adapter and client
├── ui/              Theme + design tokens, components, ViewModels, screens (MVVM), adaptive navigation rail
└── utils/           Service locator, feedback, speech, formatters, permission helpers
```

### One switch, one owner
All input paths (accessibility key filter or the app itself) emit into `SwitchInputRouter`. In-app scanners register with it, and the cross-app `ScanController` stands aside while one is active, so a press is never handled twice.

### Honest integrations
Every external action reports what actually happened:
- Calls start only with `CALL_PHONE`; otherwise the dialer opens.
- SMS reports the network's sent receipt; without `SEND_SMS` the user's messaging app opens.
- Home Assistant failures clear the device list and show the error; demo devices are always marked "Simulated".
- No operation shows a fake success state.

---

## Requirements

- Android 10 (API 29) or newer device
- JDK 17+ (JDK 21 works)
- Android SDK Platform 35 and Build-Tools 35.0.0
- Gradle 8.11.1 (the included wrapper downloads the right version)

## Build

```bash
# Windows
.\gradlew.bat assembleDebug

# Linux / macOS
./gradlew assembleDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.
The minified release APK is written to `app/build/outputs/apk/release/app-release.apk`.
Release signing reads a local, untracked `keystore.properties`; without it the
release APK is unsigned.

Install it:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Open the project in Android Studio (Ladybug or newer) if you prefer; `local.properties` must point at your SDK (`sdk.dir=...`).

## Tests

```bash
./gradlew test
```

JVM tests cover the sequential and row-column scanning sequences, debounce handling, in-app scanner pause/resume and speed changes, settings persistence and value clamping, navigation routes, formatting and the Home Assistant service mapping. Hardware behaviour (real switches, calls, SMS) must be verified on a physical device.

---

## Permissions

See [docs/PERMISSIONS.md](docs/PERMISSIONS.md) for the full table. Summary:

| Permission | Needed for | If denied |
|---|---|---|
| Accessibility service (system setting) | Cross-app scanning, switch key filtering | Only in-app scanning works |
| `CALL_PHONE` | One-press calls | Dialer opens |
| `READ_CONTACTS` | Contact cards | Type a number manually |
| `SEND_SMS` | Sending messages | Messaging app opens |
| `POST_NOTIFICATIONS` | Scanning controls notification | Service still runs |
| `INTERNET` | Home Assistant only | Smart home stays in demo mode |
| `VIBRATE` | Haptic feedback | No vibration |

## Hardware

See [docs/HARDWARE.md](docs/HARDWARE.md). Bluetooth/USB switches and keyboards work directly. Breath and head-tap switches work **through compatible hardware** that presents itself as a HID keyboard (or via a vendor SDK implementing `AssistiveInputSource`). The phone cannot sense breath or head taps by itself, and SwitchControl does not claim to.

## Smart home setup

1. In Home Assistant create a long-lived token: Profile → Security → Long-lived access tokens.
2. Open SwitchControl → Settings → Smart home connection.
3. Enter the server address (`https://…` recommended) and token, turn off Demo mode, save.
4. Lights, switches, fans, climate and input_boolean entities appear as large scannable cards.

The token is stored in the app's private DataStore. Use a restricted, revocable token and HTTPS outside your home network. Cleartext HTTP is allowed only because many local Home Assistant servers use it; SwitchControl warns in the UI.

## Privacy

- No account, no analytics, no advertising.
- Settings, favourites, emergency contact and the optional Home Assistant token stay in app-private storage.
- Screen content read by the accessibility service is processed in memory and never stored or transmitted.
- Calls and messages go through Android's own telephony APIs. Network access happens only for the Home Assistant server you configure.

See [docs/PRIVACY.md](docs/PRIVACY.md) for the full data-handling and deletion details.

## Known platform limits

- Android does not let apps control other apps arbitrarily. Cross-app scanning needs the accessibility service and cannot operate the lock screen, secure fields, or screens that block accessibility.
- Row-column scanning applies to SwitchControl's own screens and grids; cross-app scanning follows the accessibility tree in reading order.
- Incoming calls are handled by Android's own in-call interface; SwitchControl can place calls but does not replace the system dialer.
- SMS permissions are restricted by Google Play; reading conversations may require being the default SMS app on some Android versions. Sending still falls back to the messaging app.
- Media keys only reach an app that owns an active media session.
- Physical switch, breath and head-tap hardware must be tested on the actual device.
- Home Assistant is the only smart-home backend implemented; the repository layer is the place to add others.
=======
# 25BCS069
Student repository - Naghul Aadhithya M - 25BCS069

