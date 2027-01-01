# Agent Work History

## 2026-12-29 — FinFlow v2.0.0 Production Polish
- Audited codebase, build files, theme, fonts, assets, and security posture.
- Cleaned `gradle/libs.versions.toml` (removed 14 unused dependencies/plugins, bumped `okhttp` to `4.12.0`).
- Added single-source `AppVersion` block in `app/build.gradle.kts` (`versionName = "2.0.0"`, `versionCode = 201`) and disabled AAB bundle metadata.
- Added `scripts/update-deps.ps1` and `scripts/update-deps.sh` for one-command dependency checks.
- Bundled full variable TTF files for `Plus Jakarta Sans`, `Inter`, and `JetBrains Mono` locally in `app/src/main/res/font/`; kept `google_sans_rounded.ttf` as default; removed `space_grotesk.ttf` and `nunito.ttf`.
- Implemented Signature Lime default theme across Light, Dark, and Black modes with dynamic colors off by default.
- Updated splash screen colors, renamed `Theme.MyApplication` to `Theme.FinFlow`, refreshed adaptive launcher icons and `assets/finflow_logo.svg`, and redesigned animated `docs/assets/finflow-hero.svg` without version clutter.
- Disabled cloud backup (`android:allowBackup="false"`) and added `LocalAutoBackupManager` for automatic local SQLite snapshots on app backgrounding (keeps latest 7 backups).
- Hardened `TinkGeminiKeyVault` to avoid deleting keys on transient exceptions.
- Updated `WhatsNewBottomSheet` with structured `v2.0.0` and `v1.6.3` in-app changelog cards.
- Updated `CHANGELOG.md`, `README.md`, and created `.agents/AGENTS.md` + `.agents/HISTORY.md`.
- Kept `TinkGeminiKeyVault` for local Gemini API key encryption and locked down `backup_rules.xml` / `data_extraction_rules.xml` to block all cloud and device-transfer domains.
- Added **Local Auto-Backups** management UI inside **Data & Lock** settings (`N/7` pill, Save Now, confirmed Restore, Delete).
- Added `restoreSqliteBackupFromFile()` in `FinanceRepository` and ViewModel actions for local snapshot management.
- Enabled Room schema export (`exportSchema = true`, exported `6.json`) and removed duplicate `assets/logo.png`.
- Fixed unnecessary `!!` compiler warnings in `ExpressiveCalculatorSheet.kt` and `FinFlowChatViewModel.kt`.
- Added Robolectric unit tests in `LocalAutoBackupTest.kt` (27/27 tests pass).

## 2026-12-31 — Money Studio, Proactive Check-Ins, Expanded Tools & Caching
- Added Room `v6 -> v7` migration (`expense_plans`, `expense_plan_items`, `ExpensePlanDao`, exported `7.json`).
- Added `projectMonthIncome()` in `IncomeScheduleCalculator.kt` for next-month income projections.
- Added `AiIntentRouter`, `LocalCommandFastPath` (0 tokens, <10 ms), and `TokenSavingsFormatter` (tabular outputs + history compaction).
- Upgraded `ByokGeminiClient` with prefix-stable implicit caching, optional explicit `cachedContents`, and `usageMetadata` telemetry.
- Added `FinFlowAiToolRegistry` with expanded read, planning, savings goal, refund, batch-log, and local-backup tools.
- Added interactive `MoneyStudioHomeCard` (Pie, Bars, Table, Notes + multi-turn replies) and `MoneyStudioController` on Home.
- Added `MoneyReplyReceiver` (`RemoteInput`) and allocation/check-in notifications triggered after income and on reminders.
- Added Smart AI & Caching controls + live Session Token Savings card in `AiSettingsScreen` and token/cache badges in `AssistantScreen`.
- Added 5 unit test suites (`39/39` total passing tests); release APK builds cleanly (5.62 MB, 0 compiler warnings).
- Bumped version to `v2.1.0` (`versionCode = 210`) as a SemVer MINOR release (4,691+ lines added across 32+ source/test files, Room `v6 -> v7`, zero breaking changes) and updated `CHANGELOG.md`, `README.md`, and `WhatsNewSheet.kt`.
- Scheduled commit dates on `2027-01-01` (`+06:00`).
