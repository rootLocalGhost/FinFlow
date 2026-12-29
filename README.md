<div align="center">

<img src="docs/assets/finflow-hero.svg" alt="FinFlow — Material 3 Expressive Personal Finance" width="100%" />

<br /><br />

<p>
  <a href="https://github.com/rootLocalGhost/FinFlow/releases">
    <img src="https://img.shields.io/badge/Version-v2.0.0-B8F229?style=for-the-badge&labelColor=0D110A&logoColor=0D110A" alt="Version v2.0.0" />
  </a>
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/License-PolyForm%20Noncommercial%201.0.0-3B6300?style=for-the-badge&labelColor=0D110A" alt="PolyForm Noncommercial 1.0.0 License" />
  </a>
  <img src="https://img.shields.io/badge/Android-7.0%2B%20(API%2024%E2%80%9336)-5CE07B?style=for-the-badge&labelColor=0D110A" alt="Android API 24-36" />
  <img src="https://img.shields.io/badge/Design-Material%203%20Expressive-C3FF38?style=for-the-badge&labelColor=0D110A" alt="Material 3 Expressive" />
  <img src="https://img.shields.io/badge/Storage-100%25%20Local--First-1E7E34?style=for-the-badge&labelColor=0D110A" alt="100% Local-First" />
</p>

<p>
  <strong>FinFlow</strong> is an offline-first, open-source Android personal finance companion crafted with
  <strong>Jetpack Compose</strong> and <strong>Material 3 Expressive</strong>.<br />
  Track cash flow, budgets, recurring bills, income windows, savings goals, and debts—with zero ads, zero telemetry, and full data ownership.
</p>

<p>
  <a href="#-expressive-feature-suite">Features</a> ·
  <a href="#-material-3-expressive-studio">Design System</a> ·
  <a href="#-privacy--open-source-readiness">Privacy &amp; Permissions</a> ·
  <a href="#-architecture--tech-stack">Architecture</a> ·
  <a href="#-build-from-source">Build Guide</a> ·
  <a href="docs/FEATURES.md">Docs</a>
</p>

</div>

## Screenshots

<div align="center">
  <img src="assets/screenshots/home_screen.png" alt="Arca Main Browser" width="18%" />
  <img src="assets/screenshots/add_finance_screen.png" alt="File Actions Sheet" width="18%" />
  <img src="assets/screenshots/ledger_screen.png" alt="Archive Actions Sheet" width="18%" />
  <img src="assets/screenshots/calculator_screen.png" alt="Android/data via Shizuku" width="18%" />
  <img src="assets/screenshots/settings_screen.png" alt="Root Traversal" width="18%" />
</div>

---

> [!NOTE]
> **100% Functional Offline — Zero Account Required.**
> FinFlow stores your entire financial ledger locally in an on-device Room SQLite database. The optional **FinFlow Coach** (Bring-Your-Own-Key Gemini AI) is strictly opt-in, stores your API key in an Android Keystore + Google Tink encrypted vault, and never requires proprietary Google Play Services.

---

## ✨ Expressive Feature Suite

<table>
  <tr>
    <td width="50%" valign="top">
      <h3>💳 Hero Balance Card &amp; Overview</h3>
      <p>Swipeable monthly overview with an animated hero wallet card, Safe-to-Spend pulse guidance, 3-up quick metric tiles, customizable home sections, and category budget progress alerts.</p>
    </td>
    <td width="50%" valign="top">
      <h3>🧮 Quick Log &amp; Calculator Engine</h3>
      <p>Log Income, Expense, and Savings in seconds with an inline math expression evaluator (<code>120+45×2</code>), voice-parsed entry, category chips, and transaction splitting.</p>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>🎯 Savings Goals &amp; Overdraft Guard</h3>
      <p>Track targeted savings milestones with live progress bars. When spending exceeds available cash, guided overdraft resolution lets you cover deficits cleanly from Savings, Income, or Debts.</p>
    </td>
    <td width="50%" valign="top">
      <h3>📊 Interactive Analytics</h3>
      <p>Explore category spending donut charts, 6-month cash-flow bar &amp; trend comparisons, savings rate, and daily spend averages—harmonized to your active theme.</p>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>🔁 Recurring Bills &amp; Income Windows</h3>
      <p>Schedule recurring bills with optional auto-logging and track expected paydays across Monthly, Biweekly, Weekly, or Custom income cycles.</p>
    </td>
    <td width="50%" valign="top">
      <h3>🤝 Debts &amp; Receivables Ledger</h3>
      <p>Keep clear records of money owed to you and by you, log partial settlements, and review smart payoff timing recommendations.</p>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>🤖 FinFlow Coach (Optional BYOK AI)</h3>
      <p>Opt in with your own Gemini API key for receipt camera/gallery scanning, PDF &amp; CSV statement extraction with review, voice commands, and user-confirmed ledger tool actions.</p>
    </td>
    <td width="50%" valign="top">
      <h3>🧩 Glance Widget &amp; Smart Reminders</h3>
      <p>Check your monthly balance from the Android home screen with a Jetpack Glance Material 3 widget and configure daily reminder schedules with quiet hours.</p>
    </td>
  </tr>
</table>

---

## 🎨 Material 3 Expressive Studio

FinFlow embraces Material 3 Expressive (`MaterialExpressiveTheme`, `MotionScheme.expressive()`) with deep visual personalization:

| Surface / Token | Options Included |
| :--- | :--- |
| **Default & Curated Palettes** | **Signature Lime** (default across Light, Dark, and Black modes), optional Android 12+ Material You Dynamic Color, curated tri-color palettes, and a custom 3-seed hex picker |
| **Palette Styles** | `Tonal spot`, `Expressive`, `Vibrant`, `Fidelity`, `Monochrome` + **Light**, **Dark**, **Black (AMOLED)**, and **System** modes |
| **Offline-First Typography** | `Google Sans Rounded` (default), `Jakarta + Inter + Mono`, `Inter`, `JetBrains Mono`, and `System Default` — all TTF fonts bundled locally in `res/font` |
| **Balance Card Studio** | **9 shader-like Canvas animations** (*Aurora Mesh*, *Prism Wave*, *3D Holo Tilt*, *Kinetic Flow*, *Liquid Waves*, *Plasma Orbs*, *Starfield Glow*, *Geo Pulse*, *Clean Satin*), 6 gradient presets, and angle control |
| **Adaptive Navigation** | Reorder or hide bottom navigation tabs, toggle the floating AI Coach pill (with transparent mode), and customize home dashboard cards |

---

## 🔐 Privacy & Open-Source Readiness

FinFlow is built to meet the strict transparency and reproducibility standards of open-source Android app stores (**Orion Store**, **Obtainium**, and **GitHub Releases**):

- **Zero Trackers, Ads, or Analytics**: No Firebase Analytics, Crashlytics, AdMob, or third-party telemetry SDKs are compiled into the app.
- **No Signing/Dependency Metadata Bloat**: `dependenciesInfo.includeInApk` is explicitly disabled (`false`) in [`app/build.gradle.kts`](app/build.gradle.kts).
- **Hardware-Backed Secret Vault**: Optional Gemini API keys are encrypted locally using **Google Tink (`AES256_GCM`)** and **Android Keystore** via [`TinkGeminiKeyVault`](app/src/main/java/com/example/security/TinkGeminiKeyVault.kt).
- **Biometric Protection & Portable Backups**: Lock the app with Android `BiometricPrompt`, and export/restore your full ledger as **JSON** or **validated SQLite** files anytime.
- **Transparent Permissions**: Every manifest permission maps strictly to an explicit user-facing feature (see [Privacy & Security](docs/PRIVACY_AND_SECURITY.md)).

<details>
<summary><strong>Permission Audit Summary (click to expand)</strong></summary>

| Permission | Purpose | Required? |
| :--- | :--- | :--- |
| `INTERNET` | Used **only** when you configure a personal Gemini API key and send prompts in FinFlow Coach. | Optional (AI feature only) |
| `POST_NOTIFICATIONS` | Delivers budget limit alerts (80%/100%) and user-configured daily check-in reminders (Android 13+). | Optional |
| `RECEIVE_BOOT_COMPLETED` | Re-schedules your configured reminders and recurring bill checks after device reboot. | Automatic if reminders used |
| `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` | Optional user-initiated prompt if OEM battery savers delay scheduled reminders. | Optional |
| `USE_BIOMETRIC` | Enables fingerprint/face lock screen when toggled on in **Data & Lock**. | Optional |
| `RECORD_AUDIO` | Captures voice input for quick transaction parsing or voice notes when you tap the mic button. | Optional |

</details>

---

## 🧱 Architecture & Tech Stack

FinFlow follows a clean **UDF / MVVM** architecture written in 100% Kotlin:

- **UI Layer**: Jetpack Compose (BOM `2025.12.01`), Material 3 Expressive (`1.5.0-alpha11`), Navigation Compose with type-safe Kotlin Serialization routes, Jetpack Glance (`1.1.1`) AppWidget.
- **State & Domain**: `FinFlowViewModel` & `FinFlowChatViewModel`, pure domain calculators (`CalculatorEngine`, `FinancialAdvisoryEngine`, `IncomeScheduleCalculator`, `VoiceTransactionParser`, `SqliteBackupValidator`).
- **Data & Persistence**: Room (`2.7.0`, schema v5 with migrations), Jetpack DataStore Preferences (`1.1.7`), OkHttp (`4.10.0`) for direct BYOK Gemini REST calls.
- **Security & Background**: Google Tink (`1.24.0`), AndroidX Biometric (`1.1.0`), WorkManager (`2.10.0`) + AlarmManager.

> For a full module diagram and data flow breakdown, see [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md).

---

## 🛠️ Build from Source

### Prerequisites
- **JDK 21** (Temurin / OpenJDK 21)
- **Android SDK** (`compileSdk 36`, `minSdk 24`, `targetSdk 36`)
- **Gradle Wrapper** (`9.9.3` — included)

### Commands

```bash
# 1. Clone the repository
git clone https://github.com/rootLocalGhost/FinFlow.git
cd FinFlow

# 2. Run unit & Robolectric tests
./gradlew testDebugUnitTest --stacktrace

# 3. Build a debug APK
./gradlew assembleDebug --stacktrace

# 4. Build a signed release APK (requires keystore environment variables)
./gradlew assembleRelease --stacktrace
```

Release builds output to `app/build/outputs/apk/release/`. See [docs/BUILD_AND_RELEASE.md](docs/BUILD_AND_RELEASE.md) for signing environment variables (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`) and CI/CD release tags.

---

## 📚 Documentation

| Document | Description |
| :--- | :--- |
| [docs/FEATURES.md](docs/FEATURES.md) | Complete walkthrough of every screen, tool, and customization studio |
| [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) | Package structure, database schema, state management, and workers |
| [docs/PRIVACY_AND_SECURITY.md](docs/PRIVACY_AND_SECURITY.md) | Encryption vault, offline guarantees, backups, and full permission audit |
| [docs/BUILD_AND_RELEASE.md](docs/BUILD_AND_RELEASE.md) | Local builds, keystore setup, GitHub Actions workflows, and store metadata |
| [docs/CONTRIBUTING.md](docs/CONTRIBUTING.md) | Contribution guidelines, coding standards, and test verification |
| [CHANGELOG.md](CHANGELOG.md) | Release history starting from `v1.0.0` |
| [SECURITY.md](SECURITY.md) | Responsible vulnerability disclosure policy |

---

<div align="center">

Licensed under the [PolyForm Noncommercial License 1.0.0](LICENSE) · Built with Kotlin &amp; Jetpack Compose

</div>
