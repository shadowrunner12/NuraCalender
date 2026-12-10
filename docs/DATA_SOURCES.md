# Official Calendar Data Sources (`1405` & `1406`)

Nura (`نورا`) bundles versioned JSON occasion and official holiday files per Shamsi year under `app/src/main/assets/occasions/<year>.json`.

## Verification Policy
- **Zero guessed or extrapolated lunar holidays**: Lunar Hijri holidays shift relative to the Solar Hijri (Shamsi) calendar every year based on astronomical crescent visibility calculations published annually by Iran's official calendar authority.
- Only years officially published and verified against the **Calendar Center of the Institute of Geophysics, University of Tehran** (`مرکز تقویم مؤسسه ژئوفیزیک دانشگاه تهران`) are bundled.
- For years outside `1405` and `1406`, Nura marks weekly Fridays in red and displays an explicit notice that official occasions are only bundled for verified years (`1405`–`1406`) rather than guessing lunar dates.

## Primary Sources

### Shamsi Year 1405 (21 March 2026 – 20 March 2027)
- **Bundled file**: `app/src/main/assets/occasions/1405.json` (`schemaVersion: 1`)
- **Extracting & Regulating Authority**: Council of the Calendar Center, Institute of Geophysics, University of Tehran (`شورای مرکز تقویم مؤسسه ژئوفیزیک دانشگاه تهران`)
- **Occasions Approval Authority**: Public Culture Council of Iran (`مصوب جلسات ۸۱۹، ۸۲۲، ۸۴۰ و ۸۴۱ شورای فرهنگ عمومی کشور و جلسات ۹۰۹، ۹۱۰ و ۹۲۲ شورای عالی انقلاب فرهنگی`)
- **Official PDF**: `https://calendar.ut.ac.ir/documents/2139738/7092644/Calendar-1405.pdf/64228cbb-f4de-dc32-4d2b-57db3c8e322f`
- **Vernal Equinox (تحویل سال ۱۴۰۵)**: Friday 29 Esfand 1404 at `18:15:59` IRST (`2026-03-20`)
- **Length & Leap Status**: Common year (365 days; Esfand has 29 days), 26 official holiday dates.

### Shamsi Year 1406 (21 March 2027 – 19 March 2028)
- **Bundled file**: `app/src/main/assets/occasions/1406.json` (`schemaVersion: 1`)
- **Extracting & Regulating Authority**: Council of the Calendar Center, Institute of Geophysics, University of Tehran (`شورای مرکز تقویم مؤسسه ژئوفیزیک دانشگاه تهران`)
- **Occasions Approval Authority**: Public Culture Council of Iran (`مصوب جلسات ۸۴۴، ۸۴۵، ۸۴۶، ۸۴۸، ۸۵۱ و ۸۵۷ شورای فرهنگ عمومی و جلسات ۹۲۷ و ۹۲۹ شورای عالی انقلاب فرهنگی`)
- **Official PDF**: `https://calendar.ut.ac.ir/documents/2139738/7092644/Calendar-1406-Edited.pdf/5544e23e-f7e7-50f7-4cbf-48ece1c607a2`
- **Vernal Equinox (تحویل سال ۱۴۰۶)**: Saturday 29 Esfand 1405 at `23:54:43` IRST (`2027-03-20`)
- **Length & Leap Status**: Common year (365 days; Esfand has 29 days), 27 official holiday dates.

## Shamsi ↔ Gregorian Leap-Year Reference
Date conversion uses the astronomical Jalali break-year table (`-61` to `3178`) matching the University of Tehran Calendar Center's official leap-year table (`سال‌های عادی و کبیسه هجری شمسی ۱۲۰۶ تا ۱۴۹۸`), accurately handling 5-year leap intervals such as `1403` (`1403-12-30 = 2025-03-20`) and `1408` (`1408-12-30 = 2030-03-20`).
