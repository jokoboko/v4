package com.udl.rafiqstudent.domain

import com.udl.rafiqstudent.data.Slide
import com.udl.rafiqstudent.data.UdlDataset
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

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
 * Central Gemini client — the app's only networking code.
 *
 * Uses [HttpURLConnection] on [Dispatchers.IO] (zero extra Gradle dependencies).
 * The API key is the *user's own* key, read from private SharedPreferences via
 * `AppState.userGeminiApiKey` at the call sites, inserted into the
 * `generativelanguage.googleapis.com/v1beta/models/<model>:generateContent?key=`
 * URL, and never hardcoded, backed up, or exported. If the primary model
 * (`gemini-3.8-flash`) answers HTTP 404, the call is retried once on
 * `gemini-3.5-flash-lite`.
 */
object GeminiClient {

    private const val BASE_URL = "https://generativelanguage.googleapis.com/v1beta/models/"
    private const val PRIMARY_MODEL = "gemini-3.8-flash"
    private const val FALLBACK_MODEL = "gemini-3.5-flash-lite"

    const val MISSING_KEY_ERROR =
        "Missing Gemini API key — paste your personal key in the mode settings (top-bar cloud icon)."

    private data class Attempt(val text: String? = null, val error: String? = null, val httpCode: Int = 0)

    /**
     * Single generateContent call with 404 fallback to gemini-3.5-flash-lite.
     * Returns the model text on success, or the exact HTTP/API/network error.
     */
    suspend fun generateOutcome(
        apiKey: String,
        prompt: String,
        maxOutputTokens: Int = 2048,
        temperature: Double = 0.45
    ): GeminiOutcome {
        val key = apiKey.trim()
        if (key.isEmpty()) return GeminiOutcome(error = MISSING_KEY_ERROR)
        if (prompt.isBlank()) return GeminiOutcome(error = "Empty prompt — nothing to send to Gemini.")
        val first = attemptModel(PRIMARY_MODEL, key, prompt, maxOutputTokens, temperature)
        val settled = if (first.httpCode == 404) {
            val retry = attemptModel(FALLBACK_MODEL, key, prompt, maxOutputTokens, temperature)
            if (retry.text == null && retry.error != null) {
                retry.copy(error = retry.error + " (primary model gemini-3.8-flash returned HTTP 404)")
            } else retry
        } else first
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
        generateOutcome(apiKey, "Say OK", maxOutputTokens = 16, temperature = 0.0)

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
