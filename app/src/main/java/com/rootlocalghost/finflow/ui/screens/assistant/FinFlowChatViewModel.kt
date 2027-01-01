package com.rootlocalghost.finflow.ui.screens.assistant

import android.content.Context
import android.net.Uri
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.rootlocalghost.finflow.FinFlowApplication
import com.rootlocalghost.finflow.data.ai.AiTokenUsage
import com.rootlocalghost.finflow.data.ai.ByokGeminiClient
import com.rootlocalghost.finflow.data.ai.GeminiFunctionCall
import com.rootlocalghost.finflow.data.ai.GeminiToolTurnOutcome
import com.rootlocalghost.finflow.data.local.AiStateStore
import com.rootlocalghost.finflow.data.local.PersistedChatAttachment
import com.rootlocalghost.finflow.data.local.PersistedChatMessage
import com.rootlocalghost.finflow.data.preferences.PreferencesDataStore
import com.rootlocalghost.finflow.data.repository.FinanceRepository
import com.rootlocalghost.finflow.domain.ai.AiIntentRouter
import com.rootlocalghost.finflow.domain.ai.AiToolScope
import com.rootlocalghost.finflow.domain.ai.FinFlowAiToolRegistry
import com.rootlocalghost.finflow.domain.ai.FinancialFactClassifier
import com.rootlocalghost.finflow.domain.ai.LocalCommandFastPath
import com.rootlocalghost.finflow.domain.ai.LocalFastPathAction
import com.rootlocalghost.finflow.domain.ai.TokenSavingsFormatter
import com.rootlocalghost.finflow.domain.model.AppFontStyle
import com.rootlocalghost.finflow.domain.model.Category
import com.rootlocalghost.finflow.domain.model.CategoryBudget
import com.rootlocalghost.finflow.domain.model.CustomReminderSchedule
import com.rootlocalghost.finflow.domain.model.DebtDirection
import com.rootlocalghost.finflow.domain.model.DebtOwed
import com.rootlocalghost.finflow.domain.model.IncomeFrequency
import com.rootlocalghost.finflow.domain.model.IncomeSource
import com.rootlocalghost.finflow.domain.model.PaletteStyle
import com.rootlocalghost.finflow.domain.model.ThemeMode
import com.rootlocalghost.finflow.domain.model.Transaction
import com.rootlocalghost.finflow.domain.model.TransactionType
import com.rootlocalghost.finflow.domain.util.AttachmentKind
import com.rootlocalghost.finflow.domain.util.Formatters
import com.rootlocalghost.finflow.domain.util.MultimodalMediaHelper
import com.rootlocalghost.finflow.domain.util.PreparedChatAttachment
import com.rootlocalghost.finflow.security.TinkGeminiKeyVault
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.booleanOrNull
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.doubleOrNull
import kotlinx.serialization.json.intOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.longOrNull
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
    val pendingConfirmation: PendingToolConfirmationState? = null,
    val metaBadge: String? = null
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
    val selectedModelId: String = "gemini-flash-lite-latest",
    val selectedModelLabel: String = "Gemini Flash-Lite Latest",
    val voiceAutoSend: Boolean = false,
    val aiAutoExecuteTools: Boolean = false,
    val pendingAttachments: List<PreparedChatAttachment> = emptyList(),
    val statementImportEntries: List<StatementImportEntry> = emptyList(),
    val isStatementSheetOpen: Boolean = false
)

class FinFlowChatViewModel(
    private val repository: FinanceRepository,
    private val geminiClient: ByokGeminiClient,
    private val keyVault: TinkGeminiKeyVault,
    private val preferencesDataStore: PreferencesDataStore,
    private val appContext: Context? = null
) : ViewModel() {

    private val writeToolsRequiringConfirmation = setOf(
        "log_transaction",
        "update_transaction",
        "delete_transaction",
        "adjust_balance",
        "add_debt_person",
        "record_debt_payment",
        "mark_debt_settled",
        "create_income_source",
        "update_income_source",
        "log_income_payout",
        "set_category_budget",
        "manage_custom_reminder",
        "manage_recurring_bill",
        "delete_debt_person",
        "delete_income_source",
        "create_category",
        "update_app_settings"
    ) + FinFlowAiToolRegistry.expandedWriteToolsRequiringConfirmation

    private var activeTurnScope: AiToolScope = AiToolScope.FULL
    private var lastTurnTokenUsage: AiTokenUsage = AiTokenUsage()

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
                    put("required", buildJsonArray { add(JsonPrimitive("entries")) })
                }
            )
        },
        buildJsonObject {
            put("name", "list_transactions")
            put("description", "List or filter the user's recent transactions by type, category, or search text.")
            put("parameters", buildJsonObject {
                put("type", "OBJECT")
                put("properties", buildJsonObject {
                    put("type", buildJsonObject {
                        put("type", "STRING")
                        put("enum", buildJsonArray { add(JsonPrimitive("EXPENSE")); add(JsonPrimitive("INCOME")); add(JsonPrimitive("SAVINGS")) })
                    })
                    put("category_name", buildJsonObject { put("type", "STRING") })
                    put("query", buildJsonObject { put("type", "STRING") })
                    put("limit", buildJsonObject { put("type", "INTEGER") })
                })
            })
        },
        buildJsonObject {
            put("name", "update_transaction")
            put("description", "Update an existing transaction's amount, category, type, or note by transaction_id.")
            put("parameters", buildJsonObject {
                put("type", "OBJECT")
                put("properties", buildJsonObject {
                    put("transaction_id", buildJsonObject { put("type", "INTEGER") })
                    put("amount", buildJsonObject { put("type", "NUMBER") })
                    put("type", buildJsonObject { put("type", "STRING") })
                    put("category_name", buildJsonObject { put("type", "STRING") })
                    put("note", buildJsonObject { put("type", "STRING") })
                })
                put("required", buildJsonArray { add(JsonPrimitive("transaction_id")) })
            })
        },
        buildJsonObject {
            put("name", "delete_transaction")
            put("description", "Delete a transaction from the ledger by transaction_id.")
            put("parameters", buildJsonObject {
                put("type", "OBJECT")
                put("properties", buildJsonObject {
                    put("transaction_id", buildJsonObject { put("type", "INTEGER") })
                })
                put("required", buildJsonArray { add(JsonPrimitive("transaction_id")) })
            })
        },
        buildJsonObject {
            put("name", "add_debt_person")
            put("description", "Add a new owed money / debt entry (someone owes the user, or user owes someone).")
            put("parameters", buildJsonObject {
                put("type", "OBJECT")
                put("properties", buildJsonObject {
                    put("person_name", buildJsonObject { put("type", "STRING") })
                    put("total_amount", buildJsonObject { put("type", "NUMBER") })
                    put("direction", buildJsonObject {
                        put("type", "STRING")
                        put("enum", buildJsonArray { add(JsonPrimitive("OWED_BY_OTHERS")); add(JsonPrimitive("OWED_TO_OTHERS")) })
                    })
                    put("note", buildJsonObject { put("type", "STRING") })
                })
                put("required", buildJsonArray { add(JsonPrimitive("person_name")); add(JsonPrimitive("total_amount")) })
            })
        },
        buildJsonObject {
            put("name", "mark_debt_settled")
            put("description", "Mark an active debt/IOU record for a person as fully settled.")
            put("parameters", buildJsonObject {
                put("type", "OBJECT")
                put("properties", buildJsonObject {
                    put("person_name", buildJsonObject { put("type", "STRING") })
                })
                put("required", buildJsonArray { add(JsonPrimitive("person_name")) })
            })
        },
        buildJsonObject {
            put("name", "create_income_source")
            put("description", "Create a new recurring income source with expected amount and payout window.")
            put("parameters", buildJsonObject {
                put("type", "OBJECT")
                put("properties", buildJsonObject {
                    put("name", buildJsonObject { put("type", "STRING") })
                    put("expected_amount", buildJsonObject { put("type", "NUMBER") })
                    put("start_day", buildJsonObject { put("type", "INTEGER") })
                    put("end_day", buildJsonObject { put("type", "INTEGER") })
                    put("frequency", buildJsonObject {
                        put("type", "STRING")
                        put("enum", buildJsonArray { add(JsonPrimitive("MONTHLY")); add(JsonPrimitive("BIWEEKLY")); add(JsonPrimitive("WEEKLY")); add(JsonPrimitive("CUSTOM")) })
                    })
                    put("note", buildJsonObject { put("type", "STRING") })
                })
                put("required", buildJsonArray { add(JsonPrimitive("name")); add(JsonPrimitive("expected_amount")) })
            })
        },
        buildJsonObject {
            put("name", "update_income_source")
            put("description", "Update an existing income source's expected amount, payout window, or active status.")
            put("parameters", buildJsonObject {
                put("type", "OBJECT")
                put("properties", buildJsonObject {
                    put("source_name", buildJsonObject { put("type", "STRING") })
                    put("expected_amount", buildJsonObject { put("type", "NUMBER") })
                    put("start_day", buildJsonObject { put("type", "INTEGER") })
                    put("end_day", buildJsonObject { put("type", "INTEGER") })
                    put("is_active", buildJsonObject { put("type", "BOOLEAN") })
                })
                put("required", buildJsonArray { add(JsonPrimitive("source_name")) })
            })
        },
        buildJsonObject {
            put("name", "set_category_budget")
            put("description", "Set or update the monthly spending budget limit for a category.")
            put("parameters", buildJsonObject {
                put("type", "OBJECT")
                put("properties", buildJsonObject {
                    put("category_name", buildJsonObject { put("type", "STRING") })
                    put("monthly_limit", buildJsonObject { put("type", "NUMBER") })
                    put("warning_percent", buildJsonObject { put("type", "INTEGER") })
                })
                put("required", buildJsonArray { add(JsonPrimitive("category_name")); add(JsonPrimitive("monthly_limit")) })
            })
        },
        buildJsonObject {
            put("name", "manage_custom_reminder")
            put("description", "Create, update, or delete a custom daily reminder notification schedule.")
            put("parameters", buildJsonObject {
                put("type", "OBJECT")
                put("properties", buildJsonObject {
                    put("action", buildJsonObject {
                        put("type", "STRING")
                        put("enum", buildJsonArray { add(JsonPrimitive("create")); add(JsonPrimitive("update")); add(JsonPrimitive("delete")) })
                    })
                    put("id", buildJsonObject { put("type", "STRING") })
                    put("hour", buildJsonObject { put("type", "INTEGER") })
                    put("minute", buildJsonObject { put("type", "INTEGER") })
                    put("enabled", buildJsonObject { put("type", "BOOLEAN") })
                })
                put("required", buildJsonArray { add(JsonPrimitive("action")) })
            })
        },
        buildJsonObject {
            put("name", "update_app_settings")
            put("description", "Toggle or update app appearance and display settings (theme, AMOLED, dynamic color, palette, font, smooth motion, harmonize_category_colors, floating_gemini_pill_transparent).")
            put("parameters", buildJsonObject {
                put("type", "OBJECT")
                put("properties", buildJsonObject {
                    put("theme_mode", buildJsonObject { put("type", "STRING") })
                    put("amoled_black", buildJsonObject { put("type", "BOOLEAN") })
                    put("use_dynamic_color", buildJsonObject { put("type", "BOOLEAN") })
                    put("palette_style", buildJsonObject { put("type", "STRING") })
                    put("font_style", buildJsonObject { put("type", "STRING") })
                    put("unlock_high_refresh_rate", buildJsonObject { put("type", "BOOLEAN") })
                    put("harmonize_category_colors", buildJsonObject { put("type", "BOOLEAN") })
                    put("floating_gemini_pill_transparent", buildJsonObject { put("type", "BOOLEAN") })
                })
            })
        },
        buildJsonObject {
            put("name", "manage_recurring_bill")
            put("description", "Create, log now, toggle active/auto-log, or delete a recurring monthly bill.")
            put("parameters", buildJsonObject {
                put("type", "OBJECT")
                put("properties", buildJsonObject {
                    put("action", buildJsonObject {
                        put("type", "STRING")
                        put("enum", buildJsonArray {
                            add(JsonPrimitive("create"))
                            add(JsonPrimitive("log_now"))
                            add(JsonPrimitive("toggle_active"))
                            add(JsonPrimitive("toggle_auto_log"))
                            add(JsonPrimitive("delete"))
                        })
                    })
                    put("title", buildJsonObject { put("type", "STRING") })
                    put("amount", buildJsonObject { put("type", "NUMBER") })
                    put("category_name", buildJsonObject { put("type", "STRING") })
                    put("due_day_of_month", buildJsonObject { put("type", "INTEGER") })
                    put("auto_log_enabled", buildJsonObject { put("type", "BOOLEAN") })
                    put("note", buildJsonObject { put("type", "STRING") })
                })
                put("required", buildJsonArray { add(JsonPrimitive("action")); add(JsonPrimitive("title")) })
            })
        },
        buildJsonObject {
            put("name", "delete_debt_person")
            put("description", "Delete a debt/IOU record by person name.")
            put("parameters", buildJsonObject {
                put("type", "OBJECT")
                put("properties", buildJsonObject {
                    put("person_name", buildJsonObject { put("type", "STRING") })
                })
                put("required", buildJsonArray { add(JsonPrimitive("person_name")) })
            })
        },
        buildJsonObject {
            put("name", "delete_income_source")
            put("description", "Delete a recurring income source by name.")
            put("parameters", buildJsonObject {
                put("type", "OBJECT")
                put("properties", buildJsonObject {
                    put("name", buildJsonObject { put("type", "STRING") })
                })
                put("required", buildJsonArray { add(JsonPrimitive("name")) })
            })
        },
        buildJsonObject {
            put("name", "create_category")
            put("description", "Create a custom transaction category for EXPENSE, INCOME, or SAVINGS.")
            put("parameters", buildJsonObject {
                put("type", "OBJECT")
                put("properties", buildJsonObject {
                    put("name", buildJsonObject { put("type", "STRING") })
                    put("type", buildJsonObject {
                        put("type", "STRING")
                        put("enum", buildJsonArray {
                            add(JsonPrimitive("EXPENSE"))
                            add(JsonPrimitive("INCOME"))
                            add(JsonPrimitive("SAVINGS"))
                        })
                    })
                })
                put("required", buildJsonArray { add(JsonPrimitive("name")); add(JsonPrimitive("type")) })
            })
        }
    )

    private val aiStateStore: AiStateStore? = appContext?.let { AiStateStore.getInstance(it) }
    private val historyJson = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private var chatHistory: List<JsonObject> = emptyList()

    private val _uiState = MutableStateFlow(FinFlowChatUiState())
    val uiState: StateFlow<FinFlowChatUiState> = _uiState.asStateFlow()

    @OptIn(kotlinx.coroutines.FlowPreview::class)
    private fun startChatPersistence() {
        val store = aiStateStore ?: return
        // Hydrate saved conversation and model turn history on startup.
        val saved = store.current
        if (saved.chatMessages.isNotEmpty()) {
            val restoredMessages = saved.chatMessages.map { msg ->
                ChatMessage(
                    id = msg.id,
                    isUser = msg.isUser,
                    text = msg.text,
                    timestamp = msg.timestamp,
                    isStreaming = false,
                    executedActions = msg.executedActions,
                    attachments = msg.attachments.map { att ->
                        val kind = runCatching { AttachmentKind.valueOf(att.kindName) }
                            .getOrDefault(AttachmentKind.DOCUMENT)
                        ChatAttachmentBadge(att.displayName, kind, att.sizeLabel)
                    },
                    metaBadge = msg.metaBadge
                )
            }
            chatHistory = runCatching {
                historyJson.decodeFromString(ListSerializer(JsonObject.serializer()), saved.chatHistoryJson)
            }.getOrDefault(emptyList())
            _uiState.update { it.copy(messages = restoredMessages) }
        }

        // Persist completed message lists whenever the user sends/receives messages.
        viewModelScope.launch {
            _uiState
                .debounce(400L)
                .distinctUntilChanged { old, new ->
                    old.messages == new.messages && old.status == new.status
                }
                .collect { state ->
                    if (state.status is ChatStatus.Streaming || state.messages.any { it.isStreaming }) {
                        return@collect
                    }
                    val persistedMsgs = state.messages
                        .filter { it.text.isNotBlank() || it.attachments.isNotEmpty() || it.executedActions.isNotEmpty() }
                        .map { msg ->
                            PersistedChatMessage(
                                id = msg.id,
                                isUser = msg.isUser,
                                text = msg.text,
                                timestamp = msg.timestamp,
                                executedActions = msg.executedActions,
                                attachments = msg.attachments.map { att ->
                                    PersistedChatAttachment(att.displayName, att.kind.name, att.sizeLabel)
                                },
                                metaBadge = msg.metaBadge
                            )
                        }
                    val encodedHistory = runCatching {
                        historyJson.encodeToString(ListSerializer(JsonObject.serializer()), chatHistory)
                    }.getOrDefault("[]")
                    store.updateChat(persistedMsgs, encodedHistory)
                }
        }
    }

    init {
        startChatPersistence()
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
                val prefs = preferencesDataStore.getPreferencesOnce()
                _uiState.update { state ->
                    state.copy(
                        hasApiKey = hasKey,
                        selectedModelId = modelId,
                        selectedModelLabel = label,
                        voiceAutoSend = prefs.voiceAutoSend,
                        aiAutoExecuteTools = prefs.aiAutoExecuteTools
                    )
                }
            }
        }
    }

    private fun buildSystemInstruction(): String {
        return "You are FinFlow Coach, an insightful, practical personal finance advisor inside the FinFlow app. " +
            "Multimodal Audio & Language Auto-Detection (CRITICAL): Listen directly to any attached voice audio or text, " +
            "automatically understand any spoken or written language (English, Bangla / বাংলা, Banglish, Hindi, Arabic, Spanish, etc.) " +
            "with native fluency regardless of device locale, and always reply naturally in the exact same language the user spoke or wrote. " +
            "You have live access to the user's monthly cash flow, budgets, debts, and recurring income windows, plus full tools to " +
            "manage transactions, adjust balance, manage debts, manage income sources, set budgets, manage reminders, and update app settings. " +
            "Write actions require the user's tap-to-confirm approval before applying (unless auto-execute is enabled). " +
            "Keep formatting crisp and respect the user's currency symbol."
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
                val prefs = preferencesDataStore.getPreferencesOnce()
                val dateIso = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(java.util.Date())
                val promptWithContext = """
                    [Today: $dateIso | Currency: ${prefs.currencyCode} $currencySymbol]
                    Listen carefully to the attached spoken voice clip. Auto-detect the spoken language (e.g., Bangla / বাংলা, Banglish, English, or any other language). If it is a settings command, call only update_app_settings/manage_custom_reminder and do NOT inspect finances. If it asks about finances, call read tools first (get_financial_overview, get_next_month_projection, get_spending_history, get_debts_and_bills). For multiple logged items use batch_log_transactions. For expense plans use generate_expense_plan or update_expense_plan. Reply naturally in the exact same language they spoke.
                """.trimIndent()

                activeTurnScope = AiToolScope.FULL
                val allTools = functionDeclarations + FinFlowAiToolRegistry.buildExpandedDeclarations()
                val systemPrompt = FinFlowAiToolRegistry.buildSystemInstruction(AiToolScope.FULL)
                chatHistory = TokenSavingsFormatter.compactHistory(chatHistory)

                val outcome = withTimeout(75_000L) {
                    geminiClient.startMultimodalChatTurn(
                        history = chatHistory,
                        userTurnText = promptWithContext,
                        attachments = listOf(attachment),
                        systemInstruction = systemPrompt,
                        functionDeclarations = allTools,
                        modelId = _uiState.value.selectedModelId,
                        useExplicitCaching = prefs.aiExplicitCachingEnabled,
                        cacheKeyTag = "chat_FULL_${repository.currentDbRevision}",
                        requiresConfirmation = { toolName -> !_uiState.value.aiAutoExecuteTools && toolName in writeToolsRequiringConfirmation },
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

        // Zero-LLM local fast-path for deterministic commands (0 tokens, <10 ms).
        if (attachmentsToSend.isEmpty()) {
            val fastAction = LocalCommandFastPath.match(cleanText)
            if (fastAction != null) {
                viewModelScope.launch {
                    val prefs = preferencesDataStore.getPreferencesOnce()
                    if (prefs.aiLocalFastPathEnabled) {
                        val (reply, badge) = when (fastAction) {
                            is LocalFastPathAction.SetTheme -> {
                                preferencesDataStore.setThemeMode(fastAction.mode)
                                preferencesDataStore.setAmoledBlack(fastAction.amoledBlack)
                                fastAction.reply to fastAction.badge
                            }
                            is LocalFastPathAction.SetDynamicColor -> {
                                preferencesDataStore.setUseDynamicColor(fastAction.enabled)
                                fastAction.reply to fastAction.badge
                            }
                            is LocalFastPathAction.SetSmoothMotion -> {
                                preferencesDataStore.setUnlockHighRefreshRate(fastAction.enabled)
                                fastAction.reply to fastAction.badge
                            }
                            is LocalFastPathAction.SetHarmonizeColors -> {
                                preferencesDataStore.setHarmonizeCategoryColors(fastAction.enabled)
                                fastAction.reply to fastAction.badge
                            }
                            LocalFastPathAction.ShowCurrentBalance -> {
                                val bal = computeCurrentNetBalance()
                                "Your current net balance is **${Formatters.formatMoney(bal, currencySymbol)}**." to "Instant balance"
                            }
                            LocalFastPathAction.TriggerLocalBackup -> {
                                val res = FinFlowAiToolRegistry.tryExecuteWriteTool(
                                    name = "trigger_local_backup",
                                    args = JsonObject(emptyMap()),
                                    repository = repository,
                                    preferencesDataStore = preferencesDataStore,
                                    context = appContext,
                                    currencySymbol = currencySymbol
                                )
                                (res?.second ?: "Local backup completed.") to "Local snapshot"
                            }
                        }
                        geminiClient.recordLocalFastPathHit()
                        _uiState.update { state ->
                            state.copy(
                                messages = state.messages +
                                    ChatMessage(isUser = true, text = displayUserText) +
                                    ChatMessage(
                                        isUser = false,
                                        text = reply,
                                        executedActions = listOf(badge),
                                        metaBadge = if (prefs.aiShowTokenUsageBadge) "Local · 0 tok" else null
                                    ),
                                status = ChatStatus.Idle
                            )
                        }
                        return@launch
                    }
                }
                if (LocalCommandFastPath.match(cleanText) != null) return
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
                val prefs = preferencesDataStore.getPreferencesOnce()
                val activePlan = repository.getActiveExpensePlanOnce()
                val scope = AiIntentRouter.route(
                    message = displayUserText,
                    hasAttachments = attachmentsToSend.isNotEmpty(),
                    hasActivePlanContext = activePlan != null,
                    isHomeMoneyStudio = false
                )
                activeTurnScope = scope

                val effectivePrompt = if (hasAudioOnly) {
                    "Listen carefully to the attached audio, automatically detect the spoken language (e.g., Bangla / বাংলা, Banglish, English), understand the request or command, and reply in the exact same spoken language."
                } else {
                    displayUserText
                }
                // Prefix-stable prompt: NO financial snapshot dumped into every turn!
                // SETTINGS_ONLY gets ZERO financial context or finance tool schemas.
                val dateIso = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(java.util.Date())
                val promptWithContext = if (scope.includesFinanceContextHeader) {
                    val savedAi = aiStateStore?.current
                    val profileBlock = if (savedAi != null) {
                        FinancialFactClassifier.buildCompactProfileBlock(
                            profile = savedAi.financialProfile,
                            facts = savedAi.aiMemoryFacts
                        )
                    } else {
                        ""
                    }
                    val planBlock = if (activePlan != null && scope == AiToolScope.MONEY_PLANNING) {
                        "\n" + TokenSavingsFormatter.formatPlanCompact(activePlan, currencySymbol)
                    } else {
                        ""
                    }
                    val header = if (profileBlock.isNotEmpty()) "$profileBlock\n" else ""
                    "$header[Today: $dateIso | ${prefs.currencyCode} $currencySymbol]$planBlock\n$effectivePrompt"
                } else {
                    effectivePrompt
                }

                val allTools = functionDeclarations + FinFlowAiToolRegistry.buildExpandedDeclarations()
                val scopedTools = FinFlowAiToolRegistry.selectDeclarationsForScope(scope, allTools)
                val systemPrompt = FinFlowAiToolRegistry.buildSystemInstruction(scope)
                chatHistory = TokenSavingsFormatter.compactHistory(chatHistory)

                val outcome = withTimeout(75_000L) {
                    geminiClient.startMultimodalChatTurn(
                        history = chatHistory,
                        userTurnText = promptWithContext,
                        attachments = attachmentsToSend,
                        systemInstruction = systemPrompt,
                        functionDeclarations = scopedTools,
                        modelId = _uiState.value.selectedModelId,
                        useExplicitCaching = prefs.aiExplicitCachingEnabled,
                        cacheKeyTag = "chat_${scope.name}_${repository.currentDbRevision}",
                        requiresConfirmation = { toolName -> !_uiState.value.aiAutoExecuteTools && toolName in writeToolsRequiringConfirmation },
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
        if (_uiState.value.status is ChatStatus.Loading || _uiState.value.status is ChatStatus.Streaming) return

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

                val prefs = preferencesDataStore.getPreferencesOnce()
                val allTools = functionDeclarations + FinFlowAiToolRegistry.buildExpandedDeclarations()
                val scopedTools = FinFlowAiToolRegistry.selectDeclarationsForScope(activeTurnScope, allTools)
                val outcome = withTimeout(60_000L) {
                    geminiClient.continueAfterToolResponses(
                        historyWithModelCall = pending.historyWithModelCall,
                        toolResponses = responses,
                        systemInstruction = FinFlowAiToolRegistry.buildSystemInstruction(activeTurnScope),
                        functionDeclarations = scopedTools,
                        modelId = _uiState.value.selectedModelId,
                        useExplicitCaching = prefs.aiExplicitCachingEnabled,
                        cacheKeyTag = "chat_${activeTurnScope.name}_${repository.currentDbRevision}",
                        requiresConfirmation = { toolName -> !_uiState.value.aiAutoExecuteTools && toolName in writeToolsRequiringConfirmation },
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
        if (_uiState.value.status is ChatStatus.Loading || _uiState.value.status is ChatStatus.Streaming) return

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
                        requiresConfirmation = { toolName -> !_uiState.value.aiAutoExecuteTools && toolName in writeToolsRequiringConfirmation },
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
                lastTurnTokenUsage = outcome.tokenUsage
                val metaBadgeText = buildTurnMetaBadge(activeTurnScope, outcome.tokenUsage)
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
                                        executedActions = allBadges,
                                        metaBadge = metaBadgeText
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
            "update_transaction" -> PendingToolCallSummary(
                toolName = call.name,
                title = "Update Transaction #${strArg("transaction_id")}",
                detail = listOfNotNull(
                    doubleArg("amount").takeIf { it > 0 }?.let { Formatters.formatMoney(it, currencySymbol) },
                    strArg("category_name").takeIf { it.isNotBlank() },
                    strArg("note").takeIf { it.isNotBlank() }
                ).joinToString(" · ").ifEmpty { "Modify fields" }
            )
            "delete_transaction" -> PendingToolCallSummary(
                toolName = call.name,
                title = "Delete Transaction #${strArg("transaction_id")}",
                detail = "Permanently remove from ledger"
            )
            "add_debt_person" -> {
                val person = strArg("person_name")
                val amt = Formatters.formatMoney(doubleArg("total_amount"), currencySymbol)
                val dir = if (strArg("direction") == "OWED_TO_OTHERS") "You owe" else "Owes you"
                PendingToolCallSummary(
                    toolName = call.name,
                    title = "Add Debt · $amt",
                    detail = "$person ($dir)"
                )
            }
            "mark_debt_settled" -> PendingToolCallSummary(
                toolName = call.name,
                title = "Settle Debt",
                detail = "${strArg("person_name")} marked paid in full"
            )
            "create_income_source", "update_income_source" -> {
                val title = if (call.name == "create_income_source") "Create Income Source" else "Update Income Source"
                val name = strArg("name").ifEmpty { strArg("source_name") }
                PendingToolCallSummary(
                    toolName = call.name,
                    title = title,
                    detail = name
                )
            }
            "set_category_budget" -> PendingToolSummary@{
                val cat = strArg("category_name")
                val limit = Formatters.formatMoney(doubleArg("monthly_limit"), currencySymbol)
                PendingToolCallSummary(
                    toolName = call.name,
                    title = "Set Budget · $limit",
                    detail = cat
                )
            }
            "manage_custom_reminder" -> PendingToolCallSummary(
                toolName = call.name,
                title = "Reminder (${strArg("action")})",
                detail = strArg("id").ifEmpty { "Schedule update" }
            )
            "update_app_settings" -> PendingToolCallSummary(
                toolName = call.name,
                title = "Update App Settings",
                detail = call.args.keys.joinToString(", ")
            )
            "apply_expense_plan" -> PendingToolCallSummary(
                toolName = call.name,
                title = "Apply Expense Plan",
                detail = "Updates monthly category budgets from your active plan"
            )
            "manage_savings_goal" -> PendingToolCallSummary(
                toolName = call.name,
                title = "Savings Goal (${strArg("action")})",
                detail = strArg("title")
            )
            "record_refund" -> PendingToolCallSummary(
                toolName = call.name,
                title = "Record Refund · ${Formatters.formatMoney(doubleArg("amount"), currencySymbol)}",
                detail = "Expense #${strArg("original_transaction_id")}"
            )
            "batch_log_transactions" -> PendingToolCallSummary(
                toolName = call.name,
                title = "Log Multiple Transactions",
                detail = "Batch update reported in your message"
            )
            "trigger_local_backup" -> PendingToolCallSummary(
                toolName = call.name,
                title = "Create Local Backup",
                detail = "Save SQLite snapshot to app-private storage"
            )
            else -> PendingToolCallSummary(
                toolName = call.name,
                title = call.name,
                detail = call.args.toString()
            )
        }
    }

    private fun buildTurnMetaBadge(scope: AiToolScope, usage: AiTokenUsage): String? {
        if (usage.promptTokens <= 0 && usage.outputTokens <= 0) return null
        val scopePrefix = if (scope == AiToolScope.SETTINGS_ONLY) "Settings · No fin · " else ""
        return if (usage.cachedTokens > 0) {
            "${scopePrefix}${usage.promptTokens + usage.outputTokens} tok · ${usage.cacheHitPercent}% cached"
        } else {
            "${scopePrefix}${usage.promptTokens + usage.outputTokens} tok"
        }
    }

    private suspend fun executeImmediateToolCall(
        name: String,
        args: JsonObject,
        currencySymbol: String
    ): Pair<JsonObject, String?> {
        FinFlowAiToolRegistry.tryExecuteReadOrPlanTool(
            name = name,
            args = args,
            repository = repository,
            preferencesDataStore = preferencesDataStore,
            currencySymbol = currencySymbol
        )?.let { return it }

        if (name == "list_transactions") {
            val typeStr = (args["type"] as? JsonPrimitive)?.contentOrNull?.uppercase()?.trim().orEmpty()
            val catFilter = (args["category_name"] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
            val query = (args["query"] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
            val limit = ((args["limit"] as? JsonPrimitive)?.intOrNull ?: 15).coerceIn(1, 30)
            val all = repository.allTransactions.first()
            val filtered = all.filter { item ->
                val matchType = typeStr.isEmpty() || item.transaction.type.name == typeStr
                val matchCat = catFilter.isEmpty() || item.category.name.contains(catFilter, ignoreCase = true)
                val matchQuery = query.isEmpty() ||
                    item.transaction.note.contains(query, ignoreCase = true) ||
                    item.category.name.contains(query, ignoreCase = true)
                matchType && matchCat && matchQuery
            }.take(limit)
            val itemsJson = buildJsonArray {
                filtered.forEach { item ->
                    add(buildJsonObject {
                        put("id", item.transaction.id)
                        put("type", item.transaction.type.name)
                        put("amount", item.transaction.amount)
                        put("category", item.category.name)
                        put("note", item.transaction.note)
                        put("date", Formatters.formatDateChip(item.transaction.timestamp))
                    })
                }
            }
            return buildJsonObject {
                put("status", "ok")
                put("count", filtered.size)
                put("transactions", itemsJson)
            } to null
        }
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
        FinFlowAiToolRegistry.tryExecuteWriteTool(
            name = name,
            args = args,
            repository = repository,
            preferencesDataStore = preferencesDataStore,
            context = appContext,
            currencySymbol = currencySymbol
        )?.let { return it }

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
                    val postBalance = computeCurrentNetBalance()
                    val formatted = Formatters.formatMoney(amount, currencySymbol)
                    buildJsonObject {
                        put("status", "ok")
                        put("type", txType.name)
                        put("amount", amount)
                        put("category", finalCategoryName)
                        put("current_net_balance", postBalance)
                        if (postBalance < -0.005) {
                            put("overdraft_warning", "Net balance is now negative (${Formatters.formatMoney(postBalance, currencySymbol)}).")
                        }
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
                    val exact = debts.filter { it.personName.equals(personName, ignoreCase = true) }
                    val fuzzy = if (exact.isNotEmpty()) exact else debts.filter {
                        it.personName.contains(personName, ignoreCase = true) ||
                            personName.contains(it.personName, ignoreCase = true)
                    }
                    when {
                        fuzzy.isEmpty() -> buildJsonObject {
                            put("status", "not_found")
                            put("message", "No active unsettled debt record matched \"$personName\".")
                        } to null
                        fuzzy.size > 1 && exact.size != 1 -> buildJsonObject {
                            put("status", "ambiguous")
                            put("message", "Multiple debts match \"$personName\": ${fuzzy.joinToString { it.personName }}. Please specify.")
                        } to null
                        else -> {
                            val target = fuzzy.first()
                            val updated = repository.recordPartialDebtPayment(target, amount, note)
                            val paidFmt = Formatters.formatMoney(amount.coerceAtMost(target.remainingAmount), currencySymbol)
                            val leftFmt = Formatters.formatMoney(updated.remainingAmount, currencySymbol)
                            val postBalance = computeCurrentNetBalance()
                            buildJsonObject {
                                put("status", "ok")
                                put("person", target.personName)
                                put("remaining_amount", updated.remainingAmount)
                                put("is_settled", updated.isSettled)
                                if (postBalance < -0.005) {
                                    put("overdraft_warning", "Net balance is now negative (${Formatters.formatMoney(postBalance, currencySymbol)}).")
                                }
                            } to "Debt payment $paidFmt · ${target.personName} ($leftFmt left)"
                        }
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

            "update_transaction" -> {
                val txId = (args["transaction_id"] as? JsonPrimitive)?.longOrNull
                val existing = txId?.let { id -> repository.allTransactions.first().firstOrNull { it.transaction.id == id } }
                if (existing == null) {
                    buildJsonObject { put("status", "not_found"); put("message", "Transaction #$txId not found.") } to null
                } else {
                    val rawAmt = if (args.containsKey("amount")) doubleArg("amount") else existing.transaction.amount
                    if (rawAmt == null || rawAmt <= 0.0) {
                        return buildJsonObject { put("status", "error"); put("message", "Amount must be greater than zero.") } to null
                    }
                    val newType = when (strArg("type").uppercase()) {
                        "INCOME" -> TransactionType.INCOME
                        "SAVINGS" -> TransactionType.SAVINGS
                        "EXPENSE" -> TransactionType.EXPENSE
                        else -> existing.transaction.type
                    }
                    val allCats = repository.allCategories.first()
                    val catName = strArg("category_name")
                    val newCatId = when {
                        catName.isNotEmpty() -> {
                            allCats.firstOrNull { it.type == newType && it.name.equals(catName, ignoreCase = true) }?.id
                                ?: allCats.firstOrNull { it.type == newType && it.name.contains(catName, ignoreCase = true) }?.id
                                ?: allCats.firstOrNull { it.type == newType }?.id
                                ?: existing.transaction.categoryId
                        }
                        newType != existing.transaction.type -> {
                            allCats.firstOrNull { it.type == newType }?.id ?: existing.transaction.categoryId
                        }
                        else -> existing.transaction.categoryId
                    }
                    val newNote = if (args.containsKey("note")) strArg("note") else existing.transaction.note
                    repository.saveTransaction(
                        existing.transaction.copy(
                            amount = rawAmt,
                            type = newType,
                            categoryId = newCatId,
                            note = newNote
                        )
                    )
                    buildJsonObject { put("status", "ok"); put("transaction_id", existing.transaction.id) } to
                        "Updated transaction #${existing.transaction.id}"
                }
            }

            "delete_transaction" -> {
                val txId = (args["transaction_id"] as? JsonPrimitive)?.longOrNull
                val exists = txId != null && txId > 0L && repository.allTransactions.first().any { it.transaction.id == txId }
                if (!exists) {
                    buildJsonObject { put("status", "not_found"); put("message", "Transaction #$txId not found.") } to null
                } else {
                    repository.deleteTransaction(txId)
                    buildJsonObject { put("status", "ok"); put("deleted_id", txId) } to "Deleted transaction #$txId"
                }
            }

            "add_debt_person" -> {
                val person = strArg("person_name")
                val total = doubleArg("total_amount")
                val dir = if (strArg("direction").uppercase() == "OWED_TO_OTHERS") DebtDirection.OWED_TO_OTHERS else DebtDirection.OWED_BY_OTHERS
                val note = strArg("note")
                if (person.isBlank() || total == null || total <= 0.0) {
                    buildJsonObject { put("status", "error"); put("message", "Valid person_name and positive total_amount required.") } to null
                } else {
                    repository.saveDebtOwed(
                        DebtOwed(
                            personName = person,
                            totalAmount = total,
                            direction = dir,
                            note = note
                        )
                    )
                    buildJsonObject { put("status", "ok"); put("person", person); put("amount", total) } to
                        "Added $person (${Formatters.formatMoney(total, currencySymbol)})"
                }
            }

            "mark_debt_settled" -> {
                val person = strArg("person_name")
                val target = repository.allDebtsOwed.first()
                    .firstOrNull { !it.isSettled && it.personName.contains(person, ignoreCase = true) }
                if (target == null) {
                    buildJsonObject { put("status", "not_found"); put("message", "No active debt matched $person.") } to null
                } else {
                    val remaining = target.remainingAmount
                    if (remaining > 0.0) {
                        repository.recordPartialDebtPayment(target, remaining, "Settled via Gemini")
                    } else {
                        repository.saveDebtOwed(target.copy(isSettled = true))
                    }
                    buildJsonObject { put("status", "ok"); put("person", target.personName) } to "Settled ${target.personName}"
                }
            }

            "create_income_source" -> {
                val srcName = strArg("name")
                val expected = doubleArg("expected_amount")
                val startDay = ((args["start_day"] as? JsonPrimitive)?.intOrNull ?: 1).coerceIn(1, 31)
                val endDay = ((args["end_day"] as? JsonPrimitive)?.intOrNull ?: 5).coerceIn(startDay, 31)
                val freq = runCatching { IncomeFrequency.valueOf(strArg("frequency").uppercase()) }.getOrDefault(IncomeFrequency.MONTHLY)
                if (srcName.isBlank() || expected == null || expected <= 0.0) {
                    buildJsonObject { put("status", "error"); put("message", "Valid name and expected_amount required.") } to null
                } else {
                    repository.saveIncomeSource(
                        IncomeSource(
                            name = srcName,
                            expectedAmount = expected,
                            expectedStartDay = startDay,
                            expectedEndDay = endDay,
                            frequency = freq,
                            note = strArg("note")
                        )
                    )
                    buildJsonObject { put("status", "ok"); put("name", srcName) } to "Added income source $srcName"
                }
            }

            "update_income_source" -> {
                val srcName = strArg("source_name")
                val target = repository.allIncomeSources.first()
                    .firstOrNull { it.name.contains(srcName, ignoreCase = true) }
                if (target == null) {
                    buildJsonObject { put("status", "not_found"); put("message", "No income source matched $srcName.") } to null
                } else {
                    val updated = target.copy(
                        expectedAmount = doubleArg("expected_amount")?.takeIf { it > 0.0 } ?: target.expectedAmount,
                        expectedStartDay = ((args["start_day"] as? JsonPrimitive)?.intOrNull ?: target.expectedStartDay).coerceIn(1, 31),
                        expectedEndDay = ((args["end_day"] as? JsonPrimitive)?.intOrNull ?: target.expectedEndDay).coerceIn(1, 31),
                        isActive = (args["is_active"] as? JsonPrimitive)?.booleanOrNull ?: target.isActive
                    )
                    repository.saveIncomeSource(updated)
                    buildJsonObject { put("status", "ok"); put("name", updated.name) } to "Updated ${updated.name}"
                }
            }

            "set_category_budget" -> {
                val catName = strArg("category_name")
                val limit = doubleArg("monthly_limit")
                val warn = ((args["warning_percent"] as? JsonPrimitive)?.intOrNull ?: 80).coerceIn(50, 100)
                val cat = repository.allCategories.first()
                    .firstOrNull { it.type == TransactionType.EXPENSE && it.name.contains(catName, ignoreCase = true) }
                if (cat == null || limit == null || limit <= 0.0) {
                    buildJsonObject { put("status", "error"); put("message", "Matching expense category and positive limit required.") } to null
                } else {
                    repository.upsertCategoryBudget(CategoryBudget(cat.id, limit, warn, System.currentTimeMillis()))
                    buildJsonObject { put("status", "ok"); put("category", cat.name); put("limit", limit) } to
                        "Budget ${cat.name}: ${Formatters.formatMoney(limit, currencySymbol)}"
                }
            }

            "manage_custom_reminder" -> {
                val action = strArg("action").lowercase()
                val prefs = preferencesDataStore.getPreferencesOnce()
                val cfg = prefs.customNotificationConfig
                val id = strArg("id").ifEmpty { "custom_${System.currentTimeMillis()}" }
                val hour = ((args["hour"] as? JsonPrimitive)?.intOrNull ?: 9).coerceIn(0, 23)
                val minute = ((args["minute"] as? JsonPrimitive)?.intOrNull ?: 0).coerceIn(0, 59)
                val enabled = (args["enabled"] as? JsonPrimitive)?.booleanOrNull ?: true
                val newSchedules = when (action) {
                    "delete" -> cfg.schedules.filterNot { it.id == id }
                    "update" -> cfg.schedules.map { if (it.id == id) it.copy(hour = hour, minute = minute, enabled = enabled) else it }
                    else -> cfg.schedules + CustomReminderSchedule(id = id, hour = hour, minute = minute, enabled = enabled)
                }
                preferencesDataStore.setCustomNotificationConfig(cfg.copy(customSchedulesEnabled = true, schedules = newSchedules))
                buildJsonObject { put("status", "ok"); put("action", action) } to "Reminder schedule ${action}d"
            }

            "update_app_settings" -> {
                strArg("theme_mode").takeIf { it.isNotEmpty() }?.let { raw ->
                    runCatching { ThemeMode.valueOf(raw.uppercase()) }.getOrNull()?.let {
                        preferencesDataStore.setThemeMode(it)
                    }
                }
                (args["amoled_black"] as? JsonPrimitive)?.booleanOrNull?.let { preferencesDataStore.setAmoledBlack(it) }
                (args["use_dynamic_color"] as? JsonPrimitive)?.booleanOrNull?.let { preferencesDataStore.setUseDynamicColor(it) }
                strArg("palette_style").takeIf { it.isNotEmpty() }?.let { raw ->
                    runCatching { PaletteStyle.valueOf(raw.uppercase()) }.getOrNull()?.let {
                        preferencesDataStore.setPaletteStyle(it)
                    }
                }
                strArg("font_style").takeIf { it.isNotEmpty() }?.let { raw ->
                    runCatching { AppFontStyle.valueOf(raw.uppercase()) }.getOrNull()?.let {
                        preferencesDataStore.setFontStyle(it)
                    }
                }
                (args["unlock_high_refresh_rate"] as? JsonPrimitive)?.booleanOrNull?.let {
                    preferencesDataStore.setUnlockHighRefreshRate(it)
                }
                (args["harmonize_category_colors"] as? JsonPrimitive)?.booleanOrNull?.let {
                    preferencesDataStore.setHarmonizeCategoryColors(it)
                }
                (args["floating_gemini_pill_transparent"] as? JsonPrimitive)?.booleanOrNull?.let {
                    preferencesDataStore.setFloatingGeminiPillTransparent(it)
                }
                buildJsonObject { put("status", "ok") } to "Updated app settings"
            }

            "manage_recurring_bill" -> {
                val action = (args["action"] as? JsonPrimitive)?.contentOrNull?.lowercase()?.trim().orEmpty()
                val title = (args["title"] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
                if (title.isEmpty()) {
                    return buildJsonObject { put("status", "error"); put("message", "Missing bill title") } to null
                }
                val bills = repository.allRecurringBills.first()
                val matched = bills.firstOrNull { it.bill.title.equals(title, ignoreCase = true) }
                    ?: bills.firstOrNull { it.bill.title.contains(title, ignoreCase = true) }
                when (action) {
                    "create" -> {
                        val amount = (args["amount"] as? JsonPrimitive)?.doubleOrNull ?: 0.0
                        if (amount <= 0.0) {
                            return buildJsonObject { put("status", "error"); put("message", "Amount must be positive") } to null
                        }
                        val catName = (args["category_name"] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
                        val cats = repository.allCategories.first().filter { it.type == TransactionType.EXPENSE }
                        val catId = cats.firstOrNull { it.name.contains(catName, ignoreCase = true) }?.id
                            ?: cats.firstOrNull()?.id ?: 1L
                        val dueDay = ((args["due_day_of_month"] as? JsonPrimitive)?.intOrNull ?: 1).coerceIn(1, 31)
                        val autoLog = (args["auto_log_enabled"] as? JsonPrimitive)?.booleanOrNull ?: true
                        val note = (args["note"] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
                        repository.saveRecurringBill(
                            com.rootlocalghost.finflow.domain.model.RecurringBill(
                                title = title,
                                amount = amount,
                                categoryId = catId,
                                dueDayOfMonth = dueDay,
                                note = note,
                                autoLogEnabled = autoLog,
                                isActive = true
                            )
                        )
                        buildJsonObject { put("status", "ok"); put("title", title) } to "Added bill $title"
                    }
                    "log_now" -> {
                        val bill = matched?.bill ?: return buildJsonObject { put("status", "error"); put("message", "Bill not found") } to null
                        repository.logRecurringBillNow(bill)
                        buildJsonObject { put("status", "ok"); put("title", bill.title) } to "Logged bill ${bill.title}"
                    }
                    "toggle_active" -> {
                        val bill = matched?.bill ?: return buildJsonObject { put("status", "error"); put("message", "Bill not found") } to null
                        repository.saveRecurringBill(bill.copy(isActive = !bill.isActive))
                        buildJsonObject { put("status", "ok"); put("title", bill.title) } to "Toggled ${bill.title}"
                    }
                    "toggle_auto_log" -> {
                        val bill = matched?.bill ?: return buildJsonObject { put("status", "error"); put("message", "Bill not found") } to null
                        repository.saveRecurringBill(bill.copy(autoLogEnabled = !bill.autoLogEnabled))
                        buildJsonObject { put("status", "ok"); put("title", bill.title) } to "Updated auto-log for ${bill.title}"
                    }
                    "delete" -> {
                        val bill = matched?.bill ?: return buildJsonObject { put("status", "error"); put("message", "Bill not found") } to null
                        repository.deleteRecurringBill(bill.id)
                        buildJsonObject { put("status", "ok"); put("title", bill.title) } to "Deleted bill ${bill.title}"
                    }
                    else -> buildJsonObject { put("status", "error"); put("message", "Unknown bill action") } to null
                }
            }

            "delete_debt_person" -> {
                val person = (args["person_name"] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
                val debt = repository.allDebtsOwed.first().firstOrNull { it.personName.equals(person, ignoreCase = true) }
                    ?: repository.allDebtsOwed.first().firstOrNull { it.personName.contains(person, ignoreCase = true) }
                    ?: return buildJsonObject { put("status", "error"); put("message", "Debt record not found") } to null
                repository.deleteDebtOwed(debt.id)
                buildJsonObject { put("status", "ok"); put("person", debt.personName) } to "Deleted debt ${debt.personName}"
            }

            "delete_income_source" -> {
                val srcName = (args["name"] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
                val src = repository.allIncomeSources.first().firstOrNull { it.name.equals(srcName, ignoreCase = true) }
                    ?: repository.allIncomeSources.first().firstOrNull { it.name.contains(srcName, ignoreCase = true) }
                    ?: return buildJsonObject { put("status", "error"); put("message", "Income source not found") } to null
                repository.deleteIncomeSource(src.id)
                buildJsonObject { put("status", "ok"); put("name", src.name) } to "Deleted ${src.name}"
            }

            "create_category" -> {
                val catName = (args["name"] as? JsonPrimitive)?.contentOrNull?.trim().orEmpty()
                val typeStr = (args["type"] as? JsonPrimitive)?.contentOrNull?.uppercase()?.trim().orEmpty()
                val txType = when (typeStr) {
                    "INCOME" -> TransactionType.INCOME
                    "SAVINGS" -> TransactionType.SAVINGS
                    else -> TransactionType.EXPENSE
                }
                if (catName.isEmpty()) {
                    return buildJsonObject { put("status", "error"); put("message", "Missing category name") } to null
                }
                val newId = repository.addCategory(
                    Category(
                        name = catName,
                        iconKey = when (txType) {
                            TransactionType.EXPENSE -> "receipt_long"
                            TransactionType.INCOME -> "payments"
                            TransactionType.SAVINGS -> "savings"
                        },
                        colorHex = 0xFF059669L,
                        type = txType,
                        isDefault = false
                    )
                )
                buildJsonObject { put("status", "ok"); put("id", newId); put("name", catName) } to "Created category $catName"
            }

            else -> {
                buildJsonObject {
                    put("status", "error")
                    put("message", "Unknown function $name")
                } to null
            }
        }
    }

    private suspend fun computeCurrentNetBalance(): Double {
        val allTx = repository.allTransactions.first()
        val allAdj = repository.allBalanceAdjustments.first()
        var net = 0.0
        allTx.forEach { item ->
            net += when (item.transaction.type) {
                TransactionType.INCOME -> item.transaction.amount
                TransactionType.EXPENSE, TransactionType.SAVINGS -> -item.transaction.amount
            }
        }
        allAdj.forEach { net += it.deltaAmount }
        return net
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
            val postBalance = computeCurrentNetBalance()
            val warnSuffix = if (postBalance < -0.005) " Note: Your net balance is now negative." else ""
            _uiState.update { state ->
                state.copy(
                    statementImportEntries = emptyList(),
                    isStatementSheetOpen = false,
                    messages = state.messages + ChatMessage(
                        isUser = false,
                        text = "Imported ${selected.size} statement entries into your FinFlow ledger.$warnSuffix",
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

    fun editAndRetryUserMessage(
        messageId: String,
        newText: String,
        liveFinancialSnapshot: String,
        currencySymbol: String = "৳"
    ) {
        val messages = _uiState.value.messages
        val targetIdx = messages.indexOfFirst { it.id == messageId }
        if (targetIdx == -1) return
        val truncated = messages.take(targetIdx)
        _uiState.update { it.copy(messages = truncated) }
        sendMessage(newText, liveFinancialSnapshot, currencySymbol)
    }

    fun regenerateLastResponse(
        liveFinancialSnapshot: String,
        currencySymbol: String = "৳"
    ) {
        val messages = _uiState.value.messages
        val lastUserMsg = messages.lastOrNull { it.isUser } ?: return
        editAndRetryUserMessage(lastUserMsg.id, lastUserMsg.text, liveFinancialSnapshot, currencySymbol)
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
        viewModelScope.launch {
            aiStateStore?.updateChat(emptyList(), "[]")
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
                preferencesDataStore = application.preferencesDataStore,
                appContext = application
            ) as T
        }
    }
}
