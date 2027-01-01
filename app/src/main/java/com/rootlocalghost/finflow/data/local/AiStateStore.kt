package com.rootlocalghost.finflow.data.local

import android.content.Context
import com.rootlocalghost.finflow.data.local.entity.AiChatMessageEntity
import com.rootlocalghost.finflow.data.local.entity.AiMemoryFactEntity
import com.rootlocalghost.finflow.data.local.entity.AiPinnedCardEntity
import com.rootlocalghost.finflow.domain.model.AiMemoryFact
import com.rootlocalghost.finflow.domain.model.UserFinancialProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.io.File
import java.util.UUID

@Serializable
data class PersistedStudioNote(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val badge: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Serializable
data class PersistedPinnedCard(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val markdown: String,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Serializable
data class PersistedAdvisoryEntry(
    val id: String = UUID.randomUUID().toString(),
    val prompt: String? = null,
    val insightMarkdown: String,
    val timestamp: Long = System.currentTimeMillis()
)

@Serializable
data class PersistedChatAttachment(
    val displayName: String,
    val kindName: String,
    val sizeLabel: String
)

@Serializable
data class PersistedChatMessage(
    val id: String = UUID.randomUUID().toString(),
    val isUser: Boolean,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val executedActions: List<String> = emptyList(),
    val attachments: List<PersistedChatAttachment> = emptyList(),
    val metaBadge: String? = null
)

@Serializable
data class PersistedAiState(
    val schemaVersion: Int = 1,
    val moneyStudioNotes: List<PersistedStudioNote> = emptyList(),
    val moneyStudioPinnedPlanIds: List<Long> = emptyList(),
    val moneyStudioPinnedCards: List<PersistedPinnedCard> = emptyList(),
    val moneyStudioHistoryJson: String = "[]",
    val smartAdvisoryInsight: String? = null,
    val smartAdvisoryHistory: List<PersistedAdvisoryEntry> = emptyList(),
    val chatMessages: List<PersistedChatMessage> = emptyList(),
    val chatHistoryJson: String = "[]",
    val financialProfile: UserFinancialProfile = UserFinancialProfile(),
    val aiMemoryFacts: List<AiMemoryFact> = emptyList()
)

/**
 * Offline-first persistence store for AI responses and history:
 * Money Studio notes, pinned studio artifacts, Smart Advisory results,
 * and FinFlow Coach chat transcripts.
 */
class AiStateStore(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        coerceInputValues = true
    }

    private val mutex = Mutex()
    private val file: File
        get() = File(context.applicationContext.filesDir, FILE_NAME)

    private val _state = MutableStateFlow(loadFromDiskSync())
    val state: StateFlow<PersistedAiState> = _state.asStateFlow()

    val current: PersistedAiState
        get() = _state.value

    private fun loadFromDiskSync(): PersistedAiState {
        return runCatching {
            val target = file
            if (!target.exists() || target.length() == 0L) {
                PersistedAiState()
            } else {
                val raw = target.readText(Charsets.UTF_8)
                json.decodeFromString(PersistedAiState.serializer(), raw)
            }
        }.getOrDefault(PersistedAiState())
    }

    suspend fun update(transform: (PersistedAiState) -> PersistedAiState) {
        withContext(Dispatchers.IO) {
            mutex.withLock {
                val updated = transform(_state.value)
                _state.value = updated
                writeToDiskLocked(updated)
            }
        }
    }

    suspend fun updateMoneyStudio(
        notes: List<PersistedStudioNote>? = null,
        historyJson: String? = null
    ) {
        update { prev ->
            prev.copy(
                moneyStudioNotes = (notes ?: prev.moneyStudioNotes).takeLast(MAX_STUDIO_NOTES),
                moneyStudioHistoryJson = historyJson ?: prev.moneyStudioHistoryJson
            )
        }
    }

    suspend fun clearMoneyStudioNotes() {
        update { prev ->
            prev.copy(
                moneyStudioNotes = emptyList(),
                moneyStudioHistoryJson = "[]"
            )
        }
    }

    suspend fun togglePinPlan(planId: Long) {
        update { prev ->
            val current = prev.moneyStudioPinnedPlanIds.toMutableList()
            if (planId in current) {
                current.remove(planId)
            } else {
                current.add(0, planId)
            }
            prev.copy(moneyStudioPinnedPlanIds = current.distinct().take(MAX_PINNED_ITEMS))
        }
    }

    suspend fun setPlanPinned(planId: Long, pinned: Boolean) {
        update { prev ->
            val current = prev.moneyStudioPinnedPlanIds.toMutableList()
            if (pinned) {
                if (planId !in current) current.add(0, planId)
            } else {
                current.remove(planId)
            }
            prev.copy(moneyStudioPinnedPlanIds = current.distinct().take(MAX_PINNED_ITEMS))
        }
    }

    suspend fun pinStudioCard(title: String, markdown: String, existingCardId: String? = null) {
        val cleanMarkdown = markdown.trim()
        if (cleanMarkdown.isEmpty()) return
        val cleanTitle = title.trim().ifEmpty { "Pinned Insight" }
        update { prev ->
            val now = System.currentTimeMillis()
            val list = prev.moneyStudioPinnedCards.toMutableList()
            val idx = if (existingCardId != null) {
                list.indexOfFirst { it.id == existingCardId }
            } else {
                -1
            }
            if (idx >= 0) {
                list[idx] = list[idx].copy(
                    title = cleanTitle,
                    markdown = cleanMarkdown,
                    updatedAt = now
                )
            } else {
                list.add(
                    0,
                    PersistedPinnedCard(
                        title = cleanTitle,
                        markdown = cleanMarkdown,
                        createdAt = now,
                        updatedAt = now
                    )
                )
            }
            prev.copy(moneyStudioPinnedCards = list.take(MAX_PINNED_ITEMS))
        }
    }

    suspend fun unpinStudioCard(cardId: String) {
        update { prev ->
            prev.copy(
                moneyStudioPinnedCards = prev.moneyStudioPinnedCards.filterNot { it.id == cardId }
            )
        }
    }

    suspend fun recordSmartAdvisory(insightMarkdown: String, userPrompt: String? = null) {
        val clean = insightMarkdown.trim()
        if (clean.isEmpty()) return
        update { prev ->
            val entry = PersistedAdvisoryEntry(
                prompt = userPrompt?.trim()?.takeIf { it.isNotEmpty() },
                insightMarkdown = clean,
                timestamp = System.currentTimeMillis()
            )
            prev.copy(
                smartAdvisoryInsight = clean,
                smartAdvisoryHistory = (listOf(entry) + prev.smartAdvisoryHistory)
                    .take(MAX_ADVISORY_HISTORY)
            )
        }
    }

    suspend fun updateChat(
        messages: List<PersistedChatMessage>,
        historyJson: String
    ) {
        update { prev ->
            prev.copy(
                chatMessages = messages.takeLast(MAX_CHAT_MESSAGES),
                chatHistoryJson = historyJson
            )
        }
    }

    suspend fun updateFinancialProfile(profile: UserFinancialProfile) {
        update { prev ->
            prev.copy(financialProfile = profile)
        }
    }

    suspend fun addMemoryFact(text: String, category: String = "general", source: String = "user") {
        val clean = text.trim()
        if (clean.isEmpty()) return
        update { prev ->
            val exists = prev.aiMemoryFacts.any { it.text.equals(clean, ignoreCase = true) }
            if (exists) return@update prev
            val entry = AiMemoryFact(
                text = clean,
                category = category.trim().lowercase().ifEmpty { "general" },
                source = source
            )
            prev.copy(aiMemoryFacts = (listOf(entry) + prev.aiMemoryFacts).take(MAX_MEMORY_FACTS))
        }
    }

    suspend fun removeMemoryFact(factId: String) {
        update { prev ->
            prev.copy(aiMemoryFacts = prev.aiMemoryFacts.filterNot { it.id == factId })
        }
    }

    suspend fun removeMemoryFactMatching(query: String): Boolean {
        val q = query.trim().lowercase()
        if (q.isEmpty()) return false
        var removed = false
        update { prev ->
            val idx = prev.aiMemoryFacts.indexOfFirst { it.text.lowercase().contains(q) }
            if (idx >= 0) {
                removed = true
                val copy = prev.aiMemoryFacts.toMutableList()
                copy.removeAt(idx)
                prev.copy(aiMemoryFacts = copy)
            } else {
                prev
            }
        }
        return removed
    }

    suspend fun restore(newState: PersistedAiState) {
        withContext(Dispatchers.IO) {
            mutex.withLock {
                _state.value = newState
                writeToDiskLocked(newState)
                syncToRoomLocked(newState)
            }
        }
    }

    /**
     * Hydrates indexed Room AI tables when available; migrates legacy JSON rows on first run.
     */
    suspend fun syncWithRoom() = withContext(Dispatchers.IO) {
        mutex.withLock {
            runCatching {
                val dao = FinFlowDatabase.getInstance(context).aiHistoryDao()
                val roomFacts = dao.getMemoryFactsOnce()
                val roomPinned = dao.getPinnedCardsOnce()
                val roomChats = dao.getChatMessagesOnce()
                val current = _state.value

                if (roomFacts.isEmpty() && roomPinned.isEmpty() && roomChats.isEmpty()) {
                    syncToRoomLocked(current)
                } else {
                    val merged = current.copy(
                        aiMemoryFacts = if (roomFacts.isNotEmpty()) {
                            roomFacts.map {
                                AiMemoryFact(
                                    id = it.id,
                                    text = it.text,
                                    category = it.category,
                                    source = it.source,
                                    createdAt = it.createdAt
                                )
                            }
                        } else current.aiMemoryFacts,
                        moneyStudioPinnedCards = if (roomPinned.isNotEmpty()) {
                            roomPinned.map {
                                PersistedPinnedCard(
                                    id = it.id,
                                    title = it.title,
                                    markdown = it.markdown,
                                    createdAt = it.createdAt,
                                    updatedAt = it.updatedAt
                                )
                            }
                        } else current.moneyStudioPinnedCards,
                        chatMessages = if (roomChats.isNotEmpty()) {
                            roomChats.map { m ->
                                val actions = runCatching {
                                    json.decodeFromString(ListSerializer(kotlinx.serialization.serializer<String>()), m.executedActionsJson)
                                }.getOrDefault(emptyList())
                                PersistedChatMessage(
                                    id = m.id,
                                    isUser = m.isUser,
                                    text = m.text,
                                    timestamp = m.timestamp,
                                    executedActions = actions,
                                    metaBadge = m.metaBadge
                                )
                            }
                        } else current.chatMessages
                    )
                    _state.value = merged
                }
            }
        }
    }

    private suspend fun syncToRoomLocked(state: PersistedAiState) {
        runCatching {
            val dao = FinFlowDatabase.getInstance(context).aiHistoryDao()
            dao.deleteAllMemoryFacts()
            if (state.aiMemoryFacts.isNotEmpty()) {
                dao.upsertMemoryFacts(
                    state.aiMemoryFacts.map {
                        AiMemoryFactEntity(
                            id = it.id,
                            text = it.text,
                            category = it.category,
                            source = it.source,
                            createdAt = it.createdAt
                        )
                    }
                )
            }
            dao.deleteAllPinnedCards()
            state.moneyStudioPinnedCards.forEach { card ->
                dao.upsertPinnedCard(
                    AiPinnedCardEntity(
                        id = card.id,
                        title = card.title,
                        markdown = card.markdown,
                        createdAt = card.createdAt,
                        updatedAt = card.updatedAt
                    )
                )
            }
            dao.deleteAllChatMessages()
            if (state.chatMessages.isNotEmpty()) {
                dao.upsertChatMessages(
                    state.chatMessages.map { msg ->
                        AiChatMessageEntity(
                            id = msg.id,
                            isUser = msg.isUser,
                            text = msg.text,
                            timestamp = msg.timestamp,
                            executedActionsJson = runCatching {
                                json.encodeToString(
                                    ListSerializer(kotlinx.serialization.serializer<String>()),
                                    msg.executedActions
                                )
                            }.getOrDefault("[]"),
                            metaBadge = msg.metaBadge
                        )
                    }
                )
            }
        }
    }

    fun exportSnapshot(): PersistedAiState = _state.value

    private suspend fun writeToDiskLocked(state: PersistedAiState) {
        runCatching {
            val encoded = json.encodeToString(PersistedAiState.serializer(), state)
            val target = file
            val temp = File(target.parentFile, "$FILE_NAME.tmp")
            temp.writeText(encoded, Charsets.UTF_8)
            if (target.exists()) target.delete()
            if (!temp.renameTo(target)) {
                temp.copyTo(target, overwrite = true)
                temp.delete()
            }
        }
        syncToRoomLocked(state)
    }

    companion object {
        private const val FILE_NAME = "finflow_ai_state.json"
        private const val MAX_STUDIO_NOTES = 80
        private const val MAX_PINNED_ITEMS = 12
        private const val MAX_ADVISORY_HISTORY = 30
        private const val MAX_CHAT_MESSAGES = 200
        private const val MAX_MEMORY_FACTS = 50

        @Volatile
        private var INSTANCE: AiStateStore? = null

        fun getInstance(context: Context): AiStateStore {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: AiStateStore(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
