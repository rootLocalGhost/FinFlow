package com.rootlocalghost.finflow.domain.util

import android.content.Context
import android.net.Uri
import com.rootlocalghost.finflow.data.ai.ByokGeminiClient
import com.rootlocalghost.finflow.data.ai.MissingGeminiApiKeyException
import com.rootlocalghost.finflow.domain.model.Category
import com.rootlocalghost.finflow.domain.model.GeminiModelTier
import com.rootlocalghost.finflow.domain.model.TransactionType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.io.File
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

data class ParsedVoiceTransaction(
    val amount: Double?,
    val type: TransactionType,
    val categoryId: Long?,
    val note: String,
    val confidence: Float,
    val transcript: String = ""
)

data class ParsedReceiptTransaction(
    val amount: Double?,
    val type: TransactionType,
    val categoryId: Long?,
    val merchant: String,
    val note: String,
    val timestampMillis: Long?
)

@Serializable
private data class GeminiVoiceParseDto(
    val transcript: String = "",
    val amount: Double? = null,
    val type: String = "EXPENSE",
    val categoryName: String = "",
    val note: String = ""
)

@Serializable
private data class GeminiReceiptParseDto(
    val amount: Double? = null,
    val type: String = "EXPENSE",
    val categoryName: String = "",
    val merchant: String = "",
    val note: String = "",
    val dateIso: String = ""
)

object VoiceTransactionParser {

    private val json = Json { ignoreUnknownKeys = true }

    private val incomeKeywords = setOf(
        "earned", "earn", "received", "receive", "salary", "paid me", "freelance",
        "tutoring", "bonus", "dividend", "income", "profit", "refund", "sold", "gift",
        "আয়", "আয়", "বেতন", "পেলাম", "পেয়েছি", "টিউশনি", "বোনাস", "উপহার", "লাভ",
        "beton", "ay", "aay", "pelam", "peyechi"
    )

    private val savingsKeywords = setOf(
        "saved", "save", "saving", "savings", "deposit", "emergency fund", "invested",
        "retirement", "travel fund", "travel goal", "rainy day", "stash", "set aside",
        "সঞ্চয়", "সঞ্চয়", "জমা", "ডিপিএস", "জমিয়েছি", "ফান্ড",
        "sonchoy", "joma", "dps"
    )

    private val expenseKeywords = setOf(
        "spent", "spend", "paid", "bought", "buy", "purchased", "ordered", "cost",
        "bill", "rent", "groceries", "grocery", "lunch", "dinner", "breakfast",
        "coffee", "uber", "taxi", "bus", "fuel", "medicine", "doctor",
        "খরচ", "দিলাম", "দিয়েছি", "কিনলাম", "কিনেছি", "বাজার", "ভাড়া", "বিল", "খাবার", "রাস্তা", "রিকশা",
        "khoroch", "dilam", "kinlam", "bazar", "bhara"
    )

    private val categorySynonyms: Map<String, List<String>> = mapOf(
        "groceries" to listOf(
            "grocery", "groceries", "vegetables", "fruit", "supermarket", "bazar", "milk", "rice",
            "বাজার", "সবজি", "চাল", "দুধ", "মুদি"
        ),
        "food & dining" to listOf(
            "food", "dining", "lunch", "dinner", "breakfast", "coffee", "tea", "snack", "restaurant",
            "burger", "pizza", "biryani", "khawa", "nasta",
            "খাবার", "নাশতা", "চা", "কফি", "দুপুরের খাবার", "রাতের খাবার", "রেস্তোরাঁ"
        ),
        "transport" to listOf(
            "uber", "pathao", "taxi", "cab", "bus", "train", "metro", "fuel", "petrol", "rickshaw",
            "ride", "commute", "transport", "bhara",
            "রিকশা", "বাস", "ট্রেন", "মেট্রো", "গাড়ি", "যাতায়াত", "তেল"
        ),
        "housing & rent" to listOf(
            "rent", "apartment", "housing", "landlord", "mortgage", "basha",
            "বাসা ভাড়া", "ভাড়া", "বাড়ি"
        ),
        "utilities & bills" to listOf(
            "bill", "electricity", "water", "gas", "internet", "wifi", "phone", "recharge",
            "utility", "utilities", "বিল", "বিদ্যুৎ", "গ্যাস", "পানি", "ইন্টারনেট", "মোবাইল", "রিচার্জ"
        ),
        "shopping" to listOf(
            "shopping", "clothes", "shoes", "shirt", "amazon", "daraz", "electronics", "gadget",
            "কেনাকাটা", "জামা", "জুতা", "শপিং"
        ),
        "health" to listOf(
            "health", "medicine", "pharmacy", "doctor", "hospital", "clinic", "dental", "gym",
            "স্বাস্থ্য", "ওষুধ", "ডাক্তার", "হাসপাতাল", "চিকিৎসা"
        ),
        "entertainment" to listOf(
            "movie", "cinema", "netflix", "spotify", "game", "concert", "entertainment",
            "সিনেমা", "মুভি", "গেম", "বিনোদন"
        ),
        "education" to listOf(
            "tuition", "book", "books", "course", "school", "college", "exam", "education",
            "পড়াশোনা", "বই", "টিউশন", "কোর্স", "স্কুল", "কলেজ"
        ),
        "salary" to listOf("salary", "paycheck", "payroll", "wages", "beton", "বেতন"),
        "freelance" to listOf("freelance", "tutoring", "client", "consulting", "gig", "project", "ফ্রিল্যান্স", "টিউশনি"),
        "business" to listOf("business", "sales", "shop", "revenue", "profit", "ব্যবসা", "বিক্রি"),
        "investments" to listOf("dividend", "interest", "stock", "stocks", "mutual fund", "return", "বিনিয়োগ", "মুনাফা"),
        "gift & bonus" to listOf("gift", "bonus", "eid", "reward", "cashback", "উপহার", "বোনাস", "ঈদ"),
        "emergency fund" to listOf("emergency", "safety net", "backup fund", "জরুরি তহবিল", "জরুরি"),
        "travel goal" to listOf("travel", "trip", "vacation", "flight", "tour", "ভ্রমণ", "ট্যুর"),
        "house & asset" to listOf("house", "home fund", "property", "asset", "land", "বাড়ি", "জমি", "সম্পদ"),
        "retirement" to listOf("retirement", "pension", "dps", "provident", "অবসর", "পেনশন", "ডিপিএস"),
        "rainy day" to listOf("rainy", "reserve", "future", "সঞ্চয়", "রিজার্ভ")
    )

    fun normalizeDigits(input: String): String {
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '০'..'৯') {
                sb.append(('0'.code + (ch.code - '০'.code)).toChar())
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun parseDeterministic(
        transcript: String,
        categories: List<Category>
    ): ParsedVoiceTransaction {
        val raw = transcript.trim()
        val normalized = normalizeDigits(raw)
        val lower = normalized.lowercase()

        val amount = extractAmount(lower)

        val detectedType = when {
            savingsKeywords.any { lower.contains(it) } -> TransactionType.SAVINGS
            incomeKeywords.any { lower.contains(it) } -> TransactionType.INCOME
            expenseKeywords.any { lower.contains(it) } -> TransactionType.EXPENSE
            else -> TransactionType.EXPENSE
        }

        val matchingCategory = matchCategory(lower, detectedType, categories)
        val finalType = matchingCategory?.type ?: detectedType

        val cleanedNote = extractNote(normalized)
        val confidence = when {
            amount != null && matchingCategory != null -> 0.92f
            amount != null -> 0.68f
            else -> 0.25f
        }

        return ParsedVoiceTransaction(
            amount = amount,
            type = finalType,
            categoryId = matchingCategory?.id,
            note = cleanedNote,
            confidence = confidence,
            transcript = raw
        )
    }

    suspend fun parseSmart(
        transcript: String,
        categories: List<Category>,
        geminiClient: ByokGeminiClient? = null,
        modelId: String = GeminiModelTier.FLASH.modelId
    ): ParsedVoiceTransaction {
        val local = parseDeterministic(transcript, categories)
        if (local.confidence >= 0.85f && local.amount != null && local.categoryId != null) {
            return local
        }

        if (geminiClient == null || !geminiClient.hasApiKey()) {
            return local
        }

        val aiResult = runCatching {
            parseWithGemini(transcript, categories, geminiClient, modelId)
        }.onFailure {
            if (it is CancellationException) throw it
        }.getOrNull()

        return if (aiResult != null && (aiResult.amount ?: 0.0) > 0.0) {
            aiResult
        } else {
            local
        }
    }

    suspend fun parseVoiceAudio(
        audioFile: File,
        categories: List<Category>,
        geminiClient: ByokGeminiClient,
        modelId: String = GeminiModelTier.FLASH.modelId
    ): Result<ParsedVoiceTransaction> = runCatching {
        if (!geminiClient.hasApiKey()) {
            throw MissingGeminiApiKeyException()
        }

        val attachment = withContext(Dispatchers.IO) {
            MultimodalMediaHelper.prepareAudioFileAttachment(audioFile).getOrThrow()
        }

        val catNames = categories.groupBy { it.type }.entries.joinToString("\n") { (type, list) ->
            "${type.name}: ${list.joinToString(", ") { it.name }}"
        }

        val schema = buildJsonObject {
            put("type", "OBJECT")
            put(
                "properties",
                buildJsonObject {
                    put("transcript", buildJsonObject { put("type", "STRING") })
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
                    put("categoryName", buildJsonObject { put("type", "STRING") })
                    put("note", buildJsonObject { put("type", "STRING") })
                }
            )
            put("required", buildJsonArray {
                add(JsonPrimitive("transcript"))
                add(JsonPrimitive("type"))
                add(JsonPrimitive("categoryName"))
            })
        }

        val prompt = """
            Listen carefully to the attached voice recording of a personal finance transaction.
            Automatically detect the spoken language (e.g., Bangla / বাংলা, Banglish, English, or any other language) regardless of phone locale.
            Convert spoken number words (like "পাঁচশো", "দুই হাজার", "five hundred") into numeric digits.
            Return structured JSON:
            - transcript: exact transcription of what was spoken in its original language/script.
            - amount: positive numeric amount if mentioned, or null if no amount was spoken.
            - type: EXPENSE, INCOME, or SAVINGS.
            - categoryName: best matching category from this list:
            $catNames
            - note: short clean summary under 50 chars describing the transaction in the same language the user spoke.
        """.trimIndent()

        val responseText = withTimeout(60_000L) {
            geminiClient.generateJson(
                prompt = prompt,
                responseSchema = schema,
                modelId = modelId,
                inlineImageBase64 = attachment.base64Data,
                mimeType = attachment.mimeType
            ).getOrThrow()
        }

        val dto = json.decodeFromString(GeminiVoiceParseDto.serializer(), responseText)
        val cleanTranscript = dto.transcript.trim()
        val parsedType = runCatching { TransactionType.valueOf(dto.type.uppercase()) }
            .getOrDefault(TransactionType.EXPENSE)

        val matchedCategory = categories.firstOrNull {
            it.type == parsedType && it.name.equals(dto.categoryName.trim(), ignoreCase = true)
        } ?: matchCategory(
            "${dto.categoryName} $cleanTranscript ${dto.note}".lowercase(),
            parsedType,
            categories
        ) ?: categories.firstOrNull { it.type == parsedType }

        ParsedVoiceTransaction(
            amount = dto.amount?.takeIf { it > 0.0 },
            type = matchedCategory?.type ?: parsedType,
            categoryId = matchedCategory?.id,
            note = dto.note.trim().ifEmpty { extractNote(normalizeDigits(cleanTranscript)) }.take(120),
            confidence = 0.96f,
            transcript = cleanTranscript
        )
    }.onFailure {
        if (it is CancellationException) throw it
    }

    private suspend fun parseWithGemini(
        transcript: String,
        categories: List<Category>,
        geminiClient: ByokGeminiClient,
        modelId: String
    ): ParsedVoiceTransaction {
        val catNames = categories.groupBy { it.type }.entries.joinToString("\n") { (type, list) ->
            "${type.name}: ${list.joinToString(", ") { it.name }}"
        }

        val schema = buildJsonObject {
            put("type", "OBJECT")
            put(
                "properties",
                buildJsonObject {
                    put("transcript", buildJsonObject { put("type", "STRING") })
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
                    put("categoryName", buildJsonObject { put("type", "STRING") })
                    put("note", buildJsonObject { put("type", "STRING") })
                }
            )
            put("required", buildJsonArray {
                add(JsonPrimitive("type"))
                add(JsonPrimitive("categoryName"))
            })
        }

        val prompt = """
            Auto-detect the language (English, Bangla / বাংলা, Banglish, or other) and parse this spoken finance transaction into structured JSON.
            Convert spoken number words into numeric digits.
            Available categories:
            $catNames

            Spoken text: "$transcript"
        """.trimIndent()

        val responseText = withTimeout(60_000L) {
            geminiClient.generateJson(
                prompt = prompt,
                responseSchema = schema,
                modelId = modelId
            ).getOrThrow()
        }

        val dto = json.decodeFromString(GeminiVoiceParseDto.serializer(), responseText)
        val parsedType = runCatching { TransactionType.valueOf(dto.type.uppercase()) }
            .getOrDefault(TransactionType.EXPENSE)

        val matchedCategory = categories.firstOrNull {
            it.type == parsedType && it.name.equals(dto.categoryName.trim(), ignoreCase = true)
        } ?: matchCategory(dto.categoryName.lowercase(), parsedType, categories)
            ?: categories.firstOrNull { it.type == parsedType }

        return ParsedVoiceTransaction(
            amount = dto.amount?.takeIf { it > 0.0 },
            type = matchedCategory?.type ?: parsedType,
            categoryId = matchedCategory?.id,
            note = dto.note.trim().ifEmpty { extractNote(normalizeDigits(transcript)) }.take(120),
            confidence = 0.95f,
            transcript = dto.transcript.trim().ifEmpty { transcript }
        )
    }

    suspend fun parseReceiptImage(
        context: Context,
        imageUri: Uri,
        categories: List<Category>,
        geminiClient: ByokGeminiClient,
        modelId: String = GeminiModelTier.FLASH.modelId
    ): Result<ParsedReceiptTransaction> = runCatching {
        if (!geminiClient.hasApiKey()) {
            throw MissingGeminiApiKeyException()
        }

        val (base64Webp, _) = withContext(Dispatchers.IO) {
            MultimodalMediaHelper.encodeImageUriToWebpBase64(context, imageUri)
        }

        val catNames = categories.groupBy { it.type }.entries.joinToString("\n") { (type, list) ->
            "${type.name}: ${list.joinToString(", ") { it.name }}"
        }

        val schema = buildJsonObject {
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
                    put("categoryName", buildJsonObject { put("type", "STRING") })
                    put("merchant", buildJsonObject { put("type", "STRING") })
                    put("note", buildJsonObject { put("type", "STRING") })
                    put("dateIso", buildJsonObject { put("type", "STRING") })
                }
            )
            put("required", buildJsonArray {
                add(JsonPrimitive("type"))
                add(JsonPrimitive("categoryName"))
            })
        }

        val prompt = """
            Analyze this receipt or payment screenshot (including bKash/Nagad/bank slips in English or Bangla) and extract structured transaction JSON.
            - amount: total final paid amount as a positive number (excluding tax breakdown ambiguity).
            - type: usually EXPENSE, or INCOME/SAVINGS if it's clearly a payout/deposit slip.
            - categoryName: best match from this exact list:
            $catNames
            - merchant: store or vendor name (concise).
            - note: short human-readable summary under 50 chars.
            - dateIso: receipt date in YYYY-MM-DD format if visible, otherwise empty string.
        """.trimIndent()

        val rawJson = withTimeout(60_000L) {
            geminiClient.generateJson(
                prompt = prompt,
                responseSchema = schema,
                modelId = modelId,
                inlineImageBase64 = base64Webp,
                mimeType = "image/webp"
            ).getOrThrow()
        }

        val dto = json.decodeFromString(GeminiReceiptParseDto.serializer(), rawJson)
        val parsedType = runCatching { TransactionType.valueOf(dto.type.uppercase()) }
            .getOrDefault(TransactionType.EXPENSE)

        val matchedCategory = categories.firstOrNull {
            it.type == parsedType && it.name.equals(dto.categoryName.trim(), ignoreCase = true)
        } ?: matchCategory(
            "${dto.categoryName} ${dto.merchant} ${dto.note}".lowercase(),
            parsedType,
            categories
        ) ?: categories.firstOrNull { it.type == parsedType }

        val cleanMerchant = dto.merchant.trim()
        val cleanNote = dto.note.trim().ifEmpty { cleanMerchant }.take(120)
        val parsedDate = parseIsoDateToMillis(dto.dateIso)

        ParsedReceiptTransaction(
            amount = dto.amount?.takeIf { it > 0.0 },
            type = matchedCategory?.type ?: parsedType,
            categoryId = matchedCategory?.id,
            merchant = cleanMerchant,
            note = cleanNote,
            timestampMillis = parsedDate
        )
    }.onFailure {
        if (it is CancellationException) throw it
    }

    private fun parseIsoDateToMillis(rawDate: String): Long? {
        val trimmed = rawDate.trim()
        if (trimmed.isBlank()) return null
        return runCatching {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply {
                isLenient = false
            }
            val date = sdf.parse(trimmed) ?: return null
            Calendar.getInstance().apply {
                time = date
                set(Calendar.HOUR_OF_DAY, 12)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
            }.timeInMillis
        }.getOrNull()
    }

    private fun extractAmount(lower: String): Double? {
        val kMatch = Regex("""(\d+(?:,\d{3})*(?:\.\d+)?)\s*k\b""").find(lower)
        if (kMatch != null) {
            val num = kMatch.groupValues[1].replace(",", "").toDoubleOrNull()
            if (num != null && num > 0.0) return num * 1000.0
        }

        // Prefer explicit currency-prefixed or price-preposition amounts (avoids grabbing "2" in "2 coffees for 300")
        val pricedMatch = Regex(
            """(?:৳|tk|bdt|\$|usd|€|eur|£|gbp|₹|rs|inr|\bfor\b|\bat\b|\bcost\b|\bworth\b|\bspent\b|\bpaid\b)\s*(\d+(?:,\d{3})*(?:\.\d+)?)"""
        ).findAll(lower).lastOrNull()
        if (pricedMatch != null) {
            val num = pricedMatch.groupValues[1].replace(",", "").toDoubleOrNull()
            if (num != null && num > 0.0) return num
        }

        val allNums = Regex("""(\d+(?:,\d{3})*(?:\.\d+)?)""")
            .findAll(lower)
            .mapNotNull { it.groupValues[1].replace(",", "").toDoubleOrNull()?.takeIf { v -> v > 0.0 } }
            .toList()
        return allNums.lastOrNull()
    }

    private fun matchCategory(
        lower: String,
        preferredType: TransactionType,
        categories: List<Category>
    ): Category? {
        val prioritized = categories.filter { it.type == preferredType } +
            categories.filter { it.type != preferredType }

        prioritized.firstOrNull { cat ->
            lower.contains(cat.name.lowercase())
        }?.let { return it }

        for (cat in prioritized) {
            val key = cat.name.lowercase()
            val synonyms = categorySynonyms[key] ?: listOf(key)
            if (synonyms.any { kw ->
                    if (kw.any { it.code > 127 }) {
                        lower.contains(kw)
                    } else {
                        Regex("""\b${Regex.escape(kw)}\b""").containsMatchIn(lower)
                    }
                }
            ) {
                return cat
            }
        }
        return categories.firstOrNull { it.type == preferredType }
    }

    private fun extractNote(raw: String): String {
        val cleaned = raw
            .replace(Regex("""^(i\s+)?(spent|spend|paid|earned|earn|received|receive|saved|save|bought|buy)\s+""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""(\d+(?:,\d{3})*(?:\.\d+)?k?)""", RegexOption.IGNORE_CASE), "")
            .replace(Regex("""\b(taka|tk|bdt|dollars|usd|on|for|from|into|to|in|at|my)\b""", RegexOption.IGNORE_CASE), " ")
            .replace(Regex("""(টাকা|খরচ|দিলাম|দিয়েছি|পেলাম|পেয়েছি|কিনলাম|জমা|সঞ্চয়|সঞ্চয়)"""), " ")
            .replace(Regex("""\s+"""), " ")
            .trim()
        return if (cleaned.isNotEmpty()) {
            cleaned.replaceFirstChar { it.uppercaseChar() }.take(100)
        } else {
            raw.trim().take(100)
        }
    }
}
