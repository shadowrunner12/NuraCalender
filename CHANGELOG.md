# Changelog

All notable changes to **Nura (`نورا`)** are documented in this file.

## [1.0.1] - 2026-12-13 (`versionCode = 6`)
### Changed & Fixed
- **Persistent Date Notification RTL**: Added a dedicated RTL custom notification layout (`notification_persistent_date_rtl.xml`) with light/dark adaptive colors so Persian dates always align right-to-left and stick to the right side even on English-locale phones.
- **Header Alignment & Bidi Order**: Centered the top-right Shamsi date block within its own section without shifting other sections, and enforced RTL `TextDirection` on both Shamsi and Gregorian Persian header dates so the day number always appears on the right of the month name.
- **Tap-to-Toggle Numeric Dates**: Tapping either the Shamsi or Gregorian header date toggles both dates to compact `DD/MM/YYYY` format (e.g. `۲۲/۰۹/۱۴۰۵` & `۱۳/۱۲/۲۰۲۶`) and tapping again restores full text format.
- **Bolder Month Grid Numbers**: Enlarged calendar grid day numbers to `18sp` bold inside `36dp` cells for improved legibility.
- **Minimal App Icon**: Replaced launcher icon with a clean minimal Persian teal gradient logo featuring crisp Vazirmatn Bold `"نورا"` vector typography and a golden solar dot.

## [1.0.0] - 2026-12-13 (`versionCode = 5`)
### Added
- **Home Screen Widget (Jetpack Glance)**: Displays Shamsi day badge, weekday + Shamsi date, Gregorian date (no Hijri), official holiday indicator/occasion, and today's upcoming reminders; auto-refreshes at midnight, on reminder changes, language switches, and device reboot.
- **Date Tools Screen**:
  - **Date Converter**: Bidirectional Shamsi ↔ Gregorian conversion with instant Jump-to-Date.
  - **Date Difference**: Exact Shamsi years, months, days, and total days between any two dates.
  - **Age Calculator**: Exact Shamsi age, total days lived, Gregorian birth date, and countdown to next Shamsi birthday (with leap-year Esfand 30 clamping).
- **Jump to Date**: Tap the month header on the main calendar screen to jump directly to any Shamsi date.
- **Local JSON Backup & Restore**: Versioned offline JSON export and deduplicated restore of all reminders and preferences via Android Storage Access Framework (SAF).

## [0.4.0] - 2026-12-10 (`versionCode = 4`)
### Added
- Non-destructive Room database migration **`v1 → v2`** (`MIGRATION_1_2`, exported schema `2.json`) adding `calendar_sync_links` and `calendar_sync_tombstones` while preserving 100% of existing user reminders.
- Two-way Device / Google Calendar synchronization using Android's `CalendarContract` (zero Google REST API, zero OAuth, zero Play Services):
  - User-selectable writable device calendar in Settings, two-way create/update/delete reconciliation without duplicates, and manual **Sync Now** + automatic sync on reminder CRUD and app resume.
  - Nura-specific fields (`category`, `link`, `color`) remain preserved in Room mapped by `CalendarContract` event ID.
  - Shamsi monthly and Shamsi yearly reminders are expanded into individual Gregorian events across a rolling window (24 months / 5 years) with exact day 30/31 clamping.
  - Suppresses `CalendarContract.Reminders` rows and sets `HAS_ALARM = 0` on synced events so the device calendar app never fires a duplicate second alert alongside Nura's own exact alarm.
  - Continues working normally offline when `READ_CALENDAR` / `WRITE_CALENDAR` permission is denied.

## [0.3.0] - 2026-12-10 (`versionCode = 3`)
### Added
- Silent, ongoing persistent status-bar date notification showing weekday + Shamsi date, Gregorian date below (no Hijri), and a dynamically rendered Shamsi day-number status-bar icon (`۱`–`۳۱`) + rounded calendar tile adapting automatically to system Light / Dark mode.
- Automatic midnight date rollover alarm, restoration after reboot/app update/time/locale change, and Android 14+ swipe-dismissal `deleteIntent` re-posting whenever enabled.
- Dedicated Settings screen with On/Off persistent notification switch, `POST_NOTIFICATIONS` permission handling, language/theme controls, and a bilingual **Battery Optimization Guide** for **Samsung (One UI)**, **Xiaomi / Redmi / Poco (MIUI & HyperOS)**, and standard Android devices.

## [0.2.0] - 2026-12-10 (`versionCode = 2`)
### Added
- Room database (`version = 1`, exported schema `1.json`) for offline reminders with title, category, Shamsi date & time, alert offset, repeat (`None`, `Daily`, `Weekly`, `Shamsi Monthly`, `Shamsi Yearly` with automatic day 30/31 clamping to the month's last day), description, location, link, and 4 colors (Red, Green, Yellow, Blue).
- Colored reminder dots under calendar days on the month grid (including recurring Shamsi/weekly/daily occurrences).
- Long-press on any day cell directly opens the Add Reminder form prefilled with that date; added full create, edit, delete, All Reminders list, status filters, and instant multi-field search.
- `AlarmManager` exact alarms with `SCHEDULE_EXACT_ALARM` permission handling, `POST_NOTIFICATIONS` runtime flow, **Snooze (10m)** and **Done** notification actions, and automatic rescheduling on device reboot, app update, time change, timezone change, and exact-alarm permission grant.

## [0.1.0] - 2026-12-10 (`versionCode = 1`)
### Added
- Initial Android project architecture targeting **Android 17 (`targetSdk = 37`, `minSdk = 26`)** with Kotlin, Jetpack Compose, Material 3, DataStore, and Gradle Kotlin DSL.
- Bundled open-license **Vazirmatn** font family with full RTL Persian layout (default) and instant bilingual switching (`فارسی` / `English`) plus System / Light / Dark themes.
- Astronomically verified Shamsi ↔ Gregorian calendar engine and JUnit test suite (`1405-09-19 = 2026-12-10`, `1405-01-01 = 2026-03-21`, `1403-12-30 = 2025-03-20`, 200-year daily round-trip, and day 30/31 clamping).
- Main calendar screen featuring:
  - Right-side 3-line Shamsi header (weekday, Shamsi day + month, Shamsi year), center selected-day badge, and left-side Gregorian date header updating on any day tap.
  - Horizontal swipeable month grid starting on Saturday (rightmost column), red Fridays and official holidays, reminder indicator dot slots, and "Go to Today" button.
  - Separate "Reminders" (`یادآوری‌ها`) and "Occasions" (`مناسبت‌ها`) sections below the grid with empty states and red official holiday badges.
- Bundled official Iranian calendar occasions and holidays for Shamsi years **1405** and **1406** verified from the University of Tehran Calendar Center (`docs/DATA_SOURCES.md`).
- GitHub Actions CI (`ci.yml`) and tag-based signed APK release (`release.yml`) workflows.
