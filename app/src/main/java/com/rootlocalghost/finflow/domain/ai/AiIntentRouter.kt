package com.rootlocalghost.finflow.domain.ai

/**
 * Defines which tool schemas and data context are attached to a Gemini request.
 * Prevents leaking financial context on settings commands and cuts input tokens.
 */
enum class AiToolScope(val label: String, val includesFinanceContextHeader: Boolean) {
    SETTINGS_ONLY("Settings", includesFinanceContextHeader = false),
    QUICK_LOG("Quick Log", includesFinanceContextHeader = true),
    FINANCE_QUERY("Finance Read", includesFinanceContextHeader = true),
    MONEY_PLANNING("Plan Studio", includesFinanceContextHeader = true),
    FULL("Full Assistant", includesFinanceContextHeader = true)
}

/**
 * Local zero-latency intent router that scopes AI context and tool declarations per turn.
 */
object AiIntentRouter {

    private val settingsKeywords = listOf(
        "dark mode", "light mode", "black mode", "amoled", "system theme", "theme",
        "dynamic color", "material you", "signature lime", "palette", "font",
        "jetbrains", "inter", "jakarta", "google sans", "smooth motion", "refresh rate",
        "120hz", "floating pill", "transparent pill", "harmonize", "reminder", "quiet hours",
        "notification", "settings", "appearance"
    )

    private val financeKeywords = listOf(
        "spend", "spent", "expense", "income", "salary", "earn", "earned", "earning",
        "budget", "debt", "owe", "owed", "bill", "rent", "loan", "save", "saved",
        "saving", "goal", "balance", "money", "wallet", "cash", "transaction", "ledger",
        "category", "refund", "pay", "paid", "bought", "cost", "price", "next month",
        "last month", "history", "plan", "allocate", "allocation", "backup", "snapshot",
        "৳", "$", "€", "£", "₹", "bdt", "usd", "eur", "taka"
    )

    private val planningKeywords = listOf(
        "plan", "allocate", "allocation", "distribute", "split my", "what should i do with",
        "what to do with", "expense plan", "budget plan", "monthly plan", "move ",
        "adjust plan", "update plan", "change plan", "rebalance", "pie chart", "bar chart",
        "table", "savings target", "afford"
    )

    private val queryKeywords = listOf(
        "how much", "show", "list", "review", "analyze", "summary", "report", "compare",
        "previous", "last month", "next month", "history", "overdue", "who owes",
        "what will i earn", "projection", "forecast", "where am i", "why", "check",
        "which debt", "how many", "remaining", "left"
    )

    private val quickLogKeywords = listOf(
        "log ", "add ", "record ", "spent ", "spend ", "paid ", "bought ", "got ",
        "received ", "earned ", "saved ", "refund", "adjust balance", "settle "
    )

    private val numberRegex = Regex("\\d")

    fun route(
        message: String,
        hasAttachments: Boolean = false,
        hasActivePlanContext: Boolean = false,
        isHomeMoneyStudio: Boolean = false
    ): AiToolScope {
        // Attachments (audio, receipt image, PDF/CSV) need full tool access after Gemini inspects media.
        if (hasAttachments) return AiToolScope.FULL

        val lower = message.trim().lowercase()
        if (lower.isEmpty()) return if (isHomeMoneyStudio) AiToolScope.MONEY_PLANNING else AiToolScope.FULL

        val mentionsSettings = settingsKeywords.any { lower.contains(it) }
        val mentionsFinance = financeKeywords.any { lower.contains(it) }
        val hasNumber = numberRegex.containsMatchIn(lower)

        // Strict privacy & token rule: settings-only prompts NEVER include financial data or finance tools.
        if (mentionsSettings && !mentionsFinance) {
            return AiToolScope.SETTINGS_ONLY
        }

        if (isHomeMoneyStudio && (hasActivePlanContext || planningKeywords.any { lower.contains(it) })) {
            return AiToolScope.MONEY_PLANNING
        }

        val mentionsPlanning = planningKeywords.any { lower.contains(it) }
        if (mentionsPlanning) {
            return AiToolScope.MONEY_PLANNING
        }

        val mentionsQuery = queryKeywords.any { lower.contains(it) }
        val mentionsLog = quickLogKeywords.any { lower.contains(it) }

        if (mentionsQuery && !mentionsLog) {
            return AiToolScope.FINANCE_QUERY
        }

        if (mentionsLog && hasNumber && !mentionsSettings) {
            return AiToolScope.QUICK_LOG
        }

        if (mentionsFinance && !mentionsLog) {
            return AiToolScope.FINANCE_QUERY
        }

        return AiToolScope.FULL
    }
}
