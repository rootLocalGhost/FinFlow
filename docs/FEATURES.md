# FinFlow Feature Guide

## 1. Overview Dashboard
- **Swipeable Hero Balance Card**: Swipe left or right to switch months seamlessly. Displays net balance, total inflows, and savings rate.
- **Safe-to-Spend Pulse**: Calculates discretionary headroom after accounting for active budget commitments and reserves (`FinancialAdvisoryEngine`).
- **3-Up Quick Metrics**: At-a-glance Income, Expense, and Savings tiles.
- **Savings Goals Card**: Create targeted savings goals, log incremental contributions, and monitor completion progress.
- **Overdraft Funding Resolution**: When balance dips negative, `OverdraftFundingSheet` guides covering deficits cleanly using Savings, Income adjustments, or Debt records.
- **Customizable Home Sections**: Show or hide individual cards from **Settings → Navigation & Home** (`All Cards` or `Minimal Focus` presets).

## 2. Quick Entry & Built-In Calculator
- Accessible from the primary FAB, Balance Card, Glance Widget, or notification actions.
- Supports **Expense**, **Income**, and **Savings** entry types with category selection and custom notes.
- **Calculator Engine**: Type or tap arithmetic expressions (`+`, `−`, `×`, `÷`) directly in the amount pad; FinFlow evaluates precedence in real time.
- **Voice Quick Parse**: Tap the microphone to dictate transactions (parsed locally by `VoiceTransactionParser` or via Gemini when configured).

## 3. Ledger & Split Transactions
- Filterable transaction history with **List** and **Calendar Timeline** view modes.
- Tap any entry to inspect details or split a single transaction across multiple categories/amounts (`TransactionDetailSplitSheet`).

## 4. Analytics & Insights
- **Spending Distribution**: Interactive category donut chart with harmonized or category-native accents.
- **6-Month Cash Flow**: Visualizes income, expense, and savings trends across the last six months.
- **Key Ratios**: Savings rate and daily average spending indicators.

## 5. Recurring Bills, Income Windows & Debts
- **Recurring Bills**: Manage monthly subscriptions and bills with optional auto-logging and reminder notifications.
- **Income Sources**: Configure Monthly, Biweekly, Weekly, or Custom pay cycles (`IncomeScheduleCalculator`) and log received payments.
- **Debts & Receivables**: Track both *Owed by Others* and *Owed to Others*, record partial repayments, and view payoff timing suggestions.

## 6. FinFlow Coach (Optional BYOK Gemini AI)
- Requires **your own Gemini API key** configured in **Settings → Gemini AI**.
- **Searchable Model Selector**: Defaults to `gemini-flash-lite-latest`, with live model list refresh and support for `gemini-2.5-flash` and `gemini-2.5-pro`.
- **Multimodal Attachments**: Capture receipt photos, attach gallery images, record audio clips, or import **PDF / CSV** bank statements for batch review before committing to the ledger.
- **Safe Tool Execution**: Supports creating/updating/deleting transactions, budgets, bills, income sources, and debts—with explicit confirmation cards unless Auto-Execute Tools is enabled.

## 7. Balance Card Studio & Appearance
- **9 Card Animations**: `Clean Satin`, `Aurora Mesh`, `Prism Wave`, `3D Holo Tilt`, `Kinetic Flow`, `Liquid Waves`, `Plasma Orbs`, `Starfield Glow`, and `Geo Pulse`.
- **6 Gradient Presets** with custom 3-stop colors and adjustable gradient angle.
- **8 Accent Palettes**, **5 Palette Styles**, **AMOLED Black**, **5 Font Styles**, and high-refresh-rate unlock toggle.
