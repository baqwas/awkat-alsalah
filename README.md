# 🕌 Awkat Alsalah (أوقات الصلاة)

[![Android CI](https://github.com/baqwas/awkat-alsalah/actions/workflows/android-ci.yml/badge.svg?branch=android)](https://github.com/baqwas/awkat-alsalah/actions/workflows/android-ci.yml)
[![Tests](https://raw.githubusercontent.com/baqwas/awkat-alsalah/android/badges/test-status.svg)](https://github.com/baqwas/awkat-alsalah/actions/workflows/android-ci.yml)
[![License: MIT](https://img.shields.io/badge/License-MIT-yellow.svg)](https://opensource.org/licenses/MIT)
[![Copyright](https://img.shields.io/badge/Copyright-2026%20ParkCircus%20Productions-blue?style=flat-square)](#license-and-copyright) 

[![Min API](https://img.shields.io/badge/API-24%2B-brightgreen.svg?style=flat&logo=android)](https://android-arsenal.com/api?level=24)
[![Target API](https://img.shields.io/badge/Target%20API-35-blue.svg?style=flat&logo=android)](https://developer.android.com/about/versions/15)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0%2B-purple.svg?style=flat&logo=kotlin)](https://kotlinlang.org/)
[![Android Studio](https://img.shields.io/badge/Android%20Studio-Ladybug%20%7C%202024.2%2B-blue.svg?style=flat&logo=androidstudio)](https://developer.android.com/studio)

[![GitHub issues](https://img.shields.io/github/issues/baqwas/awkat-alsalah?logo=github)](https://github.com/baqwas/awkat-alsalah/issues)
[![PRs Welcome](https://img.shields.io/badge/PRs-welcome-brightgreen.svg)](CONTRIBUTING.md)

**Awkat Alsalah** is a high-precision, astronomical Islamic prayer calculation and astronomical visualization suite built natively for Android using **Jetpack Compose**, **Kotlin Coroutines / StateFlow**, and **NOAA/Meeus Solar Ephemeris Algorithms**.

Designed with a simple, low-strain dark tactical aesthetic, the application provides millisecond-precise NTP network synchronization, global geolocation with interactive OpenStreetMap, 10 calculation standards, dual Gregorian-Hijri lunar dates, real-time prayer window progress bars, and sensor-fused Qibla trigonometry.

---

## 🌟 Features

### 🌌 High-Precision Astronomical Calculations
- **6 Tabulated Daily Events:** Fajr, Sunrise (Shuruq), Dhuhr, Asr, Maghrib, and Isha.
- **10 International Calculation Conventions:**
    1. Muslim World League (MWL)
    2. Islamic Society of North America (ISNA)
    3. Egyptian General Authority of Survey
    4. University of Islamic Sciences, Karachi
    5. Umm al-Qura University, Makkah (90-min Isha interval)
    6. Dubai / UAE Awqaf
    7. Qatar Ministry of Awqaf (90-min Isha interval)
    8. Kuwait Ministry of Awqaf
    9. MUIS (Majlis Ugama Islam Singapura)
    10. Diyanet İşleri Başkanlığı (Turkey)
- **Juristic Madhab Selection:** Standard (Shafi, Maliki, Hanbali - 1x shadow) and Hanafi (2x shadow).
- **High-Latitude Sun Angle Rules:** Angle-Based, Middle of the Night (1/2 Night), and One-Seventh Night rules for polar/extreme latitudes.

### ⏱ Ergonomic Live Dashboard & Rollover Engine
- **Upcoming Obligatory Timer:** Live second-by-second countdown with automatic midnight rollover to tomorrow's Fajr.
- **Real-Time Prayer Window Progress:** Instant visual progress bars displaying exact percentage elapsed and time remaining for the active prayer window.
- **NTP Live Clock Synchronization:** Real-time round-trip time (RTT) latency tracking and millisecond-accurate epoch adjustment.

### 🗺 Interactive OpenStreetMap & City Geocoding
- **Touch-to-Locate OpenStreetMap:** Drag-and-drop or tap anywhere on the map to position the custom Mosque Dome pin.
- **City Search & Geocoding:** Search cities, regions, or monuments worldwide with auto-suggested matches.
- **Automatic Reverse Geocoding:** Resolves exact coordinates to readable locality names via Nominatim and Android Geocoder.
- **Persistent Session Storage:** Selected coordinates and active conventions automatically persist across app launches.

### 🧭 Precision Qibla Compass & Lunar Engine
- **Sensor-Fused Qibla Compass:** Magnetometer and accelerometer fusion with Great-Circle bearing trigonometry pointing toward the Kaaba in Makkah.
- **Dual Calendar Engine:** Simultaneous Gregorian and calculated Hijri calendar dates.
- **Astronomical Moon Phase Engine:** Precise lunar phase name, percentage illumination, and lunar age.

---

## 🛠 Tech Stack & Architecture

- **Language:** Kotlin 2.0+
- **UI Toolkit:** Jetpack Compose (Material 3 with custom high-contrast dark theme)
- **State Management:** Android ViewModel, Kotlin Coroutines, and reactive `StateFlow`
- **Mapping & Geolocation:** Leaflet.js / OpenStreetMap embedded via two-way Android-JS bridge with native Android Geocoder fallback
- **Ephemeris Engine:** Pure Kotlin NOAA Solar Ephemeris & Jean Meeus Astronomical Algorithms
- **Alarm & Notification Management:** Android Exact Alarm Scheduler with BroadcastReceivers for background Adhan alerts
- **Target Platform:** Minimum SDK 24 (Android 7.0) • Target SDK 35 (Android 15)

---

## 🚀 Getting Started

### Prerequisites
- **Android Studio:** Ladybug (2024.2.1) or newer
- **JDK:** Java 17
- **Android SDK:** API Level 35

### Installation & Build

1. **Clone the repository:**
   ```bash
   git clone -b android https://github.com/baqwas/awkat-alsalah.git
   cd awkat-alsalah
   ```

## License and Copyright

Copyright © 2026 **ParkCircus Productions**. All Rights Reserved.

This project is licensed under the **MIT License** - see the [LICENSE](LICENSE) file for complete details.