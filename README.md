<div align="center">

<img src="docs/assets/finflow-hero.svg" alt="FinFlow — Material 3 Expressive Personal Finance" width="100%" />

<br /><br />

<p>
  <a href="https://github.com/rootLocalGhost/FinFlow/releases">
    <img src="https://img.shields.io/badge/Version-v2.5.0-B8F229?style=for-the-badge&labelColor=0D110A&logoColor=0D110A" alt="Version v2.5.0" />
  </a>
  <a href="LICENSE">
    <img src="https://img.shields.io/badge/License-AGPL--3.0-3B6300?style=for-the-badge&labelColor=0D110A" alt="GNU AGPL-3.0 License" />
  </a>
  <img src="https://img.shields.io/badge/Android-7.0%2B%20(API%2024%E2%80%9336)-5CE07B?style=for-the-badge&labelColor=0D110A" alt="Android API 24-36" />
  <img src="https://img.shields.io/badge/Design-Material%203%20Expressive-C3FF38?style=for-the-badge&labelColor=0D110A" alt="Material 3 Expressive" />
  <img src="https://img.shields.io/badge/Storage-100%25%20Local--First-1E7E34?style=for-the-badge&labelColor=0D110A" alt="100% Local-First" />
</p>

<p>
  <strong>FinFlow</strong> is an offline-first, open-source Android personal finance companion crafted with
  <strong>Jetpack Compose</strong> and <strong>Material 3 Expressive</strong>.<br />
  Track wallets, cash flow, budgets, recurring bills, income windows, savings goals, expense plans, and debts—with zero ads, zero telemetry, and full data ownership.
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
  <img src="assets/screenshots/home_screen.png" alt="FinFlow Home Dashboard" width="18%" />
  <img src="assets/screenshots/add_finance_screen.png" alt="FinFlow Quick Entry Sheet" width="18%" />
  <img src="assets/screenshots/ledger_screen.png" alt="FinFlow Ledger Screen" width="18%" />
  <img src="assets/screenshots/calculator_screen.png" alt="FinFlow Expressive Calculator" width="18%" />
  <img src="assets/screenshots/settings_screen.png" alt="FinFlow Settings Screen" width="18%" />
</div>

---

> [!NOTE]
> **100% Functional Offline — Zero Account Required.**
> FinFlow stores your entire financial ledger locally in an on-device Room SQLite database (`schema v8`). The optional **FinFlow Coach** and **Money Studio** (Bring-Your-Own-Key Gemini AI) are strictly opt-in, store your API key in an Android Keystore + Google Tink encrypted vault, and never require proprietary Google Play Services.

---

## ✨ Expressive Feature Suite

<table>
  <tr>
    <td width="50%" valign="top">
      <h3>💳 Hero Balance Card &amp; Multi-Wallet</h3>
      <p>Swipeable monthly overview with an animated hero wallet card, Safe-to-Spend pulse guidance, 2×2 bento metrics, hold-and-drag reorderable Home sections, and <strong>Wallets &amp; Accounts</strong> (Cash, Bank, Mobile Wallet, Card) with internal transfers that never inflate income or expenses.</p>
    </td>
    <td width="50%" valign="top">
      <h3>✨ Home Money Studio &amp; Rich Visuals</h3>
      <p>Interactive AI workspace on Home with persistent <strong>Pie</strong>, <strong>Bar</strong>, <strong>Table</strong>, <strong>Flowchart</strong>, <strong>Comparison</strong>, and <strong>Checklist</strong> cards—all dynamically theme-matched. Pin generated plans or insights directly to Home, reopen them in Studio anytime, and record direct AAC/M4A voice prompts sent straight to Gemini AI.</p>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>🧠 AI Profile, Memory &amp; Fact Classifier</h3>
      <p>Save your role (Student, Salaried, Freelancer, etc.), living situation, fixed obligations, goals, and approval-gated memory rules. <code>FinancialFactClassifier</code> separates recurring income from debt recoveries, refunds, and one-time inflows so AI recommendations stay grounded in reality.</p>
    </td>
    <td width="50%" valign="top">
      <h3>🧮 Quick Log, FX &amp; Calculator Engine</h3>
      <p>Log Income, Expense, and Savings in seconds with an inline math evaluator (<code>120+45×2</code>), foreign currency conversion (FX), full/partial refunds, voice-parsed entry, category chips, and transaction splitting.</p>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>🎯 Savings Goals &amp; Overdraft Guard</h3>
      <p>Track targeted savings milestones with live progress bars. When spending exceeds available cash, guided overdraft resolution lets you cover deficits cleanly from Savings, Income, or Debts.</p>
    </td>
    <td width="50%" valign="top">
      <h3>📊 Interactive Analytics</h3>
      <p>Explore category spending donut charts, 6-month cash-flow trends, savings rate, and daily spend averages—harmonized to your active theme palette.</p>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>🔁 Recurring Bills &amp; Income Windows</h3>
      <p>Schedule recurring bills with optional auto-logging and project upcoming income across Monthly, Biweekly, Weekly, or Custom pay cycles with next-month projections.</p>
    </td>
    <td width="50%" valign="top">
      <h3>🤝 Debts &amp; Receivables Ledger</h3>
      <p>Keep clear records of money owed to you and by you, log partial settlements, view overdue badges, and review smart payoff timing recommendations.</p>
    </td>
  </tr>
  <tr>
    <td width="50%" valign="top">
      <h3>🤖 FinFlow Coach (Optional BYOK AI)</h3>
      <p>Opt in with your own Gemini API key for receipt camera/gallery scanning, PDF &amp; CSV statement extraction, native rich visual rendering (Flowcharts, Charts, Tables), context caching, zero-token local fast-path commands, and confirmation-gated tool execution.</p>
    </td>
    <td width="50%" valign="top">
      <h3>🧩 Glance Widget &amp; Smart Reminders</h3>
      <p>Check your monthly balance from the Android home screen with a Jetpack Glance Material 3 widget and reply inline to proactive money check-in notifications via <code>RemoteInput</code>.</p>
    </td>
  </tr>
</table>

---

## 🎨 Material 3 Expressive Studio

FinFlow uses `MaterialExpressiveTheme` and `MotionScheme.expressive()` with deep visual personalization:

| Surface / Token | Options Included |
| :--- | :--- |
| **Default & Curated Palettes** | **Signature Lime** (default across Light, Dark, and Black modes), optional Android 12+ Material You Dynamic Color, curated tri-color palettes, and a custom 3-seed hex picker |
| **Modes & Palette Styles** | **Light**, **Dark**, **Black (AMOLED `#000000`)**, and **System** + `Tonal spot`, `Expressive`, `Vibrant`, `Fidelity`, `Monochrome` |
| **Offline-First Typography** | `Google Sans Rounded` (default), `Jakarta + Inter + Mono`, `Inter`, `JetBrains Mono`, and `System Default` — all TTF fonts bundled locally in `app/src/main/res/font/` |
| **Balance Card Studio** | Expressive `MaterialShapes` silhouettes (9-Sided Cookie, Soft Burst, 4-Leaf Clover, Flower, Sunny, Puffy, Gem, 6-Sided Cookie), gradient presets, and angle control |
| **Customizable Home & Nav** | Hold-and-drag reorder and toggle all **14 Home sections** (including **Money Studio** and **Pinned Studio Cards**) and bottom bar tabs, plus transparent floating Gemini pill |

---

## 🔐 Privacy & Open-Source Readiness

FinFlow is built as a local-first, zero-telemetry Android app ready for **Orion Store**, **Obtainium**, and **GitHub Releases**:

- **Zero Trackers, Ads, or Analytics**: No Firebase Analytics, Crashlytics, AdMob, or third-party telemetry SDKs are compiled into the app.
- **Cloud Backup Disabled**: `android:allowBackup="false"` in `AndroidManifest.xml` keeps financial data strictly on-device.
- **Automatic Local Snapshots**: `LocalAutoBackupManager` saves checkpointed SQLite snapshots plus companion `.meta.json` (preferences + AI history/memory) in app-private storage (`filesDir/auto_backups`), keeping the latest 7 backups automatically.
- **Hardware-Backed Secret Vault**: Optional Gemini API keys are encrypted locally using **Google Tink (`AES256_GCM`)** and **Android Keystore** via [`TinkGeminiKeyVault`](app/src/main/java/com/rootlocalghost/finflow/security/TinkGeminiKeyVault.kt).
- **Clean Release APKs**: `dependenciesInfo.includeInApk` and `includeInBundle` are explicitly disabled (`false`) in [`app/build.gradle.kts`](app/build.gradle.kts).
- **Full Portable Backups (`v8`)**: Export and restore categories, transactions, budgets, debts, recurring bills, income sources, expense plans, **wallets & transfers**, **all user settings**, and **AI history/profile/memory** via Android Storage Access Framework JSON or validated SQLite files.

<details>
<summary><strong>Permission Audit Summary (click to expand)</strong></summary>

| Permission | Purpose | Required? |
| :--- | :--- | :--- |
| `INTERNET` | Used **only** when you configure a personal Gemini API key and send prompts in FinFlow Coach or Money Studio. | Optional (AI feature only) |
| `POST_NOTIFICATIONS` | Delivers budget limit alerts (80%/100%) and proactive money check-in reminders (Android 13+). | Optional |
| `RECEIVE_BOOT_COMPLETED` | Re-schedules your configured reminders and recurring bill checks after device reboot. | Automatic if reminders used |
| `REQUEST_IGNORE_BATTERY_OPTIMIZATIONS` | Optional user-initiated prompt if OEM battery savers delay scheduled reminders. | Optional |
| `USE_BIOMETRIC` | Enables fingerprint/face lock screen when toggled on in **Data & Lock**. | Optional |
| `RECORD_AUDIO` | Captures direct audio voice clips sent to Gemini AI or voice quick-log when you tap the mic button. | Optional |

</details>

---

## 🧱 Architecture & Tech Stack

FinFlow follows a clean **UDF / MVVM** architecture written in 100% Kotlin (`com.rootlocalghost.finflow`):

- **UI Layer**: Jetpack Compose (BOM `2025.12.01`), Material 3 Expressive (`1.5.0-alpha11`), Navigation Compose with type-safe Kotlin Serialization routes, Jetpack Glance (`1.1.1`) AppWidget.
- **State & Domain**: `FinFlowViewModel`, `FinFlowChatViewModel`, `MoneyStudioController`, `FinancialFactClassifier`, `DeterministicBudgetMath`, `RichVisualParser`, `AiIntentRouter`, `LocalCommandFastPath`, `TokenSavingsFormatter`, `IncomeScheduleCalculator`, `CalculatorEngine`, `SqliteBackupValidator`.
- **Data & Persistence**: Room (`2.7.0`, schema **v8** with migrations `1→8` and exported schemas), Jetpack DataStore Preferences (`1.1.7`), `AiStateStore` (synced with indexed Room `AiHistoryDao` tables), OkHttp (`4.12.0`).
- **Security & Tooling**: Google Tink (`1.24.0`), AndroidX Biometric (`1.1.0`), WorkManager (`2.10.0`), Kotlin `2.4.21`, KSP `2.3.16`, AGP `9.5.3`.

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

# 3. Build a release APK (FinFlow builds APK only; no AAB)
./gradlew assembleRelease --stacktrace

# 4. Refresh and inspect dependency updates
./scripts/update-deps.sh       # Linux/macOS
.\scripts\update-deps.ps1      # Windows PowerShell
```

Release builds output to `app/build/outputs/apk/release/`. See [docs/BUILD_AND_RELEASE.md](docs/BUILD_AND_RELEASE.md) for signing environment variables (`KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`) and CI/CD release tags.

---

## 📚 Documentation

| Document | Description |
| :--- | :--- |
| [docs/FEATURES.md](docs/FEATURES.md) | Complete walkthrough of every screen, AI studio tool, and customization option |
| [docs/ARCHITECTURE.md](docs/ARCHITECTURE.md) | Package structure, Room v8 schema, state management, and workers |
| [docs/PRIVACY_AND_SECURITY.md](docs/PRIVACY_AND_SECURITY.md) | Encryption vault, offline guarantees, auto-backups, and full permission audit |
| [docs/BUILD_AND_RELEASE.md](docs/BUILD_AND_RELEASE.md) | Local builds, keystore setup, GitHub Actions workflows, and store metadata |
| [docs/CONTRIBUTING.md](docs/CONTRIBUTING.md) | Contribution guidelines, coding standards, and test verification |
| [CHANGELOG.md](CHANGELOG.md) | Release history starting from `v1.0.0` |
| [SECURITY.md](SECURITY.md) | Responsible vulnerability disclosure policy |

---

<div align="center">

Licensed under the [GNU Affero General Public License v3.0 (AGPL-3.0)](LICENSE) · Built with Kotlin &amp; Jetpack Compose

</div>
