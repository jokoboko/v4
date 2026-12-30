package com.udl.rafiqstudent.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.platform.LocalContext
import com.udl.rafiqstudent.data.AppState
import com.udl.rafiqstudent.data.Slide
import com.udl.rafiqstudent.data.InventorProject
import com.udl.rafiqstudent.domain.GeminiClient
import com.udl.rafiqstudent.domain.InventorEngine
import com.udl.rafiqstudent.domain.Util
import com.udl.rafiqstudent.domain.printInventionDoc
import com.udl.rafiqstudent.ui.theme.AuroraButton
import com.udl.rafiqstudent.ui.theme.ChipRow
import com.udl.rafiqstudent.ui.theme.Dim
import com.udl.rafiqstudent.ui.theme.GlassCard
import com.udl.rafiqstudent.ui.theme.LocalAurora
import com.udl.rafiqstudent.ui.theme.Pill
import com.udl.rafiqstudent.ui.theme.Txt
import com.udl.rafiqstudent.ui.theme.AField
import com.udl.rafiqstudent.ui.theme.ScreenHeader
import com.udl.rafiqstudent.ui.theme.AiErrorBanner
import com.udl.rafiqstudent.ui.theme.AiLoadingRow
import kotlinx.coroutines.launch
import com.udl.rafiqstudent.ui.theme.t

@Composable
fun InventorLabScreen(state: AppState, onExportToPresenter: () -> Unit = {}) {
    val d = state.data
    val ctx = LocalContext.current
    val c = LocalAurora.current

    val tools = listOf(
        t("صائد المشكلات", "Chasseur", "Problem Hunter"),
        t("TRIZ/SCAMPER", "TRIZ", "TRIZ/SCAMPER"),
        t("ماذا لو؟", "Et si…", "What-If"),
        t("استوديو النمذجة", "Prototype", "Rapid Prototyping"),
        t("غرفة الفريق", "3 agents", "3-Agent Room"),
        t("مختبر المحاكاة", "Simulation", "Stress-Test"),
        t("INAPI", "INAPI", "INAPI")
    )
    var tab by remember { mutableIntStateOf(0) }

    ScreenColumn {
        ScreenHeader(
            t("مختبر المخترع الذكي", "Laboratoire de l'inventeur", "AI Inventor Lab"),
            t("تفكير من المبادئ الأولى • 7 أدوات ذكية", "Pensée première • 7 outils intelligents", "First principles • 7 smart tools"),
            "💡"
        )
        ChipRow(tools, tab, { tab = it })

        when (tab) {
            0 -> ProblemHunterTab(state)
            1 -> TrizTab(state, ctx)
            2 -> WhatIfTab(state)
            3 -> PrototypingTab(state, ctx)
            4 -> AgentRoomTab(state)
            5 -> StressTestTab(state)
            6 -> InapiTab(state, ctx, onExportToPresenter)
        }
    }
}

// ── 1) Problem Hunter ─────────────────────────────────────────

@Composable
private fun ProblemHunterTab(state: AppState) {
    val c = LocalAurora.current
    val online = state.isOnlineMode
    val domains = listOf("", "energy", "agri", "health", "service")
    val domainLabels = listOf(
        t("الكل", "Tous", "All"),
        t("الطاقة", "Énergie", "Energy"),
        t("الفلاحة", "Agriculture", "Agriculture"),
        t("الصحة", "Santé", "Health"),
        t("الخدمات", "Services", "Campus Services")
    )
    var domainIdx by remember { mutableIntStateOf(0) }
    var domainText by remember { mutableStateOf("") }
    var openIdx by remember { mutableIntStateOf(-1) }
    var onlineProblems by remember { mutableStateOf<List<Pair<String, List<String>>>>(emptyList()) }
    var aiBusy by remember { mutableStateOf(false) }
    var aiError by remember { mutableStateOf<String?>(null) }
    val hunterScope = rememberCoroutineScope()
    val msgMissingKey = t(
        "مفتاح Gemini مفقود — أضفه من أيقونة السحابة أعلى الشاشة",
        "Clé Gemini manquante — ajoutez-la via l'icône nuage en haut",
        "Missing Gemini key — add it via the cloud icon at the top"
    )
    val msgDomainNeeded = t("اكتب مجالك أو مشكلتك أولاً", "Décrivez d'abord votre domaine", "Describe your domain first")
    val msgAiWorking = t("جارٍ توليد مشكلات حقيقية عبر Gemini…", "Génération de vrais problèmes via Gemini…", "Generating real problems via Gemini…")
    val msgAiFormat = t("تعذّر قراءة رد Gemini — حاول مجدداً", "Réponse Gemini illisible — réessayez", "Could not read Gemini's reply — try again")

    GlassCard(padding = 14.dp) {
        Txt(t("مجالك أو المشكلة التي تواجهك", "Votre domaine ou problème", "Your domain or problem"), size = 14.sp, weight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        AField(domainText, { domainText = it }, t("مثال: هدر الماء في الحي الجامعي، انقطاع التيار…", "Ex. gaspillage d'eau au campus…", "e.g. water waste in student housing…"), singleLine = false, minLines = 2)
        Spacer(Modifier.height(8.dp))
        ChipRow(domainLabels, domainIdx, { idx -> domainIdx = idx; if (idx > 0) domainText = domainLabels[idx] })
        if (online) {
            Spacer(Modifier.height(10.dp))
            AuroraButton(t("توليد مشكلات حقيقية عبر Gemini", "Générer de vrais problèmes via Gemini", "Generate real problems via Gemini"), {
                if (domainText.isBlank()) {
                    aiError = msgDomainNeeded
                } else if (state.userGeminiApiKey.isBlank()) {
                    aiError = msgMissingKey
                } else {
                    aiBusy = true; aiError = null
                    hunterScope.launch {
                        val prompt = "You are an innovation scout for Algerian university students. " +
                            "Domain/problem area: \"" + domainText.trim() + "\". " +
                            "Generate 4 real, concrete problems actually faced in this domain in Algeria (campus, city, market). " +
                            "For each problem give a title and exactly 5 root-cause questions in 5-Whys style (questions only, no solutions). " +
                            "Write everything in the same language as the domain text. " +
                            "Format exactly, one problem per block:\nPROBLEM: <title>\nWHY: <question>\nWHY: <question>\nWHY: <question>\nWHY: <question>\nWHY: <question>\n---"
                        val outcome = GeminiClient.askOutcome(state.userGeminiApiKey, prompt, maxOutputTokens = 2048)
                        aiBusy = false
                        val raw = outcome.text
                        if (raw == null) {
                            aiError = outcome.error ?: msgAiFormat
                        } else {
                            val parsed = ArrayList<Pair<String, List<String>>>()
                            var curTitle: String? = null
                            val curCauses = ArrayList<String>()
                            for (line in raw.lineSequence()) {
                                val clean = line.trim()
                                when {
                                    clean.startsWith("PROBLEM:", ignoreCase = true) -> {
                                        if (curTitle != null) parsed.add(Pair(curTitle!!, curCauses.toList()))
                                        curTitle = clean.removePrefix("PROBLEM:").trim()
                                        curCauses.clear()
                                    }
                                    clean.startsWith("WHY:", ignoreCase = true) ->
                                        curCauses.add(clean.removePrefix("WHY:").trim())
                                }
                            }
                            if (curTitle != null) parsed.add(Pair(curTitle!!, curCauses.toList()))
                            val clean = parsed.filter { it.first.isNotBlank() && it.second.isNotEmpty() }
                            if (clean.isEmpty()) aiError = msgAiFormat else onlineProblems = clean
                        }
                    }
                }
            }, Modifier.fillMaxWidth(), Icons.Rounded.Lightbulb, enabled = !aiBusy)
            if (aiBusy) AiLoadingRow(msgAiWorking, Modifier.padding(top = 10.dp))
            aiError?.let { AiErrorBanner(it, Modifier.padding(top = 10.dp)) }
        }
    }

    if (online) {
        if (onlineProblems.isEmpty() && !aiBusy) {
            Dim(t("اكتب مجالك ثم ولّد مشكلات حقيقية من Gemini مع أسئلة الأسباب الجذرية.", "Décrivez votre domaine puis générez de vrais problèmes via Gemini.", "Describe your domain, then generate real problems from Gemini."), Modifier.padding(top = 10.dp))
        }
        onlineProblems.forEachIndexed { i, prob ->
            val open = openIdx == i
            GlassCard(padding = 14.dp, onClick = { openIdx = if (open) -1 else i }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Pill(domainText.trim().take(24), c.indigo)
                    Spacer(Modifier.weight(1f))
                    Txt(if (open) "▲" else "▼", size = 12.sp, color = c.textDim)
                }
                Txt(prob.first, Modifier.padding(top = 8.dp), 15.sp, FontWeight.Bold)
                if (open) {
                    Spacer(Modifier.height(8.dp))
                    Dim(t("أسئلة الأسباب الجذرية (5 Whys)", "Questions racines (5 Whys)", "Root-cause questions (5 Whys)"), size = 11.sp)
                    Spacer(Modifier.height(6.dp))
                    prob.second.forEachIndexed { j, q ->
                        Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
                            Txt("${j + 1}", Modifier.padding(end = 8.dp), 13.sp, FontWeight.ExtraBold, color = c.coral)
                            Txt(q, size = 13.sp)
                        }
                    }
                }
            }
        }
    } else {
        val domainKey = domains[domainIdx]
        val problems = InventorEngine.problemsFor(domainKey)
        Spacer(Modifier.height(10.dp))
        Txt(t("اختر مشكلة لتتبع جذورها والأسئلة المقترحة", "Choisissez un problème", "Pick a problem to trace root causes"), size = 14.sp, weight = FontWeight.Bold)
        problems.forEachIndexed { i, p ->
            val open = openIdx == i
            GlassCard(padding = 14.dp, onClick = { openIdx = if (open) -1 else i }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Pill(
                        InventorEngine.domains.firstOrNull { it.first == p.domain }?.second ?: p.domain,
                        c.indigo
                    )
                    Spacer(Modifier.weight(1f))
                    Txt(if (open) "▲" else "▼", size = 12.sp, color = c.textDim)
                }
                Txt(p.title, Modifier.padding(top = 8.dp), 15.sp, FontWeight.Bold)
                if (open) {
                    Spacer(Modifier.height(8.dp))
                    Dim(t("أسئلة الأسباب الجذرية (لا تطلِع الحلول الجاهزة)", "Questions de racine", "Root-cause questions (no canned answers)"), size = 11.sp)
                    Spacer(Modifier.height(6.dp))
                    p.rootCauses.forEachIndexed { j, q ->
                        Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
                            Txt("${j + 1}", Modifier.padding(end = 8.dp), 13.sp, FontWeight.ExtraBold, color = c.coral)
                            Txt(q, size = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

// ── 2) TRIZ & SCAMPER ─────────────────────────────────────────

@Composable
private fun TrizTab(state: AppState, context: Context) {
    var fieldA by remember { mutableStateOf("") }
    var fieldB by remember { mutableStateOf("") }
    var ideas by remember { mutableStateOf<List<String>>(emptyList()) }
    var aiBusy by remember { mutableStateOf(false) }
    var aiError by remember { mutableStateOf<String?>(null) }
    val trizScope = rememberCoroutineScope()
    val c = LocalAurora.current
    val msgEnterBothDomains = t("أدخل مجاليين أولاً", "Saisissez deux domaines", "Enter both domains first")
    val msgMissingKey = t(
        "مفتاح Gemini مفقود — أضفه من أيقونة السحابة أعلى الشاشة",
        "Clé Gemini manquante — ajoutez-la via l'icône nuage en haut",
        "Missing Gemini key — add it via the cloud icon at the top"
    )
    val msgAiWorking = t("جارٍ توليد 3 ابتكارات عبر Gemini…", "Génération de 3 idées via Gemini…", "Generating 3 ideas via Gemini…")
    val msgAiFormat = t("تعذّر قراءة رد Gemini — حاول مجدداً", "Réponse Gemini illisible — réessayez", "Could not read Gemini's reply — try again")

    GlassCard {
        Txt(t("‏الحقول غير المرتبطة", "Deux domaines non liés", "Two unrelated domains"), size = 15.sp, weight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        AField(fieldA, { fieldA = it }, t("المجال الأول (مثال: حساس رطوبة)", "Domaine 1 (ex. capteur d'humidité)", "Domain 1 (e.g. humidity sensor)"))
        Spacer(Modifier.height(8.dp))
        AField(fieldB, { fieldB = it }, t("المجال الثاني (مثال: ريّ أشجار الزيتون)", "Domaine 2 (ex. irrigation d'oliviers)", "Domain 2 (e.g. olive tree irrigation)"))
        Spacer(Modifier.height(10.dp))
        AuroraButton(t("اقتراح 3 أفكار جديدة", "Idées", "Generate 3 ideas"), {
            if (state.isOnlineMode) {
                if (fieldA.isBlank() || fieldB.isBlank()) {
                    aiError = msgEnterBothDomains
                } else if (state.userGeminiApiKey.isBlank()) {
                    aiError = msgMissingKey
                } else {
                    aiBusy = true; aiError = null
                    trizScope.launch {
                        val prompt = "You are a TRIZ/SCAMPER innovation expert. Domain A: \"" + fieldA.trim() +
                            "\". Domain B: \"" + fieldB.trim() + "\". " +
                            "Invent exactly 3 genuinely novel innovations created by transferring a principle/mechanism from A into B " +
                            "(or the reverse). For each idea: name the TRIZ principle used, explain the mechanism concretely, " +
                            "state the benefit, and end with one first prototype step a student can build cheaply in Algeria. " +
                            "Write in the same language as the domains. Format each idea on its own block starting with a line containing only IDEA:"
                        val outcome = GeminiClient.askOutcome(state.userGeminiApiKey, prompt, maxOutputTokens = 2048)
                        aiBusy = false
                        val raw = outcome.text
                        if (raw == null) {
                            aiError = outcome.error ?: msgAiFormat
                        } else {
                            val parsed = raw.split(Regex("(?im)^IDEA:\\s*$"))
                                .map { it.trim() }.filter { it.length > 30 }.take(3)
                            if (parsed.isEmpty()) aiError = msgAiFormat else ideas = parsed
                        }
                    }
                }
            } else {
                ideas = InventorEngine.trizIdeas(fieldA, fieldB)
                if (ideas.isEmpty()) Toast.makeText(context, msgEnterBothDomains, Toast.LENGTH_SHORT).show()
            }
        }, Modifier.fillMaxWidth(), Icons.Rounded.Lightbulb, enabled = !aiBusy)
        if (aiBusy) AiLoadingRow(msgAiWorking, Modifier.padding(top = 10.dp))
        aiError?.let { AiErrorBanner(it, Modifier.padding(top = 10.dp)) }
    }
    ideas.forEachIndexed { i, idea ->
        GlassCard(padding = 14.dp) {
            Txt(t("فكرة ${i + 1}", "Idée ${i + 1}", "Idea ${i + 1}"), size = 12.sp, weight = FontWeight.ExtraBold, color = c.gold)
            Spacer(Modifier.height(6.dp))
            Txt(idea, size = 14.sp)
        }
    }
}

// ── 3) What-If ────────────────────────────────────────────────

@Composable
private fun WhatIfTab(state: AppState) {
    var concept by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }
    var aiBusy by remember { mutableStateOf(false) }
    var aiError by remember { mutableStateOf<String?>(null) }
    val whatIfScope = rememberCoroutineScope()
    val msgMissingKey = t(
        "مفتاح Gemini مفقود — أضفه من أيقونة السحابة أعلى الشاشة",
        "Clé Gemini manquante — ajoutez-la via l'icône nuage en haut",
        "Missing Gemini key — add it via the cloud icon at the top"
    )
    val msgAiWorking = t("جارٍ تحليل الجدوى عبر Gemini…", "Analyse de faisabilité via Gemini…", "Analyzing feasibility via Gemini…")
    val msgAiFormat = t("تعذّر قراءة رد Gemini — حاول مجدداً", "Réponse Gemini illisible — réessayez", "Could not read Gemini's reply — try again")
    val msgEnterConcept = t("اكتب مبدأً علمياً أولاً", "Écrivez d'abord un principe", "Enter a scientific principle first")
    GlassCard {
        Txt(t("اكتب مبدأ أو قانوناً علمياً من تخصصك", "Écrivez un principe", "Enter a scientific principle"), size = 15.sp, weight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        AField(concept, { concept = it }, t("مثال: الاحتراق / قوة الجاذبية / التبريد", "Ex. combustion / gravité", "e.g. combustion / gravity"))
        Spacer(Modifier.height(10.dp))
        AuroraButton(t("ولّد سيناريو ماذا-لو", "Générer", "Generate What-If"), {
            if (state.isOnlineMode) {
                if (concept.isBlank()) {
                    aiError = msgEnterConcept
                } else if (state.userGeminiApiKey.isBlank()) {
                    aiError = msgMissingKey
                } else {
                    aiBusy = true; aiError = null
                    whatIfScope.launch {
                        val prompt = "You are a deep-tech innovation analyst. The user asks: What if we exploit \"" + concept.trim() +
                            "\" in a student-built product in Algeria? Write in the same language as the prompt. Cover: " +
                            "(1) a concrete scenario/product idea, (2) technical feasibility (physics, components, limits, risks), " +
                            "(3) market feasibility (user, willingness to pay in DZD, competitors), (4) one cheap first experiment to validate it."
                        val outcome = GeminiClient.askOutcome(state.userGeminiApiKey, prompt, maxOutputTokens = 2048)
                        aiBusy = false
                        val text = outcome.text
                        if (text.isNullOrBlank()) aiError = outcome.error ?: msgAiFormat else result = text.trim()
                    }
                }
            } else {
                result = InventorEngine.whatIf(concept)
            }
        }, Modifier.fillMaxWidth(), Icons.Rounded.Psychology, enabled = !aiBusy)
        if (aiBusy) AiLoadingRow(msgAiWorking, Modifier.padding(top = 10.dp))
        aiError?.let { AiErrorBanner(it, Modifier.padding(top = 10.dp)) }
    }
    if (result.isNotBlank()) {
        GlassCard(padding = 16.dp) {
            Dim(t("سيناريو النمذجة", "Scénario", "Scenario"), size = 11.sp)
            Spacer(Modifier.height(8.dp))
            Txt(result, size = 14.sp)
        }
    }
}

// ── 4) Rapid Prototyping ──────────────────────────────────────

@Composable
private fun PrototypingTab(state: AppState, context: Context) {
    val d = state.data
    val c = LocalAurora.current
    var problem by remember { mutableStateOf("") }
    var domainIdx by remember { mutableIntStateOf(0) }
    var langIdx by remember { mutableIntStateOf(0) }
    var built by remember { mutableStateOf(false) }
    var onlineResult by remember { mutableStateOf("") }
    var aiBusy by remember { mutableStateOf(false) }
    var aiError by remember { mutableStateOf<String?>(null) }
    val protoScope = rememberCoroutineScope()
    val msgMissingKey = t(
        "مفتاح Gemini مفقود — أضفه من أيقونة السحابة أعلى الشاشة",
        "Clé Gemini manquante — ajoutez-la via l'icône nuage en haut",
        "Missing Gemini key — add it via the cloud icon at the top"
    )
    val msgAiWorking2 = t("جارٍ البناء عبر Gemini…", "Construction via Gemini…", "Building via Gemini…")
    val msgAiFormat2 = t("تعذّر قراءة رد Gemini — حاول مجدداً", "Réponse Gemini illisible — réessayez", "Could not read Gemini's reply — try again")
    val msgDescribeFirst = t("صِف المشكلة أولاً", "Décrivez d'abord le problème", "Describe the problem first")

    val domains = InventorEngine.domains
    val langs = listOf("Arduino", "Python", "OpenSCAD")

    GlassCard {
        Txt(t("النمذجة السريعة — 3 مخرجات | 1. المعمارية 2. المواصفات 3. الكود", "Prototype rapide", "Rapid prototype — 3 outputs"), size = 15.sp, weight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        AField(problem, { problem = it }, t("صِف المشكلة المهددة", "Décrivez le problème", "Describe the problem"))
        Spacer(Modifier.height(8.dp))
        ChipRow(domains.map { it.second }, domainIdx, { domainIdx = it })
        Spacer(Modifier.height(8.dp))
        ChipRow(langs, langIdx, { langIdx = it })
        Spacer(Modifier.height(10.dp))
        AuroraButton(t("بناء المخطط والمواصفات والكود", "Construire", "Build architecture + BOM + code"), {
            if (state.isOnlineMode) {
                if (problem.isBlank()) {
                    aiError = msgDescribeFirst
                } else if (state.userGeminiApiKey.isBlank()) {
                    aiError = msgMissingKey
                } else {
                    aiBusy = true; aiError = null
                    protoScope.launch {
                        val prompt = "You are a senior embedded-systems engineer prototyping for an Algerian university student. " +
                            "Project/problem: \"" + problem.trim() + "\". Domain: " + domains[domainIdx].second + ". " +
                            "Target language/platform: " + langs[langIdx] + ". " +
                            "Reply in the same language as the project description, in exactly three sections headed ARCHITECTURE:, BOM:, CODE:. " +
                            "ARCHITECTURE: system blocks and how they connect, sensors/actuators, power, data flow. " +
                            "BOM: a priced bill of materials in Algerian dinars (DZD) — one line per part: name — specification — price DA, then a total. " +
                            "CODE: complete, working " + langs[langIdx] + " code tailored to THIS project (not generic boilerplate), with pin assignments matching the BOM."
                        val outcome = GeminiClient.askOutcome(state.userGeminiApiKey, prompt, maxOutputTokens = 4096)
                        aiBusy = false
                        val text = outcome.text
                        if (text.isNullOrBlank()) aiError = outcome.error ?: msgAiFormat2 else onlineResult = text.trim()
                    }
                }
            } else {
                built = true
            }
        }, Modifier.fillMaxWidth(), Icons.Rounded.Code, enabled = !aiBusy)
        if (aiBusy) AiLoadingRow(msgAiWorking2, Modifier.padding(top = 10.dp))
        aiError?.let { AiErrorBanner(it, Modifier.padding(top = 10.dp)) }
    }

    if (onlineResult.isNotBlank()) {
        val msgCopiedAi = t("تم النسخ ✅", "Copié ✅", "Copied ✅")
        GlassCard(padding = 14.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Txt(t("مخرجات Gemini الكاملة", "Sortie complète Gemini", "Full Gemini output"), size = 15.sp, weight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                AuroraButton(t("نسخ", "Copier", "Copy"), {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("prototype", onlineResult))
                    Toast.makeText(context, msgCopiedAi, Toast.LENGTH_SHORT).show()
                }, Modifier, Icons.Default.ContentCopy, filled = false)
            }
            Spacer(Modifier.height(8.dp))
            Txt(onlineResult, size = 13.sp)
        }
    } else if (built && !state.isOnlineMode) {
        val domainKey = domains[domainIdx].first
        val bom = InventorEngine.bom(domainKey)
        val total = bom.sumOf { it.third }

        // Architecture blocks
        Txt(t("المعمارية", "Architecture", "Architecture"), size = 16.sp, weight = FontWeight.Bold)
        InventorEngine.architecture(problem, domainKey).forEach { (name, label, detail) ->
            GlassCard(padding = 12.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Pill(name, c.coral)
                    Spacer(Modifier.width(8.dp))
                    Txt(label, size = 14.sp, weight = FontWeight.Bold)
                }
                Spacer(Modifier.height(6.dp))
                Txt(detail, size = 13.sp)
            }
        }

        // BOM
        Txt(t("المواصفات (BOM) ومتابعة السعر", "BOM", "Bill of Materials"), size = 16.sp, weight = FontWeight.Bold)
        GlassCard(padding = 12.dp) {
            bom.forEach { (name, spec, price) ->
                Row(Modifier.fillMaxWidth().padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Txt(name, size = 13.sp, weight = FontWeight.Bold)
                        Dim(spec, size = 11.sp)
                    }
                    Txt("$price دج", size = 13.sp, weight = FontWeight.ExtraBold, color = c.gold)
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(Modifier.fillMaxWidth()) {
                Txt(t("الإجمالي التقديري", "Total estimé", "Estimated total"), Modifier.weight(1f), 14.sp, FontWeight.ExtraBold)
                Txt("$total دج", size = 15.sp, weight = FontWeight.ExtraBold, color = c.coral)
            }
        }

        // Code
        val code = InventorEngine.starterCode(langs[langIdx], problem)
        val msgCopied = t("تم النسخ ✅", "Copié ✅", "Copied ✅")
        GlassCard(padding = 14.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Txt(t("الكود الابتدائي (${langs[langIdx]})", "Code", "Starter code"), size = 15.sp, weight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                AuroraButton(t("نسخ الكود", "Copier", "Copy code"), {
                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    cm.setPrimaryClip(ClipData.newPlainText("code", code))
                    Toast.makeText(context, msgCopied, Toast.LENGTH_SHORT).show()
                }, Modifier, Icons.Default.ContentCopy)
            }
            Spacer(Modifier.height(8.dp))
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp)).background(Color(0xFF0D1526)).border(1.dp, c.border, RoundedCornerShape(14.dp)).padding(12.dp)
            ) {
                Txt(code, size = 11.sp, color = Color(0xFFB6D7C3), maxLines = 16, align = androidx.compose.ui.text.style.TextAlign.Start)
            }
        }
    }
}

// ── 5) 3-Agent Room ───────────────────────────────────────────

@Composable
private fun AgentRoomTab(state: AppState) {
    var problem by remember { mutableStateOf("") }
    var innovation by remember { mutableStateOf("") }
    var turns by remember { mutableStateOf<List<Triple<String, String, String>>>(emptyList()) }
    var aiBusy by remember { mutableStateOf(false) }
    var aiError by remember { mutableStateOf<String?>(null) }
    val agentScope = rememberCoroutineScope()
    val msgMissingKey = t(
        "مفتاح Gemini مفقود — أضفه من أيقونة السحابة أعلى الشاشة",
        "Clé Gemini manquante — ajoutez-la via l'icône nuage en haut",
        "Missing Gemini key — add it via the cloud icon at the top"
    )
    val msgAiWorking3 = t("جارٍ عقد غرفة النقاش عبر Gemini…", "Débat via Gemini…", "Running the debate via Gemini…")
    val msgAiFormat3 = t("تعذّر قراءة رد Gemini — حاول مجدداً", "Réponse Gemini illisible — réessayez", "Could not read Gemini's reply — try again")
    val msgEnterProblemIdea = t("اكتب المشكلة والفكرة أولاً", "Décrivez le problème et l'idée d'abord", "Describe the problem and idea first")
    val c = LocalAurora.current
    val icons = listOf("✦", "⚙", "⚠")

    GlassCard {
        Txt(t("غرفة الفريق الافتراضي — 3 خبراء", "3 agents", "3-Agent Room"), size = 15.sp, weight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        AField(problem, { problem = it }, t("وصف المشكلة", "Problème", "Problem"))
        Spacer(Modifier.height(8.dp))
        AField(innovation, { innovation = it }, t("الفكرة المقترحة", "Idée proposée", "Proposed innovation"))
        Spacer(Modifier.height(10.dp))
        AuroraButton(t("ابدأ المناقشة", "Discuter", "Start discussion"), {
            if (state.isOnlineMode) {
                if (problem.isBlank() || innovation.isBlank()) {
                    aiError = msgEnterProblemIdea
                } else if (state.userGeminiApiKey.isBlank()) {
                    aiError = msgMissingKey
                } else {
                    aiBusy = true; aiError = null
                    agentScope.launch {
                        val prompt = "Run a real 3-persona debate about this student innovation. Problem: \"" + problem.trim() +
                            "\". Proposed innovation: \"" + innovation.trim() + "\". " +
                            "Personas: ENGINEER (technical feasibility, architecture, risks), STRATEGIST (Algerian market: users, price in DZD, competition, 1275 startup angle), SKEPTIC (critical: why it may fail, prior art, missing evidence). " +
                            "Each persona speaks 2-4 concrete sentences addressing the others. Write in the same language as the inputs. " +
                            "Start each persona block with a line containing only ENGINEER: or STRATEGIST: or SKEPTIC:"
                        val outcome = GeminiClient.askOutcome(state.userGeminiApiKey, prompt, maxOutputTokens = 2048)
                        aiBusy = false
                        val raw = outcome.text
                        if (raw == null) {
                            aiError = outcome.error ?: msgAiFormat3
                        } else {
                            val labels = mapOf(
                                "ENGINEER" to ("المهندس" to "⚙"),
                                "STRATEGIST" to ("خبير السوق الجزائري" to "✦"),
                                "SKEPTIC" to ("المشكك النقدي" to "⚠")
                            )
                            val parsed = ArrayList<Triple<String, String, String>>()
                            var curKey: String? = null
                            val buf = StringBuilder()
                            fun flushAgent() {
                                val k = curKey ?: return
                                val (name, emoji) = labels[k] ?: return
                                val text = buf.toString().trim()
                                if (text.isNotBlank()) parsed.add(Triple(name, emoji, text))
                                buf.setLength(0)
                            }
                            for (line in raw.lineSequence()) {
                                val clean = line.trim()
                                val marker = labels.keys.firstOrNull { clean.equals("$it:", ignoreCase = true) || clean.startsWith("$it:", ignoreCase = true) }
                                if (marker != null) {
                                    flushAgent()
                                    curKey = marker
                                    val rest = clean.removePrefix(marker + ":").trim()
                                    if (rest.isNotBlank()) buf.append(rest)
                                } else if (curKey != null) {
                                    if (buf.isNotEmpty()) buf.append("\n")
                                    buf.append(clean)
                                }
                            }
                            flushAgent()
                            if (parsed.isEmpty()) aiError = msgAiFormat3 else turns = parsed
                        }
                    }
                }
            } else {
                turns = InventorEngine.agentRoom(problem, innovation)
            }
        }, Modifier.fillMaxWidth(), Icons.Rounded.Psychology, enabled = !aiBusy)
        if (aiBusy) AiLoadingRow(msgAiWorking3, Modifier.padding(top = 10.dp))
        aiError?.let { AiErrorBanner(it, Modifier.padding(top = 10.dp)) }
    }
    turns.forEachIndexed { i, (persona, emoji, text) ->
        GlassCard(padding = 14.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Pill("$emoji $persona", if (i == 0) c.gold else if (i == 1) c.good else c.bad)
                Spacer(Modifier.weight(1f))
                Dim(t("دور ${i + 1}", "Tour ${i + 1}", "Turn ${i + 1}"), size = 10.sp)
            }
            Spacer(Modifier.height(8.dp))
            Txt(text, size = 13.sp)
        }
    }
}

// ── 6) Stress-Test & Prior-Art ────────────────────────────────

@Composable
private fun StressTestTab(state: AppState) {
    var cost by remember { mutableStateOf("2500") }
    var power by remember { mutableStateOf("20") }
    var size by remember { mutableStateOf("10") }
    var innovation by remember { mutableStateOf("") }
    var aiAnalysis by remember { mutableStateOf("") }
    var aiBusy by remember { mutableStateOf(false) }
    var aiError by remember { mutableStateOf<String?>(null) }
    val stressScope = rememberCoroutineScope()
    val msgMissingKey = t(
        "مفتاح Gemini مفقود — أضفه من أيقونة السحابة أعلى الشاشة",
        "Clé Gemini manquante — ajoutez-la via l'icône nuage en haut",
        "Missing Gemini key — add it via the cloud icon at the top"
    )
    val msgAiWorking4 = t("جارٍ تحليل الجِدّة والأعطال عبر Gemini…", "Analyse via Gemini…", "Analyzing prior art & failures via Gemini…")
    val msgAiFormat4 = t("تعذّر قراءة رد Gemini — حاول مجدداً", "Réponse Gemini illisible — réessayez", "Could not read Gemini's reply — try again")
    val msgEnterInnovation = t("اكتب ميزة ابتكارك أولاً", "Décrivez d'abord votre innovation", "Describe your innovation first")
    val c = LocalAurora.current
    val score = InventorEngine.stressScore(toD(cost), toD(power), toD(size))
    val scoreColor = if (score >= 70) c.good else if (score >= 40) c.gold else c.bad

    GlassCard {
        Txt(t("اختبار الإجهاد — عدّل العوامل وأدر مدى الجدوى", "Stress-test", "Stress-test — tune the factors"), size = 15.sp, weight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        Dim("التكلفة (دج)")
        AField(cost, { cost = it }, t("التكلفة (دج)", "Coût (DA)", "Cost (DZD)"), numeric = true)
        Spacer(Modifier.height(8.dp))
        Dim("الطاقة (واط)")
        AField(power, { power = it }, t("الطاقة (واط)", "Puissance (W)", "Power (W)"), numeric = true)
        Spacer(Modifier.height(8.dp))
        Dim("الحجم (سم)")
        AField(size, { size = it }, t("الحجم (سم)", "Dimensions (cm)", "Size (cm)"), numeric = true)
        Spacer(Modifier.height(10.dp))
        Txt(t("درجة الجدوى", "Faisabilité", "Feasibility score"), size = 15.sp, weight = FontWeight.Bold)
        Txt(String.format("%.0f / 100", score), size = 38.sp, weight = FontWeight.ExtraBold, color = scoreColor)
        Dim(t("التكلفة 30% • الطاقة 25% • الحجم 20% • الأساس 100", "Coût 30% • Puissance 25% • Dimensions 20%", "Cost 30% • Power 25% • Size 20%"), size = 11.sp)
    }
    GlassCard(padding = 14.dp) {
        Txt(t("فحص الجِدّة — ميزة براءة الاختراع المطلوبة", "Vérification de nouveauté", "Prior-art — patent-worthy differentiators"), size = 15.sp, weight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        AField(innovation, { innovation = it }, t("اكتب ميزة ابتكارك", "Votre innovation", "Your patentable innovation"))
        Spacer(Modifier.height(8.dp))
        if (state.isOnlineMode) {
            AuroraButton(t("تحليل الجِدّة والأعطال عبر Gemini", "Analyser via Gemini", "Analyze via Gemini"), {
                if (innovation.isBlank()) {
                    aiError = msgEnterInnovation
                } else if (state.userGeminiApiKey.isBlank()) {
                    aiError = msgMissingKey
                } else {
                    aiBusy = true; aiError = null
                    stressScope.launch {
                        val prompt = "You are a patent prior-art analyst and reliability engineer. Innovation claim: \"" + innovation.trim() +
                            "\". Constraints: estimated cost " + cost + " DZD, power " + power + " W, size " + size + " cm. " +
                            "Write in the same language as the innovation. Cover: (1) prior-art comparison — what similar solutions exist and what is genuinely different here, " +
                            "(2) the most likely failure modes of this design, (3) concrete engineering fixes for each failure mode, (4) what evidence/prototype test would prove novelty."
                        val outcome = GeminiClient.askOutcome(state.userGeminiApiKey, prompt, maxOutputTokens = 2048)
                        aiBusy = false
                        val text = outcome.text
                        if (text.isNullOrBlank()) aiError = outcome.error ?: msgAiFormat4 else aiAnalysis = text.trim()
                    }
                }
            }, Modifier.fillMaxWidth(), Icons.Rounded.Psychology, enabled = !aiBusy)
            if (aiBusy) AiLoadingRow(msgAiWorking4, Modifier.padding(top = 10.dp))
            aiError?.let { AiErrorBanner(it, Modifier.padding(top = 10.dp)) }
            if (aiAnalysis.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Txt(aiAnalysis, size = 13.sp)
            }
        } else {
            InventorEngine.priorArt(innovation, "energy").forEach { d ->
            Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
                Txt("★", Modifier.padding(end = 6.dp), 13.sp, color = c.gold)
                Txt(d, size = 12.sp)
            }
            }
        }
    }
}

// ── 7) INAPI & ONDA Drafter ───────────────────────────────────

@Composable
private fun InapiTab(state: AppState, context: Context, onExportToPresenter: () -> Unit) {
    val d = state.data
    val c = LocalAurora.current
    var title by remember { mutableStateOf("") }
    var field by remember { mutableStateOf("") }
    var problem by remember { mutableStateOf("") }
    var innovation by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var aiClaims by remember { mutableStateOf<List<String>>(emptyList()) }
    var aiDraftText by remember { mutableStateOf("") }
    var aiBusy by remember { mutableStateOf(false) }
    var aiError by remember { mutableStateOf<String?>(null) }
    val inapiScope = rememberCoroutineScope()
    val msgMissingKey = t(
        "مفتاح Gemini مفقود — أضفه من أيقونة السحابة أعلى الشاشة",
        "Clé Gemini manquante — ajoutez-la via l'icône nuage en haut",
        "Missing Gemini key — add it via the cloud icon at the top"
    )
    val msgRequiresOnline = t(
        "صياغة البراءة الكاملة عبر الذكاء الاصطناعي تتطلب وضع أونلاين",
        "La rédaction complète du brevet via IA nécessite le mode en ligne",
        "The full AI patent draft requires Online mode"
    )
    val msgAiWorking = t("جارٍ صياغة براءة رسمية عبر Gemini…", "Rédaction du brevet via Gemini…", "Drafting a formal patent via Gemini…")
    val msgAiFormat = t("تعذّر قراءة رد Gemini — حاول مجدداً", "Réponse Gemini illisible — réessayez", "Could not read Gemini's reply — try again")

    val claims = if (aiClaims.isNotEmpty()) aiClaims else InventorEngine.claims(title, field, problem, innovation)
    val fields = InventorEngine.legalFields(title, field, problem, innovation, description)
    val msgSaved = t("تم الحفظ ✅", "Enregistré ✅", "Saved ✅")

    GlassCard {
        Txt(t("ملف INAPI رسمي", "Dossier INAPI", "Formal INAPI file"), size = 15.sp, weight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        AField(title, { title = it }, t("عنوان الاختراع", "Titre de l'invention", "Invention title"))
        Spacer(Modifier.height(6.dp))
        AField(field, { field = it }, t("المجال التقني", "Domaine technique", "Technical field"))
        Spacer(Modifier.height(6.dp))
        AField(problem, { problem = it }, t("المشكلة التقنية", "Problème technique", "Technical problem"))
        Spacer(Modifier.height(6.dp))
        AField(innovation, { innovation = it }, t("الابتكار المقدَّم", "Innovation proposée", "Proposed innovation"))
        Spacer(Modifier.height(6.dp))
        AField(description, { description = it }, t("الوصف التقني", "Description technique", "Technical description"), singleLine = false, minLines = 3)
        Spacer(Modifier.height(10.dp))
        AuroraButton(t("صياغة براءة كاملة عبر Gemini", "Rédiger le brevet complet via Gemini", "Draft full patent via Gemini"), {
            if (!state.isOnlineMode) {
                aiError = msgRequiresOnline
            } else if (state.userGeminiApiKey.isBlank()) {
                aiError = msgMissingKey
            } else {
                aiBusy = true; aiError = null
                inapiScope.launch {
                    val reply = GeminiClient.patentDraftOutcome(state.userGeminiApiKey, title, field, problem, innovation, description)
                    aiBusy = false
                    val draft = reply.value
                    if (draft == null) {
                        aiError = reply.error ?: msgAiFormat
                    } else {
                        title = draft.title; field = draft.field; problem = draft.problem
                        innovation = draft.innovation; description = draft.description
                        aiClaims = draft.claims
                        aiDraftText = buildString {
                            append(draft.title).append("\n\n")
                            append("المجال: ").append(draft.field).append("\n\n")
                            append(draft.problem).append("\n\n")
                            append(draft.description).append("\n\n")
                            draft.claims.forEachIndexed { i, cl -> append("${i + 1}. ").append(cl).append("\n") }
                        }
                    }
                }
            }
        }, Modifier.fillMaxWidth(), Icons.Rounded.AutoAwesome, filled = false, enabled = !aiBusy)
        if (aiBusy) AiLoadingRow(msgAiWorking, Modifier.padding(top = 10.dp))
        aiError?.let { AiErrorBanner(it, Modifier.padding(top = 10.dp)) }
        Spacer(Modifier.height(8.dp))
        AuroraButton(t("طباعة وثيقة INAPI", "Imprimer le dossier", "Print INAPI document"), {
            printInventionDoc(context, title, field, problem, innovation, description, claims)
        }, Modifier.fillMaxWidth(), Icons.Rounded.Print)
        Spacer(Modifier.height(8.dp))
        AuroraButton(t("تصدير إلى مُعرِض", "Exporter", "Export to Presenter"), {
            val newSlides = listOf(
                Slide(0, "الاختراع: ${title.ifBlank { "المشكلة المختارة" }}", listOf("المجال: $field", "المشكلة: $problem", "الابتكار: $innovation"), emptyList(), emptyList(), emptyList(), "focus"),
                Slide(1, "المعمارية والوصف", listOf(description.ifBlank { "جهاز إلكتروني هجين: حسّاسات → وحدة تحكم → مخرجات" }, "المواصفات: ESP32 + حساسات + توصيلة"), emptyList(), emptyList(), emptyList(), "cards"),
                Slide(0, "عناصر الحماية (Claims)", claims, emptyList(), emptyList(), emptyList(), "focus")
            )
            state.update { copy(slides = slides + newSlides, presentationTitle = title.ifBlank { "عرض الاختراع" }) }
            onExportToPresenter()
        }, Modifier.fillMaxWidth(), Icons.Rounded.AutoAwesome, filled = false)
        Spacer(Modifier.height(8.dp))
        AuroraButton(t("حفظ المشروع في المخطط المركزي", "Sauvegarder", "Save to central store"), {
            state.update { copy(inventorProjects = inventorProjects + InventorProject(Util.uid("inv"), title.ifBlank { "مشروع غير مسمى" }, field.ifBlank { "—" }, Util.today())) }
            Toast.makeText(context, msgSaved, Toast.LENGTH_SHORT).show()
        }, Modifier.fillMaxWidth(), Icons.Default.ContentCopy, filled = false)
    }

    if (aiDraftText.isNotBlank()) {
        Txt(t("المسودة الكاملة من Gemini", "Brouillon complet Gemini", "Full Gemini draft"), size = 16.sp, weight = FontWeight.Bold)
        GlassCard(padding = 14.dp) {
            Txt(aiDraftText, size = 13.sp)
        }
    }

    Txt(t("الحقول القانونية", "Champs légaux", "Legal fields"), size = 16.sp, weight = FontWeight.Bold)
    GlassCard(padding = 14.dp) {
        fields.forEach { (k, v) ->
            Row(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                Txt(k, Modifier.weight(0.42f), 13.sp, FontWeight.Bold, color = c.indigo)
                Txt(v, Modifier.weight(0.58f), 13.sp)
            }
        }
    }

    Txt(t("عناصر الحماية", "Claims", "Claims"), size = 16.sp, weight = FontWeight.Bold)
    GlassCard(padding = 14.dp) {
        claims.forEachIndexed { i, cl ->
            Row(Modifier.padding(vertical = 5.dp), verticalAlignment = Alignment.Top) {
                Txt("${i + 1}.", Modifier.padding(end = 8.dp), 13.sp, FontWeight.ExtraBold, color = c.gold)
                Txt(cl, size = 13.sp)
            }
        }
    }
}

private fun toD(s: String): Double = s.trim().replace(',', '.').toDoubleOrNull() ?: 0.0
