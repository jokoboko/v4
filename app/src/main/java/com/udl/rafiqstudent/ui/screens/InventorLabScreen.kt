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
            t("تفكير من المبادئ الأولى • 7 أدوات • دون إنترنت", "Pensée première • 7 outils • hors-ligne", "First principles • 7 tools • offline"),
            "💡"
        )
        ChipRow(tools, tab, { tab = it })

        when (tab) {
            0 -> ProblemHunterTab(state)
            1 -> TrizTab(ctx)
            2 -> WhatIfTab()
            3 -> PrototypingTab(state, ctx)
            4 -> AgentRoomTab()
            5 -> StressTestTab()
            6 -> InapiTab(state, ctx, onExportToPresenter)
        }
    }
}

// ── 1) Problem Hunter ─────────────────────────────────────────

@Composable
private fun ProblemHunterTab(state: AppState) {
    val c = LocalAurora.current
    val domains = listOf("", "energy", "agri", "health", "service")
    val domainLabels = listOf(
        t("الكل", "Tous", "All"),
        t("الطاقة", "Énergie", "Energy"),
        t("الفلاحة", "Agriculture", "Agriculture"),
        t("الصحة", "Santé", "Health"),
        t("الخدمات", "Services", "Campus Services")
    )
    var domainIdx by remember { mutableIntStateOf(0) }
    val domainKey = domains[domainIdx]
    val problems = InventorEngine.problemsFor(domainKey)
    var openIdx by remember { mutableIntStateOf(-1) }

    ChipRow(domainLabels, domainIdx, { domainIdx = it })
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

// ── 2) TRIZ & SCAMPER ─────────────────────────────────────────

@Composable
private fun TrizTab(context: Context) {
    var fieldA by remember { mutableStateOf("") }
    var fieldB by remember { mutableStateOf("") }
    var ideas by remember { mutableStateOf<List<String>>(emptyList()) }
    val c = LocalAurora.current
    val msgEnterBothDomains = t("أدخل مجاليين أولاً", "Saisissez deux domaines", "Enter both domains first")

    GlassCard {
        Txt(t("‏الحقول غير المرتبطة", "Deux domaines non liés", "Two unrelated domains"), size = 15.sp, weight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        AField(fieldA, { fieldA = it }, t("المجال الأول (مثال: حساس رطوبة)", "Domaine 1 (ex. capteur d'humidité)", "Domain 1 (e.g. humidity sensor)"))
        Spacer(Modifier.height(8.dp))
        AField(fieldB, { fieldB = it }, t("المجال الثاني (مثال: ريّ أشجار الزيتون)", "Domaine 2 (ex. irrigation d'oliviers)", "Domain 2 (e.g. olive tree irrigation)"))
        Spacer(Modifier.height(10.dp))
        AuroraButton(t("اقتراح 3 أفكار جديدة", "Idées", "Generate 3 ideas"), {
            ideas = InventorEngine.trizIdeas(fieldA, fieldB)
            if (ideas.isEmpty()) Toast.makeText(context, msgEnterBothDomains, Toast.LENGTH_SHORT).show()
        }, Modifier.fillMaxWidth(), Icons.Rounded.Lightbulb)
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
private fun WhatIfTab() {
    var concept by remember { mutableStateOf("") }
    var result by remember { mutableStateOf("") }
    GlassCard {
        Txt(t("اكتب مبدأ أو قانوناً علمياً من تخصصك", "Écrivez un principe", "Enter a scientific principle"), size = 15.sp, weight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        AField(concept, { concept = it }, t("مثال: الاحتراق / قوة الجاذبية / التبريد", "Ex. combustion / gravité", "e.g. combustion / gravity"))
        Spacer(Modifier.height(10.dp))
        AuroraButton(t("ولّد سيناريو ماذا-لو", "Générer", "Generate What-If"), { result = InventorEngine.whatIf(concept) }, Modifier.fillMaxWidth(), Icons.Rounded.Psychology)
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
        AuroraButton(t("بناء المخطط والمواصفات والكود", "Construire", "Build architecture + BOM + code"), { built = true }, Modifier.fillMaxWidth(), Icons.Rounded.Code)
    }

    if (built) {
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
private fun AgentRoomTab() {
    var problem by remember { mutableStateOf("") }
    var innovation by remember { mutableStateOf("") }
    var turns by remember { mutableStateOf<List<Triple<String, String, String>>>(emptyList()) }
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
            turns = InventorEngine.agentRoom(problem, innovation)
        }, Modifier.fillMaxWidth(), Icons.Rounded.Psychology)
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
private fun StressTestTab() {
    var cost by remember { mutableStateOf("2500") }
    var power by remember { mutableStateOf("20") }
    var size by remember { mutableStateOf("10") }
    var innovation by remember { mutableStateOf("") }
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
        InventorEngine.priorArt(innovation, "energy").forEach { d ->
            Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
                Txt("★", Modifier.padding(end = 6.dp), 13.sp, color = c.gold)
                Txt(d, size = 12.sp)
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

    val claims = InventorEngine.claims(title, field, problem, innovation)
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
