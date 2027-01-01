# Tick

A minimal, widget-only Android app (no app drawer icon) that shows the percentage of time elapsed or remaining for an annual date or a one-off milestone.

<p align="center">
  <img src="screenshots/homescreen.png" width="320" alt="Tick widget on home screen" />
  &nbsp;&nbsp;&nbsp;
  <img src="screenshots/config.png" width="320" alt="Tick widget configuration screen" />
</p>

## Features

- **Widget-only:** No launcher icon cluttering your app drawer.
- **Multiple independent widgets:** Add as many widgets as you want, each with its own date, style, and settings.
- **Annual & Milestone cycles:** Track a recurring annual date (e.g., birthday) or a one-off milestone starting from the moment you create the widget.
- **Elapsed or Remaining:** Toggle between counting up to `100%` or counting down to `0%`.
- **Auto-precision decimals:** Automatically chooses `0–4` decimal places based on the total duration so each tick is closest to 30 minutes.
- **6 Fonts & Auto-Scaling:** System, Pixel (*Silkscreen*), Mono (*JetBrains Mono*), Serif (*Instrument Serif*), Tall (*Bebas Neue*), and Rounded (*Fredoka*)—rendered cleanly at high DPI with configurable auto-scale fill.
- **Blends into your wallpaper:** Fully transparent or Material You translucent pill tinted with your wallpaper's Primary, Secondary, or Tertiary color and adjustable opacity.
- **Material 3 Expressive config UI:** Built with Jetpack Compose Material 3 (`1.5.0`) using your device's system font and dynamic wallpaper colors.

## Install

1. Download the latest `Tick-v*.apk` from [Releases](https://github.com/eggmasonvalue/Tick/releases).
2. Install the APK (future releases are signed with the same key for seamless in-place upgrades).
3. Long-press your home screen → **Widgets** → add **Tick**.
4. Long-press any placed widget and tap the edit icon to reconfigure it anytime.

## Requirements

- Android 15+ (`minSdk 35`)

## License

[MIT](LICENSE)
