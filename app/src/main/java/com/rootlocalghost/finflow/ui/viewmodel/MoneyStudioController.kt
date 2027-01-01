package com.rootlocalghost.finflow.ui.viewmodel

import android.content.Context
import com.rootlocalghost.finflow.data.ai.ByokGeminiClient
import com.rootlocalghost.finflow.data.ai.GeminiToolTurnOutcome
import com.rootlocalghost.finflow.data.local.AiStateStore
import com.rootlocalghost.finflow.data.local.PersistedStudioNote
import com.rootlocalghost.finflow.data.preferences.PreferencesDataStore
import com.rootlocalghost.finflow.data.repository.FinanceRepository
import com.rootlocalghost.finflow.domain.ai.AiIntentRouter
import com.rootlocalghost.finflow.domain.ai.AiToolScope
import com.rootlocalghost.finflow.domain.ai.FinFlowAiToolRegistry
import com.rootlocalghost.finflow.domain.ai.FinancialFactClassifier
import com.rootlocalghost.finflow.domain.ai.LocalCommandFastPath
import com.rootlocalghost.finflow.domain.ai.LocalFastPathAction
import com.rootlocalghost.finflow.domain.ai.TokenSavingsFormatter
import com.rootlocalghost.finflow.domain.model.TransactionType
import com.rootlocalghost.finflow.domain.util.Formatters
import com.rootlocalghost.finflow.domain.util.MultimodalMediaHelper
import com.rootlocalghost.finflow.domain.util.PreparedChatAttachment
import com.rootlocalghost.finflow.ui.components.StudioTurnNote
import kotlinx.coroutines.flow.first
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class StudioTurnResult(
    val replyText: String,
    val badge: String?,
    val notes: List<StudioTurnNote>
)

/**
 * Orchestrates persistent, token-efficient, multi-turn Money Studio interactions
 * including direct Gemini audio voice prompts.
 */
class MoneyStudioController(
    private val context: Context,
    private val repository: FinanceRepository,
    private val preferencesDataStore: PreferencesDataStore,
    private val geminiClient: ByokGeminiClient,
    private val aiStateStore: AiStateStore = AiStateStore.getInstance(context)
) {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    private fun loadPersistedHistory(): List<JsonObject> {
        val raw = aiStateStore.current.moneyStudioHistoryJson
        if (raw.isBlank() || raw == "[]") return emptyList()
        return runCatching {
            json.decodeFromString(ListSerializer(JsonObject.serializer()), raw)
        }.getOrDefault(emptyList())
    }

    private suspend fun persistTurn(
        userText: String,
        replyText: String,
        badge: String?,
        updatedHistory: List<JsonObject>
    ) {
        val prevNotes = aiStateStore.current.moneyStudioNotes
        val newNotes = prevNotes + listOf(
            PersistedStudioNote(isUser = true, text = userText),
            PersistedStudioNote(isUser = false, text = replyText, badge = badge)
        )
        val historyJson = runCatching {
            json.encodeToString(ListSerializer(JsonObject.serializer()), updatedHistory)
        }.getOrDefault("[]")
        aiStateStore.updateMoneyStudio(
            notes = newNotes,
            historyJson = historyJson
        )
    }

    suspend fun resetHistory() {
        aiStateStore.clearMoneyStudioNotes()
    }

    suspend fun handleAudioPrompt(
        audioFile: File,
        durationSeconds: Int,
        currencySymbol: String,
        currencyCode: String
    ): Result<StudioTurnResult> {
        val prepared = try {
            MultimodalMediaHelper.prepareAudioFileAttachment(
                file = audioFile,
                displayName = "Studio voice (${durationSeconds}s).m4a",
                mimeType = "audio/mp4"
            )
        } finally {
            audioFile.delete()
        }
        val attachment = prepared.getOrElse { return Result.failure(it) }
        val promptLabel = "Voice prompt (${durationSeconds}s)"
        val instruction =
            "Listen carefully to the attached audio voice prompt. Auto-detect the spoken language and respond in the exact same language. " +
                "If the user asks to plan money, adjust the pinned plan, log spending, or check projections, execute the matching tools and respond cleanly."
        return executeGeminiTurn(
            displayUserPrompt = promptLabel,
            modelUserPrompt = instruction,
            attachments = listOf(attachment),
            currencySymbol = currencySymbol,
            currencyCode = currencyCode,
            forceScope = AiToolScope.MONEY_PLANNING
        )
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
            val localMatch = LocalCommandFastPath.match(clean)
            if (localMatch != null) {
                val reply = when (localMatch) {
                    is LocalFastPathAction.SetTheme -> {
                        preferencesDataStore.setThemeMode(localMatch.mode)
                        preferencesDataStore.setAmoledBlack(localMatch.amoledBlack)
                        localMatch.reply
                    }
                    is LocalFastPathAction.SetDynamicColor -> {
                        preferencesDataStore.setUseDynamicColor(localMatch.enabled)
                        localMatch.reply
                    }
                    is LocalFastPathAction.SetSmoothMotion -> {
                        preferencesDataStore.setUnlockHighRefreshRate(localMatch.enabled)
                        localMatch.reply
                    }
                    is LocalFastPathAction.SetHarmonizeColors -> {
                        preferencesDataStore.setHarmonizeCategoryColors(localMatch.enabled)
                        localMatch.reply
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
                        "Current net balance: **${Formatters.formatMoney(bal, currencySymbol)}**."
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
                        res?.second ?: "Local backup complete."
                    }
                }
                geminiClient.recordLocalFastPathHit()
                val badge = "Local · 0 tok"
                persistTurn(clean, reply, badge, loadPersistedHistory())
                return Result.success(
                    StudioTurnResult(
                        replyText = reply,
                        badge = badge,
                        notes = listOf(StudioTurnNote(true, clean), StudioTurnNote(false, reply, badge))
                    )
                )
            }
        }

        return executeGeminiTurn(
            displayUserPrompt = clean,
            modelUserPrompt = clean,
            attachments = emptyList(),
            currencySymbol = currencySymbol,
            currencyCode = currencyCode,
            forceScope = null
        )
    }

    private suspend fun executeGeminiTurn(
        displayUserPrompt: String,
        modelUserPrompt: String,
        attachments: List<PreparedChatAttachment>,
        currencySymbol: String,
        currencyCode: String,
        forceScope: AiToolScope?
    ): Result<StudioTurnResult> {
        val prefs = preferencesDataStore.getPreferencesOnce()
        val activePlan = repository.getActiveExpensePlanOnce()
        val scope = forceScope ?: AiIntentRouter.route(
            message = modelUserPrompt,
            hasAttachments = attachments.isNotEmpty(),
            hasActivePlanContext = activePlan != null,
            isHomeMoneyStudio = true
        )

        val dateIso = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        val userPayload = if (scope.includesFinanceContextHeader) {
            val savedAi = aiStateStore.current
            val profileBlock = FinancialFactClassifier.buildCompactProfileBlock(
                profile = savedAi.financialProfile,
                facts = savedAi.aiMemoryFacts
            )
            val planBlock = if (activePlan != null && scope == AiToolScope.MONEY_PLANNING) {
                "\n" + TokenSavingsFormatter.formatPlanCompact(activePlan, currencySymbol)
            } else {
                ""
            }
            val header = if (profileBlock.isNotEmpty()) "$profileBlock\n" else ""
            "$header[Today: $dateIso | $currencyCode $currencySymbol]$planBlock\n$modelUserPrompt"
        } else {
            modelUserPrompt
        }

        val allDecls = FinFlowAiToolRegistry.buildExpandedDeclarations()
        val scopedDecls = FinFlowAiToolRegistry.selectDeclarationsForScope(scope, allDecls)
        val systemInstruction = FinFlowAiToolRegistry.buildSystemInstruction(scope, isHomeMoneyStudio = true)

        val compactedHistory = TokenSavingsFormatter.compactHistory(loadPersistedHistory())

        val outcomeResult = geminiClient.startMultimodalChatTurn(
            history = compactedHistory,
            userTurnText = userPayload,
            attachments = attachments,
            systemInstruction = systemInstruction,
            functionDeclarations = scopedDecls,
            modelId = prefs.effectiveGeminiModelId,
            useExplicitCaching = prefs.aiExplicitCachingEnabled,
            cacheKeyTag = "studio_${scope.name}_${repository.currentDbRevision}",
            requiresConfirmation = { false },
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
                    persistTurn(displayUserPrompt, reply, badge, outcome.updatedHistory)
                    StudioTurnResult(
                        replyText = reply,
                        badge = badge,
                        notes = listOf(StudioTurnNote(true, displayUserPrompt), StudioTurnNote(false, reply, badge))
                    )
                }
                is GeminiToolTurnOutcome.AwaitingConfirmation -> {
                    val reply = outcome.prefaceText.ifBlank { "Please confirm this action in FinFlow Coach." }
                    persistTurn(displayUserPrompt, reply, scope.label, outcome.historyWithModelCall)
                    StudioTurnResult(
                        replyText = reply,
                        badge = scope.label,
                        notes = listOf(StudioTurnNote(true, displayUserPrompt), StudioTurnNote(false, reply))
                    )
                }
            }
        }
    }
}
