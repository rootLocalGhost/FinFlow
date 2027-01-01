# Changelog

All notable changes to **FinFlow** are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [2.5.0] - 2027-01-01

### Added
- **Multi-Wallet / Accounts & Transfers**: Added Room `v8` `wallets` and `wallet_transfers` tables (`MIGRATION_7_8`, exported `8.json`), `WalletDao`, `DeterministicBudgetMath`, and the new **Wallets & Accounts** screen (Settings → Data & Lock → Wallets & Accounts) with internal transfers that never inflate income or expenses.
- **Indexed Room AI History Tables**: Added `ai_memory_facts`, `ai_chat_messages`, and `ai_pinned_cards` Room tables (`AiHistoryDao`) and wired `AiStateStore` to sync and hydrate directly with Room.
- **Backup v8**: Upgraded `BackupPayload` to `schemaVersion = 8` including `wallets` and `walletTransfers` (backward-compatible with `v6` and `v7`).
- **Automated Integration & Math Tests**: Added `RoomMigrationV7ToV8Test` (Robolectric Room v8 & DAO CRUD test), `DeterministicBudgetMathTest`, and `BackupV8RoundTripTest`.

### Changed
- **Cleaner Default Home Experience**: Defaulted `homeShowSmartAdvisory = false` so **Money Studio** serves as the single focused AI hub on Home (Smart Advisory remains toggleable in Settings → Home & Nav → Dashboard Sections).
- **Modular Refactor**: Extracted `AddBalanceAdjustmentSheet` and `MetricPillarTile` from `DashboardScreen.kt` into `DashboardComponents.kt`.

## [2.2.0] - 2027-01-01

### Added
- **AI Financial Profile & Memory System**: Added a dedicated **AI Profile & Memory** screen (reachable from AI Settings and FinFlow Coach Chat header) to store role, living situation, income stability, fixed obligations, goals, custom AI rules, and confirmation-gated durable memory facts.
- **Accurate Transaction Classification (`FinancialFactClassifier`)**: Separates `RECURRING_INCOME` from `DEBT_RECOVERY`, `ONE_TIME_INFLOW`, `DEBT_REPAYMENT_OUT`, `REFUND`, and `SAVINGS_TRANSFER` across AI read tools so debt repayments are never counted as monthly recurring income.
- **Unified Native Rich Visual Kit**: Added theme-matched native Compose renderers for **Flowcharts**, **Pie/Donut Charts**, **Bar Charts**, **Tables**, **Comparison Cards**, and **Checklists** inside both **Money Studio** and **FinFlow Coach Chat** (supporting fenced `finflow-visual` JSON and `mermaid` flowchart blocks).
- **Persistent AI History (`AiStateStore`)**: Persisted Money Studio notes, pinned plans, pinned insight cards, Smart Advisory insights/history, FinFlow Coach chat transcripts, AI profile, and memory facts in `filesDir/finflow_ai_state.json`.
- **Direct Audio Voice Prompts**: Added reusable AAC/M4A voice recording (`AudioClipRecorder`) to Money Studio that sends raw audio directly to Gemini AI without device speech-to-text.
- **Pinned Studio Cards & Reorderable Home Layout**: Added `HomeSection.PINNED_STUDIO` (default directly below Money Studio), **Open in Studio** flow, delete protection for pinned plans, and hold-and-drag reordering for all 14 Home sections in Settings.
- **Full Backup & Export v7**: Expanded `BackupPayload` (`schemaVersion = 7`) and `LocalAutoBackupManager` companion `.meta.json` snapshots to include all user preferences, expense plans, and full AI state/memory.

### Improved & Fixed
- **Money Studio Polish**: Layered tonal hero-style background distinct from the Hero Balance Card, auto-hiding suggestion chips after AI reply, and dynamic theme-matched chart colors.
- **Smart Advisory & Debts UI**: Fixed narrow headline wrapping in Smart Advisory debt recommendations and polished equal-height **Owed to You** / **You Owe** cards with expressive icon badges and overdue pills.
- **FinFlow Coach Chat UI**: Added a subtle tonal gradient backdrop, **AI Profile & Memory** top bar shortcut, and **Visuals** starter prompt chips.
- **Build & Tooling**: Bumped KSP from `2.3.6` to `2.3.16` to eliminate the Gradle `Configuration.setVisible(boolean)` deprecation warning.

## [2.1.0] - 2027-01-01

### Added
- **Interactive Home Money Studio**: Added a dedicated `MoneyStudioHomeCard` on the Home screen with interactive **Pie**, **Bars** (Planned vs Actual), **Table**, and **Notes** views. Users can reply multiple times on Home to refine generated plans in place.
- **Proactive Money Prompts & Inline Notification Replies**: FinFlow now asks *"What do you want to do with the money?"* after income is logged and *"What have you done with the money?"* on scheduled check-ins. Users can reply directly from the notification shade via `RemoteInput` (`MoneyReplyReceiver`) or inside the Home Money Studio card.
- **Persistent Expense Plans (Room v7)**: Added `expense_plans` and `expense_plan_items` tables (`MIGRATION_6_7` + exported `7.json` schema) with one-tap **Apply to Budgets** and live **Planned vs Actual** tracking.
- **Next-Month Income Projection**: Added `IncomeScheduleCalculator.projectMonthIncome()` for monthly, biweekly, weekly, and custom active income sources.
- **Expanded AI Tool Suite (`FinFlowAiToolRegistry`)**: Added read tools (`get_financial_overview`, `get_spending_history`, `get_next_month_projection`, `get_debts_and_bills`, `get_savings_goals`, `get_categories_and_budgets`, `get_active_expense_plan`), planning tools (`generate_expense_plan`, `update_expense_plan`, `apply_expense_plan`), and write tools (`manage_savings_goal`, `record_refund`, `batch_log_transactions`, `trigger_local_backup`).
- **Privacy-Strict Intent Routing & Zero-Token Fast-Path**: Added `AiIntentRouter` so settings-only commands never read or send financial data. Added `LocalCommandFastPath` to execute deterministic theme, dynamic color, smooth motion, balance, and backup commands locally with **0 AI tokens**.
- **Prompt & Context Caching + Token Telemetry**: Added prefix-stable implicit caching, optional explicit `cachedContents` toggle (`aiExplicitCachingEnabled`), rolling history compaction + pipe-delimited tabular tool outputs (`TokenSavingsFormatter`), live session savings card in **AI Settings**, and `JetBrains Mono` token/cache badges on replies.

## [2.0.0] - 2026-12-29

### Added
- **Signature Lime Theme (Default)**: Added the new Signature Lime theme across **Light**, **Dark**, and **Black** modes with System theme support. Dynamic colors are now off by default and can be enabled in Settings.
- **Bundled Offline-First Fonts**: Added full variable TTF files for `Plus Jakarta Sans`, `Inter`, and `JetBrains Mono` in `app/src/main/res/font/`. Kept `Google Sans Rounded` as the default font and kept `System Default` selectable.
- **Local Automatic Backups**: Added `LocalAutoBackupManager` to save checkpointed SQLite snapshots into app-private storage (`filesDir/auto_backups`) when the app enters the background. Old backups beyond the latest 7 files are deleted automatically. Added a **Local Auto-Backups** section in **Data & Lock** settings with Save Now, confirmed Restore, and Delete controls.
- **In-App Release Changelog**: Updated `WhatsNewBottomSheet` to show release notes for `v2.0.0` and `v1.6.3` inside the app.
- **Single-Command Dependency Check**: Added `scripts/update-deps.ps1` and `scripts/update-deps.sh`.
- **Agent Guides & Memory**: Added `.agents/AGENTS.md` and `.agents/HISTORY.md`.

### Changed
- **Simplified Versioning**: Added a single `AppVersion` block in `app/build.gradle.kts` (`versionName = "2.0.0"`, `versionCode = 201`) so in-place updates from `v1.6.3` succeed cleanly.
- **Splash Screen & Branding**: Renamed `Theme.MyApplication` to `Theme.FinFlow`. Aligned Android 12+ and legacy splash screens, adaptive launcher icons, `assets/finflow_logo.svg`, and the animated `docs/assets/finflow-hero.svg` with the Signature Lime palette and removed version clutter from the hero SVG.
- **Release APK Only**: Disabled bundle metadata in `dependenciesInfo` (`includeInBundle = false`).
- **Font Cleanup**: Replaced unused `space_grotesk.ttf` and `nunito.ttf` with `inter.ttf` and `jetbrains_mono.ttf`.
- **Dependency Cleanup**: Removed 14 unused library and plugin declarations from `gradle/libs.versions.toml` and commented-out dependencies from `app/build.gradle.kts`. Updated `okhttp` from `4.10.0` to `4.12.0`.

### Fixed & Secured
- **Cloud Backup Disabled**: Set `android:allowBackup="false"` in `AndroidManifest.xml` for strict local-only financial data privacy.
- **Keystore Vault Hardening**: Updated `TinkGeminiKeyVault` to clear the encrypted API key only on `GeneralSecurityException` or `IllegalArgumentException` instead of every transient exception.
- **Asset Cleanup**: Removed duplicate `assets/logo.svg`.
- **Package Refactor**: Re-architected package structure to `com.rootlocalghost.finflow` and removed legacy `metadata.json`.

## [1.6.1] - 2026-12-17
- Restored JSON backup compatibility with older releases that saved retired balance-card animation enum values.


## [1.6.0] - 2026-12-10

### Added
- **Refunds & Reimbursements**: Record full or partial refunds directly from any expense detail sheet; refunds offset net expenses without inflating income.
- **Multi-Currency Conversion (FX)**: Log foreign-currency transactions in Quick Entry with customizable exchange rates and persisted original currency/amount metadata.
- **Full-Screen Expressive Calculator**: Added a standalone pull-to-dismiss Calculator sheet accessible from the Dashboard top bar, with copy-to-clipboard and an always-visible Log Expense action.

### Improved & Fixed
- Redesigned the floating navigation bar and docked Quick Log FAB using `MaterialShapes` (`Cookie9Sided`, `Clover4Leaf`, `SoftBurst`, `Cookie6Sided`).
- Renamed `120Hz` display option to **Smooth Motion** across Settings and FinFlow Coach.
- Fixed debt overpayment ledger inflation, added `linkedTransactionId` cleanup on debt/income deletion or reopening, and hardened Room DB migration (`v5 -> v6`).
- Fixed overdraft checks to evaluate the target month's true balance, added mutex race-protection, and synced `FROM_SAVINGS` withdrawals with Savings Goals.
- Included `savingsGoals` and security/AI preferences in JSON backups, guarded duplicate recurring bill logs, fixed `CalculatorEngine` leading unary `-`/`+`, improved `VoiceTransactionParser` amount extraction, and hardened AI tool validation.

## [1.5.0] - 2026-12-09

### Redesigned
- Complete Material 3 Expressive redesign with `MaterialShapes` backgrounds, spatial/effects spring motion physics, and wider spacing.
- Redesigned Balance & Hero Summary cards with pure tonal surfaces and animated `MaterialShapes` silhouettes selectable in Settings (replacing legacy glass/gradient/mesh animations).
- Animated `MaterialShapes` backgrounds on smaller Bento metric cards across Dashboard, Ledger, Income, Debts, Analytics, and Settings.
- Redesigned Onboarding with kinetic `MaterialShapes` stages and removed the static hero image.
- Redesigned FinFlow Coach empty state with an animated emblem and 2×2 Expressive Bento grid, plus a 2-column Bento grid in Settings.
- New lime-green adaptive launcher icon and monochrome themed icon, plus theme-matched animated launch choreography.

### Added
- Native `ExpressiveMarkdownText` renderer for AI responses and Smart Advisory (headings, code blocks with copy, tables, blockquotes, lists, and inline formatting).
- Unified `ExpressiveButton`, `ExpressiveTonalButton`, `ExpressiveOutlinedButton`, `ExpressiveSwitch`, and `ExpressiveDropdownMenu` controls, plus `LinearWavyProgressIndicator`.
- Set `GoogleSansRounded` as the default app font.

## [1.0.0] - 2026-12-04

### Added
- **Material 3 Expressive UI & Kinetic Launch**: Animated adaptive emblem launch screen, expressive motion physics, 8 curated tri-color palettes, 5 palette styles (`Tonal spot`, `Expressive`, `Vibrant`, `Fidelity`, `Monochrome`), custom seed color picker, AMOLED pure black mode, and 5 typographic options (including `Google Sans Flex`, `Space Grotesk`, `Plus Jakarta Sans`, and `Nunito Rounded`).
- **Smart Overview Dashboard**: Swipeable hero Balance Card with 9 animated styles (`Aurora Mesh`, `Prism Wave`, `3D Holo Tilt`, `Kinetic Flow`, `Liquid Waves`, `Plasma Orbs`, `Starfield Glow`, `Geo Pulse`, `Clean Satin`), Safe-to-Spend pulse insights, 3-up quick metric tiles, customizable home sections, and category budget limit alerts.
- **Ledger & Built-in Calculator Quick Entry**: Fast transaction logging for Income, Expense, and Savings with an inline expression calculator, smart voice transaction parsing, calendar timeline view, and transaction splitting.
- **Savings Goals & Overdraft Resolution**: Goal progress tracking with contributions and guided overdraft funding resolution from Savings, Income, or Debts.
- **Recurring Bills, Income Windows & Debts**: Automated recurring bill scheduling, income source cycle tracking, and receivables/payables debt ledger with partial payment logs.
- **Interactive Analytics**: Category distribution donut chart, 6-month cash flow trends, savings rate, and daily spend averages with harmonized category colors.
- **FinFlow Coach (Optional BYOK Gemini AI)**: Bring-your-own-key Gemini assistant stored in an Android Keystore + Google Tink AEAD encrypted vault, supporting receipt photo scanning, PDF/CSV statement import review, voice input, and user-confirmed ledger tool execution.
- **Privacy, Lock & Local Backups**: Biometric app lock, 100% offline Room database, JSON backup export/import, and validated SQLite database export/import.
- **Home Screen Widget & Smart Reminders**: Jetpack Glance Material 3 home screen widget and customizable WorkManager / AlarmManager daily reminder schedules with quiet hours.
