# SwitchControl – browser working model

An interactive, self-contained model of the SwitchControl single-switch UI. It
exists so the interface can be demonstrated and tested on a machine without an
Android device or emulator. It mirrors the Android app's screens and scanning
logic, but it is **not** the production app and it cannot place calls, send SMS,
control real devices or play audio.

## Open it

Double-click `index.html`, or from the project root:

```powershell
start web-model\index.html
```

No build step, server, dependency or network access is required.

## Using it with one switch

- **Space or Enter** activates the highlighted option (change which key in Settings).
- **Left / Right arrow** moves the highlight manually.
- **Tab** reaches text fields and sliders; while a text field is focused the
  switch key types normally instead of scanning.
- The scan bar at the bottom shows the current highlight, position, speed and a
  progress bar. Use **Pause / Restart** there at any time.
- Every card, key and dialog option is a real button, so mouse and keyboard work
  too.

## What the model covers

| Area | Interactive in the model |
|---|---|
| Sign in | Optional local PIN lock (guest when no PIN), unlock, reset, sign out |
| Dashboard | Welcome hero, start/pause scanning, faster/slower scan, feature cards, status chips |
| Messages | Recipient picker, phrase search, favourite phrases, phrase categories, custom message, A–Z scanning keyboard with word prediction, sentence starters, spelling fix, speak preview, demo conversations, send confirmation |
| Calls | Contact list, dial pad, confirmation, simulated call status with cancel |
| Smart home | Grouped devices, per-type controls (power, brightness, fan speed, temperature), automation presets |
| Media | Demo player with progress, play/pause, next/previous, volume and mute |
| Emergency | Contact configuration, predefined messages, preview, practice mode, confirmation, simulated call |
| Settings | Theme, text size, button size, high contrast, reduced motion, switch key, scan speed and direction, sound and speech |
| Profile | Display name, stored-preference summary, PIN management, reset with confirmation |
| Scan bar | Position, progress, pause, restart and read-aloud |

Preferences are saved in `localStorage` and restored on the next visit. The
optional PIN is stored only as a salted hash; it is a convenience lock for this
demo, not encryption of the stored data.

## What is simulated

- Calls, SMS, smart-home commands and media playback are **simulated** and
  always labelled as such. Nothing leaves the browser.
- Emergency practice mode never contacts anyone and never calls emergency
  services.
- Text-to-speech uses the browser's `speechSynthesis` when it exists; otherwise
  the Speak key stays silent.

## Responsive layout

- Phones (< 600 px): single-column dashboard hub.
- Tablets / desktop (≥ 600 px): persistent side navigation rail.
- The header shows the current window width class.

## Verification

The page was smoke-tested headlessly with Chrome (`--dump-dom`): it renders the
dashboard, builds the navigation rail and starts the scan highlight. It has not
been run on a physical Android device; the native app in `app/` is the real
deliverable.
