package com.udl.rafiqstudent.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.udl.rafiqstudent.BuildConfig
import com.udl.rafiqstudent.data.AppData
import com.udl.rafiqstudent.data.AppLang
import com.udl.rafiqstudent.data.AppState
import com.udl.rafiqstudent.data.GeminiClient
import com.udl.rafiqstudent.data.GeminiMessage
import com.udl.rafiqstudent.data.GeminiResult
import com.udl.rafiqstudent.data.NetworkStatus
import com.udl.rafiqstudent.ui.theme.AField
import com.udl.rafiqstudent.ui.theme.Dim
import com.udl.rafiqstudent.ui.theme.GlassCard
import com.udl.rafiqstudent.ui.theme.LocalAurora
import com.udl.rafiqstudent.ui.theme.LocalLang
import com.udl.rafiqstudent.ui.theme.Txt
import com.udl.rafiqstudent.ui.theme.t
import kotlinx.coroutines.launch

// ─────────────────────────────────────────────────────────────
//  Models
// ─────────────────────────────────────────────────────────────

private data class ChatMsg(
    val role: String,          // "user" | "model"
    val text: String,
    /** True for notice bubbles (not part of the Gemini history). */
    val notice: Boolean = false
)

private data class QuickAction(val label: String, val prompt: String)

private data class Notices(
    val offlineNoInternet: String,
    val noKey: String,
    val connectionFailed: String,
    val badKey: String,
    val quota: String,
    val modelUnavailable: String,
    val server: String,
    val emptyParse: String
)

// ─────────────────────────────────────────────────────────────
//  Builders
// ─────────────────────────────────────────────────────────────

@Composable
private fun systemInstructionFor(lang: AppLang, d: AppData): String {
    val profile = buildString {
        if (d.studentName.isNotBlank()) append("Name: ${d.studentName}; ")
        if (d.faculty.isNotBlank()) append("Faculty: ${d.faculty}; ")
        if (d.specialty.isNotBlank()) append("Specialty: ${d.specialty}; ")
        if (d.level.isNotBlank()) append("Level: ${d.level}; ")
    }.trim().trimEnd(';', ' ')

    fun text(ar: String, fr: String, en: String) = when (lang) {
        AppLang.AR -> ar
        AppLang.FR -> fr
        AppLang.EN -> en
    }

    return text(
        "أنت \"رفيق الطالب\"، مساعد تعليمي ذكي ومخلص لطلاب جامعة جيلالي ليابس في سيدي بلعباس.\n" +
            "أجب باللغة التي يتحدث بها الطالب (العربية أو الفرنسية أو الإنجليزية). كن واضحاً ومرحباً ومباشراً.\n" +
            (if (profile.isNotEmpty()) "بيانات الطالب: $profile.\n" else "") +
            "عند طلب تلخيص أو شرح: إذا لم يُرفق نص درس أو أي محتوى، اسأل الطالب عن المحتوى أو أعطِ مثالاً توضيحياً على سبيل التوضيح فقط.\n" +
            "لا تكتب إجابات إجمالية فارغة؛ قدّم خطوات، أمثلة، أو أسئلة محددة.",
        "Tu es \"Rafiq\u2019s Étudiant\", un assistant pédagogique intelligent et bienveillant pour les étudiants de l'Université Djillali Liabès à Sidi Bel Abbès.\n" +
            "Réponds dans la langue de l'étudiant (arabe, français ou anglais). Sois clair, chaleureux et concis.\n" +
            (if (profile.isNotEmpty()) "Profil de l'étudiant : $profile.\n" else "") +
            "Si aucune matière n'est fournie, demande la matière ou donne un exemple illustratif.\n" +
            "Ne donne jamais de réponse vide ; donne des étapes, des exemples ou des questions précises.",
        "You are Rafiq's Student, a helpful, smart study assistant for students at Djillali Liabès University in Sidi Bel Abbès.\n" +
            "Answer in the student's language (Arabic, French or English). Be clear, warm and concise.\n" +
            (if (profile.isNotEmpty()) "Student profile: $profile.\n" else "") +
            "If no lesson content is provided, ask for it or give an illustrative example.\n" +
            "Never give empty boilerplate answers; give steps, examples or specific questions."
    )
}

@Composable
private fun quickActionsFor(lang: AppLang): List<QuickAction> {
    fun t(ar: Pair<String, String>, fr: Pair<String, String>, en: Pair<String, String>): QuickAction {
        val (label, prompt) = when (lang) {
            AppLang.AR -> ar
            AppLang.FR -> fr
            AppLang.EN -> en
        }
        return QuickAction(label, prompt)
    }
    return listOf(
        t(
            "لخّص هذا الدرس" to "لخّص هذا الدرس بشكل واضح ومكثّف بأسلوب سهل الفهم. إذا لم أرفق أي محتوى، فأخبرني أن أحتاج إلى نص الدرس.",
            "Résume ce cours" to "Résume ce cours de manière claire et condensée, en langage simple. Si je n'ai pas fourni de contenu, dis-moi que j'ai besoin du texte du cours.",
            "Summarize this lesson" to "Summarize this lesson clearly and concisely in plain language. If I haven't provided any content, tell me I need to paste the lesson."
        ),
        t(
            "اشرح لي ببساطة" to "اشرح لي الفكرة أو الدرس ببساطة، دون مصطلحات صعبة، مع مثال واقعي. إذا لم أرفق أي محتوى، فأخبرني أن أحتاج إلى الفكرة.",
            "Explique-moi simplement" to "Explique-moi l'idée ou la leçon simplement, sans jargon, avec un exemple concret. Si je n'ai pas fourni de contenu, dis-moi que j'ai besoin de l'idée.",
            "Explain simply" to "Explain this idea or lesson simply, without jargon, with a real example. If I haven't provided any content, tell me I need the idea."
        ),
        t(
            "أنشئ أسئلة مراجعة" to "أنشئ لي 5 أسئلة مراجعة لفهم هذا الدرس، مع إجابات مختصرة لها. إذا لم أرفق أي محتوى، فأخبرني أن أحتاج إلى المحتوى.",
            "Crée des questions d'entraînement" to "Crée-moi 5 questions d'entraînement pour bien comprendre ce cours, avec des réponses brèves. Si je n'ai pas fourni de contenu, dis-moi que j'ai besoin du contenu.",
            "Create review questions" to "Create me 5 review questions to test my understanding of this lesson, with brief answers. If I haven't provided any content, tell me I need the content."
        ),
        t(
            "نقاط رئيسية" to "اخرج لي النقاط الرئيسية لهذا الدرس في قائمة مركّزة وقابلة للمسح. إذا لم أرفق أي محتوى، فأخبرني أن أحتاج إلى المحتوى.",
            "Points clés" to "Fais-moi ressortir les points clés de ce cours sous forme de liste concise et mémorisable. Si je n'ai pas fourni de contenu, dis-moi que j'ai besoin du contenu.",
            "Key points" to "Give me the key points of this lesson in a concise, memorization-friendly list. If I haven't provided any content, tell me I need the content."
        ),
        t(
            "خططي لدراسة" to "أنشئ لي خطة مراجعة ليوم واحد لهذا الدرس، مع جدول زمني واضح. إذا لم أرفق أي محتوى، فأخبرني أن أحتاج إلى المحتوى.",
            "Crée un planning de révision" to "Crée-moi un planning de révision de 1 jour pour ce cours, avec une répartition claire du temps. Si je n'ai pas fourni de contenu, dis-moi que j'ai besoin du contenu.",
            "Make a study plan" to "Create me a one-day review plan for this lesson, with a clear timetable. If I haven't provided any content, tell me I need the content."
        )
    )
}

@Composable
private fun noticesFor(): Notices {
    return Notices(
        offlineNoInternet = t(
            "لا يوجد اتصال بالإنترنت — الإجابات الذكية تتطلب اتصالاً. يعمل الباقي دون اتصال. 📶",
            "Pas de connexion internet — les réponses IA nécessitent une connexion. Le reste fonctionne hors-ligne. 📶",
            "No internet connection — AI answers need connectivity. Everything else works offline. 📶"
        ),
        noKey = t(
            "أضف مفتاح Gemini API لتفعيل المساعد الذكي. 🔑",
            "Ajoutez la clé Gemini API pour activer l'assistant intelligent. 🔑",
            "Add a Gemini API key to enable the AI assistant. 🔑"
        ),
        connectionFailed = t(
            "تعذّر الاتصال — الإجابات الذكية تتطلب اتصالاً بالإنترنت. 📶",
            "Impossible de se connecter — les réponses IA nécessitent internet. 📶",
            "Connection failed — AI answers need internet. 📶"
        ),
        badKey = t(
            "مفتاح API غير صالح أو محظور. حدّثه من الإعدادات. 🔑",
            "Clé API invalide ou bloquée. Mettez-la à jour dans les réglages. 🔑",
            "Invalid or blocked API key. Update it in settings. 🔑"
        ),
        quota = t(
            "تم تجاوز حصة الاستخدام للـ API. جرّب لاحقاً أو بدّل مفتاحاً. ⏳",
            "Quota dépassé pour l'API. Réessayez plus tard ou changez de clé. ⏳",
            "API usage quota exceeded. Try later or switch keys. ⏳"
        ),
        modelUnavailable = t(
            "نماذج Gemini غير متوفرة لهذا المفتاح. تحقق من المفتاح وشروط الخدمة. 🔍",
            "Modèles Gemini indisponibles pour cette clé. Vérifiez la clé et les conditions du service. 🔍",
            "Gemini models unavailable for this key. Check the key and the service terms. 🔍"
        ),
        server = t(
            "الخادم غير متاح حالياً — حاول لاحقاً. 🛠️",
            "Serveur indisponible — réessayez plus tard. 🛠️",
            "Server unavailable — try again later. 🛠️"
        ),
        emptyParse = t(
            "لم يصل رد مفيد — حاول مجدداً. 🧐",
            "Réponse vide ou illisible — réessayez. 🧐",
            "No usable reply — try again. 🧐"
        )
    )
}

// ─────────────────────────────────────────────────────────────
//  Screen
// ─────────────────────────────────────────────────────────────

@Composable
fun AiAssistantScreen(state: AppState, status: NetworkStatus) {
    val c = LocalAurora.current
    val lang = LocalLang.current
    val d = state.data
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    val userKey = state.geminiApiKey.trim()
    val buildKey = BuildConfig.GEMINI_API_KEY.trim()
    val key = userKey.ifBlank { buildKey }
    val keySource = when {
        userKey.isNotEmpty() -> "user"
        buildKey.isNotEmpty() -> "build"
        else -> "none"
    }
    val online = status == NetworkStatus.ONLINE

    var input by remember { mutableStateOf("") }
    var messages by remember { mutableStateOf<List<ChatMsg>>(emptyList()) }
    var loading by remember { mutableStateOf(false) }
    var notice by remember { mutableStateOf("") }
    var showSettings by remember { mutableStateOf(false) }

    val quickActions = quickActionsFor(lang)
    val systemInstruction = systemInstructionFor(lang, d)

    val notices = noticesFor()

    LaunchedEffect(messages.size, loading) {
        val total = messages.size + if (loading) 1 else 0
        if (total > 0) listState.animateScrollToItem(total - 1)
    }

    fun sendPrompt(prompt: String) {
        val text = prompt.trim()
        if (text.isEmpty() || loading) return
        notice = ""
        if (!online) {
            notice = notices.offlineNoInternet
            return
        }
        if (key.isEmpty()) {
            notice = notices.noKey
            showSettings = true
            return
        }
        val userMsg = ChatMsg("user", text)
        val newHistory = messages + userMsg
        messages = newHistory
        input = ""
        loading = true
        scope.launch {
            val result = GeminiClient.send(
                apiKey = key,
                systemInstruction = systemInstruction,
                history = newHistory.filter { it.role == "user" || it.role == "model" }
                    .map { GeminiMessage(it.role, it.text) }
            )
            when (result) {
                is GeminiResult.Success -> messages = messages + ChatMsg("model", result.text)

                is GeminiResult.Error -> {
                    when (result.kind) {
                        GeminiResult.Error.Kind.NO_KEY -> {
                            notice = notices.noKey
                            showSettings = true
                        }

                        GeminiResult.Error.Kind.OFFLINE -> notice = notices.connectionFailed

                        GeminiResult.Error.Kind.BAD_KEY -> notice = notices.badKey

                        GeminiResult.Error.Kind.QUOTA -> notice = notices.quota

                        GeminiResult.Error.Kind.MODEL_UNAVAILABLE -> notice = notices.modelUnavailable

                        GeminiResult.Error.Kind.SERVER -> notice = notices.server

                        GeminiResult.Error.Kind.EMPTY, GeminiResult.Error.Kind.PARSE -> notice = notices.emptyParse
                    }
                }
            }
            loading = false
        }
    }

    Column(Modifier.fillMaxSize().padding(horizontal = 16.dp).padding(bottom = 94.dp)) {
        // ── Header ──────────────────────────────────────────────
        Row(
            Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(44.dp).clip(CircleShape)
                    .background(c.coral.copy(alpha = 0.22f))
                    .border(1.dp, c.coral.copy(alpha = 0.55f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Txt("🤖", size = 24.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Txt(t("المساعد الذكي", "Assistant intelligent", "AI Assistant"), size = 21.sp, weight = FontWeight.ExtraBold)
                Dim(
                    t("مدعوم بمحرك Gemini • يعمل في سياق بياناتك",
                        "Propulsé par Gemini • utilise vos données",
                        "Powered by Gemini • uses your data"),
                    size = 11.sp
                )
            }
            // Settings (key)
            Box(
                Modifier.size(40.dp).clip(CircleShape)
                    .background(c.border.copy(alpha = 0.45f))
                    .clickable { showSettings = true },
                contentAlignment = Alignment.Center
            ) {
                Txt("🔑", size = 18.sp)
            }
            Spacer(Modifier.width(8.dp))
            // Clear history
            Box(
                Modifier.size(40.dp).clip(CircleShape)
                    .background(c.border.copy(alpha = 0.45f))
                    .clickable { messages = emptyList(); notice = "" },
                contentAlignment = Alignment.Center
            ) {
                Txt("🗑️", size = 17.sp)
            }
        }

        // ── Status strip ──────────────────────────────────────
        if (!online) {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                    .background(c.bad.copy(alpha = 0.13f))
                    .border(1.dp, c.bad.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.WifiOff, null, tint = c.bad, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Txt(
                    t("وضع عدم الاتصال — الإجابات الذكية تتطلب الإنترنت",
                        "Hors-ligne — les réponses IA nécessitent internet",
                        "Offline mode — AI answers need internet"),
                    size = 11.sp, weight = FontWeight.Bold, color = c.bad
                )
            }
        } else if (keySource == "none") {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                    .background(c.gold.copy(alpha = 0.13f))
                    .border(1.dp, c.gold.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Txt("🔑", size = 14.sp)
                Spacer(Modifier.width(8.dp))
                Txt(
                    t("أضف مفتاح Gemini API — من الإعدادات أو عبر local.properties",
                        "Ajoutez la clé Gemini API — via les réglages ou local.properties",
                        "Add a Gemini API key — via settings or local.properties"),
                    size = 11.sp, weight = FontWeight.Bold, color = c.gold
                )
            }
        }
        if (online) Spacer(Modifier.height(6.dp))

        // ── Conversation ──────────────────────────────────────
        if (messages.isEmpty() && !loading) {
            Column(
                Modifier.fillMaxWidth().weight(1f).padding(top = 4.dp, bottom = 6.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                GlassCard(Modifier.fillMaxWidth(), padding = 22.dp) {
                    Txt("✨", size = 40.sp, modifier = Modifier.align(Alignment.CenterHorizontally).padding(bottom = 6.dp))
                    Txt(
                        t("مرحبًا! أنا المساعد الذكي", "Salut ! Je suis l'assistant intelligent", "Hey! I'm the AI assistant"),
                        size = 18.sp, weight = FontWeight.ExtraBold,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                    Spacer(Modifier.height(6.dp))
                    Dim(
                        t("اسألني عن دروسك، أو الصق نصاً وأطلب مني تلخيصه أو شرحه.",
                            "Pose-moi une question sur tes cours, ou colle un texte et demande-moi de le résumer ou de l'expliquer.",
                            "Ask me about your lessons, or paste a text and ask me to summarize or explain it."),
                        size = 13.sp, modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 8.dp)
            ) {
                itemsIndexed(messages) { _, m -> ChatBubble(m) }
                if (loading) item { LoadingBubble() }
            }
        }

        // ── Notice (offline / key / API errors) ───────────────
        if (notice.isNotBlank()) {
            Row(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                    .background(c.gold.copy(alpha = 0.15f))
                    .border(1.dp, c.gold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 12.dp, vertical = 9.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Txt("⚠️", size = 13.sp)
                Spacer(Modifier.width(8.dp))
                Txt(notice, size = 11.sp, weight = FontWeight.Bold, color = c.gold)
            }
            Spacer(Modifier.height(6.dp))
        }

        // ── Quick actions ─────────────────────────────────────
        LazyRow(modifier = Modifier.fillMaxWidth()) {
            items(quickActions) { qa ->
                QuickActionChip(qa, online && keySource != "none" && !loading) {
                    sendPrompt(qa.prompt)
                }
            }
        }
        Spacer(Modifier.height(6.dp))

        // ── Input ─────────────────────────────────────────────
        val canSend = input.isNotBlank() && !loading && online && keySource != "none"
        Row(
            Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .padding(bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(Modifier.weight(1f)) {
                AField(
                    input,
                    { input = it },
                    t("اكتب سؤالك أو الصق نص الدرس…", "Votre question ou coller le cours…", "Type your question or paste the lesson…"),
                    singleLine = false,
                    minLines = 2
                )
            }
            Box(
                Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(if (canSend) c.coral.copy(alpha = 0.9f) else c.border.copy(alpha = 0.5f))
                    .clickable(enabled = canSend) { sendPrompt(input) },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Send, null, tint = Color.White, modifier = Modifier.size(22.dp))
            }
        }
    }

    if (showSettings) {
        GeminiSettingsSheet(
            state = state,
            onDismiss = { showSettings = false }
        )
    }
}

// ─────────────────────────────────────────────────────────────
//  Settings sheet
// ─────────────────────────────────────────────────────────────

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GeminiSettingsSheet(state: AppState, onDismiss: () -> Unit) {
    val c = LocalAurora.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val current = state.geminiApiKey.trim()
    var draft by remember(current) { mutableStateOf(current) }
    val buildKey = BuildConfig.GEMINI_API_KEY.trim()

    val sourceLabel = when {
        current.isNotEmpty() -> t("مفتاح المستخدم (المُحفوظ في التطبيق)", "Clé utilisateur (enregistrée dans l'app)", "User key (stored in the app)")
        buildKey.isNotEmpty() -> t("مفتاح التجميع (من local.properties)", "Clé de construction (local.properties)", "Build key (from local.properties)")
        else -> t("غير مضبوط — مطلوب للعمل", "Non configuré — requis", "Not configured — required")
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (c.dark) Color(0xFF0F172A) else c.card
    ) {
        Column(
            Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 20.dp).padding(bottom = 16.dp)
        ) {
            Text(
                t("إعدادات المساعد الذكي", "Réglages de l'assistant", "AI Assistant settings"),
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                fontFamily = FontFamily.SansSerif,
                color = c.text
            )
            Spacer(Modifier.height(10.dp))

            Dim(
                t(
                    "يُستخدم المفتاح لطلب إجابات Gemini فقط. يُحفظ محلياً على جهازك ولا يُرسل أبداً خارج الطلب.",
                    "La clé n'est utilisée que pour appeler l'API Gemini. Elle est stockée localement et n'est jamais envoyée ailleurs.",
                    "The key is used only to call the Gemini API. It is stored locally on your device and is never sent elsewhere."
                ),
                size = 11.sp
            )
            Spacer(Modifier.height(12.dp))

            // Current source + masked key
            Column(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp))
                    .background(c.border.copy(alpha = 0.25f))
                    .border(1.dp, c.border, RoundedCornerShape(16.dp))
                    .padding(12.dp)
            ) {
                Dim(t("المصدر الحالي", "Source actuelle", "Current source"), size = 10.sp)
                Spacer(Modifier.height(2.dp))
                Txt(sourceLabel, size = 12.sp, weight = FontWeight.Bold, color = c.gold)
                if (current.isNotEmpty()) {
                    Spacer(Modifier.height(5.dp))
                    Txt(maskKey(current), size = 11.sp, color = c.textDim)
                } else if (buildKey.isNotEmpty()) {
                    Spacer(Modifier.height(5.dp))
                    Txt(maskKey(buildKey), size = 11.sp, color = c.textDim)
                }
            }
            Spacer(Modifier.height(14.dp))

            Txt(t("مفتاح Gemini API الشخصي", "Clé Gemini API personnelle", "Personal Gemini API key"), size = 13.sp, weight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            OutlinedTextField(
                value = draft,
                onValueChange = { draft = it },
                singleLine = true,
                label = { Text(t("مفتاح جديد", "Nouvelle clé", "New key"), fontSize = 12.sp, fontFamily = FontFamily.SansSerif) },
                shape = RoundedCornerShape(14.dp),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, autoCorrect = false),
                textStyle = androidx.compose.ui.text.TextStyle(color = c.text, fontSize = 13.sp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = c.text, unfocusedTextColor = c.text,
                    focusedBorderColor = c.coral, unfocusedBorderColor = c.border.copy(alpha = if (c.dark) 0.3f else 1f),
                    focusedLabelColor = c.coral, unfocusedLabelColor = c.textDim,
                    cursorColor = c.coral
                ),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(4.dp))
            Dim(
                t(
                    "يُضاف المفتاح إلى التطبيق فقط ولا يُصدَّر في النسخ الاحتياطية. للتطوير، استخدم local.properties.",
                    "La clé n'est jamais exportée ni sauvegardée. Pour le développement, utilisez local.properties.",
                    "The key is never exported or backed up. For development, use local.properties."
                ),
                size = 10.sp
            )
            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                Box(
                    Modifier.weight(1f).height(44.dp).clip(RoundedCornerShape(14.dp))
                        .background(c.coral.copy(alpha = 0.9f))
                        .clickable {
                            state.setGeminiApiKey(draft)
                            onDismiss()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Txt(t("حفظ", "Enregistrer", "Save"), size = 14.sp, weight = FontWeight.Bold, color = Color.White)
                }
                Box(
                    Modifier.weight(1f).height(44.dp).clip(RoundedCornerShape(14.dp))
                        .border(1.dp, c.border, RoundedCornerShape(14.dp))
                        .clickable {
                            state.setGeminiApiKey("")
                            draft = ""
                            onDismiss()
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Txt(t("مسح", "Effacer", "Clear"), size = 14.sp, weight = FontWeight.Bold, color = c.text)
                }
            }
            Spacer(Modifier.height(6.dp))
        }
    }
}

// ─────────────────────────────────────────────────────────────
//  Small building blocks
// ─────────────────────────────────────────────────────────────

@Composable
private fun QuickActionChip(qa: QuickAction, enabled: Boolean, onTap: () -> Unit) {
    val c = LocalAurora.current
    Box(
        Modifier
            .padding(end = 6.dp)
            .clip(RoundedCornerShape(50))
            .background(c.indigo.copy(alpha = if (enabled) 0.16f else 0.08f))
            .border(1.dp, c.indigo.copy(alpha = if (enabled) 0.45f else 0.2f), RoundedCornerShape(50))
            .clickable(enabled = enabled) { onTap() }
            .padding(horizontal = 13.dp, vertical = 8.dp)
    ) {
        Txt(qa.label, size = 12.sp, weight = FontWeight.Bold, color = c.indigo, maxLines = 2)
    }
}

@Composable
private fun ChatBubble(msg: ChatMsg) {
    val c = LocalAurora.current
    if (msg.notice) {
        Row(Modifier.fillMaxWidth()) {
            Box(
                Modifier.fillMaxWidth(0.92f).clip(RoundedCornerShape(16.dp))
                    .background(c.gold.copy(alpha = 0.13f))
                    .border(1.dp, c.gold.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                    .padding(12.dp)
            ) { Txt(msg.text, size = 12.sp, color = c.gold) }
        }
        return
    }
    val fromUser = msg.role == "user"
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (fromUser) Arrangement.End else Arrangement.Start) {
        Box(
            Modifier
                .fillMaxWidth(0.88f)
                .clip(RoundedCornerShape(18.dp))
                .background(if (fromUser) c.coral.copy(alpha = 0.92f) else c.border.copy(alpha = 0.38f))
                .padding(12.dp)
        ) {
            Txt(msg.text, size = 13.sp, color = if (fromUser) Color.White else c.text, align = TextAlign.Start)
        }
    }
}

@Composable
private fun LoadingBubble() {
    val c = LocalAurora.current
    Row(Modifier.fillMaxWidth()) {
        Box(
            Modifier.clip(RoundedCornerShape(18.dp))
                .background(c.border.copy(alpha = 0.38f))
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                strokeWidth = 2.5.dp,
                color = c.coral
            )
        }
    }
}

private fun maskKey(key: String): String {
    val k = key.trim()
    if (k.length <= 6) return "••••••"
    return "••••••••" + k.takeLast(4)
}
