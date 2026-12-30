package com.udl.rafiqstudent.domain

import android.content.Context
import android.content.SharedPreferences
import com.udl.rafiqstudent.data.Slide
import com.udl.rafiqstudent.data.UdlDataset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder
import java.security.MessageDigest

/**
 * Result of a single Gemini call. [error] carries the *actual* API/HTTP/network
 * error message so the UI can show it instead of silently faking content.
 * When Smart Online mode is on, callers must surface [error] to the user;
 * the deterministic offline engines are only for `isOnlineMode == false`.
 */
data class GeminiOutcome(val text: String? = null, val error: String? = null) {
    val ok: Boolean get() = text != null && error == null
}

/** Parsed result of a structured Gemini helper. */
data class GeminiReply<T>(val value: T? = null, val error: String? = null) {
    val ok: Boolean get() = value != null && error == null
}

/** One AI-generated competence-test question (specialty exam, Tier 1-3). */
data class AiCompetenceQuestion(
    val question: String,
    val options: List<String>,
    val correctIndex: Int,
    val explanation: String
)

/** AI polish suggestion for a Marketplace listing (Micro-Gig / Gear / summary). */
data class ListingSuggestion(
    val title: String,
    val description: String,
    val priceDzd: Int
)

/** Complete AI-drafted patent file (INAPI/ONDA). */
data class PatentDraft(
    val title: String,
    val field: String,
    val problem: String,
    val innovation: String,
    val description: String,
    val claims: List<String>
)

/** AI assistance for the thesis statement + Decision 1275 BMC. */
data class ThesisAssist(
    val problem: String,
    val hypotheses: List<String>,
    val bmc: Map<String, String>
)

/**
 * Central AI client — the app's only networking code. One personal-key
 * field serves eight free AI servers (see [PROVIDERS]), auto-detected
 * by key prefix ([detectProviderByPrefix]) or routed via the in-app
 * selector choice persisted in SharedPreferences.
 *
 * Uses [HttpURLConnection] on [Dispatchers.IO] (zero extra Gradle dependencies).
 * The API key is the *user's own* key, read from private SharedPreferences via
 * `AppState.userGeminiApiKey` at the call sites, inserted into the
 * `generativelanguage.googleapis.com/v1beta/models/<model>:generateContent?key=`
 * URL, and never hardcoded, backed up, or exported. Resilience: Gemini
 * HTTP 404 falls back to `gemini-3.5-flash-lite`; HTTP 503/429 waits 1s,
 * retries once, then falls back to another available flash model
 * discovered live from the models list. The other seven servers fall
 * back to their second listed model. Successful responses are cached locally
 * by prompt hash so repeats resolve instantly during provider spikes.
 */
object GeminiClient {

    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/"
    private const val PRIMARY_MODEL = "gemini-3.8-flash"
    private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"

    /** Browser UA: several free endpoints sit behind Cloudflare bot rules. */
    private const val USER_AGENT =
        "Mozilla/5.0 (Linux; Android 13; Pixel 7) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/120.0.0.0 Mobile Safari/537.36"

    private const val CACHE_KEY_PREFIX = "gcache_"
    private const val CACHE_MAX_ENTRIES = 150
    private const val CACHE_MAX_CHARS = 200_000

    const val MISSING_KEY_ERROR =
        "Missing API key — paste your personal key for the selected server in the mode settings (top-bar cloud icon)."

    private data class Attempt(val text: String? = null, val error: String? = null, val httpCode: Int = 0)

    /** One free AI server behind the single key field. */
    data class ApiProvider(
        val id: String,
        val name: String,
        val shortName: String,
        val endpoint: String,
        val getKeyUrl: String,
        val primaryModel: String,
        val fallbackModel: String,
        val keyPrefixes: List<String>
    )

    /** The 8 supported free AI servers. GEMINI uses the native endpoint. */
    val PROVIDERS: List<ApiProvider> = listOf(
        ApiProvider(
            id = "GEMINI", name = "Google Gemini", shortName = "Gemini",
            endpoint = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.8-flash:generateContent",
            getKeyUrl = "https://aistudio.google.com/apikey",
            primaryModel = PRIMARY_MODEL, fallbackModel = FALLBACK_MODEL,
            keyPrefixes = listOf("AIza")
        ),
        ApiProvider(
            id = "CEREBRAS", name = "Cerebras", shortName = "Cerebras",
            endpoint = "https://api.cerebras.ai/v1/chat/completions",
            getKeyUrl = "https://cloud.cerebras.ai",
            primaryModel = "qwen-3-32b", fallbackModel = "llama-3.3-70b",
            keyPrefixes = listOf("csk-")
        ),
        ApiProvider(
            id = "GROQ", name = "Groq", shortName = "Groq",
            endpoint = "https://api.groq.com/openai/v1/chat/completions",
            getKeyUrl = "https://console.groq.com/keys",
            primaryModel = "llama-3.3-70b-versatile", fallbackModel = "llama-3.1-8b-instant",
            keyPrefixes = listOf("gsk_")
        ),
        ApiProvider(
            id = "NVIDIA", name = "NVIDIA NIM", shortName = "NVIDIA",
            endpoint = "https://integrate.api.nvidia.com/v1/chat/completions",
            getKeyUrl = "https://build.nvidia.com",
            primaryModel = "meta/llama-3.3-70b-instruct", fallbackModel = "nvidia/nemotron-3-ultra-550b-a55b",
            keyPrefixes = listOf("nvapi-")
        ),
        ApiProvider(
            id = "GITHUB", name = "GitHub Models", shortName = "GitHub",
            endpoint = "https://models.inference.ai.azure.com/chat/completions",
            getKeyUrl = "https://github.com/settings/tokens",
            primaryModel = "gpt-4o-mini", fallbackModel = "Meta-Llama-3.3-70B-Instruct",
            keyPrefixes = listOf("ghp_", "github_pat_")
        ),
        ApiProvider(
            id = "OPENROUTER", name = "OpenRouter", shortName = "OpenRouter",
            endpoint = "https://openrouter.ai/api/v1/chat/completions",
            getKeyUrl = "https://openrouter.ai/keys",
            primaryModel = "openrouter/free", fallbackModel = "google/gemma-4-31b-it:free",
            keyPrefixes = listOf("sk-or-")
        ),
        ApiProvider(
            id = "SAMBANOVA", name = "SambaNova", shortName = "SambaNova",
            endpoint = "https://api.sambanova.ai/v1/chat/completions",
            getKeyUrl = "https://cloud.sambanova.ai",
            primaryModel = "Meta-Llama-3.3-70B-Instruct", fallbackModel = "DeepSeek-V3.1",
            keyPrefixes = emptyList()
        ),
        ApiProvider(
            id = "ZAI", name = "Z.ai", shortName = "Z.ai",
            endpoint = "https://api.z.ai/api/paas/v4/chat/completions",
            getKeyUrl = "https://z.ai",
            primaryModel = "glm-4.7-flash", fallbackModel = "glm-4.5-flash",
            keyPrefixes = emptyList()
        )
    )

    fun providerById(id: String): ApiProvider =
        PROVIDERS.firstOrNull { it.id == id } ?: PROVIDERS[0]

    /** Strips all whitespace (the classic copy-paste hazard) from a key. */
    fun sanitizeKey(rawKey: String): String = rawKey.trim().replace(Regex("\\s"), "")

    /** The provider implied by a known key prefix, or null when unknown. */
    fun detectProviderByPrefix(rawKey: String): ApiProvider? {
        val clean = sanitizeKey(rawKey)
        if (clean.isEmpty()) return null
        return PROVIDERS.firstOrNull { prov -> prov.keyPrefixes.any { clean.startsWith(it) } }
    }

    /**
     * Resolves the effective provider for a key: a recognized prefix wins
     * (auto-detect); otherwise the selector choice [selectedId] is used —
     * this is how prefix-less keys (SambaNova, Z.ai) get routed.
     */
    fun resolveProvider(rawKey: String, selectedId: String): ApiProvider =
        detectProviderByPrefix(rawKey) ?: providerById(selectedId)

    /** Persisted selector choice (written by AppState.setApiProvider). */
    private fun selectedProviderId(): String =
        cachePrefs?.getString("selectedApiProvider", "GEMINI") ?: "GEMINI"

    // ── Local response cache (SharedPreferences, keyed by prompt hash) ─────
    // Successful responses are stored under a hash of provider + key
    // fingerprint + prompt, so repeated queries resolve instantly even
    // while a provider is spiking. The cache lives in the same
    // backup-excluded prefs file as the mode/key (never exported).

    @Volatile
    private var cachePrefs: SharedPreferences? = null

    /** Installs the response cache. Called once from MainActivity.onCreate. */
    fun initCache(context: Context) {
        cachePrefs = try {
            context.applicationContext.getSharedPreferences("rafiq_sba_prefs", Context.MODE_PRIVATE)
        } catch (_: Exception) {
            null
        }
    }

    private fun sha256Hex(input: String): String =
        MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
            .joinToString("") { byte -> "%02x".format(byte.toInt() and 0xFF) }

    internal fun cacheKeyFor(providerId: String, key: String, prompt: String): String {
        val keyFp = sha256Hex(key).substring(0, 12)
        return CACHE_KEY_PREFIX + sha256Hex(providerId + "|" + keyFp + "|" + prompt).substring(0, 40)
    }

    internal fun cacheGet(cacheKey: String): String? {
        val prefs = cachePrefs ?: return null
        val stored = try { prefs.getString(cacheKey, null) } catch (_: Exception) { null } ?: return null
        return stored.substringAfter("\n").ifBlank { null }
    }

    internal fun cachePut(cacheKey: String, text: String) {
        val prefs = cachePrefs ?: return
        if (text.length > CACHE_MAX_CHARS) return
        try {
            // Value format: "<epochMillis>\n<response>" (timestamp drives eviction).
            prefs.edit().putString(cacheKey, System.currentTimeMillis().toString() + "\n" + text).apply()
            val keys = prefs.all.keys.filter { it.startsWith(CACHE_KEY_PREFIX) }
            if (keys.size > CACHE_MAX_ENTRIES) {
                fun stampOf(k: String): Long =
                    prefs.getString(k, "")?.substringBefore("\n")?.toLongOrNull() ?: 0L
                val editor = prefs.edit()
                keys.sortedBy { stampOf(it) }.take(keys.size - CACHE_MAX_ENTRIES).forEach { editor.remove(it) }
                editor.apply()
            }
        } catch (_: Exception) { }
    }

    /**
     * Single AI call routed to the resolved provider ([resolveProvider]):
     * GEMINI uses native generateContent with 404/503/429 recovery; the
     * other seven servers use the shared OpenAI-compatible transport
     * with automatic model fallback. Successful responses are cached
     * locally by prompt hash; pass [useCache] = false to bypass (the
     * key test). Returns the model text on success, or the exact
     * HTTP/API/network error.
     */
    suspend fun generateOutcome(
        apiKey: String,
        prompt: String,
        maxOutputTokens: Int = 2048,
        temperature: Double = 0.45,
        useCache: Boolean = true
    ): GeminiOutcome {
        val cleanKey = sanitizeKey(apiKey)
        if (cleanKey.isEmpty()) return GeminiOutcome(error = MISSING_KEY_ERROR)
        if (prompt.isBlank()) return GeminiOutcome(error = "Empty prompt — nothing to send to the AI provider.")
        val provider = resolveProvider(cleanKey, selectedProviderId())
        val cacheKey = if (useCache) cacheKeyFor(provider.id, cleanKey, prompt) else null
        if (cacheKey != null) cacheGet(cacheKey)?.let { return GeminiOutcome(text = it) }
        val settled = if (provider.id == "GEMINI") {
            attemptGeminiWithRecovery(cleanKey, prompt, maxOutputTokens, temperature)
        } else {
            attemptOpenAiCompatible(provider, cleanKey, prompt, maxOutputTokens, temperature)
        }
        val text = settled.text
        if (text != null && cacheKey != null) cachePut(cacheKey, text)
        return GeminiOutcome(text = settled.text, error = settled.error)
    }

    /** Legacy nullable wrapper kept for simple call sites; prefer [generateOutcome]. */
    suspend fun generate(apiKey: String, prompt: String): String? =
        generateOutcome(apiKey, prompt).text

    /** Generic deep-generation entry point for the smart tools. */
    suspend fun askOutcome(
        apiKey: String,
        prompt: String,
        maxOutputTokens: Int = 3072
    ): GeminiOutcome = generateOutcome(apiKey, prompt, maxOutputTokens = maxOutputTokens, temperature = 0.55)

    /** Quick key check used by the "اختبار المفتاح (Test Key)" button: sends "Say OK". */
    suspend fun testKey(apiKey: String): GeminiOutcome =
        generateOutcome(apiKey, "Say OK", maxOutputTokens = 16, temperature = 0.0, useCache = false)

    private suspend fun attemptModel(
        model: String,
        key: String,
        prompt: String,
        maxOutputTokens: Int,
        temperature: Double
    ): Attempt = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            val body = JSONObject().apply {
                put("contents", JSONArray().put(
                    JSONObject().put("parts", JSONArray().put(JSONObject().put("text", prompt)))
                ))
                put("generationConfig", JSONObject().apply {
                    put("temperature", temperature)
                    put("maxOutputTokens", maxOutputTokens)
                })
            }.toString()
            val url = URL(BASE_URL + model + ":generateContent?key=" + URLEncoder.encode(key, "UTF-8"))
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("User-Agent", USER_AGENT)
                connectTimeout = 15_000
                readTimeout = 60_000
                doOutput = true
            }
            conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            val payload = (if (code in 200..299) conn.inputStream else conn.errorStream)
                ?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
            if (code !in 200..299) {
                return@withContext Attempt(error = httpErrorMessage(code, payload), httpCode = code)
            }
            val root = JSONObject(payload)
            val candidates = root.optJSONArray("candidates")
                ?: return@withContext Attempt(error = "HTTP $code: empty Gemini response.", httpCode = code)
            if (candidates.length() == 0) {
                return@withContext Attempt(error = "HTTP $code: Gemini returned no candidates.", httpCode = code)
            }
            val parts = candidates.optJSONObject(0)
                ?.optJSONObject("content")?.optJSONArray("parts")
                ?: return@withContext Attempt(error = "HTTP $code: Gemini returned no content.", httpCode = code)
            val out = StringBuilder()
            for (i in 0 until parts.length()) {
                out.append(parts.optJSONObject(i)?.optString("text", "") ?: "")
            }
            val text = out.toString().trim()
            if (text.isBlank()) Attempt(error = "HTTP $code: Gemini returned empty text.", httpCode = code)
            else Attempt(text = text, httpCode = code)
        } catch (e: Exception) {
            Attempt(error = "Network error: ${e.message?.ifBlank { e.javaClass.simpleName } ?: e.javaClass.simpleName}")
        } finally {
            try { conn?.disconnect() } catch (_: Exception) { }
        }
    }

    /**
     * Gemini call with spike recovery: 404 falls back to [FALLBACK_MODEL];
     * 503/429 (overload / rate-limit) waits 1s and retries the primary
     * once, then falls back to another available flash model discovered
     * live via [discoverFlashModel] (or [FALLBACK_MODEL]) so the user
     * still gets an answer during Google-side bottlenecks.
     */
    private suspend fun attemptGeminiWithRecovery(
        key: String,
        prompt: String,
        maxOutputTokens: Int,
        temperature: Double
    ): Attempt {
        val first = attemptModel(PRIMARY_MODEL, key, prompt, maxOutputTokens, temperature)
        if (first.text != null) return first
        if (first.httpCode == 404) {
            val retry = attemptModel(FALLBACK_MODEL, key, prompt, maxOutputTokens, temperature)
            return if (retry.text == null && retry.error != null) {
                retry.copy(error = retry.error + " (primary model $PRIMARY_MODEL returned HTTP 404)")
            } else retry
        }
        if (first.httpCode == 503 || first.httpCode == 429) {
            delay(1000)
            val second = attemptModel(PRIMARY_MODEL, key, prompt, maxOutputTokens, temperature)
            if (second.text != null) return second
            if (second.httpCode == 404) {
                val retry = attemptModel(FALLBACK_MODEL, key, prompt, maxOutputTokens, temperature)
                return if (retry.text == null && retry.error != null) {
                    retry.copy(error = retry.error + " (primary model $PRIMARY_MODEL returned HTTP 404)")
                } else retry
            }
            if (second.httpCode == 503 || second.httpCode == 429) {
                val altModel = discoverFlashModel(key) ?: FALLBACK_MODEL
                if (altModel != PRIMARY_MODEL) {
                    val third = attemptModel(altModel, key, prompt, maxOutputTokens, temperature)
                    return if (third.text == null && third.error != null) {
                        third.copy(error = third.error + " (primary model $PRIMARY_MODEL busy: HTTP ${second.httpCode})")
                    } else third
                }
            }
            return second
        }
        return first
    }

    /**
     * Lists the models this key can access and returns the first `flash`
     * model (other than the primary just exhausted) that supports
     * generateContent — a live fallback for provider-side model churn.
     * Returns null on any failure; callers then use [FALLBACK_MODEL].
     */
    private suspend fun discoverFlashModel(key: String): String? = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            val url = URL("https://generativelanguage.googleapis.com/v1beta/models?key=" +
                URLEncoder.encode(key, "UTF-8"))
            conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                setRequestProperty("User-Agent", USER_AGENT)
                connectTimeout = 10_000
                readTimeout = 15_000
            }
            if (conn.responseCode !in 200..299) return@withContext null
            val payload = conn.inputStream?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
            val models = JSONObject(payload).optJSONArray("models") ?: return@withContext null
            for (i in 0 until models.length()) {
                val m = models.optJSONObject(i) ?: continue
                val name = m.optString("name", "").removePrefix("models/")
                if (name.isBlank() || !name.contains("flash", ignoreCase = true)) continue
                if (name == PRIMARY_MODEL) continue
                val methods = m.optJSONArray("supportedGenerationMethods")
                if (methods != null && methods.length() > 0) {
                    var ok = false
                    for (j in 0 until methods.length()) {
                        if (methods.optString(j) == "generateContent") { ok = true; break }
                    }
                    if (!ok) continue
                }
                return@withContext name
            }
            null
        } catch (_: Exception) {
            null
        } finally {
            try { conn?.disconnect() } catch (_: Exception) { }
        }
    }

    /** OpenAI-compatible chat call for any non-Gemini server, with one model fallback. */
    private suspend fun attemptOpenAiCompatible(
        provider: ApiProvider,
        key: String,
        prompt: String,
        maxOutputTokens: Int,
        temperature: Double
    ): Attempt {
        val first = attemptChatCompletions(
            provider.endpoint, provider.primaryModel, key, prompt,
            maxOutputTokens, temperature, provider.name
        )
        if (first.text != null) return first
        val retry = attemptChatCompletions(
            provider.endpoint, provider.fallbackModel, key, prompt,
            maxOutputTokens, temperature, provider.name
        )
        return if (retry.text == null && retry.error != null) {
            retry.copy(error = retry.error + " (primary model ${provider.primaryModel} also failed: HTTP ${first.httpCode})")
        } else retry
    }

    /** One OpenAI-compatible `chat/completions` POST. */
    private suspend fun attemptChatCompletions(
        url: String,
        model: String,
        key: String,
        prompt: String,
        maxOutputTokens: Int,
        temperature: Double,
        providerName: String
    ): Attempt = withContext(Dispatchers.IO) {
        var conn: HttpURLConnection? = null
        try {
            val body = JSONObject().apply {
                put("model", model)
                put("messages", JSONArray().put(JSONObject().apply {
                    put("role", "user")
                    put("content", prompt)
                }))
                put("temperature", temperature)
                put("max_tokens", maxOutputTokens)
            }.toString()
            conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Authorization", "Bearer $key")
                setRequestProperty("User-Agent", USER_AGENT)
                connectTimeout = 15_000
                readTimeout = 60_000
                doOutput = true
            }
            conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
            val code = conn.responseCode
            val payload = (if (code in 200..299) conn.inputStream else conn.errorStream)
                ?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
            if (code !in 200..299) {
                return@withContext Attempt(error = httpErrorMessage(code, payload), httpCode = code)
            }
            val choices = JSONObject(payload).optJSONArray("choices")
                ?: return@withContext Attempt(error = "HTTP $code: empty $providerName response.", httpCode = code)
            val content = choices.optJSONObject(0)?.optJSONObject("message")
                ?.optString("content", "")?.trim().orEmpty()
            if (content.isBlank()) Attempt(error = "HTTP $code: $providerName returned empty text.", httpCode = code)
            else Attempt(text = content, httpCode = code)
        } catch (e: Exception) {
            Attempt(error = "Network error: ${e.message?.ifBlank { e.javaClass.simpleName } ?: e.javaClass.simpleName}")
        } finally {
            try { conn?.disconnect() } catch (_: Exception) { }
        }
    }

    private fun httpErrorMessage(code: Int, payload: String): String {
        val apiMessage = try {
            JSONObject(payload).optJSONObject("error")?.optString("message", "")?.trim().orEmpty()
        } catch (_: Exception) {
            ""
        }
        val detail = apiMessage.ifBlank { payload.trim().replace(Regex("\\s+"), " ").take(300) }
        return if (detail.isBlank()) "HTTP $code" else "HTTP $code: $detail"
    }

    private fun cleanLines(raw: String): List<String> = raw.lineSequence()
        .map { it.trim() }
        .filter { it.isNotEmpty() }
        .toList()

    private fun stripListPrefix(line: String): String =
        line.trim().trimStart('-', '•', '*').trim().replace(Regex("^\\d+[.)]\\s*"), "").trim()

    // ── Floating AI robot: multi-turn chat with screen context ────────────

    suspend fun chatOutcome(
        apiKey: String,
        systemContext: String,
        history: List<Pair<Boolean, String>>,
        question: String
    ): GeminiOutcome {
        val transcript = history.takeLast(12).joinToString("\n") { (mine, text) ->
            if (mine) "User: $text" else "Assistant: $text"
        }
        val prompt = buildString {
            append("You are Rafiq Student SBA, a university advisor for Algerian students ")
            append("(University Djillali Liabes, Sidi Bel Abbes). ")
            append("Current screen / app context:\n").append(systemContext.trim()).append("\n\n")
            if (transcript.isNotBlank()) append("Conversation so far:\n").append(transcript).append("\n\n")
            append("Answer helpfully, concretely and concisely in the same language as the user's question. ")
            append("When the context contains the student's own data (name, modules, thesis, drafts), use it. ")
            append("If you are unsure, say what information is missing instead of inventing facts.\n")
            append("Question: ").append(question.trim())
        }
        val outcome = generateOutcome(apiKey, prompt)
        val text = outcome.text?.take(4000)?.trim()?.ifBlank { null }
        return if (text != null) GeminiOutcome(text = text) else GeminiOutcome(error = outcome.error)
    }

    /** Legacy nullable chat wrapper; prefer [chatOutcome]. */
    suspend fun chat(apiKey: String, systemContext: String, question: String): String? =
        chatOutcome(apiKey, systemContext, emptyList(), question).text

    // ── Academia: lecture converter ────────────────────────────────────────

    suspend fun summarizeOutcome(apiKey: String, text: String): GeminiReply<List<String>> {
        val prompt = "Summarize the following lecture text in exactly 5 short bullet lines, " +
            "one sentence per line, no numbering, same language as the text:\\n\\n" + text.take(12_000)
        val outcome = generateOutcome(apiKey, prompt)
        val raw = outcome.text ?: return GeminiReply(error = outcome.error)
        val lines = cleanLines(raw).map { stripListPrefix(it) }
            .filter { it.length >= 12 }.distinct().take(8)
        return if (lines.isEmpty()) GeminiReply(error = "Gemini returned an unreadable summary format.")
        else GeminiReply(lines)
    }

    suspend fun summarize(apiKey: String, text: String): List<String>? = summarizeOutcome(apiKey, text).value

    suspend fun flashcardsOutcome(apiKey: String, text: String): GeminiReply<List<Pair<String, String>>> {
        val prompt = "Create up to 8 flashcards from this text. " +
            "Reply with one line per card in exactly this format: Q: <question> | A: <answer>\\n\\n" +
            text.take(12_000)
        val outcome = generateOutcome(apiKey, prompt)
        val raw = outcome.text ?: return GeminiReply(error = outcome.error)
        val cards = cleanLines(raw).mapNotNull { line ->
            val clean = stripListPrefix(line)
            if (!clean.startsWith("Q:", ignoreCase = true)) return@mapNotNull null
            val parts = clean.split("|", limit = 2)
            if (parts.size != 2) return@mapNotNull null
            val q = parts[0].trim().removePrefix("Q:").removePrefix("q:").trim()
            val a = parts[1].trim().removePrefix("A:").removePrefix("a:").trim()
            if (q.isBlank() || a.isBlank()) null else Pair(q, a)
        }.take(12)
        return if (cards.isEmpty()) GeminiReply(error = "Gemini returned no usable flashcards.")
        else GeminiReply(cards)
    }

    suspend fun flashcards(apiKey: String, text: String): List<Pair<String, String>>? =
        flashcardsOutcome(apiKey, text).value

    suspend fun generateQcmOutcome(apiKey: String, text: String, n: Int = 5): GeminiReply<List<Qcm>> {
        val prompt = "Create exactly $n multiple-choice questions from this text, each with 4 options, " +
            "the index (0-3) of the correct option, and a one-sentence explanation of the answer. " +
            "Reply with one line per question in exactly this format: " +
            "Q: <question> | <option1>; <option2>; <option3>; <option4> | <correct index 0-3> | <explanation>\\n\\n" +
            text.take(12_000)
        val outcome = generateOutcome(apiKey, prompt)
        val raw = outcome.text ?: return GeminiReply(error = outcome.error)
        val out = cleanLines(raw).mapNotNull { line ->
            val clean = stripListPrefix(line)
            if (!clean.startsWith("Q:", ignoreCase = true)) return@mapNotNull null
            val parts = clean.split("|")
            if (parts.size !in 3..4) return@mapNotNull null
            val q = parts[0].trim().removePrefix("Q:").removePrefix("q:").trim()
            val opts = parts[1].split(";").map { it.trim() }.filter { it.isNotEmpty() }
            val ans = parts[2].trim().trim('.', ')').toIntOrNull() ?: return@mapNotNull null
            val expl = parts.getOrNull(3)?.trim().orEmpty()
            if (q.isBlank() || opts.size != 4 || ans !in 0..3) null else Qcm(q, opts, ans, expl)
        }.take(n)
        return if (out.isEmpty()) GeminiReply(error = "Gemini returned no usable QCM questions.")
        else GeminiReply(out)
    }

    suspend fun generateQcm(apiKey: String, text: String, n: Int = 5): List<Qcm>? =
        generateQcmOutcome(apiKey, text, n).value

    // ── Competence test: specialty exam, Tier 1 مبتدئ / Tier 2 متوسط / Tier 3 متقدم ──

    suspend fun competenceQuestionOutcome(
        apiKey: String,
        specialty: String,
        tier: Int,
        avoidQuestions: List<String> = emptyList()
    ): GeminiReply<AiCompetenceQuestion> {
        val tierLabel = when (tier.coerceIn(1, 3)) {
            1 -> "Tier 1: مبتدئ (Beginner — fundamentals, definitions, basic concepts)"
            2 -> "Tier 2: متوسط (Intermediate — applied analysis, case reasoning, problem solving)"
            else -> "Tier 3: متقدم (Advanced — expert synthesis, edge cases, professional judgment)"
        }
        val avoid = avoidQuestions.takeLast(8).joinToString("\n") { "- $it" }
        val prompt = buildString {
            append("You are an expert examiner. Create ONE competence-test question strictly about this ")
            append("specialty / major / target job role: \"").append(specialty.trim()).append("\"\n")
            append("Difficulty: ").append(tierLabel).append(".\n")
            append("The question must be specific to that specialty — never generic exam trivia. ")
            append("Provide exactly 4 plausible options, the 0-based index of the correct option, ")
            append("and a clear 1-2 sentence explanation of why that option is correct. ")
            append("Write question, options and explanation in the same language as the specialty text ")
            append("(Arabic if the specialty is Arabic).\n")
            if (avoid.isNotBlank()) append("Do NOT repeat or rephrase these previous questions:\n").append(avoid).append("\n")
            append("Reply with ONLY one JSON object, no markdown, in exactly this format:\n")
            append("{\"question\":\"...\",\"options\":[\"...\",\"...\",\"...\",\"...\"],\"answer\":0,\"explanation\":\"...\"}")
        }
        val outcome = generateOutcome(apiKey, prompt, maxOutputTokens = 1024, temperature = 0.7)
        val raw = outcome.text ?: return GeminiReply(error = outcome.error)
        val start = raw.indexOf('{'); val end = raw.lastIndexOf('}')
        if (start < 0 || end <= start) return GeminiReply(error = "Gemini returned an unreadable question format.")
        return try {
            val o = JSONObject(raw.substring(start, end + 1))
            val q = o.optString("question", "").trim()
            val optsArr = o.optJSONArray("options") ?: JSONArray()
            val opts = (0 until optsArr.length()).map { optsArr.optString(it).trim() }.filter { it.isNotEmpty() }
            val ans = o.optInt("answer", -1)
            val expl = o.optString("explanation", "").trim()
            if (q.isBlank() || opts.size != 4 || ans !in 0..3) {
                GeminiReply(error = "Gemini returned an incomplete question (4 options and a valid answer are required).")
            } else GeminiReply(AiCompetenceQuestion(q, opts, ans, expl))
        } catch (_: Exception) {
            GeminiReply(error = "Gemini returned an unreadable question format.")
        }
    }

    // ── Marketplace: AI polish for Micro-Gig / Gear / summary listings ─────

    suspend fun suggestListingOutcome(
        apiKey: String,
        kind: String,
        title: String,
        description: String,
        currentPrice: String
    ): GeminiReply<ListingSuggestion> {
        val prompt = buildString {
            append("You are helping a university student in Sidi Bel Abbes, Algeria polish a marketplace listing.\n")
            append("Listing type: ").append(kind).append("\n")
            append("Current title: ").append(title.ifBlank { "(empty)" }).append("\n")
            append("Current description: ").append(description.ifBlank { "(empty)" }).append("\n")
            append("Current price (optional): ").append(currentPrice.ifBlank { "(none)" }).append(" DZD\n")
            append("Polish the title (short, attractive, in the same language as the input), ")
            append("improve the description (2-4 honest selling sentences, same language), and suggest a fair ")
            append("student price in Algerian dinars (DZD, integer, realistic for a campus micro-gig / used gear item).\n")
            append("Reply with exactly these three lines, nothing else:\n")
            append("TITLE: <polished title>\nDESCRIPTION: <polished description>\nPRICE: <just the number in DZD>")
        }
        val outcome = generateOutcome(apiKey, prompt, maxOutputTokens = 768)
        val raw = outcome.text ?: return GeminiReply(error = outcome.error)
        var newTitle = ""; var newDesc = ""; var price = 0
        for (line in cleanLines(raw)) {
            when {
                line.startsWith("TITLE:", ignoreCase = true) -> newTitle = line.removePrefix("TITLE:").trim()
                line.startsWith("DESCRIPTION:", ignoreCase = true) -> newDesc = line.removePrefix("DESCRIPTION:").trim()
                line.startsWith("PRICE:", ignoreCase = true) ->
                    price = line.removePrefix("PRICE:").filter { it.isDigit() }.toIntOrNull() ?: 0
            }
        }
        if (newTitle.isBlank() && newDesc.isBlank()) {
            return GeminiReply(error = "Gemini returned no usable listing suggestion.")
        }
        return GeminiReply(ListingSuggestion(newTitle, newDesc, price))
    }

    // ── INAPI / ONDA patent draft ──────────────────────────────────────────

    suspend fun patentDraftOutcome(
        apiKey: String,
        title: String,
        field: String,
        problem: String,
        innovation: String,
        description: String
    ): GeminiReply<PatentDraft> {
        val prompt = buildString {
            append("You are a patent attorney drafting a formal Algerian INAPI invention patent for a university student.\n")
            append("Title: ").append(title.ifBlank { "(invent one from the fields below)" }).append("\n")
            append("Technical field: ").append(field).append("\n")
            append("Technical problem: ").append(problem).append("\n")
            append("Innovation: ").append(innovation).append("\n")
            append("Technical description: ").append(description).append("\n")
            append("Write a complete formal draft in the same language as these inputs: title, technical field, ")
            append("background (the problem and limits of prior solutions), a precise technical description, and ")
            append("patent claims: exactly 1 independent claim (\"Independent claim: ...\") followed by 4-6 dependent ")
            append("claims (\"Dependent claim: ...\"), legally structured and technically consistent.\n")
            append("Reply with ONLY one JSON object, no markdown, in exactly this format:\n")
            append("{\"title\":\"...\",\"field\":\"...\",\"problem\":\"...\",\"innovation\":\"...\",\"description\":\"...\",\"claims\":[\"...\",\"...\"]}")
        }
        val outcome = generateOutcome(apiKey, prompt, maxOutputTokens = 3072, temperature = 0.35)
        val raw = outcome.text ?: return GeminiReply(error = outcome.error)
        val start = raw.indexOf('{'); val end = raw.lastIndexOf('}')
        if (start < 0 || end <= start) return GeminiReply(error = "Gemini returned an unreadable patent draft format.")
        return try {
            val o = JSONObject(raw.substring(start, end + 1))
            val claimsArr = o.optJSONArray("claims") ?: JSONArray()
            val claims = (0 until claimsArr.length()).map { claimsArr.optString(it).trim() }.filter { it.isNotEmpty() }
            val draft = PatentDraft(
                title = o.optString("title", title).trim(),
                field = o.optString("field", field).trim(),
                problem = o.optString("problem", problem).trim(),
                innovation = o.optString("innovation", innovation).trim(),
                description = o.optString("description", description).trim(),
                claims = claims
            )
            if (draft.title.isBlank() && draft.claims.isEmpty()) {
                GeminiReply(error = "Gemini returned an incomplete patent draft (title/claims missing).")
            } else GeminiReply(draft)
        } catch (_: Exception) {
            GeminiReply(error = "Gemini returned an unreadable patent draft format.")
        }
    }

    // ── Thesis 1275: problem statement, hypotheses & BMC assistance ────────

    suspend fun thesisAssistOutcome(
        apiKey: String,
        title: String,
        problem: String,
        hypotheses: List<String>,
        bmc: Map<String, String>
    ): GeminiReply<ThesisAssist> {
        val blockKeys = UdlDataset.bmcBlocks.map { it.first }
        val prompt = buildString {
            append("You are a thesis supervisor helping with a university thesis under Algerian Ministerial Decree 1275 (startup creation).\n")
            append("Thesis title: ").append(title.ifBlank { "(none yet)" }).append("\n")
            append("Current problem statement: ").append(problem.ifBlank { "(none yet)" }).append("\n")
            append("Current hypotheses: ").append(hypotheses.joinToString(" | ").ifBlank { "(none yet)" }).append("\n")
            append("Current Business Model Canvas:\n")
            blockKeys.forEach { k -> append("- ").append(k).append(": ").append(bmc[k].orEmpty()).append("\n") }
            append("Improve/formulate: (1) a sharp problem statement, (2) 3 testable research hypotheses aligned with the problem, ")
            append("(3) the BMC blocks above, filled realistically for a student startup in Algeria.\n")
            append("Write in the same language as the title/problem. Reply with ONLY one JSON object, no markdown:\n")
            append("{\"problem\":\"...\",\"hypotheses\":[\"...\",\"...\",\"...\"],\"bmc\":{\"<block key>\":\"...\", ...}}")
        }
        val outcome = generateOutcome(apiKey, prompt, maxOutputTokens = 3072, temperature = 0.5)
        val raw = outcome.text ?: return GeminiReply(error = outcome.error)
        val start = raw.indexOf('{'); val end = raw.lastIndexOf('}')
        if (start < 0 || end <= start) return GeminiReply(error = "Gemini returned an unreadable thesis-help format.")
        return try {
            val o = JSONObject(raw.substring(start, end + 1))
            val hypArr = o.optJSONArray("hypotheses") ?: JSONArray()
            val hyps = (0 until hypArr.length()).map { hypArr.optString(it).trim() }.filter { it.isNotEmpty() }
            val bmcObj = o.optJSONObject("bmc") ?: JSONObject()
            val bmcMap = HashMap<String, String>()
            blockKeys.forEach { k ->
                val v = bmcObj.optString(k, "").trim()
                if (v.isNotBlank()) bmcMap[k] = v
            }
            val assist = ThesisAssist(
                problem = o.optString("problem", problem).trim(),
                hypotheses = hyps.ifEmpty { hypotheses },
                bmc = bmcMap
            )
            if (assist.problem.isBlank() && assist.hypotheses.isEmpty() && assist.bmc.isEmpty()) {
                GeminiReply(error = "Gemini returned an empty thesis assistance.")
            } else GeminiReply(assist)
        } catch (_: Exception) {
            GeminiReply(error = "Gemini returned an unreadable thesis-help format.")
        }
    }

    // ── Presenter (مُعرِض): rich multi-slide decks + per-slide enrichment ──

    private const val SLIDE_JSON_GUIDE =
        "Reply with ONLY a JSON array, no markdown. Each slide object has exactly these fields: " +
            "{\"title\":\"...\",\"bullets\":[\"...\"],\"notes\":[\"...\"],\"tableHeaders\":[\"...\"]," +
            "\"tableRows\":[[\"...\",\"...\"]],\"labels\":[\"...\"],\"values\":[0.0],\"layoutType\":\"focus\"}. " +
            "Use tableHeaders/tableRows for comparison or data slides, labels/values for chart slides, " +
            "notes for speaker notes, and layoutType one of focus|bullets|table|chart|cards."

    private fun parseSlideObject(o: JSONObject, base: Slide): Slide {
        fun strings(key: String): List<String> {
            val arr = o.optJSONArray(key) ?: return emptyList()
            return (0 until arr.length()).map { arr.optString(it).trim() }.filter { it.isNotEmpty() }
        }
        val valuesArr = o.optJSONArray("values")
        val values = if (valuesArr == null) emptyList()
            else (0 until valuesArr.length()).map { valuesArr.optDouble(it, 0.0) }
        val rowsArr = o.optJSONArray("tableRows")
        val rows = if (rowsArr == null) emptyList() else (0 until rowsArr.length()).mapNotNull { i ->
            val r = rowsArr.optJSONArray(i) ?: return@mapNotNull null
            (0 until r.length()).map { r.optString(it).trim() }
        }
        val layout = o.optString("layoutType", "").trim()
            .takeIf { it in setOf("focus", "bullets", "table", "chart", "cards") } ?: base.layoutType
        return base.copy(
            title = o.optString("title", base.title).trim().ifBlank { base.title },
            bullets = strings("bullets").ifEmpty { base.bullets },
            notes = strings("notes").ifEmpty { base.notes },
            tableHeaders = strings("tableHeaders").ifEmpty { base.tableHeaders },
            tableRows = rows.ifEmpty { base.tableRows },
            labels = strings("labels").ifEmpty { base.labels },
            values = values.ifEmpty { base.values },
            layoutType = layout
        )
    }

    /**
     * Mu'ridh (Expose): generate a complete rich deck (cover + bullet/table/chart
     * slides with speaker notes) from a topic or pasted text.
     */
    suspend fun slidesOutcome(
        apiKey: String,
        presentationTitle: String,
        text: String
    ): GeminiReply<List<Slide>> {
        val prompt = "You are a presentation maker. Presentation title: \"$presentationTitle\". " +
            "Turn the following text — or, if it is just a topic/title, invent suitable academic content for it — " +
            "into 5-10 slides in the same language as the text. The first slide is the cover. " +
            SLIDE_JSON_GUIDE + "\\n\\n" + text.take(12_000)
        val outcome = generateOutcome(apiKey, prompt, maxOutputTokens = 4096)
        val raw = outcome.text ?: return GeminiReply(error = outcome.error)
        val start = raw.indexOf('['); val end = raw.lastIndexOf(']')
        if (start < 0 || end <= start) return GeminiReply(error = "Gemini returned an unreadable slides format.")
        return try {
            val arr = JSONArray(raw.substring(start, end + 1))
            val out = ArrayList<Slide>()
            for (i in 0 until arr.length()) {
                val item = arr.optJSONObject(i) ?: continue
                val base = Slide(
                    style = if (i == 0) 0 else 1,
                    title = presentationTitle,
                    bullets = emptyList(),
                    labels = emptyList(),
                    values = emptyList()
                )
                val slide = parseSlideObject(item, base)
                if (slide.title.isBlank() && slide.bullets.isEmpty() && slide.tableRows.isEmpty()) continue
                out.add(slide)
            }
            if (out.isEmpty()) GeminiReply(error = "Gemini returned an empty deck.") else GeminiReply(out)
        } catch (_: Exception) {
            GeminiReply(error = "Gemini returned an unreadable slides format.")
        }
    }

    suspend fun slidesFromText(apiKey: String, presentationTitle: String, text: String): List<Slide>? =
        slidesOutcome(apiKey, presentationTitle, text).value

    /** Slide Editor "إثراء بالذكاء الاصطناعي": improve/generate the active slide only. */
    suspend fun enrichSlideOutcome(
        apiKey: String,
        deckTitle: String,
        slide: Slide
    ): GeminiReply<Slide> {
        val current = JSONObject().apply {
            put("title", slide.title)
            put("bullets", JSONArray(slide.bullets))
            put("notes", JSONArray(slide.notes))
            put("tableHeaders", JSONArray(slide.tableHeaders))
            put("tableRows", JSONArray(slide.tableRows.map { JSONArray(it) }))
            put("labels", JSONArray(slide.labels))
            put("values", JSONArray(slide.values))
            put("layoutType", slide.layoutType)
        }.toString()
        val prompt = "You are improving one slide of the presentation \"$deckTitle\". " +
            "Current slide JSON: $current\n" +
            "Improve its title and bullets (sharper, complete, academic), add speaker notes, and when the " +
            "content suits it, fill a structured table (tableHeaders/tableRows) or chart data (labels/values). " +
            "Keep the same language as the current slide. " +
            "Reply with ONLY one JSON object (same slide fields, no array): " +
            "{\"title\":\"...\",\"bullets\":[\"...\"],\"notes\":[\"...\"],\"tableHeaders\":[\"...\"]," +
            "\"tableRows\":[[\"...\",\"...\"]],\"labels\":[\"...\"],\"values\":[0.0],\"layoutType\":\"focus\"}"
        val outcome = generateOutcome(apiKey, prompt, maxOutputTokens = 2048, temperature = 0.5)
        val raw = outcome.text ?: return GeminiReply(error = outcome.error)
        val start = raw.indexOf('{'); val end = raw.lastIndexOf('}')
        if (start < 0 || end <= start) return GeminiReply(error = "Gemini returned an unreadable slide format.")
        return try {
            GeminiReply(parseSlideObject(JSONObject(raw.substring(start, end + 1)), slide))
        } catch (_: Exception) {
            GeminiReply(error = "Gemini returned an unreadable slide format.")
        }
    }
}
