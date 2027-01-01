# FinFlow Architecture

FinFlow is a single-module Android application (`:app`) built with **Kotlin**, **Jetpack Compose**, **Material 3 Expressive**, and **Unidirectional Data Flow (UDF) MVVM**.

## Package Structure

```text
com.rootlocalghost.finflow
├── FinFlowApplication.kt          # Application initialization, WorkManager & notification channels
├── MainActivity.kt                # Edge-to-edge host activity, biometric gate & splash flow
├── data
│   ├── ai/ByokGeminiClient.kt     # Direct OkHttp REST client with caching & token telemetry
│   ├── local/
│   │   ├── FinFlowDatabase.kt     # Room SQLite database (v8) + migrations 1→8
│   │   ├── AiStateStore.kt        # Sync bridge for AI profile, memory, notes, pinned & chat history
│   │   ├── LocalAutoBackupManager.kt # App-private SQLite + .meta.json snapshots (max 7)
│   │   ├── converter/             # Room type converters
│   │   ├── dao/                   # 12 DAOs (transactions, budgets, bills, debts, income, adjustments, expense plans, wallets, AI history)
│   │   └── entity/                # Room @Entity definitions
│   ├── preferences/
│   │   └── PreferencesDataStore.kt# Jetpack DataStore for theme, Home order/visibility, reminders & AI prefs
│   └── repository/
│       └── FinanceRepository.kt   # Single source of truth for Room, alerts, wallets & v8 JSON/SQLite backups
├── domain
│   ├── ai/                        # AiIntentRouter, LocalCommandFastPath, TokenSavingsFormatter, FinFlowAiToolRegistry, FinancialFactClassifier, RichVisualParser
│   ├── model/                     # Immutable domain models, BackupPayload (v8), AiProfileModels, RichAiVisual, WalletModels, UserPreferences
│   └── util/                      # Pure Kotlin calculators (DeterministicBudgetMath, CalculatorEngine, FinancialAdvisoryEngine, IncomeScheduleCalculator, Formatters, SqliteBackupValidator, VoiceTransactionParser, MultimodalMediaHelper)
├── security
│   ├── BiometricHelper.kt         # AndroidX BiometricPrompt wrapper
│   └── TinkGeminiKeyVault.kt      # Android Keystore + Google Tink AES256_GCM key vault
├── ui
│   ├── FinFlowApp.kt              # Adaptive shell, navigation host, floating pill & modal sheets
│   ├── navigation/                # Type-safe Kotlin Serialization route objects
│   ├── theme/                     # Material 3 Expressive theme, Signature Lime, modes, typography & shapes
│   ├── viewmodel/                 # FinFlowViewModel & MoneyStudioController
│   ├── components/                # MoneyStudioHomeCard, RichAiVisualRenderer, AudioClipRecorder, ExpressiveMarkdownText, charts & controls
│   └── screens/                   # dashboard (+ DashboardComponents), transactions, analytics, bills, income, owed, wallets, assistant, settings (+ AiProfileMemoryScreen), onboarding
├── widget
│   └── FinFlowGlanceWidget.kt     # Jetpack Glance Material 3 home screen widget
└── worker
    ├── BootCompletedReceiver.kt   # Restores alarms & WorkManager jobs on boot
    ├── MoneyReplyReceiver.kt      # RemoteInput inline notification reply handler
    ├── ReminderAlarmReceiver.kt
    ├── ReminderNotificationHelper.kt
    ├── ReminderScheduler.kt
    └── SmartReminderWorker.kt
```

## Database Schema (Room v8)

- **Core Finance**: `transactions`, `categories`, `budgets`, `budget_alert_states`, `recurring_bills`, `income_sources`, `income_source_payments`, `debts`, `debt_payments`, `balance_adjustments`.
- **Planning & Wallets**: `expense_plans`, `expense_plan_items`, `wallets`, `wallet_transfers`.
- **Indexed AI History**: `ai_memory_facts`, `ai_chat_messages`, `ai_pinned_cards`.
- Exported schemas are tracked in `app/schemas/com.rootlocalghost.finflow.data.local.FinFlowDatabase/` (`6.json`, `7.json`, `8.json`).

## Backup & Export Integrity (`v8`)

- **Portable JSON (`BackupPayload v8`)**: Serializes all ledger tables, expense plans, wallets & transfers, all `UserPreferences`, and full `PersistedAiState` (backward-compatible with legacy `v6` and `v7` JSON files).
- **Automatic Local Snapshots**: `LocalAutoBackupManager` stores checkpointed `.db` files with companion `.meta.json` files inside `filesDir/auto_backups` and prunes snapshots beyond `MAX_BACKUPS_TO_KEEP = 7`.
- **SQLite Snapshot**: Validates headers and required tables via `SqliteBackupValidator` before replacing local storage.

## Theming & Typography (`ui/theme`)

`FinFlowTheme` wraps `MaterialExpressiveTheme` with `MotionScheme.expressive()`:
- **Default Theme**: Signature Lime (`AccentPalette.SIGNATURE_LIME`), `useDynamicColor = false`.
- **Modes**: `Light`, `Dark`, `Black` (AMOLED `#000000`), and `System`.
- **Offline Bundled Fonts** (`app/src/main/res/font/`): `google_sans_rounded.ttf` (default), `plus_jakarta_sans.ttf`, `inter.ttf`, `jetbrains_mono.ttf`, plus `SYSTEM_DEFAULT`.

## License

FinFlow is licensed under the **GNU Affero General Public License v3.0 (AGPL-3.0)**. See [LICENSE](../LICENSE).
