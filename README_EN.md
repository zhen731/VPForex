<div align="center">

# 💱 VPForex

**High-performance Native Android Forex Converter · Home Screen Widget · Scientific Calculator · Base Converter**

[中文](README.md) | **English**

[![Platform](https://img.shields.io/badge/Platform-Android%207.0%2B-3DDC84?style=flat-square&logo=android&logoColor=white)](https://developer.android.com/)
[![Kotlin](https://img.shields.io/badge/Kotlin-1.9.24-7F52FF?style=flat-square&logo=kotlin&logoColor=white)](https://kotlinlang.org/)
[![UI](https://img.shields.io/badge/UI-Jetpack%20Compose%20%7C%20Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)](https://developer.android.com/jetpack/compose)
[![CI](https://img.shields.io/github/actions/workflow/status/zhen731/VPForex/android-ci.yml?style=flat-square&label=Build)](https://github.com/zhen731/VPForex/actions)
[![License: MIT](https://img.shields.io/badge/License-MIT-blue.svg?style=flat-square)](LICENSE)

</div>

---

## ✨ Key Features

| Module | Highlights |
| :--- | :--- |
| **💱 Live Forex Converter** | Real-time conversion across major world currencies with flags, localized names, one-tap base currency swap, and instant offline snapshot caching |
| **📈 Native Trend Chart** | Pure Jetpack Compose `Canvas` chart supporting `1D / 3D / 1W / 3W / 1M / 1Y / MAX` ranges, percentage change badges, and **interactive touch scrubbing** |
| **🧩 Resizable Home Screen Widget** | **Freely resizable** (`2×2`, `4×1`, `4×2`, `4×4`, etc.) with a **scrollable multi-currency grid** (unlimited currencies), one-tap refresh `↻`, quick add `+`, and in-app pin-to-home-screen |
| **🔢 Scientific Calculator** | Pure Kotlin recursive-descent parser (`+ - × ÷ ^ √ sin cos tan π %`) with live result preview, haptic feedback, and persistent calculation history |
| **💻 Base Converter** | Arbitrary-precision `BigInteger` conversion across `DEC / HEX / BIN / OCT` with real-time sync and one-tap copy |
| **🎨 Material 3 Design** | Edge-to-Edge display with automatic Light & Dark theme support across both the app and the home screen widget |

---

## 🏗️ Architecture & Tech Stack

- **UI**: Jetpack Compose + Material 3 + custom `Canvas` trend chart — zero `WebView` overhead, zero third-party chart libraries, ultra-fast cold start.
- **Networking & Storage**: Kotlin Coroutines + lightweight `HttpURLConnection` + `SharedPreferences` caching.
- **App Widget**: `AppWidgetProvider` + `RemoteViewsService` (scrollable 2-column `GridView`) + `AppWidgetManager.requestPinAppWidget`.
- **Historical Data Backend**: Built-in Cloudflare Worker edge proxy ([backend/worker.js](backend/worker.js)) with automatic fallback to the Frankfurter API.

---

## 📂 Project Structure

```text
VPForex/
├── app/
│   └── src/
│       ├── main/
│       │   ├── java/com/vpforex/app/
│       │   │   ├── MainActivity.kt                  # Edge-to-Edge host & bottom navigation
│       │   │   ├── data/
│       │   │   │   ├── CurrencyMeta.kt              # Currency metadata (flags, symbols, names)
│       │   │   │   ├── ForexRepository.kt           # Live rates, trend history & local cache
│       │   │   │   └── CalcHistoryStore.kt          # Persistent calculator history
│       │   │   ├── domain/
│       │   │   │   ├── ExpressionEvaluator.kt       # Recursive-descent scientific expression parser
│       │   │   │   └── BaseConverter.kt             # Arbitrary-precision BigInteger base converter
│       │   │   ├── ui/
│       │   │   │   ├── forex/                       # Forex screen & native Canvas trend chart
│       │   │   │   ├── calculator/                  # Scientific calculator screen
│       │   │   │   ├── base/                        # Base converter screen
│       │   │   │   └── theme/                       # Material 3 Light/Dark color schemes
│       │   │   └── widget/
│       │   │       ├── ForexWidgetProvider.kt       # AppWidget provider & pin-to-home helper
│       │   │       └── ForexWidgetService.kt        # Scrollable multi-currency RemoteViewsService
│       │   └── res/                                 # Widget layouts, Light/Dark colors & XML config
│       └── test/                                    # Unit tests for core domain logic
├── backend/
│   └── worker.js                                    # Cloudflare Worker for historical forex rates
└── .github/workflows/
    └── android-ci.yml                               # GitHub Actions CI for unit tests & APK builds
```

---

## 🚀 Getting Started

### Prerequisites
- Android Studio Iguana+ / JDK 17+
- Android SDK 34 (Min SDK 24 / Android 7.0+)

### Build & Install

```bash
# Clone the repository
git clone https://github.com/zhen731/VPForex.git
cd VPForex

# Run unit tests and build the Debug APK
./gradlew testDebugUnitTest assembleDebug

# Install onto a connected device via ADB
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### Adding the Home Screen Widget
1. Install and open **VPForex**.
2. Tap the **Add to Home Screen** icon in the top-right corner of the Forex tab to pin the widget directly, or long-press your home screen → Widgets → **VPForex**.
3. Long-press the widget to freely resize it, or tap `+` on the widget header to add more currencies.

---

## 📄 License

This project is licensed under the [MIT License](LICENSE).
