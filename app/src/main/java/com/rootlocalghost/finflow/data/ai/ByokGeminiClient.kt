package com.rootlocalghost.finflow.data.ai

import com.rootlocalghost.finflow.domain.model.GeminiModelOption
import com.rootlocalghost.finflow.domain.model.GeminiModelTier
import com.rootlocalghost.finflow.domain.util.PreparedChatAttachment
import com.rootlocalghost.finflow.security.TinkGeminiKeyVault
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlinx.serialization.json.put
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import java.io.IOException
import java.util.concurrent.TimeUnit

class MissingGeminiApiKeyException : IllegalStateException(
    "No personal Gemini API key configured. Add your key in Settings -> Gemini AI."
)

data class GeminiFunctionCall(
    val name: String,
    val args: JsonObject
)

data class AiTokenUsage(
    val promptTokens: Int = 0,
    val outputTokens: Int = 0,
    val cachedTokens: Int = 0,
    val usedExplicitCache: Boolean = false
) {
    val cacheHitPercent: Int
        get() = if (promptTokens > 0) ((cachedTokens * 100) / promptTokens).coerceIn(0, 100) else 0

    operator fun plus(other: AiTokenUsage): AiTokenUsage = AiTokenUsage(
        promptTokens = promptTokens + other.promptTokens,
        outputTokens = outputTokens + other.outputTokens,
        cachedTokens = cachedTokens + other.cachedTokens,
        usedExplicitCache = usedExplicitCache || other.usedExplicitCache
    )
}

data class AiSessionTokenStats(
    val totalPromptTokens: Long = 0L,
    val totalOutputTokens: Long = 0L,
    val totalCachedTokens: Long = 0L,
    val localFastPathCount: Int = 0
) {
    val totalTokens: Long get() = totalPromptTokens + totalOutputTokens
    val cacheHitPercent: Int
        get() = if (totalPromptTokens > 0L) ((totalCachedTokens * 100L) / totalPromptTokens).toInt().coerceIn(0, 100) else 0
}

sealed interface GeminiToolTurnOutcome {
    data class Completed(
        val replyText: String,
        val executedActionBadges: List<String>,
        val updatedHistory: List<JsonObject>,
        val tokenUsage: AiTokenUsage = AiTokenUsage(),
        val extraPayload: Any? = null
    ) : GeminiToolTurnOutcome

    data class AwaitingConfirmation(
        val pendingCalls: List<GeminiFunctionCall>,
        val historyWithModelCall: List<JsonObject>,
        val executedActionBadgesSoFar: List<String>,
        val prefaceText: String,
        val tokenUsage: AiTokenUsage = AiTokenUsage()
    ) : GeminiToolTurnOutcome
}

data class GeminiChatOutcome(
    val replyText: String,
    val executedActionBadges: List<String>,
    val updatedHistory: List<JsonObject>
)

/**
 * Direct REST client calling the Google Gemini Developer API with the user's
 * Tink-encrypted personal API key (BYOK), dynamic model discovery, multimodal parts,
 * and confirmation-gated tool execution.
 */
class ByokGeminiClient(
    private val keyVault: TinkGeminiKeyVault
) {
    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private data class ActiveExplicitCache(
        val cacheName: String,
        val cacheKey: String,
        val expiresAtMs: Long
    )

    @Volatile
    private var activeExplicitCache: ActiveExplicitCache? = null
    private val cacheLock = Any()

    private val _sessionTokenStats = kotlinx.coroutines.flow.MutableStateFlow(AiSessionTokenStats())
    val sessionTokenStats: kotlinx.coroutines.flow.StateFlow<AiSessionTokenStats> = _sessionTokenStats

    fun recordLocalFastPathHit() {
        _sessionTokenStats.value = _sessionTokenStats.value.copy(
            localFastPathCount = _sessionTokenStats.value.localFastPathCount + 1
        )
    }

    fun invalidateExplicitCache() {
        val prev = synchronized(cacheLock) {
            val old = activeExplicitCache
            activeExplicitCache = null
            old
        } ?: return
        runCatching {
            val key = kotlinx.coroutines.runBlocking { keyVault.getDecryptedApiKey() } ?: return@runCatching
            val req = Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/${prev.cacheName}")
                .addHeader("x-goog-api-key", key)
                .delete()
                .build()
            httpClient.newCall(req).execute().close()
        }
    }

    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(25, TimeUnit.SECONDS)
        .readTimeout(90, TimeUnit.SECONDS)
        .writeTimeout(45, TimeUnit.SECONDS)
        .build()

    suspend fun hasApiKey(): Boolean = keyVault.hasApiKey()

    suspend fun fetchAvailableModels(candidateKey: String? = null): Result<List<GeminiModelOption>> =
        withContext(Dispatchers.IO) {
            runCatching {
                val key = candidateKey?.trim()?.takeIf { it.isNotEmpty() }
                    ?: keyVault.getDecryptedApiKey()
                    ?: throw MissingGeminiApiKeyException()

                val request = Request.Builder()
                    .url("https://generativelanguage.googleapis.com/v1beta/models?pageSize=100")
                    .addHeader("x-goog-api-key", key)
                    .get()
                    .build()

                httpClient.newCall(request).execute().use { response ->
                    val rawBody = response.body?.string().orEmpty()
                    if (!response.isSuccessful) {
                        val parsedMessage = parseApiErrorMessage(rawBody)
                        throw IOException(parsedMessage ?: "Failed to fetch Gemini models (${response.code})")
                    }
                    val root = json.parseToJsonElement(rawBody).jsonObject
                    val modelsArray = root["models"]?.jsonArray ?: JsonArray(emptyList())
                    val parsed = modelsArray.mapNotNull { elem ->
                        val obj = elem.jsonObject
                        val fullName = obj["name"]?.jsonPrimitive?.contentOrNull.orEmpty()
                        val modelId = fullName.removePrefix("models/").trim()
                        val methods = obj["supportedGenerationMethods"]?.jsonArray
                            ?.mapNotNull { it.jsonPrimitive.contentOrNull }
                            ?: emptyList()
                        if (
                            modelId.isBlank() ||
                            "generateContent" !in methods ||
                            !modelId.contains("gemini", ignoreCase = true) ||
                            modelId.contains("embedding", ignoreCase = true) ||
                            modelId.contains("imagen", ignoreCase = true) ||
                            modelId.contains("veo", ignoreCase = true) ||
                            modelId.contains("tts", ignoreCase = true)
                        ) {
                            return@mapNotNull null
                        }
                        val displayName = obj["displayName"]?.jsonPrimitive?.contentOrNull?.trim()
                            ?.takeIf { it.isNotEmpty() } ?: modelId
                        val description = obj["description"]?.jsonPrimitive?.contentOrNull?.trim().orEmpty()
                        GeminiModelOption(
                            modelId = modelId,
                            displayName = displayName,
                            description = description
                        )
                    }.sortedWith(
                        compareByDescending<GeminiModelOption> { it.modelId.startsWith("gemini-2.5") }
                            .thenByDescending { it.modelId.contains("flash", ignoreCase = true) }
                            .thenBy { it.displayName }
                    )

                    require(parsed.isNotEmpty()) {
                        "No generateContent-capable Gemini models returned for this API key."
                    }
                    parsed
                }
            }
        }

    suspend fun testConnection(
        candidateKey: String? = null,
        modelId: String = GeminiModelTier.FLASH.modelId
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val key = candidateKey?.trim()?.takeIf { it.isNotEmpty() }
                ?: keyVault.getDecryptedApiKey()
                ?: throw MissingGeminiApiKeyException()

            val bodyJson = buildJsonObject {
                put(
                    "contents",
                    buildJsonArray {
                        add(
                            buildJsonObject {
                                put("role", "user")
                                put(
                                    "parts",
                                    buildJsonArray {
                                        add(buildJsonObject { put("text", "Reply with only: OK") })
                                    }
                                )
                            }
                        )
                    }
                )
                put(
                    "generationConfig",
                    buildJsonObject {
                        put("maxOutputTokens", 16)
                    }
                )
            }

            val responseJson = executeGenerateContent(
                apiKey = key,
                modelId = modelId,
                requestPayload = bodyJson
            )
            val reply = extractTextFromCandidate(responseJson)
            if (reply.isBlank()) {
                "Connected to $modelId"
            } else {
                "Connected to $modelId ($reply)"
            }
        }
    }

    suspend fun generateText(
        userPrompt: String,
        systemPrompt: String? = null,
        modelId: String = GeminiModelTier.FLASH.modelId
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val key = keyVault.getDecryptedApiKey() ?: throw MissingGeminiApiKeyException()
            val bodyJson = buildJsonObject {
                if (!systemPrompt.isNullOrBlank()) {
                    put(
                        "systemInstruction",
                        buildJsonObject {
                            put(
                                "parts",
                                buildJsonArray {
                                    add(buildJsonObject { put("text", systemPrompt) })
                                }
                            )
                        }
                    )
                }
                put(
                    "contents",
                    buildJsonArray {
                        add(
                            buildJsonObject {
                                put("role", "user")
                                put(
                                    "parts",
                                    buildJsonArray {
                                        add(buildJsonObject { put("text", userPrompt) })
                                    }
                                )
                            }
                        )
                    }
                )
            }
            val responseJson = executeGenerateContent(key, modelId, bodyJson)
            extractTextFromCandidate(responseJson)
                .ifBlank { error("Gemini returned an empty response.") }
        }
    }

    suspend fun generateJson(
        prompt: String,
        responseSchema: JsonObject,
        modelId: String = GeminiModelTier.FLASH.modelId,
        inlineImageBase64: String? = null,
        mimeType: String = "image/webp"
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            val key = keyVault.getDecryptedApiKey() ?: throw MissingGeminiApiKeyException()
            val parts = buildJsonArray {
                add(buildJsonObject { put("text", prompt) })
                if (!inlineImageBase64.isNullOrBlank()) {
                    add(
                        buildJsonObject {
                            put(
                                "inlineData",
                                buildJsonObject {
                                    put("mimeType", mimeType)
                                    put("data", inlineImageBase64)
                                }
                            )
                        }
                    )
                }
            }

            val bodyJson = buildJsonObject {
                put(
                    "contents",
                    buildJsonArray {
                        add(
                            buildJsonObject {
                                put("role", "user")
                                put("parts", parts)
                            }
                        )
                    }
                )
                put(
                    "generationConfig",
                    buildJsonObject {
                        put("responseMimeType", "application/json")
                        put("responseSchema", responseSchema)
                    }
                )
            }

            val responseJson = executeGenerateContent(key, modelId, bodyJson)
            extractTextFromCandidate(responseJson)
                .ifBlank { error("Gemini returned empty JSON.") }
        }
    }

    suspend fun startMultimodalChatTurn(
        history: List<JsonObject>,
        userTurnText: String,
        attachments: List<PreparedChatAttachment>,
        systemInstruction: String,
        functionDeclarations: List<JsonObject>,
        modelId: String = GeminiModelTier.FLASH.modelId,
        useExplicitCaching: Boolean = false,
        cacheKeyTag: String = "",
        requiresConfirmation: (toolName: String) -> Boolean,
        immediateToolExecutor: suspend (name: String, args: JsonObject) -> Pair<JsonObject, String?>
    ): Result<GeminiToolTurnOutcome> = withContext(Dispatchers.IO) {
        runCatching {
            val key = keyVault.getDecryptedApiKey() ?: throw MissingGeminiApiKeyException()
            val mutableHistory = history.toMutableList()

            val userParts = buildJsonArray {
                if (userTurnText.isNotBlank()) {
                    add(buildJsonObject { put("text", userTurnText) })
                }
                for (att in attachments) {
                    if (att.inlineTextPreview != null) {
                        add(
                            buildJsonObject {
                                put(
                                    "text",
                                    "[Attached Document: ${att.displayName} (${att.mimeType})]\n${att.inlineTextPreview}"
                                )
                            }
                        )
                    } else {
                        add(
                            buildJsonObject {
                                put(
                                    "inlineData",
                                    buildJsonObject {
                                        put("mimeType", att.mimeType)
                                        put("data", att.base64Data)
                                    }
                                )
                            }
                        )
                    }
                }
            }

            mutableHistory.add(
                buildJsonObject {
                    put("role", "user")
                    put("parts", userParts)
                }
            )

            runToolLoop(
                apiKey = key,
                mutableHistory = mutableHistory,
                systemInstruction = systemInstruction,
                functionDeclarations = functionDeclarations,
                modelId = modelId,
                useExplicitCaching = useExplicitCaching,
                cacheKeyTag = cacheKeyTag,
                requiresConfirmation = requiresConfirmation,
                immediateToolExecutor = immediateToolExecutor
            )
        }
    }

    suspend fun continueAfterToolResponses(
        historyWithModelCall: List<JsonObject>,
        toolResponses: List<Pair<String, JsonObject>>,
        systemInstruction: String,
        functionDeclarations: List<JsonObject>,
        modelId: String = GeminiModelTier.FLASH.modelId,
        useExplicitCaching: Boolean = false,
        cacheKeyTag: String = "",
        requiresConfirmation: (toolName: String) -> Boolean,
        immediateToolExecutor: suspend (name: String, args: JsonObject) -> Pair<JsonObject, String?>
    ): Result<GeminiToolTurnOutcome> = withContext(Dispatchers.IO) {
        runCatching {
            val key = keyVault.getDecryptedApiKey() ?: throw MissingGeminiApiKeyException()
            val mutableHistory = historyWithModelCall.toMutableList()
            val responseParts = buildJsonArray {
                toolResponses.forEach { (name, responseObj) ->
                    add(
                        buildJsonObject {
                            put(
                                "functionResponse",
                                buildJsonObject {
                                    put("name", name)
                                    put("response", responseObj)
                                }
                            )
                        }
                    )
                }
            }
            mutableHistory.add(
                buildJsonObject {
                    put("role", "user")
                    put("parts", responseParts)
                }
            )

            runToolLoop(
                apiKey = key,
                mutableHistory = mutableHistory,
                systemInstruction = systemInstruction,
                functionDeclarations = functionDeclarations,
                modelId = modelId,
                useExplicitCaching = useExplicitCaching,
                cacheKeyTag = cacheKeyTag,
                requiresConfirmation = requiresConfirmation,
                immediateToolExecutor = immediateToolExecutor
            )
        }
    }

    private suspend fun runToolLoop(
        apiKey: String,
        mutableHistory: MutableList<JsonObject>,
        systemInstruction: String,
        functionDeclarations: List<JsonObject>,
        modelId: String,
        useExplicitCaching: Boolean,
        cacheKeyTag: String,
        requiresConfirmation: (toolName: String) -> Boolean,
        immediateToolExecutor: suspend (name: String, args: JsonObject) -> Pair<JsonObject, String?>
    ): GeminiToolTurnOutcome {
        val toolsPayload = if (functionDeclarations.isNotEmpty()) {
            buildJsonArray {
                add(
                    buildJsonObject {
                        put("functionDeclarations", JsonArray(functionDeclarations))
                    }
                )
            }
        } else {
            null
        }

        val resolvedCacheName = if (useExplicitCaching && functionDeclarations.isNotEmpty()) {
            getOrCreateExplicitCache(
                apiKey = apiKey,
                modelId = modelId,
                systemInstruction = systemInstruction,
                toolsPayload = toolsPayload,
                cacheKeyTag = cacheKeyTag
            )
        } else {
            null
        }

        val badges = mutableListOf<String>()
        var accumulatedUsage = AiTokenUsage()
        var rounds = 0

        while (rounds < 6) {
            rounds++
            val bodyJson = buildJsonObject {
                if (resolvedCacheName != null) {
                    put("cachedContent", resolvedCacheName)
                } else {
                    put(
                        "systemInstruction",
                        buildJsonObject {
                            put(
                                "parts",
                                buildJsonArray {
                                    add(buildJsonObject { put("text", systemInstruction) })
                                }
                            )
                        }
                    )
                    if (toolsPayload != null) {
                        put("tools", toolsPayload)
                    }
                }
                put("contents", JsonArray(mutableHistory))
            }

            val responseJson = executeGenerateContent(apiKey, modelId, bodyJson)
            val turnUsage = extractTokenUsage(responseJson, usedExplicitCache = resolvedCacheName != null)
            accumulatedUsage += turnUsage
            recordSessionUsage(turnUsage)

            val contentObj = extractFirstCandidateContent(responseJson)
                ?: error("Gemini returned no candidate content.")

            val modelRole = contentObj["role"]?.jsonPrimitive?.contentOrNull ?: "model"
            val parts = contentObj["parts"]?.jsonArray ?: JsonArray(emptyList())
            mutableHistory.add(
                buildJsonObject {
                    put("role", modelRole)
                    put("parts", parts)
                }
            )

            val functionCalls = parts.mapNotNull { part ->
                part.jsonObject["functionCall"]?.jsonObject?.let { call ->
                    val name = call["name"]?.jsonPrimitive?.contentOrNull.orEmpty()
                    val args = call["args"]?.jsonObject ?: JsonObject(emptyMap())
                    if (name.isNotEmpty()) GeminiFunctionCall(name, args) else null
                }
            }

            val textParts = parts.mapNotNull { part ->
                part.jsonObject["text"]?.jsonPrimitive?.contentOrNull
            }.joinToString("\n").trim()

            if (functionCalls.isEmpty()) {
                return GeminiToolTurnOutcome.Completed(
                    replyText = textParts,
                    executedActionBadges = badges,
                    updatedHistory = mutableHistory,
                    tokenUsage = accumulatedUsage
                )
            }

            // If ANY call requires explicit user confirmation, pause and ask the user in-chat.
            val needsConfirm = functionCalls.any { requiresConfirmation(it.name) }
            if (needsConfirm) {
                return GeminiToolTurnOutcome.AwaitingConfirmation(
                    pendingCalls = functionCalls,
                    historyWithModelCall = mutableHistory.toList(),
                    executedActionBadgesSoFar = badges.toList(),
                    prefaceText = textParts,
                    tokenUsage = accumulatedUsage
                )
            }

            val functionResponseParts = buildJsonArray {
                for (call in functionCalls) {
                    val (resultJson, badge) = immediateToolExecutor(call.name, call.args)
                    if (badge != null) {
                        badges.add(badge)
                    }
                    add(
                        buildJsonObject {
                            put(
                                "functionResponse",
                                buildJsonObject {
                                    put("name", call.name)
                                    put("response", resultJson)
                                }
                            )
                        }
                    )
                }
            }

            mutableHistory.add(
                buildJsonObject {
                    put("role", "user")
                    put("parts", functionResponseParts)
                }
            )
        }

        return GeminiToolTurnOutcome.Completed(
            replyText = "",
            executedActionBadges = badges,
            updatedHistory = mutableHistory,
            tokenUsage = accumulatedUsage
        )
    }

    private fun getOrCreateExplicitCache(
        apiKey: String,
        modelId: String,
        systemInstruction: String,
        toolsPayload: JsonArray?,
        cacheKeyTag: String
    ): String? {
        val cleanModelId = modelId.removePrefix("models/").trim().ifEmpty { GeminiModelTier.FLASH.modelId }
        val estimatedChars = systemInstruction.length + (toolsPayload?.toString()?.length ?: 0)
        // Skip explicit cache when prefix is smaller than Gemini's minimum token threshold (~2,048 tokens).
        if (estimatedChars < 8_000) return null

        val key = "$cleanModelId|$cacheKeyTag|${systemInstruction.hashCode()}|${toolsPayload?.hashCode() ?: 0}"
        val now = System.currentTimeMillis()
        synchronized(cacheLock) {
            val current = activeExplicitCache
            if (current != null && current.cacheKey == key && current.expiresAtMs > now + 30_000L) {
                return current.cacheName
            }
        }

        return runCatching {
            val payload = buildJsonObject {
                put("model", "models/$cleanModelId")
                put(
                    "systemInstruction",
                    buildJsonObject {
                        put(
                            "parts",
                            buildJsonArray {
                                add(buildJsonObject { put("text", systemInstruction) })
                            }
                        )
                    }
                )
                if (toolsPayload != null) {
                    put("tools", toolsPayload)
                }
                put("ttl", "1800s")
            }
            val request = Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/cachedContents")
                .addHeader("x-goog-api-key", apiKey)
                .addHeader("Content-Type", "application/json")
                .post(payload.toString().toRequestBody(JSON_MEDIA_TYPE))
                .build()
            httpClient.newCall(request).execute().use { response ->
                if (!response.isSuccessful) return null
                val body = response.body?.string().orEmpty()
                val obj = json.parseToJsonElement(body).jsonObject
                val name = obj["name"]?.jsonPrimitive?.contentOrNull?.takeIf { it.isNotBlank() } ?: return null
                synchronized(cacheLock) {
                    activeExplicitCache = ActiveExplicitCache(
                        cacheName = name,
                        cacheKey = key,
                        expiresAtMs = now + 29L * 60L * 1000L
                    )
                }
                name
            }
        }.getOrNull()
    }

    private fun extractTokenUsage(root: JsonObject, usedExplicitCache: Boolean): AiTokenUsage {
        val meta = root["usageMetadata"]?.jsonObject ?: return AiTokenUsage(usedExplicitCache = usedExplicitCache)
        val prompt = meta["promptTokenCount"]?.jsonPrimitive?.contentOrNull?.toIntOrNull() ?: 0
        val output = meta["candidatesTokenCount"]?.jsonPrimitive?.contentOrNull?.toIntOrNull() ?: 0
        val cached = meta["cachedContentTokenCount"]?.jsonPrimitive?.contentOrNull?.toIntOrNull() ?: 0
        return AiTokenUsage(
            promptTokens = prompt,
            outputTokens = output,
            cachedTokens = cached,
            usedExplicitCache = usedExplicitCache
        )
    }

    private fun recordSessionUsage(usage: AiTokenUsage) {
        val cur = _sessionTokenStats.value
        _sessionTokenStats.value = cur.copy(
            totalPromptTokens = cur.totalPromptTokens + usage.promptTokens.toLong(),
            totalOutputTokens = cur.totalOutputTokens + usage.outputTokens.toLong(),
            totalCachedTokens = cur.totalCachedTokens + usage.cachedTokens.toLong()
        )
    }

    private fun executeGenerateContent(
        apiKey: String,
        modelId: String,
        requestPayload: JsonObject
    ): JsonObject {
        val cleanModelId = modelId.removePrefix("models/").trim().ifEmpty { GeminiModelTier.FLASH.modelId }
        val url = "https://generativelanguage.googleapis.com/v1beta/models/$cleanModelId:generateContent"
        val body = requestPayload.toString().toRequestBody(JSON_MEDIA_TYPE)
        val request = Request.Builder()
            .url(url)
            .addHeader("x-goog-api-key", apiKey)
            .addHeader("Content-Type", "application/json")
            .post(body)
            .build()

        httpClient.newCall(request).execute().use { response ->
            val rawBody = response.body?.string().orEmpty()
            if (!response.isSuccessful) {
                val parsedMessage = parseApiErrorMessage(rawBody)
                throw IOException(
                    parsedMessage ?: "Gemini API error (${response.code})"
                )
            }
            return json.parseToJsonElement(rawBody).jsonObject
        }
    }

    private fun extractFirstCandidateContent(root: JsonObject): JsonObject? {
        val candidates = root["candidates"]?.jsonArray ?: return null
        val first = candidates.firstOrNull()?.jsonObject ?: return null
        return first["content"]?.jsonObject
    }

    private fun extractTextFromCandidate(root: JsonObject): String {
        val content = extractFirstCandidateContent(root) ?: return ""
        val parts = content["parts"]?.jsonArray ?: return ""
        return parts.mapNotNull { it.jsonObject["text"]?.jsonPrimitive?.contentOrNull }
            .joinToString("\n")
            .trim()
    }

    private fun parseApiErrorMessage(rawBody: String): String? {
        if (rawBody.isBlank()) return null
        return runCatching {
            val root = json.parseToJsonElement(rawBody).jsonObject
            root["error"]?.jsonObject?.get("message")?.jsonPrimitive?.contentOrNull
        }.getOrNull()
    }

    companion object {
        private val JSON_MEDIA_TYPE = "application/json; charset=utf-8".toMediaType()
    }
}
