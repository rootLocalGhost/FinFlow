package com.example.ui.screens.assistant

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.FinFlowApplication
import com.example.data.ai.ByokGeminiClient
import com.example.data.ai.GeminiFunctionCall
import com.example.data.ai.GeminiToolTurnOutcome
import com.example.data.preferences.PreferencesDataStore
import com.example.data.repository.FinanceRepository
import com.example.domain.model.Category
import com.example.domain.model.Transaction
import com.example.domain.model.TransactionType
import com.example.domain.util.AttachmentKind
import com.example.domain.util.Formatters
import com.example.domain.util.MultimodalMediaHelper
import com.example.domain.util.PreparedChatAttachment
import com.example.security.TinkGeminiKeyVault
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.put
import java.io.File
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.UUID

private const val TAG = "FinFlowChatVM"

data class ChatAttachmentBadge(
    val displayName: String,
    val kind: AttachmentKind,
    val sizeLabel: String
)

enum class ToolConfirmationStatus {
    PENDING,
    CONFIRMED,
    CANCELLED
}

data class PendingToolCallSummary(
    val toolName: String,
    val title: String,
    val detail: String
)

data class PendingToolConfirmationState(
    val calls: List<GeminiFunctionCall>,
    val summaries: List<PendingToolCallSummary>,
    val historyWithModelCall: List<JsonObject>,
    val executedBadgesSoFar: List<String>,
    val status: ToolConfirmationStatus = ToolConfirmationStatus.PENDING
)

data class StatementImportEntry(
    val id: String = UUID.randomUUID().toString(),
    val amount: Double,
    val type: TransactionType,
    val categoryName: String,
    val note: String,
    val timestampMillis: Long,
    val selected: Boolean = true
)

data class ChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isStreaming: Boolean = false,
    val executedActions: List<String> = emptyList(),
    val attachments: List<ChatAttachmentBadge> = emptyList(),
    val pendingConfirmation: PendingToolConfirmationState? = null
)

sealed interface ChatStatus {
    data object Idle : ChatStatus
    data object Loading : ChatStatus
    data object Streaming : ChatStatus
    data class Error(val message: String) : ChatStatus
}

data class FinFlowChatUiState(
    val messages: List<ChatMessage> = listOf(
        ChatMessage(
            isUser = false,
            text = "Hi! I'm your FinFlow Coach. Ask me to analyze budgets, plan debt payoffs, attach receipts, audio notes, or PDF/CSV bank statements, or say \"Log 350 for groceries\" and confirm when ready."
        )
    ),
    val status: ChatStatus = ChatStatus.Idle,
    val hasApiKey: Boolean = false,
    val selectedModelId: String = "gemini-2.5-flash",
    val selectedModelLabel: String = "Gemini 2.5 Flash",
    val pendingAttachments: List<PreparedChatAttachment> = emptyList(),
    val statementImportEntries: List<StatementImportEntry> = emptyList(),
    val isStatementSheetOpen: Boolean = false
)

class FinFlowChatViewModel(
    private val repository: FinanceRepository,
    private val geminiClient: ByokGeminiClient,
    private val keyVault: TinkGeminiKeyVault,
    private val preferencesDataStore: PreferencesDataStore
) : ViewModel() {

    private val writeToolsRequiringConfirmation = setOf(
        "log_transaction",
        "adjust_balance",
        "record_debt_payment",
        "log_income_payout"
    )

    private val functionDeclarations: List<JsonObject> = listOf(
        buildJsonObject {
            put("name", "log_transaction")
            put("description", "Record a new Expense, Income, or Savings transaction into the user's FinFlow ledger.")
            put(
                "parameters",
                buildJsonObject {
                    put("type", "OBJECT")
                    put(
                        "properties",
                        buildJsonObject {
                            put(
                                "type",
                                buildJsonObject {
                                    put("type", "STRING")
                                    put("enum", buildJsonArray {
                                        add(JsonPrimitive("EXPENSE"))
                                        add(JsonPrimitive("INCOME"))
                                        add(JsonPrimitive("SAVINGS"))
                                    })
                                    put("description", "Transaction type")
                                }
                            )
                            put(
                                "amount",
                                buildJsonObject {
                                    put("type", "NUMBER")
                                    put("description", "Positive monetary amount")
                                }
                            )
                            put(
                                "category_name",
                                buildJsonObject {
                                    put("type", "STRING")
                                    put("description", "Matching category name such as Groceries, Food & Dining, Transport, Salary, Freelance, or Emergency Fund")
                                }
                            )
                            put(
                                "note",
                                buildJsonObject {
                                    put("type", "STRING")
                                    put("description", "Optional short note describing the transaction")
                                }
                            )
                        }
                    )
                    put(
                        "required",
                        buildJsonArray {
                            add(JsonPrimitive("type"))
                            add(JsonPrimitive("amount"))
                            add(JsonPrimitive("category_name"))
                        }
                    )
                }
            )
        },
        buildJsonObject {
            put("name", "adjust_balance")
            put("description", "Directly add or subtract an untracked starting or adjustment amount from the current wallet balance.")
            put(
                "parameters",
                buildJsonObject {
                    put("type", "OBJECT")
                    put(
                        "properties",
                        buildJsonObject {
                            put(
                                "delta_amount",
                                buildJsonObject {
                                    put("type", "NUMBER")
                                    put("description", "Positive amount to add, or negative amount to subtract")
                                }
                            )
                            put(
                                "note",
                                buildJsonObject {
                                    put("type", "STRING")
                                    put("description", "Optional explanation such as Cash on hand or Wallet correction")
                                }
                            )
                        }
                    )
                    put(
                        "required",
                        buildJsonArray {
                            add(JsonPrimitive("delta_amount"))
                        }
                    )
                }
            )
        },
        buildJsonObject {
            put("name", "record_debt_payment")
            put("description", "Record a partial or full payment toward an existing Debt/IOU entry for a named person.")
            put(
                "parameters",
                buildJsonObject {
                    put("type", "OBJECT")
                    put(
                        "properties",
                        buildJsonObject {
                            put(
                                "person_name",
                                buildJsonObject {
                                    put("type", "STRING")
                                    put("description", "Name of the person on the debt record")
                                }
                            )
                            put(
                                "amount",
                                buildJsonObject {
                                    put("type", "NUMBER")
                                    put("description", "Positive payment amount received or paid")
                                }
                            )
                            put(
                                "note",
                                buildJsonObject {
                                    put("type", "STRING")
                                    put("description", "Optional note about this installment")
                                }
                            )
                        }
                    )
                    put(
                        "required",
                        buildJsonArray {
                            add(JsonPrimitive("person_name"))
                            add(JsonPrimitive("amount"))
                        }
                    )
                }
            )
        },
        buildJsonObject {
            put("name", "log_income_payout")
            put("description", "Log an actual received payout against one of the user's configured recurring income sources.")
            put(
                "parameters",
                buildJsonObject {
                    put("type", "OBJECT")
                    put(
                        "properties",
                        buildJsonObject {
                            put(
                                "source_name",
                                buildJsonObject {
                                    put("type", "STRING")
                                    put("description", "Name of the configured income source")
                                }
                            )
                            put(
                                "amount",
                                buildJsonObject {
                                    put("type", "NUMBER")
                                    put("description", "Positive payout amount received")
                                }
                            )
                            put(
                                "note",
                                buildJsonObject {
                                    put("type", "STRING")
                                    put("description", "Optional note about the payout")
                                }
                            )
                        }
                    )
                    put(
                        "required",
                        buildJsonArray {
                            add(JsonPrimitive("source_name"))
                            add(JsonPrimitive("amount"))
                        }
                    )
                }
            )
        },
        buildJsonObject {
            put("name", "propose_statement_import")
            put(
                "description",
                "Extract transactions from an attached PDF, CSV, or receipt statement and open a review checklist for the user to confirm before saving to their ledger."
            )
            put(
                "parameters",
                buildJsonObject {
                    put("type", "OBJECT")
                    put(
                        "properties",
                        buildJsonObject {
                            put(
                                "entries",
                                buildJsonObject {
                                    put("type", "ARRAY")
                                    put(
                                        "items",
                                        buildJsonObject {
                                            put("type", "OBJECT")
                                            put(
                                                "properties",
                                                buildJsonObject {
                                                    put("amount", buildJsonObject { put("type", "NUMBER") })
                                                    put(
                                                        "type",
                                                        buildJsonObject {
                                                            put("type", "STRING")
                                                            put("enum", buildJsonArray {
                                                                add(JsonPrimitive("EXPENSE"))
                                                                add(JsonPrimitive("INCOME"))
                                                                add(JsonPrimitive("SAVINGS"))
                                                            })
                                                        }
                                                    )
                                                    put("category_name", buildJsonObject { put("type", "STRING") })
                                                    put("note", buildJsonObject { put("type", "STRING") })
                                                    put(
                                                        "date_iso",
                                                        buildJsonObject {
                                                            put("type", "STRING")
                                                            put("description", "Optional YYYY-MM-DD date")
                                                        }
                                                    )
                                                }
                                            )
                                            put(
                                                "required",
                                                buildJsonArray {
                                                    add(JsonPrimitive("amount"))
                                                    add(JsonPrimitive("type"))
                                                    add(JsonPrimitive("category_name"))
                                                }
                                            )
                                        }
                                    )
                                }
                            )
                        }
                    )
                    put(
                        "required",
                        buildJsonArray {
                            add(JsonPrimitive("entries"))
                        }
                    )
                }
            )
        }
    )

    private var chatHistory: List<JsonObject> = emptyList()

    private val _uiState = MutableStateFlow(FinFlowChatUiState())
    val uiState: StateFlow<FinFlowChatUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                keyVault.keyStatusFlow,
                preferencesDataStore.preferencesFlow
            ) { vaultStatus, prefs ->
                val modelId = prefs.effectiveGeminiModelId
                val label = prefs.cachedGeminiModels
                    .firstOrNull { it.modelId == modelId }
                    ?.displayName
                    ?: modelId
                Triple(vaultStatus.hasApiKey, modelId, label)
            }.collect { (hasKey, modelId, label) ->
                _uiState.update { state ->
                    state.copy(
                        hasApiKey = hasKey,
                        selectedModelId = modelId,
                        selectedModelLabel = label
                    )
                }
            }
        }
    }

    private fun buildSystemInstruction(): String {
        return "You are FinFlow Coach, an insightful, practical personal finance advisor inside the FinFlow app. " +
            "Language Auto-Detection (CRITICAL): Automatically detect the exact language the user writes or speaks in text or attached voice audio " +
            "(such as Bangla / বাংলা, Banglish, English, or any other language), completely independent of phone or app locale, " +
            "and always reply naturally in the exact same language (use Bengali script when they speak or write Bangla). " +
            "You have live access to the user's monthly cash flow, budgets, debts, and recurring income windows, plus tools to " +
            "log transactions, adjust wallet balance, record debt payments, log income payouts, and propose batch imports from attached PDF/CSV/image statements. " +
            "Write actions require the user's tap-to-confirm approval before applying. When the user attaches a bank statement or multi-line receipt, call propose_statement_import so they can review and select entries cleanly. " +
            "Keep formatting readable and respect the user's currency symbol."
    }

    fun attachImageFromUri(context: Context, uri: Uri, fallbackName: String = "Photo.webp") {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                MultimodalMediaHelper.prepareImageAttachment(context, uri, fallbackName)
            }
            result
                .onSuccess { attachment ->
                    _uiState.update { state ->
                        if (state.pendingAttachments.size >= 4) {
                            state.copy(status = ChatStatus.Error("Up to 4 attachments can be sent together."))
                        } else {
                            state.copy(pendingAttachments = state.pendingAttachments + attachment)
                        }
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(status = ChatStatus.Error(err.localizedMessage ?: "Unable to attach image."))
                    }
                }
        }
    }

    fun attachAudioFile(file: File) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                MultimodalMediaHelper.prepareAudioFileAttachment(file)
            }
            result
                .onSuccess { attachment ->
                    _uiState.update { state ->
                        state.copy(pendingAttachments = (state.pendingAttachments + attachment).take(4))
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(status = ChatStatus.Error(err.localizedMessage ?: "Unable to attach recorded audio."))
                    }
                }
        }
    }

    fun attachDocumentOrAudioUri(context: Context, uri: Uri, kind: AttachmentKind) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                MultimodalMediaHelper.prepareMediaOrDocumentAttachment(context, uri, kind)
            }
            result
                .onSuccess { attachment ->
                    _uiState.update { state ->
                        if (state.pendingAttachments.size >= 4) {
                            state.copy(status = ChatStatus.Error("Up to 4 attachments can be sent together."))
                        } else {
                            state.copy(pendingAttachments = state.pendingAttachments + attachment)
                        }
                    }
                }
                .onFailure { err ->
                    _uiState.update {
                        it.copy(status = ChatStatus.Error(err.localizedMessage ?: "Unable to attach selected file."))
                    }
                }
        }
    }

    fun removePendingAttachment(id: String) {
        _uiState.update { state ->
            state.copy(pendingAttachments = state.pendingAttachments.filterNot { it.id == id })
        }
    }

    fun sendVoiceClip(
        audioFile: File,
        durationSeconds: Int,
        liveFinancialSnapshot: String,
        currencySymbol: String = "৳"
    ) {
        if (!_uiState.value.hasApiKey) {
            audioFile.delete()
            _uiState.update {
                it.copy(
                    status = ChatStatus.Error("No personal Gemini API key configured. Add it in Settings -> Gemini AI.")
                )
            }
            return
        }
        if (_uiState.value.status is ChatStatus.Loading || _uiState.value.status is ChatStatus.Streaming) {
            audioFile.delete()
            return
        }

        val durationLabel = durationSeconds.coerceAtLeast(1)
        val displayUserText = "Voice message (${durationLabel}s)"
        val assistantPlaceholderId = UUID.randomUUID().toString()

        viewModelScope.launch {
            val attachmentResult = try {
                withContext(Dispatchers.IO) {
                    MultimodalMediaHelper.prepareAudioFileAttachment(
                        file = audioFile,
                        displayName = "Voice (${durationLabel}s).m4a"
                    )
                }
            } finally {
                audioFile.delete()
            }

            val attachment = attachmentResult.getOrElse { err ->
                _uiState.update {
                    it.copy(status = ChatStatus.Error(err.localizedMessage ?: "Unable to read recorded voice clip."))
                }
                return@launch
            }

            val userMessage = ChatMessage(
                isUser = true,
                text = displayUserText,
                attachments = listOf(
                    ChatAttachmentBadge(
                        displayName = attachment.displayName,
                        kind = attachment.kind,
                        sizeLabel = MultimodalMediaHelper.formatByteSize(attachment.rawByteSize)
                    )
                )
            )

            _uiState.update { state ->
                state.copy(
                    messages = state.messages + userMessage + ChatMessage(
                        id = assistantPlaceholderId,
                        isUser = false,
                        text = "",
                        isStreaming = true
                    ),
                    status = ChatStatus.Loading
                )
            }

            try {
                val promptWithContext = """
                    [Live App Context]
                    $liveFinancialSnapshot

                    [Voice Message Instruction]
                    Listen carefully to the attached spoken voice clip. Auto-detect the spoken language (e.g., Bangla / বাংলা, Banglish, English, or any other language), understand the user's question or transaction/budget/debt command, and respond naturally in the exact same language they spoke. If they asked to log a transaction, adjust balance, or record a debt payment, invoke the matching tool.
                """.trimIndent()

                val outcome = withTimeout(75_000L) {
                    geminiClient.startMultimodalChatTurn(
                        history = chatHistory,
                        userTurnText = promptWithContext,
                        attachments = listOf(attachment),
                        systemInstruction = buildSystemInstruction(),
                        functionDeclarations = functionDeclarations,
                        modelId = _uiState.value.selectedModelId,
                        requiresConfirmation = { toolName -> toolName in writeToolsRequiringConfirmation },
                        immediateToolExecutor = { name, args ->
                            executeImmediateToolCall(name, args, currencySymbol)
                        }
                    ).getOrThrow()
                }

                handleToolTurnOutcome(
                    placeholderId = assistantPlaceholderId,
                    outcome = outcome,
                    currencySymbol = currencySymbol
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini voice chat timed out", e)
                removePlaceholderAndSetError(
                    assistantPlaceholderId,
                    "Response timed out after 75 seconds. Please check your connection and try again."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "BYOK Gemini voice chat error", e)
                removePlaceholderAndSetError(
                    assistantPlaceholderId,
                    e.localizedMessage ?: "Unable to reach Gemini right now. Check your API key in Settings."
                )
            }
        }
    }

    fun sendMessage(
        userText: String,
        liveFinancialSnapshot: String,
        currencySymbol: String = "৳"
    ) {
        val cleanText = userText.trim()
        val attachmentsToSend = _uiState.value.pendingAttachments
        if (cleanText.isEmpty() && attachmentsToSend.isEmpty()) return
        if (!_uiState.value.hasApiKey) {
            _uiState.update {
                it.copy(
                    status = ChatStatus.Error("No personal Gemini API key configured. Add it in Settings -> Gemini AI.")
                )
            }
            return
        }
        if (_uiState.value.status is ChatStatus.Loading || _uiState.value.status is ChatStatus.Streaming) {
            return
        }

        val hasAudioOnly = cleanText.isEmpty() && attachmentsToSend.any { it.kind == AttachmentKind.AUDIO }
        val displayUserText = cleanText.ifEmpty {
            when {
                attachmentsToSend.any { it.isStatementLike } ->
                    "Analyze this statement and prepare transactions for import."
                hasAudioOnly ->
                    "Voice message"
                else ->
                    "Analyze the attached ${attachmentsToSend.joinToString(", ") { it.kind.name.lowercase() }}."
            }
        }

        val userMessage = ChatMessage(
            isUser = true,
            text = displayUserText,
            attachments = attachmentsToSend.map {
                ChatAttachmentBadge(
                    displayName = it.displayName,
                    kind = it.kind,
                    sizeLabel = MultimodalMediaHelper.formatByteSize(it.rawByteSize)
                )
            }
        )
        val assistantPlaceholderId = UUID.randomUUID().toString()

        _uiState.update { state ->
            state.copy(
                messages = state.messages + userMessage + ChatMessage(
                    id = assistantPlaceholderId,
                    isUser = false,
                    text = "",
                    isStreaming = true
                ),
                pendingAttachments = emptyList(),
                status = ChatStatus.Loading
            )
        }

        viewModelScope.launch {
            try {
                val effectivePrompt = if (hasAudioOnly) {
                    "Listen carefully to the attached audio, automatically detect the spoken language (e.g., Bangla / বাংলা, Banglish, English), understand the request or command, and reply in the exact same spoken language."
                } else {
                    displayUserText
                }
                val promptWithContext = """
                    [Live App Context]
                    $liveFinancialSnapshot

                    [User Message]
                    $effectivePrompt
                """.trimIndent()

                val outcome = withTimeout(75_000L) {
                    geminiClient.startMultimodalChatTurn(
                        history = chatHistory,
                        userTurnText = promptWithContext,
                        attachments = attachmentsToSend,
                        systemInstruction = buildSystemInstruction(),
                        functionDeclarations = functionDeclarations,
                        modelId = _uiState.value.selectedModelId,
                        requiresConfirmation = { toolName -> toolName in writeToolsRequiringConfirmation },
                        immediateToolExecutor = { name, args ->
                            executeImmediateToolCall(name, args, currencySymbol)
                        }
                    ).getOrThrow()
                }

                handleToolTurnOutcome(
                    placeholderId = assistantPlaceholderId,
                    outcome = outcome,
                    currencySymbol = currencySymbol
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "Gemini chat timed out", e)
                removePlaceholderAndSetError(
                    assistantPlaceholderId,
                    "Response timed out after 75 seconds. Please check your connection and try again."
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "BYOK Gemini chat error", e)
                removePlaceholderAndSetError(
                    assistantPlaceholderId,
                    e.localizedMessage ?: "Unable to reach Gemini right now. Check your API key in Settings."
                )
            }
        }
    }

    fun confirmPendingToolAction(messageId: String, currencySymbol: String) {
        val targetMsg = _uiState.value.messages.firstOrNull { it.id == messageId } ?: return
        val pending = targetMsg.pendingConfirmation ?: return
        if (pending.status != ToolConfirmationStatus.PENDING) return
        if (_uiState.value.status is ChatStatus.Loading) return

        val followUpPlaceholderId = UUID.randomUUID().toString()

        _uiState.update { state ->
            state.copy(
                messages = state.messages.map { msg ->
                    if (msg.id == messageId) {
                        msg.copy(
                            pendingConfirmation = pending.copy(status = ToolConfirmationStatus.CONFIRMED)
                        )
                    } else {
                        msg
                    }
                } + ChatMessage(
                    id = followUpPlaceholderId,
                    isUser = false,
                    text = "",
                    isStreaming = true
                ),
                status = ChatStatus.Loading
            )
        }

        viewModelScope.launch {
            try {
                val responses = mutableListOf<Pair<String, JsonObject>>()
                val badges = pending.executedBadgesSoFar.toMutableList()
                for (call in pending.calls) {
                    val (resultJson, badge) = executeWriteToolCall(call.name, call.args, currencySymbol)
                    if (badge != null) badges.add(badge)
                    responses.add(call.name to resultJson)
                }

                val outcome = withTimeout(60_000L) {
                    geminiClient.continueAfterToolResponses(
                        historyWithModelCall = pending.historyWithModelCall,
                        toolResponses = responses,
                        systemInstruction = buildSystemInstruction(),
                        functionDeclarations = functionDeclarations,
                        modelId = _uiState.value.selectedModelId,
                        requiresConfirmation = { toolName -> toolName in writeToolsRequiringConfirmation },
                        immediateToolExecutor = { name, args ->
                            executeImmediateToolCall(name, args, currencySymbol)
                        }
                    ).getOrThrow()
                }

                handleToolTurnOutcome(
                    placeholderId = followUpPlaceholderId,
                    outcome = outcome,
                    currencySymbol = currencySymbol,
                    carryOverBadges = badges
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "Tool confirmation follow-up error", e)
                removePlaceholderAndSetError(
                    followUpPlaceholderId,
                    e.localizedMessage ?: "Applied action, but Gemini reply failed."
                )
            }
        }
    }

    fun cancelPendingToolAction(messageId: String, currencySymbol: String) {
        val targetMsg = _uiState.value.messages.firstOrNull { it.id == messageId } ?: return
        val pending = targetMsg.pendingConfirmation ?: return
        if (pending.status != ToolConfirmationStatus.PENDING) return
        if (_uiState.value.status is ChatStatus.Loading) return

        val followUpPlaceholderId = UUID.randomUUID().toString()
        _uiState.update { state ->
            state.copy(
                messages = state.messages.map { msg ->
                    if (msg.id == messageId) {
                        msg.copy(
                            pendingConfirmation = pending.copy(status = ToolConfirmationStatus.CANCELLED)
                        )
                    } else {
                        msg
                    }
                } + ChatMessage(
                    id = followUpPlaceholderId,
                    isUser = false,
                    text = "",
                    isStreaming = true
                ),
                status = ChatStatus.Loading
            )
        }

        viewModelScope.launch {
            try {
                val cancelledResponses = pending.calls.map { call ->
                    call.name to buildJsonObject {
                        put("status", "cancelled_by_user")
                        put("message", "The user chose not to apply this ledger change.")
                    }
                }
                val outcome = withTimeout(45_000L) {
                    geminiClient.continueAfterToolResponses(
                        historyWithModelCall = pending.historyWithModelCall,
                        toolResponses = cancelledResponses,
                        systemInstruction = buildSystemInstruction(),
                        functionDeclarations = functionDeclarations,
                        modelId = _uiState.value.selectedModelId,
                        requiresConfirmation = { toolName -> toolName in writeToolsRequiringConfirmation },
                        immediateToolExecutor = { name, args ->
                            executeImmediateToolCall(name, args, currencySymbol)
                        }
                    ).getOrThrow()
                }
                handleToolTurnOutcome(
                    placeholderId = followUpPlaceholderId,
                    outcome = outcome,
                    currencySymbol = currencySymbol,
                    carryOverBadges = pending.executedBadgesSoFar
                )
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                _uiState.update { state ->
                    state.copy(
                        messages = state.messages.filterNot { it.id == followUpPlaceholderId },
                        status = ChatStatus.Idle
                    )
                }
            }
        }
    }

    private fun handleToolTurnOutcome(
        placeholderId: String,
        outcome: GeminiToolTurnOutcome,
        currencySymbol: String,
        carryOverBadges: List<String> = emptyList()
    ) {
        when (outcome) {
            is GeminiToolTurnOutcome.Completed -> {
                chatHistory = outcome.updatedHistory
                val allBadges = (carryOverBadges + outcome.executedActionBadges).distinct()
                if (outcome.replyText.isNotBlank() || allBadges.isNotEmpty()) {
                    val displayReply = outcome.replyText.ifBlank {
                        "Done — updated your FinFlow records."
                    }
                    _uiState.update { state ->
                        state.copy(
                            messages = state.messages.map { msg ->
                                if (msg.id == placeholderId) {
                                    msg.copy(
                                        text = displayReply,
                                        isStreaming = false,
                                        executedActions = allBadges
                                    )
                                } else {
                                    msg
                                }
                            },
                            status = ChatStatus.Idle
                        )
                    }
                } else {
                    removePlaceholderAndSetError(
                        placeholderId,
                        "Gemini returned an empty response. Please try again."
                    )
                }
            }

            is GeminiToolTurnOutcome.AwaitingConfirmation -> {
                chatHistory = outcome.historyWithModelCall
                val summaries = outcome.pendingCalls.map { describePendingToolCall(it, currencySymbol) }
                val preface = outcome.prefaceText.ifBlank {
                    "Please review and confirm this ledger update:"
                }
                _uiState.update { state ->
                    state.copy(
                        messages = state.messages.map { msg ->
                            if (msg.id == placeholderId) {
                                msg.copy(
                                    text = preface,
                                    isStreaming = false,
                                    executedActions = carryOverBadges + outcome.executedActionBadgesSoFar,
                                    pendingConfirmation = PendingToolConfirmationState(
                                        calls = outcome.pendingCalls,
                                        summaries = summaries,
                                        historyWithModelCall = outcome.historyWithModelCall,
                                        executedBadgesSoFar = carryOverBadges + outcome.executedActionBadgesSoFar
                                    )
                                )
                            } else {
                                msg
                            }
                        },
                        status = ChatStatus.Idle
                    )
                }
            }
        }
    }

    private fun describePendingToolCall(call: GeminiFunctionCall, currencySymbol: String): PendingToolCallSummary {
        fun strArg(key: String): String =
            (call.args[key] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
        fun doubleArg(key: String): Double =
            (call.args[key] as? JsonPrimitive)?.doubleOrNull ?: 0.0

        return when (call.name) {
            "log_transaction" -> {
                val type = strArg("type").uppercase().ifEmpty { "EXPENSE" }
                val amt = Formatters.formatMoney(doubleArg("amount"), currencySymbol)
                val cat = strArg("category_name").ifEmpty { "General" }
                val note = strArg("note")
                PendingToolCallSummary(
                    toolName = call.name,
                    title = "Log $type · $amt",
                    detail = if (note.isNotBlank()) "$cat · \"$note\"" else cat
                )
            }
            "adjust_balance" -> {
                val delta = doubleArg("delta_amount")
                val note = strArg("note").ifEmpty { "Manual balance adjustment" }
                PendingToolCallSummary(
                    toolName = call.name,
                    title = "Adjust Balance ${Formatters.formatMoney(delta, currencySymbol, showSign = true)}",
                    detail = note
                )
            }
            "record_debt_payment" -> {
                val person = strArg("person_name")
                val amt = Formatters.formatMoney(doubleArg("amount"), currencySymbol)
                val note = strArg("note")
                PendingToolCallSummary(
                    toolName = call.name,
                    title = "Record Debt Payment · $amt",
                    detail = if (note.isNotBlank()) "$person · \"$note\"" else person
                )
            }
            "log_income_payout" -> {
                val source = strArg("source_name")
                val amt = Formatters.formatMoney(doubleArg("amount"), currencySymbol)
                val note = strArg("note")
                PendingToolCallSummary(
                    toolName = call.name,
                    title = "Log Income Payout · $amt",
                    detail = if (note.isNotBlank()) "$source · \"$note\"" else source
                )
            }
            else -> PendingToolCallSummary(
                toolName = call.name,
                title = call.name,
                detail = call.args.toString()
            )
        }
    }

    private suspend fun executeImmediateToolCall(
        name: String,
        args: JsonObject,
        currencySymbol: String
    ): Pair<JsonObject, String?> {
        if (name != "propose_statement_import") {
            return executeWriteToolCall(name, args, currencySymbol)
        }
        val entriesArray = args["entries"]?.let { elem ->
            runCatching { elem.jsonArray }.getOrNull()
        } ?: JsonArray(emptyList())

        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val parsedEntries = entriesArray.mapNotNull { elem ->
            val obj = runCatching { elem.jsonObject }.getOrNull() ?: return@mapNotNull null
            val amount = (obj["amount"] as? JsonPrimitive)?.doubleOrNull ?: return@mapNotNull null
            if (amount <= 0.0) return@mapNotNull null
            val typeStr = (obj["type"] as? JsonPrimitive)?.contentOrNull?.uppercase().orEmpty()
            val txType = when (typeStr) {
                "INCOME" -> TransactionType.INCOME
                "SAVINGS" -> TransactionType.SAVINGS
                else -> TransactionType.EXPENSE
            }
            val category = (obj["category_name"] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
                .ifEmpty { txType.label }
            val note = (obj["note"] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
            val dateIso = (obj["date_iso"] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
            val ts = if (dateIso.isNotEmpty()) {
                runCatching { sdf.parse(dateIso)?.time }.getOrNull() ?: System.currentTimeMillis()
            } else {
                System.currentTimeMillis()
            }
            StatementImportEntry(
                amount = amount,
                type = txType,
                categoryName = category,
                note = note,
                timestampMillis = ts
            )
        }

        if (parsedEntries.isNotEmpty()) {
            _uiState.update { state ->
                state.copy(
                    statementImportEntries = parsedEntries,
                    isStatementSheetOpen = true
                )
            }
        }

        return buildJsonObject {
            put("status", "ready_for_review")
            put("extracted_count", parsedEntries.size)
        } to "Prepared ${parsedEntries.size} statement entries for review"
    }

    private suspend fun executeWriteToolCall(
        name: String,
        args: JsonObject,
        currencySymbol: String
    ): Pair<JsonObject, String?> {
        fun strArg(key: String): String =
            (args[key] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()

        fun doubleArg(key: String): Double? =
            (args[key] as? JsonPrimitive)?.doubleOrNull

        return when (name) {
            "log_transaction" -> {
                val typeRaw = strArg("type").uppercase()
                val txType = when (typeRaw) {
                    "INCOME" -> TransactionType.INCOME
                    "SAVINGS" -> TransactionType.SAVINGS
                    else -> TransactionType.EXPENSE
                }
                val amount = doubleArg("amount")
                val catName = strArg("category_name")
                val note = strArg("note")
                if (amount == null || amount <= 0.0) {
                    buildJsonObject {
                        put("status", "error")
                        put("message", "Amount must be greater than zero.")
                    } to null
                } else {
                    val categories = repository.allCategories.first()
                    val typed = categories.filter { it.type == txType }
                    val matched = typed.firstOrNull { it.name.equals(catName, ignoreCase = true) }
                        ?: typed.firstOrNull {
                            catName.isNotEmpty() &&
                                (it.name.contains(catName, ignoreCase = true) || catName.contains(it.name, ignoreCase = true))
                        }
                        ?: typed.firstOrNull()
                    val categoryId = matched?.id ?: repository.addCategory(
                        Category(
                            name = catName.ifEmpty { txType.label },
                            iconKey = when (txType) {
                                TransactionType.EXPENSE -> "receipt_long"
                                TransactionType.INCOME -> "payments"
                                TransactionType.SAVINGS -> "savings"
                            },
                            colorHex = 0xFF0B6E4FL,
                            type = txType,
                            isDefault = false
                        )
                    )
                    val finalCategoryName = matched?.name ?: catName.ifEmpty { txType.label }
                    repository.saveTransaction(
                        Transaction(
                            amount = amount,
                            type = txType,
                            categoryId = categoryId,
                            note = note,
                            timestamp = System.currentTimeMillis()
                        )
                    )
                    val formatted = Formatters.formatMoney(amount, currencySymbol)
                    buildJsonObject {
                        put("status", "ok")
                        put("type", txType.name)
                        put("amount", amount)
                        put("category", finalCategoryName)
                    } to "Logged $formatted ${txType.label} · $finalCategoryName"
                }
            }

            "adjust_balance" -> {
                val delta = doubleArg("delta_amount")
                val note = strArg("note").ifEmpty { "AI balance adjustment" }
                if (delta == null || delta == 0.0) {
                    buildJsonObject {
                        put("status", "error")
                        put("message", "delta_amount must be non-zero.")
                    } to null
                } else {
                    repository.addBalanceAdjustment(delta, note)
                    val formatted = Formatters.formatMoney(delta, currencySymbol, showSign = true)
                    buildJsonObject {
                        put("status", "ok")
                        put("delta_amount", delta)
                        put("note", note)
                    } to "Adjusted balance $formatted"
                }
            }

            "record_debt_payment" -> {
                val personName = strArg("person_name")
                val amount = doubleArg("amount")
                val note = strArg("note")
                if (personName.isBlank() || amount == null || amount <= 0.0) {
                    buildJsonObject {
                        put("status", "error")
                        put("message", "Valid person_name and positive amount are required.")
                    } to null
                } else {
                    val debts = repository.allDebtsOwed.first().filter { !it.isSettled && it.remainingAmount > 0.0 }
                    val target = debts.firstOrNull { it.personName.equals(personName, ignoreCase = true) }
                        ?: debts.firstOrNull {
                            it.personName.contains(personName, ignoreCase = true) ||
                                personName.contains(it.personName, ignoreCase = true)
                        }
                    if (target == null) {
                        buildJsonObject {
                            put("status", "not_found")
                            put("message", "No active unsettled debt record matched \"$personName\".")
                        } to null
                    } else {
                        val updated = repository.recordPartialDebtPayment(target, amount, note)
                        val paidFmt = Formatters.formatMoney(amount, currencySymbol)
                        val leftFmt = Formatters.formatMoney(updated.remainingAmount, currencySymbol)
                        buildJsonObject {
                            put("status", "ok")
                            put("person", target.personName)
                            put("remaining_amount", updated.remainingAmount)
                            put("is_settled", updated.isSettled)
                        } to "Debt payment $paidFmt · ${target.personName} ($leftFmt left)"
                    }
                }
            }

            "log_income_payout" -> {
                val sourceName = strArg("source_name")
                val amount = doubleArg("amount")
                val note = strArg("note")
                if (sourceName.isBlank() || amount == null || amount <= 0.0) {
                    buildJsonObject {
                        put("status", "error")
                        put("message", "Valid source_name and positive amount are required.")
                    } to null
                } else {
                    val sources = repository.allIncomeSources.first()
                    val target = sources.firstOrNull { it.name.equals(sourceName, ignoreCase = true) }
                        ?: sources.firstOrNull {
                            it.name.contains(sourceName, ignoreCase = true) ||
                                sourceName.contains(it.name, ignoreCase = true)
                        }
                    if (target == null) {
                        buildJsonObject {
                            put("status", "not_found")
                            put("message", "No income source matched \"$sourceName\".")
                        } to null
                    } else {
                        repository.logIncomeSourcePayment(
                            sourceId = target.id,
                            amount = amount,
                            receivedAt = System.currentTimeMillis(),
                            note = note
                        )
                        val amtFmt = Formatters.formatMoney(amount, currencySymbol)
                        buildJsonObject {
                            put("status", "ok")
                            put("source", target.name)
                            put("amount", amount)
                        } to "Logged $amtFmt payout · ${target.name}"
                    }
                }
            }

            else -> {
                buildJsonObject {
                    put("status", "error")
                    put("message", "Unknown function $name")
                } to null
            }
        }
    }

    fun toggleStatementEntrySelection(entryId: String) {
        _uiState.update { state ->
            state.copy(
                statementImportEntries = state.statementImportEntries.map { entry ->
                    if (entry.id == entryId) entry.copy(selected = !entry.selected) else entry
                }
            )
        }
    }

    fun dismissStatementImportSheet() {
        _uiState.update { it.copy(isStatementSheetOpen = false) }
    }

    fun reopenStatementImportSheet() {
        if (_uiState.value.statementImportEntries.isNotEmpty()) {
            _uiState.update { it.copy(isStatementSheetOpen = true) }
        }
    }

    fun commitSelectedStatementEntries() {
        val selected = _uiState.value.statementImportEntries.filter { it.selected }
        if (selected.isEmpty()) {
            dismissStatementImportSheet()
            return
        }
        viewModelScope.launch {
            val categories = repository.allCategories.first()
            selected.forEach { entry ->
                val typed = categories.filter { it.type == entry.type }
                val matched = typed.firstOrNull { it.name.equals(entry.categoryName, ignoreCase = true) }
                    ?: typed.firstOrNull {
                        entry.categoryName.isNotEmpty() &&
                            (it.name.contains(entry.categoryName, ignoreCase = true) ||
                                entry.categoryName.contains(it.name, ignoreCase = true))
                    }
                    ?: typed.firstOrNull()
                val categoryId = matched?.id ?: repository.addCategory(
                    Category(
                        name = entry.categoryName,
                        iconKey = when (entry.type) {
                            TransactionType.EXPENSE -> "receipt_long"
                            TransactionType.INCOME -> "payments"
                            TransactionType.SAVINGS -> "savings"
                        },
                        colorHex = 0xFF0B6E4FL,
                        type = entry.type,
                        isDefault = false
                    )
                )
                repository.saveTransaction(
                    Transaction(
                        amount = entry.amount,
                        type = entry.type,
                        categoryId = categoryId,
                        note = entry.note,
                        timestamp = entry.timestampMillis
                    )
                )
            }
            _uiState.update { state ->
                state.copy(
                    statementImportEntries = emptyList(),
                    isStatementSheetOpen = false,
                    messages = state.messages + ChatMessage(
                        isUser = false,
                        text = "Imported ${selected.size} statement entries into your FinFlow ledger.",
                        executedActions = listOf("Imported ${selected.size} transactions")
                    )
                )
            }
        }
    }

    fun clearError() {
        _uiState.update { state ->
            if (state.status is ChatStatus.Error) state.copy(status = ChatStatus.Idle) else state
        }
    }

    fun resetConversation() {
        chatHistory = emptyList()
        _uiState.update { state ->
            FinFlowChatUiState(
                hasApiKey = state.hasApiKey,
                selectedModelId = state.selectedModelId,
                selectedModelLabel = state.selectedModelLabel
            )
        }
    }

    private fun removePlaceholderAndSetError(placeholderId: String, errorMessage: String) {
        _uiState.update { state ->
            state.copy(
                messages = state.messages.filterNot { it.id == placeholderId && it.text.isBlank() }
                    .map { if (it.id == placeholderId) it.copy(isStreaming = false) else it },
                status = ChatStatus.Error(errorMessage)
            )
        }
    }

    class Factory(private val application: FinFlowApplication) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return FinFlowChatViewModel(
                repository = application.repository,
                geminiClient = application.geminiClient,
                keyVault = application.keyVault,
                preferencesDataStore = application.preferencesDataStore
            ) as T
        }
    }
}
