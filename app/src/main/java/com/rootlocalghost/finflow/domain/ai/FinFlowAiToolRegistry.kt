package com.rootlocalghost.finflow.domain.ai

import android.content.Context
import com.rootlocalghost.finflow.data.local.AiStateStore
import com.rootlocalghost.finflow.data.local.LocalAutoBackupManager
import com.rootlocalghost.finflow.data.preferences.PreferencesDataStore
import com.rootlocalghost.finflow.data.repository.FinanceRepository
import com.rootlocalghost.finflow.domain.model.Category
import com.rootlocalghost.finflow.domain.model.DebtDirection
import com.rootlocalghost.finflow.domain.model.ExpensePlan
import com.rootlocalghost.finflow.domain.model.ExpensePlanItem
import com.rootlocalghost.finflow.domain.model.PlanBucket
import com.rootlocalghost.finflow.domain.model.PlanVisualMode
import com.rootlocalghost.finflow.domain.model.SavingsGoal
import com.rootlocalghost.finflow.domain.model.Transaction
import com.rootlocalghost.finflow.domain.model.TransactionType
import com.rootlocalghost.finflow.domain.util.Formatters
import com.rootlocalghost.finflow.domain.util.IncomeScheduleCalculator
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.longOrNull
import kotlinx.serialization.json.put
import java.util.Calendar
import java.util.Locale

/**
 * Provides prefix-stable, scope-filtered tool schemas and executes new read,
 * planning, goal, refund, batch-log, and local-backup tools for FinFlow AI.
 */
object FinFlowAiToolRegistry {

    val expandedReadTools: Set<String> = setOf(
        "get_financial_overview",
        "get_spending_history",
        "get_next_month_projection",
        "get_debts_and_bills",
        "get_savings_goals",
        "get_categories_and_budgets",
        "get_active_expense_plan",
        "list_transactions"
    )

    val expandedWriteToolsRequiringConfirmation: Set<String> = setOf(
        "apply_expense_plan",
        "manage_savings_goal",
        "record_refund",
        "batch_log_transactions",
        "trigger_local_backup",
        "save_user_memory_fact",
        "delete_user_memory_fact"
    )

    private const val FINANCIAL_ACCURACY_RULE =
        "CRITICAL Accuracy Rule: NEVER confuse DebtRecovery (repayment of money someone owed the user), " +
            "OneTimeInflow (gifts, bonuses, resales), Refunds, or BalanceAdjustments with predictable recurring monthly income. " +
            "Always base monthly earning/saving/spending advice strictly on RecurringIncome and scheduled IncomeSources, " +
            "and always respect the user's [User Financial Profile & Approved Memory] context."

    private const val RICH_VISUAL_RULE =
        "Rich Visuals: When helpful, include a native visual block using fenced ```finflow-visual JSON. Supported types: " +
            "{\"type\":\"flowchart\",\"title\":\"...\",\"steps\":[{\"title\":\"...\",\"subtitle\":\"...\",\"badge\":\"...\"}]}, " +
            "{\"type\":\"pie\",\"title\":\"...\",\"unitPrefix\":\"৳\",\"slices\":[{\"label\":\"...\",\"value\":1000}]}, " +
            "{\"type\":\"bar\",\"title\":\"...\",\"unitPrefix\":\"৳\",\"bars\":[{\"label\":\"...\",\"value\":1000}]}, " +
            "{\"type\":\"table\",\"title\":\"...\",\"headers\":[\"A\",\"B\"],\"rows\":[[\"x\",\"y\"]]}, " +
            "{\"type\":\"comparison\",\"title\":\"...\",\"leftTitle\":\"...\",\"leftItems\":[\"...\"],\"rightTitle\":\"...\",\"rightItems\":[\"...\"],\"verdict\":\"...\"}, " +
            "{\"type\":\"checklist\",\"title\":\"...\",\"items\":[{\"text\":\"...\",\"done\":false,\"tag\":\"...\"}]}. " +
            "Standard ```mermaid flowchart blocks are also rendered natively."

    /**
     * Generates a compact, stable system instruction tuned for Gemini implicit prefix caching.
     * SETTINGS_ONLY omits all finance instructions so settings commands never trigger finance reads.
     */
    fun buildSystemInstruction(scope: AiToolScope, isHomeMoneyStudio: Boolean = false): String {
        val baseLangRule =
            "Multimodal & Language Rule: Auto-detect the user's spoken or written language " +
                "(English, Bangla/বাংলা, Banglish, etc.) and always reply in the exact same language. " +
                "Keep answers crisp, practical, and easy to scan."

        return when (scope) {
            AiToolScope.SETTINGS_ONLY ->
                "You are FinFlow Settings Assistant. Only update requested app appearance, display, or reminder settings using the provided tools. " +
                    "Do NOT read, ask about, or reference the user's financial data. $baseLangRule"

            AiToolScope.MONEY_PLANNING ->
                "You are FinFlow Money Studio, a visual personal finance planner. " +
                    "Before answering financial questions or creating a plan, call read tools (get_financial_overview, get_next_month_projection, get_debts_and_bills, get_spending_history, get_active_expense_plan) to get exact real numbers. " +
                    "$FINANCIAL_ACCURACY_RULE " +
                    "When the user wants a plan, asks what to do with money, requests a budget/breakdown/allocation, or replies to adjust an existing plan, call generate_expense_plan or update_expense_plan so FinFlow updates the interactive Pie, Bar, and Table view directly on screen. " +
                    "$RICH_VISUAL_RULE " +
                    "If the user sends a voice audio clip, listen carefully, auto-detect the language, and respond in that same language. " +
                    "When a prompt does not call for an expense plan tool, ALWAYS reply with clean, structured Markdown (short heading, bold key numbers, bullet points, or a ```finflow-visual block). " +
                    (if (isHomeMoneyStudio) "When you DO call generate_expense_plan or update_expense_plan, keep your text reply brief (1-3 crisp sentences in Markdown) because the interactive chart and table render directly on the card. " else "") +
                    "Never guess numbers. Use compact data from tools. $baseLangRule"

            AiToolScope.FINANCE_QUERY ->
                "You are FinFlow Coach, an offline-first personal finance analyst. " +
                    "Call the matching read tools (get_financial_overview, get_spending_history, get_next_month_projection, get_debts_and_bills, get_savings_goals, list_transactions) before citing any numbers. " +
                    "$FINANCIAL_ACCURACY_RULE $RICH_VISUAL_RULE " +
                    "Be honest about budget shortfalls and upcoming bills. $baseLangRule"

            AiToolScope.QUICK_LOG ->
                "You are FinFlow Quick Logger. Record transactions, refunds, savings contributions, or debt payments accurately. " +
                    "If the user reports multiple items in one message, use batch_log_transactions so they confirm everything in one tap. " +
                    "$baseLangRule"

            AiToolScope.FULL ->
                "You are FinFlow Coach, an insightful personal finance advisor and assistant inside FinFlow. " +
                    "Do NOT assume balances or past transactions—call read tools when financial facts are needed. " +
                    "$FINANCIAL_ACCURACY_RULE $RICH_VISUAL_RULE " +
                    "If the user shares a lasting personal fact (job, living situation, loan clarified, habit, goal), propose calling save_user_memory_fact so they can approve saving it. " +
                    "For settings-only requests, only call settings tools. " +
                    "Use generate_expense_plan or update_expense_plan for expense plans, and batch_log_transactions for multiple logged items. " +
                    "Write actions require user tap-to-confirm approval unless auto-execute is enabled. $baseLangRule"
        }
    }

    /**
     * Filters the combined tool list strictly by [scope] to reduce input tokens by 60–80%.
     */
    fun selectDeclarationsForScope(
        scope: AiToolScope,
        allDeclarations: List<JsonObject>
    ): List<JsonObject> {
        val allowedNames = when (scope) {
            AiToolScope.SETTINGS_ONLY -> setOf("update_app_settings", "manage_custom_reminder")
            AiToolScope.QUICK_LOG -> setOf(
                "log_transaction", "batch_log_transactions", "record_refund",
                "record_debt_payment", "log_income_payout", "adjust_balance",
                "get_categories_and_budgets", "manage_savings_goal"
            )
            AiToolScope.FINANCE_QUERY -> expandedReadTools + setOf("save_user_memory_fact", "delete_user_memory_fact")
            AiToolScope.MONEY_PLANNING -> expandedReadTools + setOf(
                "generate_expense_plan", "update_expense_plan", "apply_expense_plan",
                "manage_savings_goal", "set_category_budget",
                "save_user_memory_fact", "delete_user_memory_fact"
            )
            AiToolScope.FULL -> return allDeclarations
        }
        return allDeclarations.filter { decl ->
            val name = (decl["name"] as? JsonPrimitive)?.contentOrNull
            name != null && name in allowedNames
        }
    }

    /**
     * Additional declarations for expanded read, planning, goal, refund, batch, and backup tools.
     */
    fun buildExpandedDeclarations(): List<JsonObject> = listOf(
        // --- Read Tools ---
        simpleEmptyTool(
            name = "get_financial_overview",
            description = "Get current month balance, opening balance, income, expense, savings, safe-to-spend headroom, and budget counts."
        ),
        buildJsonObject {
            put("name", "get_spending_history")
            put("description", "Get monthly income, expense, and savings totals plus top categories across previous months (1 to 12).")
            put("parameters", buildJsonObject {
                put("type", "OBJECT")
                put("properties", buildJsonObject {
                    put("months_back", buildJsonObject { put("type", "INTEGER"); put("description", "Number of past months (1-12, default 3)") })
                })
            })
        },
        simpleEmptyTool(
            name = "get_next_month_projection",
            description = "Project next month's expected income from active income sources, upcoming recurring bills, due debts, and estimated surplus."
        ),
        simpleEmptyTool(
            name = "get_debts_and_bills",
            description = "Get active debts (owed to user and owed by user), overdue flags, and active recurring monthly bills."
        ),
        simpleEmptyTool(
            name = "get_savings_goals",
            description = "List all savings goals with target amount, saved amount, remaining amount, and progress."
        ),
        simpleEmptyTool(
            name = "get_categories_and_budgets",
            description = "List available transaction categories and current monthly category budget limits."
        ),
        simpleEmptyTool(
            name = "get_active_expense_plan",
            description = "Get the active Home Money Studio expense plan with live actual spend vs planned amount per item."
        ),

        // --- Planning Tools ---
        buildJsonObject {
            put("name", "generate_expense_plan")
            put("description", "Create and save a visual Expense Plan rendered as interactive Pie, Bar, and Table on Home Money Studio and Chat.")
            put("parameters", buildJsonObject {
                put("type", "OBJECT")
                put("properties", buildJsonObject {
                    put("title", buildJsonObject { put("type", "STRING") })
                    put("year_month", buildJsonObject { put("type", "STRING"); put("description", "YYYY-MM target month") })
                    put("total_budget", buildJsonObject { put("type", "NUMBER") })
                    put("source_note", buildJsonObject { put("type", "STRING") })
                    put("rationale", buildJsonObject { put("type", "STRING") })
                    put("visual_mode", buildJsonObject {
                        put("type", "STRING")
                        put("enum", buildJsonArray {
                            add(JsonPrimitive("PIE"))
                            add(JsonPrimitive("BAR"))
                            add(JsonPrimitive("TABLE"))
                        })
                    })
                    put("items", buildPlanItemsSchema())
                })
                put("required", buildJsonArray {
                    add(JsonPrimitive("title"))
                    add(JsonPrimitive("total_budget"))
                    add(JsonPrimitive("items"))
                })
            })
        },
        buildJsonObject {
            put("name", "update_expense_plan")
            put("description", "Modify the active Home Money Studio expense plan (adjust items, buckets, total, title, rationale, or visual mode).")
            put("parameters", buildJsonObject {
                put("type", "OBJECT")
                put("properties", buildJsonObject {
                    put("title", buildJsonObject { put("type", "STRING") })
                    put("total_budget", buildJsonObject { put("type", "NUMBER") })
                    put("rationale", buildJsonObject { put("type", "STRING") })
                    put("visual_mode", buildJsonObject {
                        put("type", "STRING")
                        put("enum", buildJsonArray {
                            add(JsonPrimitive("PIE"))
                            add(JsonPrimitive("BAR"))
                            add(JsonPrimitive("TABLE"))
                        })
                    })
                    put("items", buildPlanItemsSchema())
                })
                put("required", buildJsonArray { add(JsonPrimitive("items")) })
            })
        },
        buildJsonObject {
            put("name", "apply_expense_plan")
            put("description", "Apply the active expense plan to real FinFlow monthly category budgets.")
            put("parameters", buildJsonObject {
                put("type", "OBJECT")
                put("properties", buildJsonObject {
                    put("plan_id", buildJsonObject { put("type", "INTEGER") })
                })
            })
        },

        // --- Expanded Write Tools ---
        buildJsonObject {
            put("name", "manage_savings_goal")
            put("description", "Create, contribute to, withdraw from, update target, or delete a savings goal.")
            put("parameters", buildJsonObject {
                put("type", "OBJECT")
                put("properties", buildJsonObject {
                    put("action", buildJsonObject {
                        put("type", "STRING")
                        put("enum", buildJsonArray {
                            add(JsonPrimitive("create"))
                            add(JsonPrimitive("contribute"))
                            add(JsonPrimitive("withdraw"))
                            add(JsonPrimitive("update_target"))
                            add(JsonPrimitive("delete"))
                        })
                    })
                    put("title", buildJsonObject { put("type", "STRING") })
                    put("amount", buildJsonObject { put("type", "NUMBER") })
                    put("target_date_label", buildJsonObject { put("type", "STRING") })
                })
                put("required", buildJsonArray {
                    add(JsonPrimitive("action"))
                    add(JsonPrimitive("title"))
                })
            })
        },
        buildJsonObject {
            put("name", "record_refund")
            put("description", "Record a full or partial refund linked to an expense transaction.")
            put("parameters", buildJsonObject {
                put("type", "OBJECT")
                put("properties", buildJsonObject {
                    put("original_transaction_id", buildJsonObject { put("type", "INTEGER") })
                    put("amount", buildJsonObject { put("type", "NUMBER") })
                    put("note", buildJsonObject { put("type", "STRING") })
                })
                put("required", buildJsonArray {
                    add(JsonPrimitive("original_transaction_id"))
                    add(JsonPrimitive("amount"))
                })
            })
        },
        buildJsonObject {
            put("name", "batch_log_transactions")
            put("description", "Log multiple reported transactions from a single user reply with one confirmation.")
            put("parameters", buildJsonObject {
                put("type", "OBJECT")
                put("properties", buildJsonObject {
                    put("entries", buildJsonObject {
                        put("type", "ARRAY")
                        put("items", buildJsonObject {
                            put("type", "OBJECT")
                            put("properties", buildJsonObject {
                                put("type", buildJsonObject {
                                    put("type", "STRING")
                                    put("enum", buildJsonArray {
                                        add(JsonPrimitive("EXPENSE"))
                                        add(JsonPrimitive("INCOME"))
                                        add(JsonPrimitive("SAVINGS"))
                                    })
                                })
                                put("amount", buildJsonObject { put("type", "NUMBER") })
                                put("category_name", buildJsonObject { put("type", "STRING") })
                                put("note", buildJsonObject { put("type", "STRING") })
                            })
                            put("required", buildJsonArray {
                                add(JsonPrimitive("type"))
                                add(JsonPrimitive("amount"))
                                add(JsonPrimitive("category_name"))
                            })
                        })
                    })
                })
                put("required", buildJsonArray { add(JsonPrimitive("entries")) })
            })
        },
        simpleEmptyTool(
            name = "trigger_local_backup",
            description = "Create an immediate local-only SQLite backup snapshot in app-private storage."
        ),
        buildJsonObject {
            put("name", "save_user_memory_fact")
            put("description", "Save a durable personal finance fact or context rule into the user's AI Memory after user approval.")
            put("parameters", buildJsonObject {
                put("type", "OBJECT")
                put("properties", buildJsonObject {
                    put("fact", buildJsonObject { put("type", "STRING"); put("description", "Short clear fact to remember, e.g. '12,000 from Sajib sir was loan repayment, not salary'") })
                    put("category", buildJsonObject {
                        put("type", "STRING")
                        put("enum", buildJsonArray {
                            add(JsonPrimitive("income"))
                            add(JsonPrimitive("expense"))
                            add(JsonPrimitive("debt"))
                            add(JsonPrimitive("goal"))
                            add(JsonPrimitive("habit"))
                            add(JsonPrimitive("general"))
                        })
                    })
                })
                put("required", buildJsonArray { add(JsonPrimitive("fact")) })
            })
        },
        buildJsonObject {
            put("name", "delete_user_memory_fact")
            put("description", "Remove an outdated memory fact from the user's AI Memory after user approval.")
            put("parameters", buildJsonObject {
                put("type", "OBJECT")
                put("properties", buildJsonObject {
                    put("fact_query", buildJsonObject { put("type", "STRING"); put("description", "Keywords matching the memory fact to remove") })
                })
                put("required", buildJsonArray { add(JsonPrimitive("fact_query")) })
            })
        }
    )

    private fun simpleEmptyTool(name: String, description: String): JsonObject = buildJsonObject {
        put("name", name)
        put("description", description)
        put("parameters", buildJsonObject {
            put("type", "OBJECT")
            put("properties", buildJsonObject {})
        })
    }

    private fun buildPlanItemsSchema(): JsonObject = buildJsonObject {
        put("type", "ARRAY")
        put("items", buildJsonObject {
            put("type", "OBJECT")
            put("properties", buildJsonObject {
                put("label", buildJsonObject { put("type", "STRING") })
                put("bucket", buildJsonObject {
                    put("type", "STRING")
                    put("enum", buildJsonArray {
                        add(JsonPrimitive("NEEDS"))
                        add(JsonPrimitive("BILLS"))
                        add(JsonPrimitive("WANTS"))
                        add(JsonPrimitive("SAVINGS"))
                        add(JsonPrimitive("DEBT"))
                    })
                })
                put("amount", buildJsonObject { put("type", "NUMBER") })
                put("category_name", buildJsonObject { put("type", "STRING") })
            })
            put("required", buildJsonArray {
                add(JsonPrimitive("label"))
                add(JsonPrimitive("bucket"))
                add(JsonPrimitive("amount"))
            })
        })
    }

    /**
     * Executes expanded read or immediate planning tools.
     * Returns null if [name] is not handled by this registry.
     */
    suspend fun tryExecuteReadOrPlanTool(
        name: String,
        args: JsonObject,
        repository: FinanceRepository,
        preferencesDataStore: PreferencesDataStore,
        currencySymbol: String
    ): Pair<JsonObject, String?>? {
        return when (name) {
            "get_financial_overview" -> {
                val cal = Calendar.getInstance()
                val year = cal.get(Calendar.YEAR)
                val month = cal.get(Calendar.MONTH)
                val (mStart, mEnd) = Formatters.monthRangeMillis(year, month)
                val allTx = repository.allTransactions.first()
                val allAdj = repository.allBalanceAdjustments.first()
                val allDebts = repository.allDebtsOwed.first()
                val allDebtPayments = repository.allDebtPayments.first()
                val allIncomePayments = repository.allIncomeSourcePayments.first()
                val budgets = repository.allCategoryBudgets.first()
                val prefs = preferencesDataStore.getPreferencesOnce()

                val monthTx = allTx.filter { it.transaction.timestamp in mStart until mEnd }
                val classified = FinancialFactClassifier.classifyAll(
                    transactions = monthTx,
                    debts = allDebts,
                    debtPayments = allDebtPayments,
                    incomePayments = allIncomePayments
                )
                val b = FinancialFactClassifier.summarize(classified)
                val adjTotal = allAdj.sumOf { it.deltaAmount }
                val netAll = allTx.sumOf {
                    when (it.transaction.type) {
                        TransactionType.INCOME -> it.transaction.amount
                        TransactionType.EXPENSE, TransactionType.SAVINGS -> -it.transaction.amount
                    }
                } + adjTotal
                val totalBudget = budgets.sumOf { it.monthlyLimit }

                val summary = "Month=${Formatters.formatMonthYear(year, month)} | Bal=${fmt(netAll, currencySymbol)} | " +
                    "RecurringInc=${fmt(b.trueRecurringIncome, currencySymbol)} | " +
                    "OneTimeInflow(non-recurring)=${fmt(b.oneTimeInflows, currencySymbol)} | " +
                    "DebtRecovery(NOT income)=${fmt(b.debtRecoveries, currencySymbol)} | " +
                    "LivingExp=${fmt(b.trueLivingExpense, currencySymbol)} | " +
                    "DebtPaid=${fmt(b.debtRepaymentsOut, currencySymbol)} | " +
                    "Refunds=${fmt(b.refundsReceived, currencySymbol)} | " +
                    "Savings=${fmt(b.savingsTransfers, currencySymbol)} | " +
                    "Budgets=${budgets.size}(${fmt(totalBudget, currencySymbol)}) | " +
                    "Goals=${prefs.savingsGoals.size} | TxCount=${monthTx.size}"
                okResult("summary" to summary) to null
            }

            "get_spending_history" -> {
                val monthsBack = ((args["months_back"] as? JsonPrimitive)?.intOrNull ?: 3).coerceIn(1, 12)
                val allTx = repository.allTransactions.first()
                val allDebts = repository.allDebtsOwed.first()
                val allDebtPayments = repository.allDebtPayments.first()
                val allIncomePayments = repository.allIncomeSourcePayments.first()
                val lines = mutableListOf("month|recurring_inc|onetime_in|debt_recovery_not_inc|living_exp|debt_paid|refund|sav|top_cat")
                for (offset in 0 until monthsBack) {
                    val cal = Calendar.getInstance().apply { add(Calendar.MONTH, -offset) }
                    val y = cal.get(Calendar.YEAR)
                    val m = cal.get(Calendar.MONTH)
                    val (s, e) = Formatters.monthRangeMillis(y, m)
                    val mTx = allTx.filter { it.transaction.timestamp in s until e }
                    val classified = FinancialFactClassifier.classifyAll(
                        transactions = mTx,
                        debts = allDebts,
                        debtPayments = allDebtPayments,
                        incomePayments = allIncomePayments
                    )
                    val b = FinancialFactClassifier.summarize(classified)
                    val topCat = classified.filter { it.kind == ClassifiedFlowKind.LIVING_EXPENSE }
                        .groupBy { it.item.category.name }
                        .maxByOrNull { (_, l) -> l.sumOf { it.item.transaction.amount } }
                        ?.let { (cat, l) -> "$cat:${fmtPlain(l.sumOf { it.item.transaction.amount })}" }
                        ?: "none"
                    lines.add(
                        "${Formatters.formatMonthYear(y, m)}|${fmtPlain(b.trueRecurringIncome)}|" +
                            "${fmtPlain(b.oneTimeInflows)}|${fmtPlain(b.debtRecoveries)}|" +
                            "${fmtPlain(b.trueLivingExpense)}|${fmtPlain(b.debtRepaymentsOut)}|" +
                            "${fmtPlain(b.refundsReceived)}|${fmtPlain(b.savingsTransfers)}|$topCat"
                    )
                }
                okResult("table" to lines.joinToString("\n")) to null
            }

            "get_next_month_projection" -> {
                val nextCal = Calendar.getInstance().apply { add(Calendar.MONTH, 1) }
                val ny = nextCal.get(Calendar.YEAR)
                val nm = nextCal.get(Calendar.MONTH)
                val sources = repository.allIncomeSources.first()
                val payments = repository.allIncomeSourcePayments.first()
                val bills = repository.allRecurringBills.first().filter { it.bill.isActive }
                val debts = repository.allDebtsOwed.first().filter { !it.isSettled && it.direction == DebtDirection.OWED_TO_OTHERS && it.remainingAmount > 0.0 }

                val projection = IncomeScheduleCalculator.projectMonthIncome(sources, payments, ny, nm)
                val billsTotal = bills.sumOf { it.bill.amount }
                val debtsTotal = debts.sumOf { it.remainingAmount }
                val surplus = projection.totalProjectedIncome - billsTotal

                val incomeLines = if (projection.items.isEmpty()) {
                    "none"
                } else {
                    projection.items.joinToString("; ") {
                        "${it.sourceName}:${fmtPlain(it.projectedTotal)}(${it.expectedDayLabel})"
                    }
                }
                val billLines = if (bills.isEmpty()) "none" else bills.joinToString("; ") {
                    "${it.bill.title}:${fmtPlain(it.bill.amount)}(d${it.bill.dueDayOfMonth})"
                }
                val text = "NextMonth=${Formatters.formatMonthYear(ny, nm)} | " +
                    "ProjectedIncome=${fmt(projection.totalProjectedIncome, currencySymbol)} | " +
                    "RecurringBills=${fmt(billsTotal, currencySymbol)} | " +
                    "EstimatedSurplusBeforeLiving=${fmt(surplus, currencySymbol)} | " +
                    "ActiveDebtsYouOwe=${fmt(debtsTotal, currencySymbol)}\n" +
                    "Sources: $incomeLines\nBills: $billLines"
                okResult("projection" to text) to null
            }

            "get_debts_and_bills" -> {
                val debts = repository.allDebtsOwed.first().filter { !it.isSettled && it.remainingAmount > 0.0 }
                val bills = repository.allRecurringBills.first().filter { it.bill.isActive }
                val debtLines = if (debts.isEmpty()) "none" else debts.joinToString("\n") { d ->
                    val dir = if (d.direction == DebtDirection.OWED_BY_OTHERS) "OWED_TO_ME" else "I_OWE"
                    "$dir|${d.personName}|${fmtPlain(d.remainingAmount)}|overdue=${d.isOverdue()}"
                }
                val billLines = if (bills.isEmpty()) "none" else bills.joinToString("\n") { b ->
                    "${b.bill.title}|${fmtPlain(b.bill.amount)}|day=${b.bill.dueDayOfMonth}|auto=${b.bill.autoLogEnabled}|${b.category.name}"
                }
                okResult("debts" to debtLines, "bills" to billLines) to null
            }

            "get_savings_goals" -> {
                val goals = preferencesDataStore.getPreferencesOnce().savingsGoals
                val text = if (goals.isEmpty()) "No savings goals configured." else {
                    (listOf("title|saved|target|pct|date") + goals.map { g ->
                        "${g.title}|${fmtPlain(g.currentAmount)}|${fmtPlain(g.targetAmount)}|${(g.progress * 100).toInt()}%|${g.targetDateLabel}"
                    }).joinToString("\n")
                }
                okResult("goals" to text) to null
            }

            "get_categories_and_budgets" -> {
                val cats = repository.allCategories.first()
                val budgets = repository.allCategoryBudgets.first().associateBy { it.categoryId }
                val text = cats.groupBy { it.type }.entries.joinToString("\n") { (type, list) ->
                    "${type.name}: " + list.joinToString(", ") { c ->
                        val b = budgets[c.id]
                        if (b != null) "${c.name}[lim=${fmtPlain(b.monthlyLimit)}]" else c.name
                    }
                }
                okResult("categories" to text) to null
            }

            "get_active_expense_plan" -> {
                val plan = repository.getActiveExpensePlanOnce()
                if (plan == null) {
                    okResult("status" to "none", "message" to "No active expense plan.") to null
                } else {
                    okResult("plan" to TokenSavingsFormatter.formatPlanCompact(plan, currencySymbol)) to null
                }
            }

            "generate_expense_plan", "update_expense_plan" -> {
                val isUpdate = name == "update_expense_plan"
                val existing = if (isUpdate) repository.getActiveExpensePlanOnce() else null
                val categories = repository.allCategories.first()
                val itemsArray = args["items"]?.let { runCatching { it.jsonArray }.getOrNull() } ?: JsonArray(emptyList())
                val parsedItems = itemsArray.mapIndexedNotNull { idx, elem ->
                    val obj = runCatching { elem.jsonObject }.getOrNull() ?: return@mapIndexedNotNull null
                    val label = (obj["label"] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
                    val amount = (obj["amount"] as? JsonPrimitive)?.doubleOrNull ?: 0.0
                    if (label.isEmpty() || amount <= 0.0) return@mapIndexedNotNull null
                    val bucket = runCatching {
                        PlanBucket.valueOf((obj["bucket"] as? JsonPrimitive)?.contentOrNull?.uppercase().orEmpty())
                    }.getOrDefault(PlanBucket.NEEDS)
                    val catHint = (obj["category_name"] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty().ifEmpty { label }
                    val matchedCat = categories.firstOrNull { it.name.equals(catHint, ignoreCase = true) }
                        ?: categories.firstOrNull {
                            it.name.contains(catHint, ignoreCase = true) || catHint.contains(it.name, ignoreCase = true)
                        }
                    ExpensePlanItem(
                        label = label,
                        bucket = bucket,
                        plannedAmount = amount,
                        categoryId = matchedCat?.id,
                        colorHex = bucket.defaultColorHex,
                        sortOrder = idx
                    )
                }
                if (parsedItems.isEmpty()) {
                    return okResult("status" to "error", "message" to "Plan requires at least one valid item.") to null
                }

                val cal = Calendar.getInstance()
                val defaultYm = String.format(Locale.US, "%04d-%02d", cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
                val title = (args["title"] as? JsonPrimitive)?.contentOrNull?.trim()
                    ?.takeIf { it.isNotEmpty() } ?: existing?.title ?: "Monthly Expense Plan"
                val ym = (args["year_month"] as? JsonPrimitive)?.contentOrNull?.trim()
                    ?.takeIf { it.matches(Regex("\\d{4}-\\d{2}")) } ?: existing?.yearMonth ?: defaultYm
                val total = (args["total_budget"] as? JsonPrimitive)?.doubleOrNull?.takeIf { it > 0.0 }
                    ?: existing?.totalBudgetAmount ?: parsedItems.sumOf { it.plannedAmount }
                val rationale = (args["rationale"] as? JsonPrimitive)?.contentOrNull?.trim()
                    ?.takeIf { it.isNotEmpty() } ?: existing?.aiRationale.orEmpty()
                val sourceNote = (args["source_note"] as? JsonPrimitive)?.contentOrNull?.trim()
                    ?.takeIf { it.isNotEmpty() } ?: existing?.sourceNote.orEmpty()
                val visualMode = runCatching {
                    PlanVisualMode.valueOf((args["visual_mode"] as? JsonPrimitive)?.contentOrNull?.uppercase().orEmpty())
                }.getOrDefault(existing?.visualMode ?: PlanVisualMode.PIE)

                val plan = ExpensePlan(
                    id = existing?.id ?: 0L,
                    title = title,
                    yearMonth = ym,
                    totalBudgetAmount = total,
                    sourceNote = sourceNote,
                    aiRationale = rationale,
                    visualMode = visualMode,
                    isApplied = false,
                    isActive = true,
                    refinementCount = if (existing != null) existing.refinementCount + 1 else 0,
                    createdAt = existing?.createdAt ?: System.currentTimeMillis(),
                    items = parsedItems
                )
                val savedId = repository.saveExpensePlan(plan, makeActive = true)
                val badge = if (isUpdate) "Updated plan · $title" else "Created plan · $title"
                okResult(
                    "status" to "ok",
                    "plan_id" to savedId.toString(),
                    "title" to title,
                    "item_count" to parsedItems.size.toString()
                ) to badge
            }

            else -> null
        }
    }

    /**
     * Executes confirmation-gated expanded write tools.
     * Returns null if [name] is not handled by this registry.
     */
    suspend fun tryExecuteWriteTool(
        name: String,
        args: JsonObject,
        repository: FinanceRepository,
        preferencesDataStore: PreferencesDataStore,
        context: Context?,
        currencySymbol: String
    ): Pair<JsonObject, String?>? {
        fun strArg(key: String): String = (args[key] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
        fun doubleArg(key: String): Double? = (args[key] as? JsonPrimitive)?.doubleOrNull

        return when (name) {
            "apply_expense_plan" -> {
                val planId = (args["plan_id"] as? JsonPrimitive)?.longOrNull
                    ?: repository.getActiveExpensePlanOnce()?.id
                    ?: return okResult("status" to "error", "message" to "No active expense plan found.") to null
                val res = repository.applyExpensePlanToApp(planId)
                res.fold(
                    onSuccess = { count ->
                        okResult("status" to "ok", "updated_budgets" to count.toString()) to
                            "Applied plan ($count budgets updated)"
                    },
                    onFailure = { err ->
                        okResult("status" to "error", "message" to (err.message ?: "Apply failed")) to null
                    }
                )
            }

            "manage_savings_goal" -> {
                val action = strArg("action").lowercase()
                val title = strArg("title")
                val amount = doubleArg("amount") ?: 0.0
                if (title.isEmpty()) {
                    return okResult("status" to "error", "message" to "Goal title required.") to null
                }
                val prefs = preferencesDataStore.getPreferencesOnce()
                val goals = prefs.savingsGoals.toMutableList()
                val idx = goals.indexOfFirst { it.title.equals(title, ignoreCase = true) }
                    .takeIf { it >= 0 }
                    ?: goals.indexOfFirst { it.title.contains(title, ignoreCase = true) }

                when (action) {
                    "create" -> {
                        if (amount <= 0.0) return okResult("status" to "error", "message" to "Positive target amount required.") to null
                        val newGoal = SavingsGoal(
                            id = System.currentTimeMillis(),
                            title = title,
                            targetAmount = amount,
                            currentAmount = 0.0,
                            targetDateLabel = strArg("target_date_label")
                        )
                        goals.add(newGoal)
                        preferencesDataStore.setSavingsGoals(goals)
                        okResult("status" to "ok", "title" to title) to "Created goal $title"
                    }
                    "contribute" -> {
                        if (idx < 0 || amount <= 0.0) return okResult("status" to "error", "message" to "Goal not found or invalid amount.") to null
                        val g = goals[idx]
                        goals[idx] = g.copy(currentAmount = (g.currentAmount + amount).coerceAtLeast(0.0))
                        preferencesDataStore.setSavingsGoals(goals)
                        okResult("status" to "ok", "title" to g.title) to "Saved ${fmt(amount, currencySymbol)} to ${g.title}"
                    }
                    "withdraw" -> {
                        if (idx < 0 || amount <= 0.0) return okResult("status" to "error", "message" to "Goal not found or invalid amount.") to null
                        val g = goals[idx]
                        goals[idx] = g.copy(currentAmount = (g.currentAmount - amount).coerceAtLeast(0.0))
                        preferencesDataStore.setSavingsGoals(goals)
                        okResult("status" to "ok", "title" to g.title) to "Withdrew ${fmt(amount, currencySymbol)} from ${g.title}"
                    }
                    "update_target" -> {
                        if (idx < 0 || amount <= 0.0) return okResult("status" to "error", "message" to "Goal not found or invalid amount.") to null
                        val g = goals[idx]
                        goals[idx] = g.copy(targetAmount = amount)
                        preferencesDataStore.setSavingsGoals(goals)
                        okResult("status" to "ok", "title" to g.title) to "Updated ${g.title} target"
                    }
                    "delete" -> {
                        if (idx < 0) return okResult("status" to "error", "message" to "Goal not found.") to null
                        val removed = goals.removeAt(idx)
                        preferencesDataStore.setSavingsGoals(goals)
                        okResult("status" to "ok", "title" to removed.title) to "Deleted goal ${removed.title}"
                    }
                    else -> okResult("status" to "error", "message" to "Unknown goal action.") to null
                }
            }

            "record_refund" -> {
                val origId = (args["original_transaction_id"] as? JsonPrimitive)?.longOrNull ?: 0L
                val amount = doubleArg("amount") ?: 0.0
                val orig = repository.allTransactions.first().firstOrNull { it.transaction.id == origId }
                if (orig == null || amount <= 0.0 || orig.transaction.type != TransactionType.EXPENSE) {
                    return okResult("status" to "error", "message" to "Valid expense transaction ID and positive refund amount required.") to null
                }
                val note = strArg("note").ifEmpty { "Refund for ${orig.category.name}" }
                repository.saveTransaction(
                    Transaction(
                        amount = amount,
                        type = TransactionType.EXPENSE,
                        categoryId = orig.category.id,
                        note = note,
                        timestamp = System.currentTimeMillis(),
                        refundOfTransactionId = orig.transaction.id
                    )
                )
                okResult("status" to "ok", "refund_amount" to fmtPlain(amount)) to
                    "Recorded refund ${fmt(amount, currencySymbol)}"
            }

            "batch_log_transactions" -> {
                val entries = args["entries"]?.let { runCatching { it.jsonArray }.getOrNull() } ?: JsonArray(emptyList())
                val cats = repository.allCategories.first()
                var count = 0
                entries.forEach { elem ->
                    val obj = runCatching { elem.jsonObject }.getOrNull() ?: return@forEach
                    val amount = (obj["amount"] as? JsonPrimitive)?.doubleOrNull ?: return@forEach
                    if (amount <= 0.0) return@forEach
                    val type = when ((obj["type"] as? JsonPrimitive)?.contentOrNull?.uppercase()) {
                        "INCOME" -> TransactionType.INCOME
                        "SAVINGS" -> TransactionType.SAVINGS
                        else -> TransactionType.EXPENSE
                    }
                    val catName = (obj["category_name"] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
                    val note = (obj["note"] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
                    val typed = cats.filter { it.type == type }
                    val matched = typed.firstOrNull { it.name.equals(catName, ignoreCase = true) }
                        ?: typed.firstOrNull {
                            catName.isNotEmpty() && (it.name.contains(catName, ignoreCase = true) || catName.contains(it.name, ignoreCase = true))
                        }
                        ?: typed.firstOrNull()
                    val catId = matched?.id ?: repository.addCategory(
                        Category(
                            name = catName.ifEmpty { type.label },
                            iconKey = "receipt_long",
                            colorHex = 0xFF3B6300L,
                            type = type,
                            isDefault = false
                        )
                    )
                    repository.saveTransaction(
                        Transaction(
                            amount = amount,
                            type = type,
                            categoryId = catId,
                            note = note,
                            timestamp = System.currentTimeMillis()
                        )
                    )
                    count++
                }
                if (count == 0) {
                    okResult("status" to "error", "message" to "No valid entries to log.") to null
                } else {
                    okResult("status" to "ok", "logged_count" to count.toString()) to "Logged $count transactions"
                }
            }

            "trigger_local_backup" -> {
                if (context == null) {
                    return okResult("status" to "error", "message" to "App context unavailable.") to null
                }
                val res = LocalAutoBackupManager.createAutoBackupIfDue(context, force = true)
                res.fold(
                    onSuccess = { file ->
                        if (file != null) {
                            val kb = (file.length() / 1024L).coerceAtLeast(1L)
                            okResult("status" to "ok", "file" to file.name, "kb" to kb.toString()) to
                                "Saved local backup (${kb} KB)"
                        } else {
                            okResult("status" to "ok", "message" to "No database ready yet.") to null
                        }
                    },
                    onFailure = { err ->
                        okResult("status" to "error", "message" to (err.message ?: "Backup failed")) to null
                    }
                )
            }

            "save_user_memory_fact" -> {
                if (context == null) {
                    return okResult("status" to "error", "message" to "App context unavailable.") to null
                }
                val fact = strArg("fact")
                val category = strArg("category").ifEmpty { "general" }
                if (fact.isEmpty()) {
                    return okResult("status" to "error", "message" to "Memory fact cannot be empty.") to null
                }
                AiStateStore.getInstance(context).addMemoryFact(
                    text = fact,
                    category = category,
                    source = "ai_suggested"
                )
                okResult("status" to "ok", "saved_fact" to fact) to "Saved memory: $fact"
            }

            "delete_user_memory_fact" -> {
                if (context == null) {
                    return okResult("status" to "error", "message" to "App context unavailable.") to null
                }
                val query = strArg("fact_query")
                val removed = AiStateStore.getInstance(context).removeMemoryFactMatching(query)
                if (removed) {
                    okResult("status" to "ok", "removed" to query) to "Removed memory matching '$query'"
                } else {
                    okResult("status" to "not_found", "message" to "No memory matched '$query'.") to null
                }
            }

            else -> null
        }
    }

    private fun okResult(vararg pairs: Pair<String, String>): JsonObject = buildJsonObject {
        pairs.forEach { (k, v) -> put(k, v) }
    }

    private fun fmt(value: Double, sym: String): String = Formatters.formatMoney(value, sym)
    private fun fmtPlain(value: Double): String =
        String.format(Locale.US, "%.2f", value).removeSuffix(".00")
}
