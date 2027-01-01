package com.rootlocalghost.finflow.ui.viewmodel

import android.content.Context
import com.rootlocalghost.finflow.data.ai.ByokGeminiClient
import com.rootlocalghost.finflow.data.ai.GeminiToolTurnOutcome
import com.rootlocalghost.finflow.data.preferences.PreferencesDataStore
import com.rootlocalghost.finflow.data.repository.FinanceRepository
import com.rootlocalghost.finflow.domain.ai.AiIntentRouter
import com.rootlocalghost.finflow.domain.ai.AiToolScope
import com.rootlocalghost.finflow.domain.ai.FinFlowAiToolRegistry
import com.rootlocalghost.finflow.domain.ai.LocalCommandFastPath
import com.rootlocalghost.finflow.domain.ai.LocalFastPathAction
import com.rootlocalghost.finflow.domain.ai.TokenSavingsFormatter
import com.rootlocalghost.finflow.domain.model.PlanVisualMode
import com.rootlocalghost.finflow.domain.model.TransactionType
import com.rootlocalghost.finflow.domain.util.Formatters
import com.rootlocalghost.finflow.ui.components.StudioTurnNote
import kotlinx.coroutines.flow.first
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class StudioTurnResult(
    val replyText: String,
    val badge: String?,
    val notes: List<StudioTurnNote>
)

/**
 * Orchestrates token-efficient, multi-turn Money Studio interactions on the Home screen.
 */
class MoneyStudioController(
    private val context: Context,
    private val repository: FinanceRepository,
    private val preferencesDataStore: PreferencesDataStore,
    private val geminiClient: ByokGeminiClient
) {
    private var studioHistory: List<JsonObject> = emptyList()

    fun resetHistory() {
        studioHistory = emptyList()
    }

    suspend fun handlePrompt(
        prompt: String,
        currencySymbol: String,
        currencyCode: String
    ): Result<StudioTurnResult> {
        val clean = prompt.trim()
        if (clean.isEmpty()) return Result.failure(IllegalArgumentException("Enter a message first."))

        val prefs = preferencesDataStore.getPreferencesOnce()

        // 1. Zero-LLM Local Fast-Path (0 tokens, <10 ms)
        if (prefs.aiLocalFastPathEnabled) {
            when (val local = LocalCommandFastPath.match(clean)) {
                is LocalFastPathAction.SetTheme -> {
                    preferencesDataStore.setThemeMode(local.mode)
                    preferencesDataStore.setAmoledBlack(local.amoledBlack)
                    geminiClient.recordLocalFastPathHit()
                    return Result.success(
                        StudioTurnResult(
                            replyText = local.reply,
                            badge = "Local · 0 tok",
                            notes = listOf(StudioTurnNote(true, clean), StudioTurnNote(false, local.reply, "Local · 0 tok"))
                        )
                    )
                }
                is LocalFastPathAction.SetDynamicColor -> {
                    preferencesDataStore.setUseDynamicColor(local.enabled)
                    geminiClient.recordLocalFastPathHit()
                    return Result.success(
                        StudioTurnResult(
                            replyText = local.reply,
                            badge = "Local · 0 tok",
                            notes = listOf(StudioTurnNote(true, clean), StudioTurnNote(false, local.reply, "Local · 0 tok"))
                        )
                    )
                }
                is LocalFastPathAction.SetSmoothMotion -> {
                    preferencesDataStore.setUnlockHighRefreshRate(local.enabled)
                    geminiClient.recordLocalFastPathHit()
                    return Result.success(
                        StudioTurnResult(
                            replyText = local.reply,
                            badge = "Local · 0 tok",
                            notes = listOf(StudioTurnNote(true, clean), StudioTurnNote(false, local.reply, "Local · 0 tok"))
                        )
                    )
                }
                is LocalFastPathAction.SetHarmonizeColors -> {
                    preferencesDataStore.setHarmonizeCategoryColors(local.enabled)
                    geminiClient.recordLocalFastPathHit()
                    return Result.success(
                        StudioTurnResult(
                            replyText = local.reply,
                            badge = "Local · 0 tok",
                            notes = listOf(StudioTurnNote(true, clean), StudioTurnNote(false, local.reply, "Local · 0 tok"))
                        )
                    )
                }
                LocalFastPathAction.ShowCurrentBalance -> {
                    val allTx = repository.allTransactions.first()
                    val allAdj = repository.allBalanceAdjustments.first()
                    val bal = allTx.sumOf {
                        when (it.transaction.type) {
                            TransactionType.INCOME -> it.transaction.amount
                            TransactionType.EXPENSE, TransactionType.SAVINGS -> -it.transaction.amount
                        }
                    } + allAdj.sumOf { it.deltaAmount }
                    val reply = "Current net balance: ${Formatters.formatMoney(bal, currencySymbol)}."
                    geminiClient.recordLocalFastPathHit()
                    return Result.success(
                        StudioTurnResult(
                            replyText = reply,
                            badge = "Local · 0 tok",
                            notes = listOf(StudioTurnNote(true, clean), StudioTurnNote(false, reply, "Local · 0 tok"))
                        )
                    )
                }
                LocalFastPathAction.TriggerLocalBackup -> {
                    val res = FinFlowAiToolRegistry.tryExecuteWriteTool(
                        name = "trigger_local_backup",
                        args = JsonObject(emptyMap()),
                        repository = repository,
                        preferencesDataStore = preferencesDataStore,
                        context = context,
                        currencySymbol = currencySymbol
                    )
                    geminiClient.recordLocalFastPathHit()
                    val reply = res?.second ?: "Local backup complete."
                    return Result.success(
                        StudioTurnResult(
                            replyText = reply,
                            badge = "Local · 0 tok",
                            notes = listOf(StudioTurnNote(true, clean), StudioTurnNote(false, reply, "Local · 0 tok"))
                        )
                    )
                }
                null -> Unit
            }
        }

        // 2. Scoped Intent Routing + Active Plan context only when relevant
        val activePlan = repository.getActiveExpensePlanOnce()
        val scope = AiIntentRouter.route(
            message = clean,
            hasAttachments = false,
            hasActivePlanContext = activePlan != null,
            isHomeMoneyStudio = true
        )

        val dateIso = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val userPayload = if (scope.includesFinanceContextHeader) {
            val planBlock = if (activePlan != null && scope == AiToolScope.MONEY_PLANNING) {
                "\n" + TokenSavingsFormatter.formatPlanCompact(activePlan, currencySymbol)
            } else {
                ""
            }
            "[Today: $dateIso | $currencyCode $currencySymbol]$planBlock\n$clean"
        } else {
            clean
        }

        val allDecls = FinFlowAiToolRegistry.buildExpandedDeclarations()
        val scopedDecls = FinFlowAiToolRegistry.selectDeclarationsForScope(scope, allDecls)
        val systemInstruction = FinFlowAiToolRegistry.buildSystemInstruction(scope, isHomeMoneyStudio = true)

        studioHistory = TokenSavingsFormatter.compactHistory(studioHistory)

        val outcomeResult = geminiClient.startMultimodalChatTurn(
            history = studioHistory,
            userTurnText = userPayload,
            attachments = emptyList(),
            systemInstruction = systemInstruction,
            functionDeclarations = scopedDecls,
            modelId = prefs.effectiveGeminiModelId,
            useExplicitCaching = prefs.aiExplicitCachingEnabled,
            cacheKeyTag = "studio_${scope.name}_${repository.currentDbRevision}",
            requiresConfirmation = { false }, // Studio read/plan drafts update directly; Apply Plan stays explicit button!
            immediateToolExecutor = { toolName, args ->
                FinFlowAiToolRegistry.tryExecuteReadOrPlanTool(
                    name = toolName,
                    args = args,
                    repository = repository,
                    preferencesDataStore = preferencesDataStore,
                    currencySymbol = currencySymbol
                ) ?: FinFlowAiToolRegistry.tryExecuteWriteTool(
                    name = toolName,
                    args = args,
                    repository = repository,
                    preferencesDataStore = preferencesDataStore,
                    context = context,
                    currencySymbol = currencySymbol
                ) ?: (buildJsonObject { put("status", "unsupported_in_studio") } to null)
            }
        )

        return outcomeResult.map { outcome ->
            when (outcome) {
                is GeminiToolTurnOutcome.Completed -> {
                    studioHistory = outcome.updatedHistory
                    val badge = if (scope == AiToolScope.SETTINGS_ONLY) {
                        "Settings · 0 fin"
                    } else if (outcome.tokenUsage.cachedTokens > 0) {
                        "${outcome.tokenUsage.promptTokens}t · ${outcome.tokenUsage.cacheHitPercent}%c"
                    } else {
                        "${outcome.tokenUsage.promptTokens + outcome.tokenUsage.outputTokens} tok"
                    }
                    val reply = outcome.replyText.ifBlank {
                        outcome.executedActionBadges.joinToString(" · ").ifBlank { "Updated your plan." }
                    }
                    StudioTurnResult(
                        replyText = reply,
                        badge = badge,
                        notes = listOf(StudioTurnNote(true, clean), StudioTurnNote(false, reply, badge))
                    )
                }
                is GeminiToolTurnOutcome.AwaitingConfirmation -> {
                    studioHistory = outcome.historyWithModelCall
                    val reply = outcome.prefaceText.ifBlank { "Open Casual Chat to confirm this action." }
                    StudioTurnResult(
                        replyText = reply,
                        badge = scope.label,
                        notes = listOf(StudioTurnNote(true, clean), StudioTurnNote(false, reply))
                    )
                }
            }
        }
    }
}
