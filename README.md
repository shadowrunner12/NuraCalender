# Nura Calendar (نورا)

**[🇮🇷 مطالعه راهنمای فارسی (Persian README)](README.fa.md)**

**Nura (`نورا`)** is an offline-first, ad-free, bilingual (Persian & English) Persian (Shamsi / Jalali) calendar application for Android built with Kotlin, Jetpack Compose, Material 3, Room, Coroutines/Flow, and Jetpack Glance.

## Highlights
- **100% Offline & Privacy-Respecting**: Zero ads, zero analytics, zero Firebase, zero Google Play Services.
- **Bilingual & Full RTL**: Native Persian (`فارسی`, RTL, Persian digits `۰–۹`, bundled open-license **Vazirmatn** font) and English (`LTR`, ASCII digits) with instant switching.
- **Astronomically Verified Shamsi Engine**: Accurate Jalali ↔ Gregorian conversion matching the official Iranian leap-year cycles (including 5-year leap cycles such as `1403-12-30 = 2025-03-20`).
- **Official Iranian Occasions (`1405` & `1406`)**: Bundled versioned JSON files sourced strictly from the **Calendar Center, Institute of Geophysics, University of Tehran** (`docs/DATA_SOURCES.md`) — never guessed or extrapolated.

## Tech Stack
- **Language & UI**: Kotlin 2.4, Jetpack Compose, Material 3, Vazirmatn open-license font (`docs/VAZIRMATN_LICENSE.txt`)
- **Architecture**: MVVM, Coroutines & StateFlow, DataStore Preferences, Room (exported schemas + non-destructive migrations)
- **SDK Levels**: `minSdk = 26` (Android 8.0), `targetSdk = 37` / `compileSdk = 37` (Android 17)

## Building & Testing Locally

```bash
# Run unit tests
./gradlew testDebugUnitTest

# Run Android Lint & build debug APK
./gradlew lintDebug assembleDebug
```

## Release Signing & GitHub Actions Secrets
All releases are signed with a single persistent keystore stored **outside** the repository so updates install seamlessly over previous versions.

To enable automated signed APKs on `vX.Y.Z` tags in GitHub Actions, configure these repository secrets under **Settings → Secrets and variables → Actions**:
1. `NURA_KEYSTORE_BASE64` — Base64-encoded `.jks` keystore (`base64 -w 0 nura-release.jks`)
2. `NURA_STORE_PASSWORD` — Keystore password
3. `NURA_KEY_ALIAS` — Key alias (`nura_release`)
4. `NURA_KEY_PASSWORD` — Key password

## Data Attribution
Official occasions and holidays for Shamsi years **1405** and **1406** are taken from the official publications of the Calendar Center of the Institute of Geophysics, University of Tehran (`calendar.ut.ac.ir`). See [`docs/DATA_SOURCES.md`](docs/DATA_SOURCES.md) for full details.