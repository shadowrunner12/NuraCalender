<div align="center">

# 🗓️ Nura Calendar (تقویم نورا)

**A 100% offline, ad-free, bilingual Persian (Shamsi / Jalali) calendar for Android**

Kotlin • Jetpack Compose • Material 3 • Room • Jetpack Glance

[![Platform](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)](#)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.x-7F52FF?logo=kotlin&logoColor=white)](#)
[![Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)](#)
[![Offline](https://img.shields.io/badge/100%25-Offline-0A6D94)](#)
[![Release](https://img.shields.io/github/v/release/shadowrunner12/NuraCalender?color=0A6D94)](https://github.com/shadowrunner12/NuraCalender/releases)

[🇮🇷 فارسی](README.md) &nbsp;|&nbsp; 🇬🇧 English

</div>

---

## 📸 Screenshots

<div align="center">
<img src="docs/screenshots/main.jpg" width="30%" alt="Main calendar" />
<img src="docs/screenshots/reminder.jpg" width="30%" alt="Add reminder" />
<img src="docs/screenshots/widget.jpg" width="30%" alt="Widget & persistent notification" />

<sub>Main screen • Add reminder (dark) • Widget & date notification</sub>
</div>

> The images above are design mockups and may differ from the exact UI (e.g. the app does not show Hijri dates).

## ✨ Features

| | |
|---|---|
| 🔒 **Offline & private** | Zero ads, analytics, Firebase or Google Play Services |
| 🌍 **Bilingual** | Persian (default, full RTL, Persian digits, bundled **Vazirmatn** font) and English; System / Light / Dark themes |
| 📅 **Main screen** | 3-line Shamsi header, Gregorian date, Saturday-first swipeable month grid, Go-to-Today, Jump to Date, red Fridays & holidays, colored reminder dots |
| 🏛️ **Official occasions 1405 & 1406** | Sourced from the **Calendar Center, Institute of Geophysics, University of Tehran** ([`docs/DATA_SOURCES.md`](docs/DATA_SOURCES.md)) — no guessed lunar holidays |
| ⏰ **Reminders & exact alarms** | Categories, repeats (daily, weekly, Shamsi monthly/yearly with day 30/31 clamping), description, location, link, 4 colors, **Snooze 10m** & **Done** actions, auto-reschedule after reboot, update, time/timezone change |
| 📌 **Persistent date notification** | Silent ongoing notification with weekday, Shamsi & Gregorian date, day-number icon, midnight updates, Samsung/Xiaomi battery guide |
| 🔄 **Device calendar sync** | Two-way via `CalendarContract` (no Google API / OAuth), no duplicates |
| 🧩 **Widget & tools** | Jetpack Glance widget, Date Converter, Date Difference, Jump to Date, Age Calculator |
| 💾 **Backup** | Offline JSON backup & restore via Storage Access Framework |

## 🛠️ Tech Stack

- **Language & UI:** Kotlin, Jetpack Compose, Material 3, Jetpack Glance
- **Architecture:** MVVM, Coroutines & StateFlow, DataStore, Room (non-destructive migrations)
- **SDK:** `minSdk = 26` (Android 8.0), `targetSdk = 37`

## 🚀 Build & Test

```bash
./gradlew testDebugUnitTest         # unit tests
./gradlew lintDebug assembleDebug   # lint & debug APK
```

### 🔑 Release signing & GitHub Actions

All releases are signed with one persistent keystore stored **outside** the repository, so updates install over previous versions without wiping data. To enable signed APKs on `vX.Y.Z` tags, add these 4 secrets under **Settings → Secrets and variables → Actions**:

1. `NURA_KEYSTORE_BASE64` — Base64 `.jks` keystore (`base64 -w 0 nura-release.jks`)
2. `NURA_STORE_PASSWORD` — Keystore password
3. `NURA_KEY_ALIAS` — Key alias (`nura_release`)
4. `NURA_KEY_PASSWORD` — Key password

## 📚 Docs

- [CHANGELOG.md](CHANGELOG.md)
- [docs/DATA_SOURCES.md](docs/DATA_SOURCES.md)
- [docs/VAZIRMATN_LICENSE.txt](docs/VAZIRMATN_LICENSE.txt)

<div align="center">

⭐ If you like this project, give it a star!

</div>
