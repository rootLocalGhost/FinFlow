# Changelog

All notable changes to **FinFlow** are documented in this file.

The format is based on [Keep a Changelog](https://keepachangelog.com/en/1.1.0/), and this project adheres to [Semantic Versioning](https://semver.org/spec/v2.0.0.html).

## [2.0.0] - 2026-12-18

### Added / Refactored
- **Version 2.0.0 Release**: Re-architected package structure to `com.rootlocalghost.finflow`.
- **Branding & Assets**: Added proper PNG and SVG logo files (`logo.svg`, `logo.png`, `finflow_logo.svg`, `finflow_logo.png`) in the root `assets/` folder.
- **Cleanup**: Removed legacy AI Studio export metadata (`metadata.json`).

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
