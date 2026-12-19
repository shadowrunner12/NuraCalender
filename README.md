<div align="center">

# 🗓️ تقویم نورا | Nura Calendar

**تقویم هجری شمسی، کاملاً آفلاین، بدون تبلیغات و دوزبانه برای اندروید**

Kotlin • Jetpack Compose • Material 3 • Room • Jetpack Glance

[![Platform](https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white)](#)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.x-7F52FF?logo=kotlin&logoColor=white)](#)
[![Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)](#)
[![Offline](https://img.shields.io/badge/100%25-Offline-0A6D94)](#)
[![Release](https://img.shields.io/github/v/release/shadowrunner12/NuraCalender?color=0A6D94)](https://github.com/shadowrunner12/NuraCalender/releases)

🇮🇷 فارسی &nbsp;|&nbsp; [🇬🇧 English](README.en.md)

</div>

---

## 📸 تصاویر برنامه

<div align="center">
<img src="docs/screenshots/main.jpg" width="30%" alt="صفحه اصلی تقویم" />
<img src="docs/screenshots/reminder.jpg" width="30%" alt="افزودن یادآوری" />
<img src="docs/screenshots/widget.jpg" width="30%" alt="ویجت و اعلان دائمی" />

<sub>صفحه اصلی • افزودن یادآوری (تم تیره) • ویجت و اعلان تاریخ</sub>
</div>

> تصاویر بالا نمونهٔ طراحی (Mockup) هستند و ممکن است با ظاهر دقیق برنامه تفاوت داشته باشند (مثلاً برنامه تاریخ قمری نمایش نمی‌دهد).

<div dir="rtl">

## ✨ امکانات

| | |
|---|---|
| 🔒 **آفلاین و بدون ردیابی** | بدون تبلیغات، آنالیتیکس، Firebase و Google Play Services |
| 🌍 **دوزبانه** | فارسی (پیش‌فرض، RTL کامل، ارقام فارسی، فونت **وزیرمتن**) و انگلیسی؛ پوستهٔ سیستم / روشن / تیره |
| 📅 **صفحهٔ اصلی** | هدر سه‌خطی تاریخ شمسی، تاریخ میلادی، جدول ماه با شروع از شنبه، سوایپ بین ماه‌ها، دکمهٔ «امروز»، پرش به تاریخ، جمعه‌ها و تعطیلات رسمی قرمز، نقطهٔ رنگی یادآوری‌ها |
| 🏛️ **مناسبت‌های رسمی ۱۴۰۵ و ۱۴۰۶** | داده از **مرکز تقویم مؤسسه ژئوفیزیک دانشگاه تهران** ([`docs/DATA_SOURCES.md`](docs/DATA_SOURCES.md)) بدون هیچ تعطیلی قمریِ حدسی |
| ⏰ **یادآوری و آلارم دقیق** | دسته‌بندی، تکرار (روزانه، هفتگی، ماهانه و سالانه شمسی با تطبیق روز ۳۰/۳۱)، توضیحات، مکان، لینک، ۴ رنگ، دکمه‌های **تعویق ۱۰ دقیقه‌ای** و **انجام شد**، زمان‌بندی مجدد پس از ری‌استارت، به‌روزرسانی و تغییر ساعت |
| 📌 **اعلان دائمی تاریخ** | اعلان بی‌صدا با روز هفته، تاریخ شمسی و میلادی، آیکون عدد روز، به‌روزرسانی نیمه‌شب و راهنمای بهینه‌سازی باتری سامسونگ/شیائومی |
| 🔄 **همگام‌سازی با تقویم گوشی** | دوطرفه از طریق `CalendarContract` (بدون API گوگل و OAuth)، بدون رویداد تکراری |
| 🧩 **ویجت و ابزارها** | ویجت Jetpack Glance، تبدیل تاریخ، فاصلهٔ دو تاریخ، پرش به تاریخ و محاسبهٔ سن شمسی |
| 💾 **پشتیبان‌گیری** | خروجی و بازیابی JSON آفلاین با Storage Access Framework |

## 🛠️ مشخصات فنی

- **زبان و رابط:** Kotlin، Jetpack Compose، Material 3، Jetpack Glance
- **معماری:** MVVM، Coroutines / StateFlow، DataStore، Room (مهاجرت‌های غیرمخرب)
- **SDK:** `minSdk = 26` (اندروید ۸٫۰) و `targetSdk = 37`

## 🚀 ساخت و آزمون

```bash
./gradlew testDebugUnitTest         # آزمون‌های واحد
./gradlew lintDebug assembleDebug   # لینت و ساخت APK دیباگ
```

### 🔑 امضای نسخهٔ انتشار و GitHub Actions

همهٔ نسخه‌ها با یک keystore ثابت (خارج از ریپو) امضا می‌شوند تا به‌روزرسانی‌ها روی نسخهٔ قبلی و بدون پاک‌شدن داده نصب شوند. برای ساخت خودکار APK امضاشده روی تگ‌های `vX.Y.Z`، این ۴ Secret را در **Settings → Secrets and variables → Actions** اضافه کنید:

1. `NURA_KEYSTORE_BASE64` — keystore به‌صورت Base64 (`base64 -w 0 nura-release.jks`)
2. `NURA_STORE_PASSWORD` — گذرواژهٔ keystore
3. `NURA_KEY_ALIAS` — نام مستعار کلید (`nura_release`)
4. `NURA_KEY_PASSWORD` — گذرواژهٔ کلید

## 📚 مستندات

- [CHANGELOG.md](CHANGELOG.md) — تاریخچهٔ تغییرات
- [docs/DATA_SOURCES.md](docs/DATA_SOURCES.md) — منابع داده‌های تقویمی
- [docs/VAZIRMATN_LICENSE.txt](docs/VAZIRMATN_LICENSE.txt) — مجوز فونت وزیرمتن

</div>

<div align="center">

⭐ اگر پروژه برایتان مفید بود، ستاره بدهید!

</div>
