package com.udl.rafiqstudent.domain

import com.udl.rafiqstudent.data.Slide
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

/**
 * Optional per-user Gemini integration (Smart Online mode).
 *
 * The API key is the *user's own* key, entered on-device (first-launch gate /
 * top-bar mode sheet) and stored only in private SharedPreferences — it is
 * never hardcoded, never put in the backed-up [com.udl.rafiqstudent.data.AppData]
 * JSON, and is sent here only as the `x-goog-api-key` header.
 *
 * Every function returns `null` on any failure (blank key, offline, non-200,
 * malformed response). Callers must fall back to the built-in deterministic
 * offline engines ([TextTools], [Advisor], `branchReply`) so the app never
 * crashes or blocks in Offline mode.
 */
object GeminiClient {

    private const val ENDPOINT =
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent"

    /**
     * Single generateContent call. Returns the model's text, or null on any
     * error (wrong/offline network, invalid key, quota, bad JSON).
     */
    suspend fun generate(apiKey: String, prompt: String): String? {
        val key = apiKey.trim()
        if (key.isEmpty() || prompt.isBlank()) return null
        return withContext(Dispatchers.IO) {
            var conn: HttpURLConnection? = null
            try {
                val body = JSONObject().apply {
                    put("contents", JSONArray().put(
                        JSONObject().put("parts", JSONArray().put(JSONObject().put("text", prompt)))
                    ))
                    put("generationConfig", JSONObject().apply {
                        put("temperature", 0.4)
                        put("maxOutputTokens", 2048)
                    })
                }.toString()
                conn = (URL(ENDPOINT).openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    setRequestProperty("Content-Type", "application/json")
                    setRequestProperty("x-goog-api-key", key)
                    connectTimeout = 15_000
                    readTimeout = 30_000
                    doOutput = true
                }
                conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
                val code = conn.responseCode
                val text = (if (code in 200..299) conn.inputStream else conn.errorStream)
                    ?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: return@withContext null
                if (code !in 200..299) return@withContext null
                val root = JSONObject(text)
                val candidates = root.optJSONArray("candidates") ?: return@withContext null
                if (candidates.length() == 0) return@withContext null
                val parts = candidates.optJSONObject(0)
                    ?.optJSONObject("content")?.optJSONArray("parts") ?: return@withContext null
                val out = StringBuilder()
                for (i in 0 until parts.length()) {
                    out.append(parts.optJSONObject(i)?.optString("text", "") ?: "")
                }
                out.toString().trim().ifBlank { null }
            } catch (e: Exception) {
                null
            } finally {
                try { conn?.disconnect() } catch (_: Exception) { }
            }
        }
    }

    /** Floating AI robot: free-form answer in the UI language, or null -> offline advisor. */
    suspend fun chat(apiKey: String, systemContext: String, question: String): String? {
        val prompt = buildString {
            append("You are Rafiq Student SBA, a university advisor for Algerian students ")
            append("(University Djillali Liabes, Sidi Bel Abbes). ")
            append(systemContext).append("\n")
            append("Answer helpfully and concisely in the same language as the question.\n")
            append("Question: ").append(question.trim())
        }
        return generate(apiKey, prompt)?.take(4000)?.trim()?.ifBlank { null }
    }

    /** Academia: focused summary, one bullet per line, or null -> [TextTools.summarize]. */
    suspend fun summarize(apiKey: String, text: String): List<String>? {
        val prompt = "Summarize the following lecture text in exactly 5 short bullet lines, " +
            "one sentence per line, no numbering, same language as the text:\n\n" + text.take(12_000)
        val raw = generate(apiKey, prompt) ?: return null
        val lines = raw.lineSequence()
            .map { it.trim().trimStart('-', '•', '*').trim() }
            .map { it.replace(Regex("^\\d+[.)]\\s*"), "") }
            .filter { it.length >= 12 }
            .distinct()
            .take(8)
            .toList()
        return lines.ifEmpty { null }
    }

    /**
     * Academia: flashcards as `Q: question | A: answer` lines,
     * or null -> offline flashcards.
     */
    suspend fun flashcards(apiKey: String, text: String): List<Pair<String, String>>? {
        val prompt = "Create up to 8 flashcards from this text. " +
            "Reply with one line per card in exactly this format: Q: <question> | A: <answer>\n\n" +
            text.take(12_000)
        val raw = generate(apiKey, prompt) ?: return null
        val cards = raw.lineSequence().mapNotNull { line ->
            val clean = line.trim().trimStart('-', '•').trim()
            if (!clean.startsWith("Q:", ignoreCase = true)) return@mapNotNull null
            val parts = clean.split("|", limit = 2)
            if (parts.size != 2) return@mapNotNull null
            val q = parts[0].trim().removePrefix("Q:").removePrefix("q:").trim()
            val a = parts[1].trim().removePrefix("A:").removePrefix("a:").trim()
            if (q.isBlank() || a.isBlank()) null else Pair(q, a)
        }.take(12).toList()
        return cards.ifEmpty { null }
    }

    /**
     * Academia: 5 MCQs as `Q: question | opt1; opt2; opt3; opt4 | answerIndex0to3` lines,
     * or null -> [TextTools.generateQcm].
     */
    suspend fun generateQcm(apiKey: String, text: String, n: Int = 5): List<Qcm>? {
        val prompt = "Create exactly $n multiple-choice questions from this text. " +
            "Reply with one line per question in exactly this format: " +
            "Q: <question> | <option1>; <option2>; <option3>; <option4> | <correct index 0-3>\n\n" +
            text.take(12_000)
        val raw = generate(apiKey, prompt) ?: return null
        val out = raw.lineSequence().mapNotNull { line ->
            val clean = line.trim().trimStart('-', '•').trim()
            if (!clean.startsWith("Q:", ignoreCase = true)) return@mapNotNull null
            val parts = clean.split("|")
            if (parts.size != 3) return@mapNotNull null
            val q = parts[0].trim().removePrefix("Q:").removePrefix("q:").trim()
            val opts = parts[1].split(";").map { it.trim() }.filter { it.isNotEmpty() }
            val ans = parts[2].trim().trim('.', ')').toIntOrNull() ?: return@mapNotNull null
            if (q.isBlank() || opts.size != 4 || ans !in 0..3) null else Qcm(q, opts, ans)
        }.take(n).toList()
        return out.ifEmpty { null }
    }

    /**
     * Mu'ridh (Expose): auto-generate slides from raw text as a JSON array of
     * `{"title": "...", "bullets": ["...", ...]}` objects,
     * or null -> [TextTools.buildSlides].
     */
    suspend fun slidesFromText(apiKey: String, presentationTitle: String, text: String): List<Slide>? {
        val prompt = "You are a presentation maker. Presentation title: \"$presentationTitle\". " +
            "Turn the text into 4-10 slides in the same language as the text. " +
            "Reply with ONLY a JSON array, no markdown, in exactly this format: " +
            "[{\"title\":\"...\",\"bullets\":[\"...\",\"...\"]}, ...]\n\n" + text.take(12_000)
        val raw = generate(apiKey, prompt) ?: return null
        val start = raw.indexOf('[')
        val end = raw.lastIndexOf(']')
        if (start < 0 || end <= start) return null
        return try {
            val arr = JSONArray(raw.substring(start, end + 1))
            val out = ArrayList<Slide>()
            for (i in 0 until arr.length()) {
                val o = arr.optJSONObject(i) ?: continue
                val title = o.optString("title", "").trim()
                val bulletsArr = o.optJSONArray("bullets")
                val bullets = if (bulletsArr == null) emptyList()
                    else (0 until bulletsArr.length()).map { bulletsArr.optString(it).trim() }
                        .filter { it.isNotEmpty() }.take(6)
                if (title.isBlank() && bullets.isEmpty()) continue
                out.add(
                    Slide(
                        style = 0,
                        title = title.ifBlank { presentationTitle },
                        bullets = bullets,
                        labels = emptyList(),
                        values = emptyList()
                    )
                )
            }
            out.ifEmpty { null }
        } catch (e: Exception) {
            null
        }
    }
}
