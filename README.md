# Nura Calendar (نورا)

**[🇮🇷 مطالعه راهنمای فارسی (Persian README)](README.fa.md)**

**Nura (`نورا`)** is a 100% offline, ad-free, bilingual (Persian & English) Persian (Shamsi / Jalali) calendar application for Android built with Kotlin, Jetpack Compose, Material 3, Room, Coroutines/Flow, and Jetpack Glance.

## Features (`v1.0.0`)
- **100% Offline & Privacy-First**: Zero ads, zero analytics, zero Firebase, zero Google Play Services.
- **Bilingual & Full RTL**: Persian (`فارسی`, default, full RTL, Persian digits `۰–۹`, bundled open-license **Vazirmatn** font) and English (`LTR`, ASCII digits) with instant switching and System / Light / Dark Material 3 themes.
- **Main Calendar Screen**:
  - Right-side 3-line Shamsi header (weekday / day + month / year), center day badge, left-side Gregorian date updating on any day tap.
  - Saturday-first swipeable month grid, Go-to-Today button, tap month title for **Jump to Date**, red Fridays & official holidays, colored reminder dots under days, and separate **Reminders** (`یادآوری‌ها`) & **Occasions** (`مناسبت‌ها`) sections.
- **Verified Official Iranian Occasions (`1405` & `1406`)**: Bundled versioned JSON files sourced directly from the **Calendar Center, Institute of Geophysics, University of Tehran** (`docs/DATA_SOURCES.md`) — zero guessed lunar holidays.
- **Reminders & Exact Alarms**:
  - Title, category, Shamsi date & time, alert offset, repeat (`None`, `Daily`, `Weekly`, `Shamsi Monthly`, `Shamsi Yearly` with day 30/31 clamped to month end), description, location, link, and 4 colors (Red, Green, Yellow, Blue).
  - Long-press any day to open Add Reminder prefilled with that date; All Reminders list + instant search + status filters.
  - Exact alarms (`SCHEDULE_EXACT_ALARM`), **Snooze (10m)** & **Done** notification actions, and automatic rescheduling after reboot, app update, time change, and timezone change.
- **Persistent Status-Bar Date Notification**:
  - Silent, ongoing notification showing weekday + Shamsi date, Gregorian date below (no Hijri), and dynamic Shamsi day-number status icon + light/dark adaptive tile.
  - Updates at midnight, restores after reboot, re-posts automatically if swiped away on Android 14+ (while enabled), with an On/Off toggle and **Samsung / Xiaomi Battery Optimization Guide**.
- **Two-Way Device / Google Calendar Sync**:
  - Uses Android `CalendarContract` directly (no Google REST API, no OAuth).
  - User selects which writable device calendar to sync; two-way create/update/delete without duplicates; `category`, `link`, and `color` stay preserved in Room; Shamsi monthly/yearly repeats expand into individual Gregorian events across a rolling window; suppresses provider alerts to avoid duplicate notifications; works normally if calendar permission is denied.
- **Glance Home Screen Widget, Date Tools & Local JSON Backup**:
  - Jetpack Glance home screen widget with Shamsi/Gregorian date, holiday indicator, and today's reminders.
  - **Date Converter** (Shamsi ↔ Gregorian), **Date Difference**, **Jump to Date**, and **Age Calculator** (exact Shamsi age + days until next Shamsi birthday).
  - Offline **Local JSON Backup & Restore** via Android Storage Access Framework.

## Tech Stack
- **Language & UI**: Kotlin 2.4, Jetpack Compose, Material 3, Jetpack Glance, Vazirmatn open-license font (`docs/VAZIRMATN_LICENSE.txt`)
- **Architecture**: MVVM, Coroutines & StateFlow, DataStore Preferences, Room (exported schemas + non-destructive `Migration`s)
- **SDK Levels**: `minSdk = 26` (Android 8.0), `targetSdk = 37` / `compileSdk = 37.2` (Android 17)

## Building & Testing Locally

```bash
# Run all unit tests
./gradlew testDebugUnitTest

# Run Android Lint & build debug APK
./gradlew lintDebug assembleDebug
```

## Release Signing & GitHub Actions Secrets
All releases are signed with a single persistent keystore stored **outside** the repository so updates install seamlessly over previous versions without wiping data.

To enable automated signed APKs on `vX.Y.Z` tags in GitHub Actions, add these 4 repository secrets under **Settings → Secrets and variables → Actions**:
1. `NURA_KEYSTORE_BASE64` — Base64-encoded `.jks` keystore (`base64 -w 0 nura-release.jks`)
2. `NURA_STORE_PASSWORD` — Keystore password
3. `NURA_KEY_ALIAS` — Key alias (`nura_release`)
4. `NURA_KEY_PASSWORD` — Key password