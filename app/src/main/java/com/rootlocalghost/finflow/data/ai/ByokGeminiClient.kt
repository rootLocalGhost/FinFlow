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

sealed interface GeminiToolTurnOutcome {
    data class Completed(
        val replyText: String,
        val executedActionBadges: List<String>,
        val updatedHistory: List<JsonObject>,
        val extraPayload: Any? = null
    ) : GeminiToolTurnOutcome

    data class AwaitingConfirmation(
        val pendingCalls: List<GeminiFunctionCall>,
        val historyWithModelCall: List<JsonObject>,
        val executedActionBadgesSoFar: List<String>,
        val prefaceText: String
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
        requiresConfirmation: (toolName: String) -> Boolean,
        immediateToolExecutor: suspend (name: String, args: JsonObject) -> Pair<JsonObject, String?>
    ): GeminiToolTurnOutcome {
        val toolsPayload = buildJsonArray {
            add(
                buildJsonObject {
                    put("functionDeclarations", JsonArray(functionDeclarations))
                }
            )
        }

        val badges = mutableListOf<String>()
        var rounds = 0

        while (rounds < 5) {
            rounds++
            val bodyJson = buildJsonObject {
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
                put("contents", JsonArray(mutableHistory))
                put("tools", toolsPayload)
            }

            val responseJson = executeGenerateContent(apiKey, modelId, bodyJson)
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
                    updatedHistory = mutableHistory
                )
            }

            // If ANY call requires explicit user confirmation, pause and ask the user in-chat.
            val needsConfirm = functionCalls.any { requiresConfirmation(it.name) }
            if (needsConfirm) {
                return GeminiToolTurnOutcome.AwaitingConfirmation(
                    pendingCalls = functionCalls,
                    historyWithModelCall = mutableHistory.toList(),
                    executedActionBadgesSoFar = badges.toList(),
                    prefaceText = textParts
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
            updatedHistory = mutableHistory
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
