# Changelog

All notable changes to **Nura (`نورا`)** are documented in this file.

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
