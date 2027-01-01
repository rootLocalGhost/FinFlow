# FinFlow Feature Guide

## 1. Overview Dashboard
- **Swipeable Hero Balance Card**: Swipe left or right to switch months seamlessly. Displays net balance, total inflows, and savings rate.
- **Home Money Studio**: Interactive AI planning card on Home with persistent **Pie**, **Bar**, **Table**, and **Notes** views, native rich visuals (**Flowchart**, **Comparison**, **Checklist**), theme-matched colors, and direct **AAC/M4A voice audio** prompts sent straight to Gemini AI.
- **Pinned Studio Cards**: Pin any generated plan or insight outside Money Studio directly onto the Home UI. Reopen pinned items back inside Money Studio anytime with **Open in Studio**. Clearing Money Studio never deletes pinned copies.
- **Safe-to-Spend Pulse**: Calculates daily discretionary headroom using deterministic Kotlin math (`DeterministicBudgetMath` and `FinancialAdvisoryEngine`).
- **2×2 Bento Quick Metrics**: Income, Expense, Savings, and Debts tiles at a glance.
- **Savings Goals Card**: Create targeted savings goals, log incremental contributions, and monitor completion progress.
- **Overdraft Funding Resolution**: When balance dips negative, `OverdraftFundingSheet` guides covering deficits cleanly using Savings, Income adjustments, or Debt records.
- **Customizable & Reorderable Home Sections**: Toggle and **hold-and-drag** reorder all **14 Home sections** from **Settings → Home & Nav → Dashboard Sections** (Smart Advisory defaults to **off** so Money Studio stays uncluttered).

## 2. Multi-Wallet / Accounts & Transfers
- Accessible from **Settings → Data & Lock → Wallets & Accounts**.
- Create multiple wallets (**Cash**, **Bank**, **Mobile Wallet**, **Card**, **Savings Account**) with opening balances and a selectable default wallet.
- Record **internal transfers** between wallets without inflating monthly income or expense totals.

## 3. Quick Entry, FX & Built-In Calculator
- Accessible from the scalloped Quick Log FAB, Quick Action strip, Glance Widget, or notification actions.
- Supports **Expense**, **Income**, and **Savings** entries with inline math evaluation (`+`, `−`, `×`, `÷`), foreign currency conversion (FX), full/partial refunds, and transaction splitting.
- Standalone full-screen **Expressive Calculator** sheet accessible from the Dashboard top bar.

## 4. Ledger & Analytics
- Filterable transaction history with **List** and **Calendar Timeline** view modes and equal-height filter cards.
- Category spending donut chart and 6-month cash-flow trend chart harmonized to the active theme.

## 5. Recurring Bills, Income Windows & Debts
- **Recurring Bills**: Manage monthly subscriptions and bills with optional auto-logging and reminder notifications.
- **Income Sources**: Configure Monthly, Biweekly, Weekly, or Custom pay cycles and project **next month's income** (`IncomeScheduleCalculator.projectMonthIncome()`).
- **Debts & Receivables**: Track *Owed to You* and *You Owe*, record partial settlements, view overdue badges, and review smart payoff timing suggestions.

## 6. FinFlow Coach, AI Profile & Memory (Optional BYOK Gemini AI)
- Requires **your own Gemini API key** stored securely in `TinkGeminiKeyVault`.
- **AI Profile & Memory**: Configure role, living situation, income stability, typical income, fixed obligations, goals, custom AI rules, and confirmation-gated durable memory facts.
- **Accurate Classification (`FinancialFactClassifier`)**: Separates recurring income from debt recoveries, refunds, and one-time inflows so AI advice stays accurate.
- **Native Rich Visual Kit**: Both **Money Studio** and **FinFlow Coach Chat** render theme-matched **Flowcharts**, **Pie/Donut Charts**, **Bar Charts**, **Tables**, **Comparison Cards**, and **Checklists** (supporting fenced `finflow-visual` JSON and `mermaid` flowchart blocks).
- **Context Caching & Fast-Path**: Prefix-stable implicit caching, optional explicit `cachedContents`, zero-token local fast-path commands, and live token/cache badges.
- **Multimodal Attachments**: Capture receipt photos, attach gallery images, record audio clips, or import **PDF / CSV** bank statements for batch review.

## 7. Design System & Personalization
- **Signature Lime Default**: Ships with Signature Lime across **Light**, **Dark**, **Black (AMOLED)**, and **System** modes. Dynamic Color is optional.
- **Offline-First Fonts**: `Google Sans Rounded` (default), `Jakarta + Inter + Mono`, `Inter`, `JetBrains Mono`, and `System Default` bundled in `app/src/main/res/font/`.
- **Balance Card Shapes**: Expressive `MaterialShapes` silhouettes, gradient presets, and angle control.
- **Hold-and-Drag Tab Reorder**: Reorder or hide bottom navigation tabs and toggle the transparent floating Gemini pill.

## 8. Backup & Export (`v8`)
- **Automatic Local Backups**: Checkpointed SQLite snapshots plus companion `.meta.json` (settings + AI state/memory) saved in app-private storage (`filesDir/auto_backups`, latest 7 kept).
- **Full JSON Backup (`v8`)**: Exports and restores all ledger tables, expense plans, wallets & transfers, all `UserPreferences`, and all AI history/profile/memory.
- **Validated SQLite Snapshot**: Export and restore live `.db` files verified by `SqliteBackupValidator`.
