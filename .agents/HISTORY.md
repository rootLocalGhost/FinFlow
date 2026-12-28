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
