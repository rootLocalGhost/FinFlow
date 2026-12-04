# FinFlow Architecture

FinFlow is structured as a single-module Android application (`:app`) using **Kotlin**, **Jetpack Compose**, **Material 3 Expressive**, and a **Unidirectional Data Flow (UDF) MVVM** pattern.

## Package Structure

```text
com.example
├── FinFlowApplication.kt          # Application initialization & WorkManager / notification channels
├── MainActivity.kt                # Edge-to-edge host activity, biometric gate, splash & launch flow
├── data
│   ├── ai/ByokGeminiClient.kt     # Direct OkHttp REST client for user-supplied Gemini API keys
│   ├── local/
│   │   ├── FinFlowDatabase.kt     # Room SQLite database (v5) + schema migrations
│   │   ├── converter/             # Room type converters
│   │   ├── dao/                   # 9 DAOs (transactions, budgets, bills, debts, income, adjustments)
│   │   └── entity/                # Room @Entity definitions
│   ├── preferences/
│   │   └── PreferencesDataStore.kt# Jetpack DataStore for theme, home layout, reminders, goals & AI prefs
│   └── repository/
│       └── FinanceRepository.kt   # Single source of truth coordinating Room, alerts, and JSON/SQLite backups
├── domain
│   ├── model/                     # Immutable domain models, BackupPayload, UserPreferences, enums
│   └── util/                      # Pure Kotlin business logic & calculators
│       ├── CalculatorEngine.kt
│       ├── FinancialAdvisoryEngine.kt
│       ├── Formatters.kt
│       ├── IncomeScheduleCalculator.kt
│       ├── MultimodalMediaHelper.kt
│       ├── SqliteBackupValidator.kt
│       └── VoiceTransactionParser.kt
├── security
│   ├── BiometricHelper.kt         # AndroidX BiometricPrompt wrapper
│   └── TinkGeminiKeyVault.kt      # Android Keystore + Google Tink AEAD encrypted key storage
├── ui
│   ├── FinFlowApp.kt              # Adaptive shell, navigation host, floating pill & modal sheets
│   ├── navigation/                # Type-safe Kotlin Serialization route objects
│   ├── theme/                     # Material 3 Expressive theme, 8 palettes, typography & shapes
│   ├── viewmodel/                 # FinFlowViewModel (ledger, budgets, goals, preferences)
│   ├── components/                # Reusable expressive cards, charts, quick-entry & launch animations
│   └── screens/                   # Feature screens (dashboard, transactions, analytics, bills, income, owed, assistant, settings, onboarding)
├── widget
│   └── FinFlowGlanceWidget.kt     # Jetpack Glance Material 3 home screen widget + receiver
└── worker
    ├── BootCompletedReceiver.kt   # Restores alarms & WorkManager jobs on boot/package replace
    ├── ReminderAlarmReceiver.kt   # Exact/inexact reminder broadcast receiver
    ├── ReminderNotificationHelper.kt
    ├── ReminderScheduler.kt
    └── SmartReminderWorker.kt     # Periodic budget & reminder evaluation
```

## Data Flow

```text
Compose Screens & Sheets
        │  (UI Events)
        ▼
FinFlowViewModel / FinFlowChatViewModel
        │  (Coroutines / StateFlow)
        ▼
FinanceRepository + PreferencesDataStore + TinkGeminiKeyVault
        │
        ├──▶ Room SQLite (FinFlowDatabase v5)
        ├──▶ Jetpack DataStore Preferences
        └──▶ ByokGeminiClient (only on explicit user AI action)
```

## Database & Backup Integrity

- **Room Schema v5**: Stores `transactions`, `categories`, `budgets`, `budget_alert_states`, `recurring_bills`, `income_sources`, `income_source_payments`, `debts`, `debt_payments`, and `balance_adjustments`.
- **Portable Backups**:
  - **JSON Backup (`BackupPayload`)**: Serializes preferences metadata and ledger tables with `kotlinx.serialization`.
  - **SQLite Backup**: Exports the live database safely and validates imported `.sqlite` files via `SqliteBackupValidator` before replacing local storage.

## Theming System (`ui/theme`)

`FinFlowTheme` wraps `MaterialExpressiveTheme` with `MotionScheme.expressive()` and resolves:
1. **Color Source**: Dynamic Color (Android 12+), Custom 3-seed palette, or one of 8 built-in `AccentPalette` presets.
2. **Palette Style**: `TONAL_SPOT`, `EXPRESSIVE`, `VIBRANT`, `FIDELITY`, or `MONOCHROME`.
3. **Accessibility Guardrails**: `ensureAccessibleContrast()` enforces readable contrast ratios across surfaces, plus optional AMOLED pure black surfaces and `harmonizedFinanceColors()`.
4. **Typography**: 5 selectable font styles (`Google Sans Flex`, `Space Grotesk`, `Plus Jakarta Sans`, `Nunito Rounded`, `System Default`) with configurable weight offset and emphasized display styles.
