package com.udl.rafiqstudent.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URI
import java.net.URL

/**
 * Minimal, dependency-free client for the Google Gemini API (REST).
 *
 * Uses only [java.net.HttpURLConnection] + org.json (both ship with Android),
 * so no third-party HTTP/SDK dependencies are required. The API key is sent in
 * the `x-goog-api-key` header — never in the URL — and is never logged.
 *
 * Network I/O happens on [Dispatchers.IO] so the UI thread never blocks.
 */

/** One message of the conversation, roles as defined by the Gemini API. */
data class GeminiMessage(val role: String, val text: String) {
    init { require(role == "user" || role == "model") { "role must be 'user' or 'model'" } }
}

sealed class GeminiResult {
    data class Success(val text: String) : GeminiResult()
    data class Error(val kind: Kind, val message: String) : GeminiResult() {
        enum class Kind {
            /** No API key was provided (build-time or user-entered). */
            NO_KEY,
            /** Device offline / connection failed / timed out. */
            OFFLINE,
            /** Key rejected (401/403) or request rejected as invalid (400). */
            BAD_KEY,
            /** Quota/rate limit exceeded (429). */
            QUOTA,
            /** Model unavailable for this key (404 on every candidate). */
            MODEL_UNAVAILABLE,
            /** Any other non-success status from the API. */
            SERVER,
            /** Successful response but no usable text (blocked / empty). */
            EMPTY,
            /** Response could not be parsed. */
            PARSE
        }
    }
}

object GeminiClient {

    // A short list of candidate models, most recent first. The client tries
    // each in order and moves to the next one only when the API reports that
    // the model is unavailable (404 or a "model …" style error body).
    private val CANDIDATE_MODELS = listOf(
        "gemini-2.5-flash",
        "gemini-2.0-flash",
        "gemini-1.5-flash"
    )

    private const val ENDPOINT = "https://generativelanguage.googleapis.com/v1beta/models"
    private const val CONNECT_TIMEOUT_MS = 20_000
    private const val READ_TIMEOUT_MS = 60_000

    /**
     * Sends [history] (user+model turns) to Gemini and returns the assistant's
     * reply. Never throws — all failure modes are mapped to a
     * [GeminiResult.Error] so the UI can show a friendly trilingual notice.
     *
     * @param apiKey Gemini API key; blank → [GeminiResult.Error] with kind NO_KEY.
     * @param systemInstruction e.g. language/persona instructions for the model.
     * @param history full conversation so far, oldest first. Last message may be blank (skipped).
     * @param temperature sampling temperature (0..2).
     */
    suspend fun send(
        apiKey: String,
        systemInstruction: String,
        history: List<GeminiMessage>,
        temperature: Float = 0.7f
    ): GeminiResult = withContext(Dispatchers.IO) {
        val key = apiKey.trim()
        if (key.isEmpty()) {
            return@withContext GeminiResult.Error(GeminiResult.Error.Kind.NO_KEY, "API key missing")
        }
        val messages = history.filter { it.text.isNotBlank() }
        if (messages.isEmpty()) {
            return@withContext GeminiResult.Error(GeminiResult.Error.Kind.EMPTY, "Empty message history")
        }

        var lastError: GeminiResult.Error? = null
        for (model in CANDIDATE_MODELS) {
            try {
                val outcome = callOnce(model, key, systemInstruction, messages, temperature)
                when (outcome) {
                    is CallOutcome.ModelMissing -> { lastError = outcome.error; continue }
                    is CallOutcome.Result -> return@withContext outcome.result
                }
            } catch (e: IOException) {
                return@withContext GeminiResult.Error(
                    GeminiResult.Error.Kind.OFFLINE,
                    "No connection: ${e.message ?: e.javaClass.simpleName}"
                )
            } catch (e: Exception) {
                return@withContext GeminiResult.Error(
                    GeminiResult.Error.Kind.OFFLINE,
                    "Network error: ${e.message ?: e.javaClass.simpleName}"
                )
            }
        }
        lastError ?: GeminiResult.Error(
            GeminiResult.Error.Kind.MODEL_UNAVAILABLE,
            "All candidate Gemini models are unavailable"
        )
    }

    private sealed class CallOutcome {
        data class Result(val result: GeminiResult) : CallOutcome()
        data class ModelMissing(val error: GeminiResult.Error) : CallOutcome()
    }

    private fun callOnce(
        model: String,
        apiKey: String,
        systemInstruction: String,
        messages: List<GeminiMessage>,
        temperature: Float
    ): CallOutcome {
        val url = URI("$ENDPOINT/$model:generateContent").toURL()
        val body = buildRequestBody(messages, systemInstruction, temperature).toString()

        val conn = (url.openConnection() as HttpURLConnection).apply {
            requestMethod = "POST"
            connectTimeout = CONNECT_TIMEOUT_MS
            readTimeout = READ_TIMEOUT_MS
            setRequestProperty("Content-Type", "application/json; charset=utf-8")
            setRequestProperty("Accept", "application/json")
            setRequestProperty("x-goog-api-key", apiKey)
            doOutput = true
        }

        conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }

        val code = conn.responseCode
        val raw = (if (code in 200..299) conn.inputStream else conn.errorStream)
            ?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""

        if (code in 200..299) {
            return parseSuccess(raw)
        }

        // Model unavailable on this key/account — signal the caller to try the next candidate.
        if (isModelMissing(code, raw)) {
            return CallOutcome.ModelMissing(
                GeminiResult.Error(GeminiResult.Error.Kind.MODEL_UNAVAILABLE, "Model '$model' unavailable")
            )
        }

        val apiMessage = extractApiMessage(raw) ?: "HTTP $code"
        val kind = when (code) {
            400, 401, 403 -> GeminiResult.Error.Kind.BAD_KEY
            429 -> GeminiResult.Error.Kind.QUOTA
            else -> GeminiResult.Error.Kind.SERVER
        }
        return CallOutcome.Result(GeminiResult.Error(kind, apiMessage))
    }

    private fun buildRequestBody(
        messages: List<GeminiMessage>,
        systemInstruction: String,
        temperature: Float
    ): JSONObject {
        val contents = JSONArray().apply {
            for (m in messages) {
                put(
                    JSONObject().apply {
                        put("role", m.role)
                        put("parts", JSONArray().put(JSONObject().put("text", m.text)))
                    }
                )
            }
        }
        val body = JSONObject().apply {
            put("contents", contents)
            put(
                "generationConfig", JSONObject().apply {
                    put("temperature", temperature.toDouble())
                    put("maxOutputTokens", 8192)
                }
            )
        }
        if (systemInstruction.isNotBlank()) {
            body.put(
                "systemInstruction", JSONObject().apply {
                    put("parts", JSONArray().put(JSONObject().put("text", systemInstruction)))
                }
            )
        }
        return body
    }

    private fun parseSuccess(raw: String): CallOutcome = try {
        val root = JSONObject(raw)
        val candidates = root.optJSONArray("candidates")
        if (candidates == null || candidates.length() == 0) {
            return CallOutcome.Result(
                GeminiResult.Error(
                    GeminiResult.Error.Kind.EMPTY,
                    root.optJSONObject("promptFeedback")?.optString("blockReason")
                        ?.let { "Blocked: $it" } ?: "No candidates returned"
                )
            )
        }
        val parts = candidates.getJSONObject(0)
            .optJSONObject("content")?.optJSONArray("parts")
        val text = if (parts != null) {
            buildString {
                for (i in 0 until parts.length()) {
                    val t = parts.getJSONObject(i).optString("text")
                    if (t.isNotBlank()) append(t)
                }
            }.trim()
        } else ""
        if (text.isEmpty()) {
            return CallOutcome.Result(
                GeminiResult.Error(
                    GeminiResult.Error.Kind.EMPTY,
                    "Empty response from model"
                )
            )
        }
        CallOutcome.Result(GeminiResult.Success(text))
    } catch (e: Exception) {
        CallOutcome.Result(
            GeminiResult.Error(
                GeminiResult.Error.Kind.PARSE,
                "Could not parse response: ${e.message ?: e.javaClass.simpleName}"
            )
        )
    }

    private fun isModelMissing(code: Int, raw: String): Boolean {
        if (code == 404) return true
        if (code == 400) {
            val lower = raw.lowercase()
            return "model" in lower && ("not found" in lower || "unavailable" in lower || "not_supported" in lower)
        }
        return false
    }

    private fun extractApiMessage(raw: String): String? = try {
        val root = JSONObject(raw)
        val err = root.optJSONObject("error")
        val msg = if (err != null) err.optString("message") else ""
        val code = if (err != null) err.optString("code") else ""
        when {
            msg.isNotBlank() -> msg
            code.isNotBlank() -> code
            raw.isNotBlank() -> raw.take(300)
            else -> null
        }
    } catch (e: Exception) {
        if (raw.isNotBlank()) raw.take(300) else null
    }
}
