package com.udl.rafiqstudent.ui.screens

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Backup
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FileOpen
import androidx.compose.material.icons.rounded.Fullscreen
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.udl.rafiqstudent.data.AppState
import com.udl.rafiqstudent.data.BankFile
import com.udl.rafiqstudent.data.Certificate
import com.udl.rafiqstudent.data.FacilityCategory
import com.udl.rafiqstudent.data.LmdModule
import com.udl.rafiqstudent.data.Offer
import com.udl.rafiqstudent.data.Slide
import com.udl.rafiqstudent.data.UdlDataset
import com.udl.rafiqstudent.domain.CertEngine
import com.udl.rafiqstudent.domain.EligibilityEngine
import com.udl.rafiqstudent.domain.INSTITUTION_BENCHMARK
import com.udl.rafiqstudent.domain.InternshipRequestData
import com.udl.rafiqstudent.domain.LmdEngine
import com.udl.rafiqstudent.domain.QuizResult
import com.udl.rafiqstudent.domain.QuizSession
import com.udl.rafiqstudent.domain.GeminiClient
import com.udl.rafiqstudent.domain.TextTools
import com.udl.rafiqstudent.domain.MONTHLY_SCHOLARSHIP_DA
import com.udl.rafiqstudent.domain.Util
import com.udl.rafiqstudent.domain.exportBackupFile
import com.udl.rafiqstudent.domain.exportExposeToHtml
import com.udl.rafiqstudent.domain.exportExposeToPptx
import com.udl.rafiqstudent.domain.exportTextFile
import com.udl.rafiqstudent.domain.printExposePdf
import com.udl.rafiqstudent.domain.printHtml
import com.udl.rafiqstudent.domain.printInternshipRequestA4
import com.udl.rafiqstudent.ui.theme.AField
import com.udl.rafiqstudent.ui.theme.AuroraButton
import com.udl.rafiqstudent.ui.theme.BarChart
import com.udl.rafiqstudent.ui.theme.ChipRow
import com.udl.rafiqstudent.ui.theme.DarkAurora
import com.udl.rafiqstudent.ui.theme.Dim
import com.udl.rafiqstudent.ui.theme.GlassCard
import com.udl.rafiqstudent.ui.theme.LocalAurora
import com.udl.rafiqstudent.ui.theme.LocalLang
import com.udl.rafiqstudent.ui.theme.LocalRole
import com.udl.rafiqstudent.ui.theme.PieChart
import com.udl.rafiqstudent.ui.theme.Pill
import com.udl.rafiqstudent.ui.theme.ProgressBar
import com.udl.rafiqstudent.ui.theme.RadarChart
import com.udl.rafiqstudent.ui.theme.RoleNote
import com.udl.rafiqstudent.ui.theme.ScreenHeader
import com.udl.rafiqstudent.ui.theme.springPress
import com.udl.rafiqstudent.ui.theme.AiErrorBanner
import com.udl.rafiqstudent.ui.theme.AiLoadingRow
import com.udl.rafiqstudent.domain.AiCompetenceQuestion
import com.udl.rafiqstudent.ui.theme.SectionTitle
import com.udl.rafiqstudent.ui.theme.StatTile
import com.udl.rafiqstudent.ui.theme.Txt
import com.udl.rafiqstudent.ui.theme.copyToClipboard
import com.udl.rafiqstudent.ui.theme.t
import com.udl.rafiqstudent.ui.theme.toast
import com.udl.rafiqstudent.data.AppLang
import com.udl.rafiqstudent.data.AppRole
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

enum class Dest { HOME, INVENTOR, ACADEMIA, INTERNSHIP, PITCH, EXPOSE, MARKET, LOGISTICS }

// ─────────────────────────────────────────────────────────────
//  Shared helpers
// ─────────────────────────────────────────────────────────────

@Composable
fun ScreenColumn(content: @Composable ColumnScope.() -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp)
            .padding(bottom = 170.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        content = content
    )
}

@Composable
fun IconBtn(icon: ImageVector, onClick: () -> Unit, tint: Color = LocalAurora.current.text, size: Int = 38) {
    val c = LocalAurora.current
    val interactionSource = remember { MutableInteractionSource() }
    Box(
        Modifier.size(size.dp)
            .then(Modifier.springPress(interactionSource, pressedScale = 0.88f))
            .clip(CircleShape).background(c.border.copy(alpha = 0.5f))
            .clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, null, tint = tint, modifier = Modifier.size((size * 0.5f).dp))
    }
}

private fun toD(s: String): Double = s.trim().replace(',', '.').toDoubleOrNull() ?: 0.0

private fun langOf(code: String): AppLang = AppLang.from(code)

// ═════════════════════════════════════════════════════════════
//  1) HOME
// ═════════════════════════════════════════════════════════════

@Composable
fun TramLine() {
    val c = LocalAurora.current
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val lang = LocalLang.current
    val inf = rememberInfiniteTransition(label = "tram")
    val p by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(9000, easing = LinearEasing), RepeatMode.Reverse),
        label = "tramProgress"
    )
    val stations = UdlDataset.tramLine
    Column(Modifier.fillMaxWidth()) {
        Canvas(Modifier.fillMaxWidth().height(36.dp)) {
            val n = stations.size
            val slot = size.width / n
            fun x(i: Float): Float {
                val raw = slot * (i + 0.5f)
                return if (rtl) size.width - raw else raw
            }
            val y = size.height / 2f
            val tp = p * (n - 1)
            drawLine(c.indigo.copy(alpha = 0.45f), Offset(x(0f), y), Offset(x(n - 1f), y), 8f, StrokeCap.Round)
            drawLine(c.coral, Offset(x(0f), y), Offset(x(tp), y), 8f, StrokeCap.Round)
            for (i in 0 until n) {
                val center = Offset(x(i.toFloat()), y)
                drawCircle(if (i <= tp) c.coral else c.card, 10f, center)
                drawCircle(c.indigo, 10f, center, style = Stroke(4f))
            }
            drawCircle(c.gold, 14f, Offset(x(tp), y))
            drawCircle(Color.White, 5f, Offset(x(tp), y))
        }
        Row(Modifier.fillMaxWidth()) {
            stations.forEach { s ->
                Txt(
                    if (lang == AppLang.AR) s.nameAr else s.nameFr,
                    Modifier.weight(1f).padding(horizontal = 1.dp),
                    size = 9.sp, align = TextAlign.Center, color = c.textDim, maxLines = 3
                )
            }
        }
    }
}

@Composable
fun HomeScreen(state: AppState, go: (Dest) -> Unit) {
    val d = state.data
    val ctx = LocalContext.current
    val c = LocalAurora.current
    val role = LocalRole.current
    val lang = LocalLang.current
    val annual = LmdEngine.annualAverage(d.modules)

    val msgSaved = t("تم حفظ النسخة الاحتياطية ✅", "Sauvegarde enregistrée ✅", "Backup saved ✅")
    val msgRestored = t("تمت استعادة البيانات بنجاح ✅", "Données restaurées ✅", "Data restored ✅")
    val msgFail = t("تعذّر تنفيذ العملية ❌", "Opération impossible ❌", "Operation failed ❌")

    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri: Uri? ->
        if (uri != null) {
            try {
                ctx.contentResolver.openOutputStream(uri)?.use { it.write(state.exportJson().toByteArray(Charsets.UTF_8)) }
                toast(ctx, msgSaved)
            } catch (e: Exception) {
                toast(ctx, msgFail)
            }
        }
    }
    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            try {
                val text = ctx.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
                toast(ctx, if (state.importJson(text)) msgRestored else msgFail)
            } catch (e: Exception) {
                toast(ctx, msgFail)
            }
        }
    }

    ScreenColumn {
        // Welcome card
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Pill(t("القرار الوزاري 1275", "Arrêté ministériel 1275", "Ministerial Decision 1275"), c.gold)
                Spacer(Modifier.width(8.dp))
                Pill(role.emoji + " " + role.label(lang), c.indigo)
            }
            Txt(
                t("مرحباً ${d.studentName.ifBlank { "بك" }} 👋", "Bonjour ${d.studentName.ifBlank { "" }} 👋", "Welcome ${d.studentName} 👋"),
                Modifier.padding(top = 10.dp), 24.sp, FontWeight.ExtraBold
            )
            Dim(
                t(
                    "رفيق الطالب SBA — جامعة جيلالي ليابس، سيدي بلعباس • يعمل 100% بدون إنترنت",
                    "Compagnon de l'étudiant SBA — Université Djillali Liabès • 100% hors-ligne",
                    "Student Companion SBA — Djillali Liabès University • 100% offline"
                ), size = 13.sp
            )
        }

        // Profile editor
        if (role == AppRole.STUDENT || role == AppRole.SUPERVISOR || role == AppRole.COMPANY) {
            var edit by remember { mutableStateOf(d.studentName.isBlank() && d.companyName.isBlank()) }
            GlassCard {
                Row(Modifier.fillMaxWidth().clickable { edit = !edit }, verticalAlignment = Alignment.CenterVertically) {
                    Txt(
                        if (role == AppRole.COMPANY) t("🏢 ملف المؤسسة", "🏢 Profil entreprise", "🏢 Company profile")
                        else t("🪪 ملفي الشخصي", "🪪 Mon profil", "🪪 My profile"),
                        Modifier.weight(1f), 16.sp, FontWeight.Bold
                    )
                    Dim(if (edit) "▲" else "▼", size = 14.sp)
                }
                if (edit) {
                    Spacer(Modifier.height(8.dp))
                    when (role) {
                        AppRole.COMPANY -> AField(d.companyName, { v -> state.update { copy(companyName = v) } }, t("اسم المؤسسة", "Nom de l'entreprise", "Company name"))
                        AppRole.SUPERVISOR -> AField(d.supervisorName, { v -> state.update { copy(supervisorName = v) } }, t("اسم الأستاذ المشرف", "Nom de l'encadreur", "Supervisor name"))
                        else -> {
                            AField(d.studentName, { v -> state.update { copy(studentName = v) } }, t("الاسم واللقب", "Nom et prénom", "Full name"))
                            Spacer(Modifier.height(8.dp))
                            AField(d.matricule, { v -> state.update { copy(matricule = v) } }, t("رقم التسجيل", "Matricule", "Student ID"))
                            Spacer(Modifier.height(8.dp))
                            AField(d.specialty, { v -> state.update { copy(specialty = v) } }, t("التخصص", "Spécialité", "Major"))
                            Spacer(Modifier.height(8.dp))
                            val faculties = UdlDataset.facilities.filter { it.category == FacilityCategory.FACULTY }
                            val idx = faculties.indexOfFirst { it.nameAr == d.faculty }
                            ChipRow(
                                faculties.map { if (lang == AppLang.AR) it.nameAr.removePrefix("كلية ") else it.nameFr.removePrefix("Faculté ").take(24) },
                                idx, { i -> state.update { copy(faculty = faculties[i].nameAr) } }
                            )
                            Spacer(Modifier.height(8.dp))
                            val levels = listOf("L1", "L2", "L3", "M1", "M2")
                            ChipRow(levels, levels.indexOf(d.level), { i -> state.update { copy(level = levels[i]) } })
                        }
                    }
                }
            }
        }

        // Role-specific live status
        GlassCard {
            when (role) {
                AppRole.STUDENT -> {
                    Txt(t("📊 حالتي الحية", "📊 Mon état en direct", "📊 My live status"), size = 16.sp, weight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile(annual.toInt(), "/20", t("معدل LMD", "Moyenne LMD", "LMD avg"), Modifier.weight(1f))
                        StatTile(d.cert?.score?.toInt() ?: 0, "%", t("شهادة الكفاءة", "Certificat", "Certificate"), Modifier.weight(1f))
                        StatTile(d.savedOffers.size, "", t("عروض محفوظة", "Offres", "Saved offers"), Modifier.weight(1f))
                    }
                    Dim(
                        if (d.cert != null) d.cert.code else t("لم تجتز اختبار الكفاءة بعد", "Test non passé", "Assessment not taken yet"),
                        Modifier.padding(top = 8.dp)
                    )
                }
                AppRole.SUPERVISOR -> {
                    Txt(t("👨‍🏫 لوحة الأستاذ المشرف", "👨‍🏫 Espace encadreur", "👨‍🏫 Supervisor panel"), size = 16.sp, weight = FontWeight.Bold)
                    Dim(t("اعتمد طلبات التربص (التوقيع باسمك)، وانشر الدروس والامتحانات في بنك المحاضرات.", "Validez les demandes de stage et publiez des cours.", "Endorse internship requests and publish course material."), Modifier.padding(top = 4.dp))
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile(d.userBank.size, "", t("ملفات منشورة", "Fichiers publiés", "Published files"), Modifier.weight(1f))
                        StatTile(d.cert?.score?.toInt() ?: 0, "%", t("نتيجة الطالب", "Score étudiant", "Student score"), Modifier.weight(1f))
                    }
                }
                AppRole.COMPANY -> {
                    Txt(t("🏢 لوحة المؤسسة", "🏢 Espace entreprise", "🏢 Company panel"), size = 16.sp, weight = FontWeight.Bold)
                    Dim(t("انشر عروض التربص وتحقق من رموز الشهادات رياضياً وفورياً.", "Publiez des offres et vérifiez les certificats instantanément.", "Publish offers and verify certificate codes instantly."), Modifier.padding(top = 4.dp))
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile(d.userOffers.size, "", t("عروضي", "Mes offres", "My offers"), Modifier.weight(1f))
                        StatTile(UdlDataset.offers.size, "", t("عروض المنصة", "Offres plateforme", "Platform offers"), Modifier.weight(1f))
                    }
                }
                AppRole.COMMITTEE -> {
                    val filled = UdlDataset.bmcBlocks.count { (k, v) -> (d.bmc[k] ?: v).isNotBlank() }
                    Txt(t("⚖️ لوحة لجنة القرار 1275", "⚖️ Espace comité 1275", "⚖️ Committee 1275 panel"), size = 16.sp, weight = FontWeight.Bold)
                    Dim(t("راجع نموذج العمل (BMC) والتحليلات الحية في شاشة «القرار 1275».", "Consultez le BMC et les analyses dans l'écran 1275.", "Review the BMC and live analytics in the 1275 screen."), Modifier.padding(top = 4.dp))
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatTile(filled, "/9", t("محاور BMC", "Blocs BMC", "BMC blocks"), Modifier.weight(1f))
                        StatTile(d.earnings, "", t("أرباح المنصة", "Gains", "Earnings"), Modifier.weight(1f))
                    }
                    AuroraButton(t("افتح ملف القرار 1275", "Ouvrir le dossier 1275", "Open 1275 file"), { go(Dest.PITCH) }, Modifier.fillMaxWidth().padding(top = 8.dp))
                }
            }
        }

        // ── Branch 1: Onboarding path + eligibility (spec Branch 1) ──
        SectionTitle(t("🗺️ مسار الطالب الجديد", "🗺️ Parcours du nouvel étudiant", "🗺️ New student roadmap"))
        var openStep by remember { mutableIntStateOf(-1) }
        val roadmapSteps = UdlDataset.roadmap
        val roadProgress = d.roadmapDone.size.toFloat() / roadmapSteps.size
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Txt(t("التقدم: ", "Progression: ", "Progress: ") + d.roadmapDone.size + " / " + roadmapSteps.size, size = 16.sp, weight = FontWeight.Bold)
                Spacer(Modifier.weight(1f))
                Pill(Math.round(roadProgress * 100).toString() + "%", c.gold)
            }
            Spacer(Modifier.height(8.dp))
            ProgressBar(roadProgress, color = c.coral)
        }
        roadmapSteps.forEachIndexed { i, s ->
            val done = i in d.roadmapDone
            GlassCard(padding = 14.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked, null,
                        tint = if (done) c.good else c.textDim,
                        modifier = Modifier.size(26.dp).clickable { state.update { copy(roadmapDone = if (done) roadmapDone - i else roadmapDone + i) } }
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f).clickable { openStep = if (openStep == i) -1 else i }) {
                        Txt("${i + 1}. " + when (lang) { AppLang.AR -> s.titleAr; AppLang.FR -> s.titleFr; AppLang.EN -> s.titleEn }, size = 15.sp, weight = FontWeight.Bold)
                        Dim(t("اضغط لعرض الوثائق المطلوبة", "Touchez pour les documents", "Tap for required documents"), size = 11.sp)
                    }
                }
                if (openStep == i) {
                    Spacer(Modifier.height(8.dp))
                    s.docs.forEach { Txt("📄 $it", Modifier.padding(vertical = 2.dp), 13.sp) }
                }
            }
        }

        // Eligibility calculator (spec Branch 1: distance + income + gender)
        var distanceText by remember { mutableStateOf(d.distanceKm.takeIf { it > 0 }?.toString() ?: "") }
        var incomeText by remember { mutableStateOf(d.parentIncomeDZD.takeIf { it > 0 }?.toString() ?: "") }
        var repeated by remember { mutableIntStateOf(0) }
        val distance = toD(distanceText).toInt()
        val income = toD(incomeText).toInt()
        val elig = EligibilityEngine.compute(distance, d.female, repeated, income)
        GlassCard {
            Txt(t("🧮 حاسبة الأهلية — الإيواء والنقل والمنحة", "🧮 Calculateur d'éligibilité", "🧮 Eligibility calculator"), size = 16.sp, weight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) {
                    AField(distanceText, { distanceText = it; state.update { copy(distanceKm = toD(it).toInt()) } }, t("المسافة عن الجامعة (كم)", "Distance (km)", "Distance (km)"), numeric = true)
                }
                Box(Modifier.weight(1f)) {
                    AField(incomeText, { incomeText = it; state.update { copy(parentIncomeDZD = toD(it).toInt()) } }, t("دخل الوالدين السنوي دج", "Revenu annuel DA", "Annual income DZD"), numeric = true)
                }
            }
            Spacer(Modifier.height(8.dp))
            ChipRow(listOf(t("ذكر", "Garçon", "Male"), t("أنثى", "Fille", "Female")), if (d.female) 1 else 0, { i -> state.update { copy(female = i == 1) } })
            Spacer(Modifier.height(8.dp))
            Dim(t("سنوات الإعادة", "Redoublements", "Repeated years"))
            ChipRow(listOf("0", "1", "2+"), repeated, { repeated = it })
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Txt(t("الإيواء الجامعي (≥ ${elig.housingThreshold} كم)", "Hébergement (≥ ${elig.housingThreshold} km)", "Housing (≥ ${elig.housingThreshold} km)"), Modifier.weight(1f), 13.sp)
                Pill(if (elig.housing) t("مؤهل ✅", "Éligible ✅", "Eligible ✅") else t("غير مؤهل ❌", "Non éligible ❌", "Not eligible ❌"), if (elig.housing) c.good else c.bad)
            }
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Txt(t("النقل الجامعي (≥ 5 كم)", "Transport (≥ 5 km)", "Transport (≥ 5 km)"), Modifier.weight(1f), 13.sp)
                Pill(if (elig.transport) t("مؤهل ✅", "Éligible ✅", "Eligible ✅") else t("غير مؤهل ❌", "Non éligible ❌", "Not eligible ❌"), if (elig.transport) c.good else c.bad)
            }
            Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Txt(t("المنحة الجامعية (دخل ≤ ${EligibilityEngine.INCOME_CEILING / 1000} ألف دج)", "Bourse (revenu ≤ ${EligibilityEngine.INCOME_CEILING / 1000}k DA)", "Scholarship (income ≤ ${EligibilityEngine.INCOME_CEILING / 1000}k DZD)"), Modifier.weight(1f), 13.sp)
                Pill(if (elig.scholarship) t("مؤهل ✅", "Éligible ✅", "Eligible ✅") else t("غير مؤهل ❌", "Non éligible ❌", "Not eligible ❌"), if (elig.scholarship) c.good else c.bad)
            }
            if (elig.scholarship) {
                Txt(t("💰 ${MONTHLY_SCHOLARSHIP_DA} دج / شهر • ${MONTHLY_SCHOLARSHIP_DA * 10} دج لسنة من 10 أشهر", "💰 ${MONTHLY_SCHOLARSHIP_DA} DA / mois • ${MONTHLY_SCHOLARSHIP_DA * 10} DA / 10 mois", "💰 ${MONTHLY_SCHOLARSHIP_DA} DZD / month • ${MONTHLY_SCHOLARSHIP_DA * 10} DZD over 10 months"), Modifier.padding(top = 8.dp), 15.sp, FontWeight.Bold, color = c.gold)
            }
            val reqDocs = buildList {
                if (elig.housing) addAll(listOf("ملف ONOU", "شهادة إقامة", "شهادة طبية", "شهادة ميلاد رقم 12"))
                if (elig.scholarship) addAll(listOf("شهادة التسجيل", "صورة لبطاقة التعريف", "حساب الدخل السنوي"))
                if (elig.transport) add("بطاقة النقل الجامعي")
            }
            if (reqDocs.isNotEmpty()) {
                Spacer(Modifier.height(8.dp))
                Txt(t("الوثائق المطلوبة", "Documents requis", "Required documents"), size = 13.sp, weight = FontWeight.Bold, color = c.indigo)
                reqDocs.forEach { Txt("📄 $it", Modifier.padding(vertical = 2.dp), 12.sp) }
            }
        }

        // Backup & restore
        GlassCard {
            Txt(t("💾 النسخ الاحتياطي والاستعادة (JSON)", "💾 Sauvegarde & restauration (JSON)", "💾 Backup & restore (JSON)"), size = 16.sp, weight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AuroraButton(t("حفظ", "Enregistrer", "Save"), { exportLauncher.launch("rafiq_backup_" + Util.today() + ".json") }, Modifier.weight(1f), Icons.Rounded.Backup)
                AuroraButton(t("استعادة", "Restaurer", "Restore"), { importLauncher.launch("*/*") }, Modifier.weight(1f), Icons.Rounded.Restore, filled = false)
                AuroraButton(t("مشاركة", "Partager", "Share"), { exportBackupFile(ctx, state.exportJson()) }, Modifier.weight(1f), Icons.Rounded.Share, filled = false)
            }
        }

        // Tram
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Txt("🚋", size = 22.sp)
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Txt(t("ترامواي سيدي بلعباس", "Tramway de Sidi Bel Abbès", "Sidi Bel Abbès Tramway"), size = 16.sp, weight = FontWeight.Bold)
                    Dim(t("الخط الحقيقي • ${UdlDataset.TRAM_LENGTH_KM} كم • 6 محطات", "Ligne réelle • ${UdlDataset.TRAM_LENGTH_KM} km • 6 stations", "Real line • ${UdlDataset.TRAM_LENGTH_KM} km • 6 stops"))
                }
            }
            Spacer(Modifier.height(8.dp))
            TramLine()
        }

        // Live counters
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            StatTile(28, "", t("مرفق", "services", "facilities"), Modifier.weight(1f))
            StatTile(4, "", t("محاور كفاءة", "axes", "skill axes"), Modifier.weight(1f))
            StatTile(80, "%", t("حصة المؤلف", "auteur", "author share"), Modifier.weight(1f))
        }

        // Quick access
        SectionTitle(t("الوصول السريع", "Accès rapide", "Quick access"))
        val quick = listOf(
            Triple(Dest.INTERNSHIP, "💼", t("التربصات", "Stages", "Internships")),
            Triple(Dest.EXPOSE, "🎞️", t("مُعرِض", "Mu'ridh", "Mu'ridh")),
            Triple(Dest.ACADEMIA, "🎓", t("الأكاديميا", "Académie", "Academia")),
            Triple(Dest.MARKET, "🛒", t("السوق 80/20", "Marché 80/20", "Market 80/20")),
            Triple(Dest.INVENTOR, "💡", t("مختبر المخترع", "Laboratoire de l'inventeur", "Inventor Lab")),
            Triple(Dest.LOGISTICS, "📍", t("المرافق والسكن", "Services & logement", "Services & housing")),
            Triple(Dest.PITCH, "⚖️", t("القرار 1275", "Décision 1275", "Decision 1275")),
            Triple(Dest.HOME, "🌐", t("3 لغات • 4 أدوار", "3 langues • 4 rôles", "3 langs • 4 roles"))
        )
        quick.chunked(2).forEach { rowItems ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                rowItems.forEach { (dest, emoji, label) ->
                    GlassCard(Modifier.weight(1f), onClick = { go(dest) }, padding = 14.dp) {
                        Txt(emoji, size = 26.sp)
                        Txt(label, Modifier.padding(top = 4.dp), 14.sp, FontWeight.Bold)
                    }
                }
            }
        }
    }
}

// ═════════════════════════════════════════════════════════════
//  2) INTERNSHIPS
// ═════════════════════════════════════════════════════════════

@Composable
private fun QuizRunner(session: QuizSession) {
    val c = LocalAurora.current
    val lang = LocalLang.current
    session.current?.let { q ->
        var remaining by remember(q.id) { mutableIntStateOf(session.secondsPerQuestion) }
        LaunchedEffect(q.id) {
            while (remaining > 0) {
                delay(1000)
                remaining--
            }
            session.timeout()
        }
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Pill(t("السؤال ", "Question ", "Question ") + (session.answeredCount + 1) + "/" + session.total, c.indigo)
                Spacer(Modifier.width(8.dp))
                Pill(when (q.level) {
                    1 -> t("مبتدئ", "Débutant", "Beginner")
                    2 -> t("متوسط", "Intermédiaire", "Intermediate")
                    else -> t("متقدم", "Avancé", "Advanced")
                }, if (q.level == 1) c.good else if (q.level == 2) c.gold else c.bad)
                Spacer(Modifier.weight(1f))
                Icon(Icons.Rounded.Timer, null, tint = if (remaining <= 10) c.bad else c.coral, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Txt("$remaining s", size = 14.sp, weight = FontWeight.Bold, color = if (remaining <= 10) c.bad else c.text)
            }
            Spacer(Modifier.height(8.dp))
            ProgressBar(remaining / session.secondsPerQuestion.toFloat(), color = if (remaining <= 10) c.bad else c.coral)
            Spacer(Modifier.height(12.dp))
            Txt(q.text, size = 16.sp, weight = FontWeight.Bold)
            Spacer(Modifier.height(10.dp))
            q.options.forEachIndexed { i, opt ->
                Box(
                    Modifier.padding(vertical = 4.dp).fillMaxWidth().clip(RoundedCornerShape(14.dp))
                        .background(c.border.copy(alpha = 0.35f))
                        .border(1.dp, c.border, RoundedCornerShape(14.dp))
                        .clickable { session.answer(i) }.padding(12.dp)
                ) {
                    Txt(opt, size = 14.sp)
                }
            }
            Dim(
                when (lang) {
                    AppLang.AR -> "3 مستويات تكيفية (مبتدئ/متوسط/متقدم) — إجابتان صحيحتان متتاليتان ترفع المستوى"
                    AppLang.FR -> "3 niveaux adaptatifs (débutant/intermédiaire/avancé) — 2 réponses correctes de suite"
                    AppLang.EN -> "3 adaptive tiers (beginner/intermediate/advanced) — 2 consecutive correct"
                }, Modifier.padding(top = 6.dp), 11.sp
            )
        }
    }
}

@Composable
fun InternshipScreen(state: AppState, onOpenModeSettings: () -> Unit = {}) {
    val d = state.data
    val ctx = LocalContext.current
    val c = LocalAurora.current
    val role = LocalRole.current
    val lang = LocalLang.current

    val tabIds = when (role) {
        AppRole.STUDENT -> listOf("offers", "test", "cert")
        AppRole.SUPERVISOR -> listOf("offers", "cert", "verify")
        AppRole.COMPANY -> listOf("offers", "publish", "verify")
        AppRole.COMMITTEE -> listOf("offers", "verify")
    }
    val tabLabels = tabIds.map {
        when (it) {
            "offers" -> t("العروض", "Offres", "Offers")
            "test" -> t("اختبار الكفاءة", "Test", "Assessment")
            "cert" -> t("شهادتي وطلبي", "Certificat & demande", "Certificate & request")
            "publish" -> t("نشر عرض", "Publier", "Publish")
            else -> t("التحقق", "Vérifier", "Verify")
        }
    }
    var tab by remember(role) { mutableIntStateOf(0) }
    val current = tabIds.getOrElse(tab) { "offers" }

    val trackNames = UdlDataset.trackNames.map { if (lang == AppLang.AR) it.first else if (lang == AppLang.FR) it.second else it.third }
    val allOffers = UdlDataset.offers + d.userOffers
    val msgNeedCert = t("اجتز اختبار الكفاءة أولاً لإرفاق الشهادة", "Passez d'abord le test", "Take the assessment first")

    fun requestFor(o: Offer) = InternshipRequestData(
        d.studentName, d.matricule, d.faculty, d.specialty, d.level, o.company, o.title, o.duration,
        d.cert?.code ?: "—", d.cert?.score ?: 0.0, d.supervisorName
    )

    ScreenColumn {
        ScreenHeader(
            t("التربصات والكفاءات", "Stages & compétences", "Internships & skills"),
            t("اختبار تكيفي • شهادة موثقة • طلب A4 رسمي", "Test adaptatif • certificat vérifié • demande A4", "Adaptive test • verified certificate • A4 request"),
            "💼"
        )
        ChipRow(tabLabels, tab, { tab = it })

        when (current) {
            "offers" -> {
                var filter by remember { mutableIntStateOf(0) }
                ChipRow(listOf(t("الكل", "Tous", "All")) + trackNames.map { it.substringBefore("(").trim().take(22) }, filter, { filter = it })
                val list = allOffers.filter { filter == 0 || it.field == filter - 1 }
                if (list.isEmpty()) Dim(t("لا توجد عروض في هذا المسار.", "Aucune offre.", "No offers."))
                list.forEach { o ->
                    GlassCard {
                        Txt(o.company, size = 15.sp, weight = FontWeight.Bold)
                        Txt(o.title, Modifier.padding(top = 2.dp), 13.sp)
                        Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Pill(trackNames[o.field].substringBefore("(").trim().take(18), c.indigo)
                            Pill(o.duration, c.coral)
                            Pill(o.commune, c.good)
                        }
                        Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (role == AppRole.STUDENT) {
                                val saved = o.id in d.savedOffers
                                AuroraButton(
                                    if (saved) t("محفوظ", "Enregistré", "Saved") else t("حفظ", "Enregistrer", "Save"),
                                    { state.update { copy(savedOffers = if (saved) savedOffers - o.id else savedOffers + o.id) } },
                                    Modifier.weight(1f), if (saved) Icons.Rounded.Bookmark else Icons.Rounded.BookmarkBorder, filled = false
                                )
                            }
                            if (role == AppRole.STUDENT || role == AppRole.SUPERVISOR) {
                                AuroraButton(t("طلب A4", "Demande A4", "A4 request"), {
                                    if (d.cert == null) toast(ctx, msgNeedCert) else printInternshipRequestA4(ctx, requestFor(o))
                                }, Modifier.weight(1f), Icons.Rounded.Print)
                            }
                            if (role == AppRole.COMPANY && o.mine) {
                                AuroraButton(t("حذف", "Supprimer", "Delete"), {
                                    state.update { copy(userOffers = userOffers.filter { it.id != o.id }) }
                                }, Modifier.weight(1f), Icons.Rounded.Delete, filled = false)
                            }
                        }
                    }
                }
            }

            "test" -> {
                // ── Competence test: manual free-text specialty, 100% online AI exam ──
                var specialty by remember { mutableStateOf(d.specialty) }
                var loading by remember { mutableStateOf(false) }
                var aiError by remember { mutableStateOf<String?>(null) }
                var question by remember { mutableStateOf<AiCompetenceQuestion?>(null) }
                var questionTier by remember { mutableIntStateOf(1) }
                var selected by remember { mutableStateOf<Int?>(null) }
                var tier by remember { mutableIntStateOf(1) }
                var streak by remember { mutableIntStateOf(0) }
                var answered by remember { mutableIntStateOf(0) }
                var correctCount by remember { mutableIntStateOf(0) }
                var earned by remember { mutableStateOf(0.0) }
                var possible by remember { mutableStateOf(0.0) }
                var history by remember { mutableStateOf<List<String>>(emptyList()) }
                var finished by remember { mutableStateOf(false) }
                var finalScore by remember { mutableStateOf(0.0) }
                val examScope = rememberCoroutineScope()
                val totalQ = 9
                val msgMissingKey = t(
                    "مفتاح Gemini مفقود — أضفه من أيقونة السحابة أعلى الشاشة",
                    "Clé Gemini manquante — ajoutez-la via l'icône nuage en haut",
                    "Missing Gemini key — add it via the cloud icon at the top"
                )
                val msgNeedOnline = t(
                    "اختبار الكفاءة بتخصص مخصص يتطلب وضع أونلاين",
                    "Le test par spécialité personnalisée nécessite le mode en ligne",
                    "The custom-specialty competence test requires Online Mode"
                )
                val msgNeedSpecialty = t("اكتب تخصصك أو الدور الوظيفي المستهدف أولاً", "Écrivez d'abord votre spécialité ou le poste visé", "Type your specialty or target job role first")
                val msgGenerating = t("جارٍ توليد سؤال في تخصصك عبر Gemini…", "Génération d'une question via Gemini…", "Generating a question in your specialty via Gemini…")
                val msgAiFormat = t("تعذّر قراءة رد Gemini — حاول مجدداً", "Réponse Gemini illisible — réessayez", "Could not read Gemini's reply — try again")

                val tierNames = listOf(
                    t("Tier 1: مبتدئ", "Tier 1: Débutant", "Tier 1: Beginner"),
                    t("Tier 2: متوسط", "Tier 2: Intermédiaire", "Tier 2: Intermediate"),
                    t("Tier 3: متقدم", "Tier 3: Avancé", "Tier 3: Advanced")
                )
                fun tierName(t: Int) = tierNames[t.coerceIn(1, 3) - 1]
                fun tierPoints(t: Int) = when (t) { 1 -> 1.0; 2 -> 1.5; else -> 2.0 }

                fun fetchNext() {
                    when {
                        specialty.isBlank() -> aiError = msgNeedSpecialty
                        !state.isOnlineMode -> aiError = msgNeedOnline
                        state.userGeminiApiKey.isBlank() -> aiError = msgMissingKey
                        else -> {
                            loading = true; aiError = null; selected = null
                            val askedTier = tier
                            val askedHistory = history
                            examScope.launch {
                                val reply = GeminiClient.competenceQuestionOutcome(
                                    state.userGeminiApiKey, specialty.trim(), askedTier, askedHistory
                                )
                                loading = false
                                val q = reply.value
                                if (q == null) {
                                    aiError = reply.error ?: msgAiFormat
                                } else {
                                    question = q
                                    questionTier = askedTier
                                    history = history + q.question
                                }
                            }
                        }
                    }
                }

                fun answerOption(idx: Int) {
                    val q = question ?: return
                    if (selected != null) return
                    selected = idx
                    val ok = idx == q.correctIndex
                    val pts = tierPoints(questionTier)
                    possible += pts
                    if (ok) { earned += pts; correctCount++ }
                    answered++
                    if (ok) {
                        streak++
                        if (streak >= 2) { tier = (tier + 1).coerceAtMost(3); streak = 0 }
                    } else {
                        streak = 0
                        tier = (tier - 1).coerceAtLeast(1)
                    }
                }

                fun finishExam() {
                    val score = if (possible > 0) earned / possible * 100.0 else 0.0
                    val academic = if (answered > 0) correctCount.toDouble() / answered * 100.0 else 0.0
                    finalScore = score
                    // Single-domain AI exam: overall score reported across the certificate axes.
                    val code = CertEngine.issue(d.matricule, d.studentName, -1, score)
                    state.update {
                        copy(
                            specialty = specialty.trim(),
                            cert = Certificate(code, -1, score, score, score, score, academic, Util.today())
                        )
                    }
                    finished = true
                }

                if (finished) {
                    GlassCard {
                        Txt(t("🎉 النتيجة النهائية", "🎉 Résultat final", "🎉 Final result"), size = 16.sp, weight = FontWeight.Bold)
                        Txt(Util.fmt2(finalScore) + " / 100", Modifier.padding(top = 4.dp), 34.sp, FontWeight.ExtraBold, color = c.coral)
                        Txt("${specialty.trim()} • $correctCount/$answered • ${tierName(tier)}", Modifier.padding(top = 4.dp), 13.sp, color = c.textDim)
                        Dim(t("تم إصدار شهادة الكفاءة وحفظها. انتقل إلى «شهادتي وطلبي».", "Certificat émis et enregistré.", "Certificate issued and saved. Open 'My certificate & request'."), Modifier.padding(top = 8.dp))
                        AuroraButton(t("إعادة الاختبار", "Refaire", "Retake"), {
                            finished = false; question = null; selected = null; aiError = null
                            tier = 1; streak = 0; answered = 0; correctCount = 0
                            earned = 0.0; possible = 0.0; history = emptyList(); finalScore = 0.0
                        }, Modifier.fillMaxWidth().padding(top = 8.dp), filled = false)
                    }
                } else if (question == null) {
                    GlassCard {
                        Txt(t("اختبار الكفاءة — تخصصك أنت من يحدده", "Test de compétence — votre spécialité", "Competence test — your specialty"), size = 16.sp, weight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        AField(specialty, { specialty = it }, t("اكتب تخصصك أو الدور الوظيفي المستهدف (مثال: إدارة الموارد البشرية)", "Écrivez votre spécialité ou le poste visé (ex. RH)", "Type your specialty or target job role (e.g. Human Resources)"), modifier = Modifier.testTag("specialtyField"), singleLine = false, minLines = 2)
                        Spacer(Modifier.height(8.dp))
                        if (!state.isOnlineMode) {
                            Box(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                                    .background(c.gold.copy(alpha = 0.14f))
                                    .border(1.dp, c.gold.copy(alpha = 0.5f), RoundedCornerShape(14.dp))
                                    .padding(12.dp)
                            ) {
                                Column {
                                    Txt(msgNeedOnline, size = 14.sp, weight = FontWeight.Bold, color = c.gold)
                                    Dim(t("الأسئلة تُولَّد خصيصاً لتخصصك المكتوب عبر Gemini — فعّل وضع أونلاين بمفتاحك الشخصي للبدء.", "Les questions sont générées pour votre spécialité via Gemini — activez le mode en ligne avec votre clé personnelle.", "Questions are generated for your typed specialty via Gemini — enable Online mode with your personal key to start."), Modifier.padding(top = 4.dp))
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            AuroraButton(t("فتح إعدادات المفتاح (وضع أونلاين)", "Ouvrir les réglages de la clé (mode en ligne)", "Open key settings (Online mode)"), { onOpenModeSettings() }, Modifier.fillMaxWidth(), Icons.Rounded.Cloud)
                        } else {
                            Dim(t("Tier 1: مبتدئ → Tier 2: متوسط → Tier 3: متقدم • إجابتان صحيحتان متتاليتان تصعدان المستوى، والخطأ ينزل مستوى • 9 أسئلة من Gemini", "Tier 1 débutant → Tier 2 intermédiaire → Tier 3 avancé • 9 questions Gemini", "Tier 1 Beginner → Tier 2 Intermediate → Tier 3 Advanced • 9 Gemini questions"), size = 12.sp)
                            Spacer(Modifier.height(10.dp))
                            if (loading) {
                                AiLoadingRow(msgGenerating, Modifier.padding(bottom = 8.dp))
                            } else {
                                AuroraButton(t("بدء الاختبار", "Commencer le test", "Start test"), { fetchNext() }, Modifier.fillMaxWidth().testTag("startCompetenceBtn"), Icons.Rounded.Timer, enabled = specialty.isNotBlank())
                            }
                        }
                        aiError?.let { AiErrorBanner(it, Modifier.padding(top = 10.dp)) }
                    }
                } else {
                    val q = question!!
                    GlassCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Pill("${t("السؤال", "Question", "Question")} ${answered + 1}/$totalQ", c.indigo)
                            Spacer(Modifier.width(8.dp))
                            Pill(tierName(questionTier), if (questionTier == 1) c.good else if (questionTier == 2) c.gold else c.bad)
                            Spacer(Modifier.weight(1f))
                            Pill(specialty.trim().take(20), c.coral)
                        }
                        Spacer(Modifier.height(8.dp))
                        ProgressBar(answered / totalQ.toFloat())
                        Spacer(Modifier.height(12.dp))
                        Txt(q.question, size = 16.sp, weight = FontWeight.Bold)
                        Spacer(Modifier.height(10.dp))
                        q.options.forEachIndexed { i, opt ->
                            val chosen = selected == i
                            val isCorrect = i == q.correctIndex
                            val bg = when {
                                selected != null && isCorrect -> c.good.copy(alpha = 0.18f)
                                selected != null && chosen -> c.bad.copy(alpha = 0.18f)
                                else -> c.border.copy(alpha = 0.35f)
                            }
                            val edge = when {
                                selected != null && isCorrect -> c.good
                                selected != null && chosen -> c.bad
                                else -> c.border
                            }
                            Box(
                                Modifier.padding(vertical = 4.dp).fillMaxWidth().clip(RoundedCornerShape(14.dp))
                                    .background(bg)
                                    .border(1.5.dp, edge, RoundedCornerShape(14.dp))
                                    .clickable(enabled = selected == null) { answerOption(i) }.padding(12.dp)
                            ) {
                                Txt(opt, size = 14.sp)
                            }
                        }
                        if (selected != null) {
                            val ok = selected == q.correctIndex
                            Spacer(Modifier.height(8.dp))
                            Box(
                                Modifier.fillMaxWidth().clip(RoundedCornerShape(14.dp))
                                    .background(if (ok) c.good.copy(alpha = 0.13f) else c.bad.copy(alpha = 0.13f))
                                    .border(1.dp, if (ok) c.good else c.bad, RoundedCornerShape(14.dp))
                                    .padding(12.dp)
                            ) {
                                Column {
                                    Txt(
                                        if (ok) t("✅ إجابة صحيحة", "✅ Bonne réponse", "✅ Correct answer")
                                        else t("❌ إجابة خاطئة — الصحيحة: ${q.options[q.correctIndex]}", "❌ Mauvaise réponse — correcte : ${q.options[q.correctIndex]}", "❌ Wrong answer — correct: ${q.options[q.correctIndex]}"),
                                        size = 14.sp, weight = FontWeight.Bold, color = if (ok) c.good else c.bad
                                    )
                                    if (q.explanation.isNotBlank()) {
                                        Txt(q.explanation, Modifier.padding(top = 4.dp), 13.sp)
                                    }
                                    Dim("${tierName(tier)} ← ${t("المستوى التالي", "Prochain niveau", "Next tier")}", Modifier.padding(top = 6.dp), 11.sp)
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            if (loading) {
                                AiLoadingRow(msgGenerating)
                            } else if (answered >= totalQ) {
                                AuroraButton(t("إنهاء وعرض النتيجة", "Terminer et voir le résultat", "Finish and see result"), { finishExam() }, Modifier.fillMaxWidth(), Icons.Rounded.Check)
                            } else {
                                AuroraButton(t("السؤال التالي", "Question suivante", "Next question"), { fetchNext() }, Modifier.fillMaxWidth(), Icons.Rounded.ArrowForward)
                            }
                        }
                        aiError?.let { AiErrorBanner(it, Modifier.padding(top = 10.dp)) }
                    }
                }
            }

            "cert" -> {
                val cert = d.cert
                var letterCompany by remember { mutableStateOf(d.companyName) }
                var letterRole by remember { mutableStateOf("") }
                var letterText by remember { mutableStateOf("") }
                var letterBusy by remember { mutableStateOf(false) }
                var letterError by remember { mutableStateOf<String?>(null) }
                val letterScope = rememberCoroutineScope()
                val msgLetterMissingKey = t(
                    "مفتاح Gemini مفقود — أضفه من أيقونة السحابة أعلى الشاشة",
                    "Clé Gemini manquante — ajoutez-la via l'icône nuage en haut",
                    "Missing Gemini key — add it via the cloud icon at the top"
                )
                val msgLetterFields = t("اكتب الشركة والمنصب المستهدف", "Écrivez l'entreprise et le poste visé", "Fill the company and target role")
                val msgLetterWorking = t("جارٍ صياغة خطاب التحفيز عبر Gemini…", "Rédaction de la lettre via Gemini…", "Drafting your motivation letter via Gemini…")
                val msgLetterFormat = t("تعذّر قراءة رد Gemini — حاول مجدداً", "Réponse Gemini illisible — réessayez", "Could not read Gemini's reply — try again")
                if (role == AppRole.SUPERVISOR) {
                    GlassCard {
                        AField(d.supervisorName, { v -> state.update { copy(supervisorName = v) } }, t("اسمك كأستاذ مشرف (يظهر في الطلب)", "Votre nom d'encadreur", "Your supervisor name"))
                    }
                }
                if (cert == null) {
                    GlassCard { Dim(t("لا توجد شهادة بعد. اجتز اختبار الكفاءة من تبويب «اختبار الكفاءة».", "Pas de certificat.", "No certificate yet. Take the assessment.")) }
                } else {
                    GlassCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Verified, null, tint = c.good)
                            Spacer(Modifier.width(6.dp))
                            Txt(t("شهادة كفاءة موثقة", "Certificat vérifié", "Verified certificate"), size = 16.sp, weight = FontWeight.Bold)
                        }
                        Txt(cert.code, Modifier.padding(top = 8.dp), 14.sp, FontWeight.Bold, color = c.gold)
                        Dim(trackNames.getOrElse(cert.track) { d.specialty } + " • " + cert.date)
                        Txt(Util.fmt2(cert.score) + " / 100", Modifier.padding(top = 4.dp), 28.sp, FontWeight.ExtraBold, color = c.coral)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 6.dp)) {
                            AuroraButton(t("نسخ الرمز", "Copier", "Copy"), { copyToClipboard(ctx, cert.code); toast(ctx, "✓") }, Modifier.weight(1f), Icons.Rounded.ContentCopy, filled = false)
                        }
                    }
                    GlassCard {
                        Txt(t("📡 كفاءتي مقابل معيار المؤسسات", "📡 Mon profil vs référence entreprises", "📡 My profile vs institutions benchmark"), size = 15.sp, weight = FontWeight.Bold)
                        Row(Modifier.padding(top = 4.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Pill(t("أنا", "Moi", "Me"), c.coral)
                            Pill(t("معيار المؤسسات", "Référence", "Benchmark"), c.indigo)
                        }
                        RadarChart(
                            listOf(t("تقني", "Tech", "Tech"), t("مواقف", "SJT", "SJT"), t("رقمي", "Num.", "Digital"), t("أكاديمي", "Acad.", "Acad.")),
                            listOf(cert.tech, cert.sjt, cert.digital, cert.academic).map { (it / 100.0).toFloat() },
                            INSTITUTION_BENCHMARK.map { (it / 100.0).toFloat() },
                            Modifier.fillMaxWidth().height(260.dp)
                        )
                    }
                    if (state.isOnlineMode) {
                        GlassCard {
                            Txt(t("✉️ خطاب تحفيز ذكي (Gemini)", "✉️ Lettre de motivation IA", "✉️ AI motivation letter"), size = 15.sp, weight = FontWeight.Bold)
                            Spacer(Modifier.height(8.dp))
                            AField(letterCompany, { letterCompany = it }, t("الشركة المستهدفة", "Entreprise cible", "Target company"))
                            Spacer(Modifier.height(6.dp))
                            AField(letterRole, { letterRole = it }, t("المنصب / موضوع التربص", "Poste / sujet du stage", "Role / internship subject"))
                            Spacer(Modifier.height(10.dp))
                            AuroraButton(t("صياغة خطاب التحفيز", "Rédiger la lettre", "Draft motivation letter"), {
                                if (letterCompany.isBlank() || letterRole.isBlank()) {
                                    letterError = msgLetterFields
                                } else if (state.userGeminiApiKey.isBlank()) {
                                    letterError = msgLetterMissingKey
                                } else {
                                    letterBusy = true; letterError = null
                                    letterScope.launch {
                                        val langName = if (lang == AppLang.FR) "French" else "Arabic"
                                        val prompt = "You are an Algerian university internship officer. Write a formal, ready-to-print " +
                                            "motivation letter in " + langName + " for this student, followed by a short technical annex.\n" +
                                            "Student: " + d.studentName.ifBlank { "(name on file)" } + ", matricule " + d.matricule +
                                            ", faculty " + d.faculty + ", specialty " + d.specialty + ", level " + d.level +
                                            ", supervisor " + d.supervisorName.ifBlank { "(supervisor)" } + ".\n" +
                                            "Target company: " + letterCompany.trim() + ". Role/subject: " + letterRole.trim() + ".\n" +
                                            "Structure: proper letter header (from the student, to the company), subject line, 3 precise paragraphs " +
                                            "(why this company, what the student brings technically, what he/she asks), polite closing and signature placeholder. " +
                                            "Then a line containing only ===ANNEX=== and a short technical annex (skills, tools, availability, duration)."
                                        val outcome = GeminiClient.askOutcome(state.userGeminiApiKey, prompt, maxOutputTokens = 2048)
                                        letterBusy = false
                                        val text = outcome.text
                                        if (text.isNullOrBlank()) letterError = outcome.error ?: msgLetterFormat else letterText = text.trim()
                                    }
                                }
                            }, Modifier.fillMaxWidth(), Icons.Rounded.AutoAwesome, enabled = !letterBusy)
                            if (letterBusy) AiLoadingRow(msgLetterWorking, Modifier.padding(top = 10.dp))
                            letterError?.let { AiErrorBanner(it, Modifier.padding(top = 10.dp)) }
                            if (letterText.isNotBlank()) {
                                Spacer(Modifier.height(10.dp))
                                Txt(letterText, size = 13.sp)
                                Spacer(Modifier.height(10.dp))
                                AuroraButton(t("طباعة خطاب التحفيز (A4)", "Imprimer la lettre (A4)", "Print motivation letter (A4)"), {
                                    val isFr = lang == AppLang.FR
                                    val html = "<!DOCTYPE html><html dir=\"" + (if (isFr) "ltr" else "rtl") + "\" lang=\"" + (if (isFr) "fr" else "ar") +
                                        "\"><head><meta charset=\"utf-8\"/><style>@page{size:A4;margin:22mm}body{font-family:'Noto Serif Arabic',serif;line-height:1.9;color:#111}.letter{max-width:760px;margin:0 auto;white-space:pre-wrap;font-size:15px}</style></head><body><div class=\"letter\">" +
                                        Util.esc(letterText).replace("\n", "<br/>") + "</div></body></html>"
                                    printHtml(ctx, html, "MotivationLetter")
                                }, Modifier.fillMaxWidth(), Icons.Rounded.Print, filled = false)
                            }
                        }
                    }
                    SectionTitle(t("اختر عرضاً لطباعة طلب التربص الرسمي", "Choisissez une offre pour imprimer la demande", "Pick an offer to print the official request"))
                    allOffers.forEach { o ->
                        GlassCard(padding = 12.dp) {
                            Txt(o.company, size = 14.sp, weight = FontWeight.Bold)
                            Dim(o.title)
                            AuroraButton(t("طباعة / حفظ PDF (A4)", "Imprimer / PDF (A4)", "Print / save PDF (A4)"), {
                                printInternshipRequestA4(ctx, requestFor(o))
                            }, Modifier.fillMaxWidth().padding(top = 8.dp), Icons.Rounded.Print)
                        }
                    }
                }
            }

            "publish" -> {
                var company by remember { mutableStateOf(d.companyName) }
                var title by remember { mutableStateOf("") }
                var fieldSel by remember { mutableIntStateOf(0) }
                var commune by remember { mutableStateOf("سيدي بلعباس") }
                var duration by remember { mutableStateOf("شهران") }
                val msgOk = t("تم نشر العرض ✅", "Offre publiée ✅", "Offer published ✅")
                val msgMissing = t("أكمل اسم المؤسسة وعنوان العرض", "Complétez les champs", "Fill company and title")
                GlassCard {
                    Txt(t("نشر عرض تربص جديد", "Publier une offre", "Publish a new offer"), size = 16.sp, weight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    AField(company, { company = it }, t("اسم المؤسسة", "Entreprise", "Company"))
                    Spacer(Modifier.height(8.dp))
                    AField(title, { title = it }, t("عنوان / موضوع التربص", "Sujet du stage", "Internship title"))
                    Spacer(Modifier.height(8.dp))
                    ChipRow(trackNames.map { it.substringBefore("(").trim().take(22) }, fieldSel, { fieldSel = it })
                    Spacer(Modifier.height(8.dp))
                    AField(commune, { commune = it }, t("البلدية", "Commune", "Municipality"))
                    Spacer(Modifier.height(8.dp))
                    AField(duration, { duration = it }, t("المدة", "Durée", "Duration"))
                    AuroraButton(t("نشر العرض", "Publier", "Publish"), {
                        if (company.isBlank() || title.isBlank()) toast(ctx, msgMissing) else {
                            state.update {
                                copy(
                                    companyName = company,
                                    userOffers = userOffers + Offer(Util.uid("of"), company.trim(), title.trim(), fieldSel, commune.trim(), duration.trim(), true)
                                )
                            }
                            title = ""
                            toast(ctx, msgOk)
                        }
                    }, Modifier.fillMaxWidth().padding(top = 12.dp), Icons.Rounded.Upload)
                }
            }

            else -> {
                var code by remember { mutableStateOf("") }
                var verdict by remember { mutableStateOf<Boolean?>(null) }
                GlassCard {
                    Txt(t("التحقق الرياضي الفوري من رمز الشهادة", "Vérification instantanée du certificat", "Instant certificate verification"), size = 16.sp, weight = FontWeight.Bold)
                    Dim(t("يُفحص الرمز عبر مجموع تحقق SHA-256 دون الحاجة للإنترنت.", "Contrôle par somme SHA-256, sans Internet.", "Checked via a SHA-256 checksum, no Internet needed."), Modifier.padding(top = 2.dp))
                    Spacer(Modifier.height(8.dp))
                    AField(code, { code = it; verdict = null }, "UDL-1275-XXXXXXXXXXXX-XXXX")
                    Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AuroraButton(t("تحقق", "Vérifier", "Verify"), { verdict = CertEngine.verify(code) }, Modifier.weight(1f), Icons.Rounded.Verified)
                        d.cert?.let { cc ->
                            AuroraButton(t("رمز شهادتي", "Mon code", "My code"), { code = cc.code; verdict = null }, Modifier.weight(1f), filled = false)
                        }
                    }
                    verdict?.let { ok ->
                        Spacer(Modifier.height(10.dp))
                        Txt(
                            if (ok) t("✅ رمز صحيح وموثق", "✅ Code valide", "✅ Valid, authentic code")
                            else t("❌ رمز غير صالح أو تم التلاعب به", "❌ Code invalide", "❌ Invalid or tampered code"),
                            size = 15.sp, weight = FontWeight.Bold, color = if (ok) c.good else c.bad
                        )
                    }
                }
            }
        }
    }
}

// ═════════════════════════════════════════════════════════════
//  3) EXPOSE (presentation maker)
// ═════════════════════════════════════════════════════════════

private val GOLD = Color(0xFFFFD60A)
private val AAA_BG = Color(0xFF05070A)

private fun accentColorOf(hex: String): Color = try {
    Color(android.graphics.Color.parseColor(hex))
} catch (e: Exception) {
    GOLD
}

private fun decodeSampledFile(path: String, maxDim: Int = 1280): Bitmap? = try {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    BitmapFactory.decodeFile(path, bounds)
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) null else {
        var sample = 1
        while (bounds.outWidth / sample > maxDim || bounds.outHeight / sample > maxDim) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        BitmapFactory.decodeFile(path, opts)
    }
} catch (e: Exception) {
    null
}

/** Copies a picked image into app-private storage (downscaled JPEG) and returns its file path. */
private fun savePickedImage(ctx: Context, uri: Uri): String? = try {
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
        null
    } else {
        var sample = 1
        while (bounds.outWidth / sample > 1280 || bounds.outHeight / sample > 1280) sample *= 2
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        val bmp = ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
        if (bmp == null) {
            null
        } else {
            val dir = File(ctx.filesDir, "slide_images").apply { mkdirs() }
            val out = File(dir, "slide_" + System.currentTimeMillis() + ".jpg")
            FileOutputStream(out).use { bmp.compress(Bitmap.CompressFormat.JPEG, 82, it) }
            bmp.recycle()
            out.absolutePath
        }
    }
} catch (e: Exception) {
    null
}

@Composable
private fun SlideImageView(imagePath: String, modifier: Modifier = Modifier, heightDp: Int = 190) {
    val ctx = LocalContext.current
    val bmp = remember(imagePath) {
        val fromFile = if (File(imagePath).isFile) decodeSampledFile(imagePath) else null
        if (fromFile != null) fromFile else try {
            ctx.contentResolver.openInputStream(Uri.parse(imagePath))?.use { BitmapFactory.decodeStream(it) }
        } catch (e: Exception) {
            null
        }
    }
    if (bmp != null) {
        Image(
            bitmap = bmp.asImageBitmap(), contentDescription = null,
            modifier = modifier.height(heightDp.dp).clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF1B2230)).border(1.dp, GOLD, RoundedCornerShape(16.dp)),
            contentScale = ContentScale.Crop
        )
    } else {
        Box(
            modifier.height(heightDp.dp).fillMaxWidth().clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF1B2230)).border(1.dp, GOLD, RoundedCornerShape(16.dp)),
            contentAlignment = Alignment.Center
        ) { Txt("🖼️", size = 32.sp) }
    }
}

@Composable
private fun SlideGraphic(s: Slide, fontSp: Int, accent: Color) {
    val items = s.bullets.filter { it.isNotBlank() }
    if (items.isEmpty()) return
    when (s.graphicKind) {
        "compare" -> {
            val half = (items.size + 1) / 2
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items.take(half).forEach { b ->
                        Box(Modifier.fillMaxWidth().border(2.dp, accent, RoundedCornerShape(14.dp)).padding(12.dp)) {
                            Txt(b, size = fontSp.sp, color = Color.White)
                        }
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items.drop(half).forEach { b ->
                        Box(Modifier.fillMaxWidth().border(2.dp, accent, RoundedCornerShape(14.dp)).padding(12.dp)) {
                            Txt(b, size = fontSp.sp, color = Color.White)
                        }
                    }
                }
            }
        }
        "timeline" -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            items.forEachIndexed { i, b ->
                Row(verticalAlignment = Alignment.Top) {
                    Box(
                        Modifier.size(34.dp).clip(CircleShape).background(accent),
                        contentAlignment = Alignment.Center
                    ) { Txt("${i + 1}", size = 13.sp, weight = FontWeight.ExtraBold, color = Color.Black) }
                    Spacer(Modifier.width(10.dp))
                    Txt(b, Modifier.weight(1f), fontSp.sp, color = Color.White)
                }
            }
        }
        "icons" -> {
            val glyphs = listOf("🎓", "📚", "🔬", "💡", "🏛️", "⭐")
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items.chunked(2).forEachIndexed { ci, rowItems ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        rowItems.forEachIndexed { i, b ->
                            Box(
                                Modifier.weight(1f).border(2.dp, accent, RoundedCornerShape(14.dp)).padding(12.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Txt(glyphs[(ci * 2 + i) % glyphs.size], size = 28.sp)
                                    Spacer(Modifier.height(6.dp))
                                    Txt(b, size = fontSp.sp, color = Color.White, align = TextAlign.Center)
                                }
                            }
                        }
                        if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
        else -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items.forEachIndexed { i, b ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(34.dp).clip(CircleShape).background(accent),
                        contentAlignment = Alignment.Center
                    ) { Txt("${i + 1}", size = 13.sp, weight = FontWeight.ExtraBold, color = Color.Black) }
                    Spacer(Modifier.width(10.dp))
                    Box(Modifier.weight(1f).border(1.5.dp, accent.copy(alpha = 0.7f), RoundedCornerShape(12.dp)).padding(10.dp)) {
                        Txt(b, size = fontSp.sp, color = Color.White)
                    }
                    if (i < items.size - 1) {
                        Spacer(Modifier.width(8.dp))
                        Txt("↓", size = 18.sp, weight = FontWeight.Bold, color = accent)
                    }
                }
            }
        }
    }
}

@Composable
fun SlideView(s: Slide, index: Int, total: Int, fontSp: Int, modifier: Modifier = Modifier) {
    CompositionLocalProvider(LocalAurora provides DarkAurora) {
        val cover = index == 0 && s.style == 0
        val accent = accentColorOf(s.accent)
        val bg = when (s.theme) {
            "dark" -> Color(0xFF0B1220)
            "split" -> Color(0xFF101826)
            "cards" -> Color(0xFF151A2A)
            else -> AAA_BG
        }
        val hasGraphic = s.graphicKind.isNotBlank()
        Column(
            modifier.background(bg).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = if (cover) Alignment.CenterHorizontally else Alignment.Start
        ) {
            if (s.theme == "split") {
                Box(Modifier.fillMaxWidth().height(5.dp).clip(RoundedCornerShape(3.dp)).background(accent))
            }
            if (cover) Spacer(Modifier.height(30.dp))
            if (index == 0 && s.coverBadge.isNotBlank()) {
                Txt(s.coverBadge, size = 40.sp, align = TextAlign.Center, modifier = Modifier.fillMaxWidth())
            }
            Txt(s.title, size = (fontSp + if (cover) 14 else 8).sp, weight = FontWeight.ExtraBold, color = accent, align = if (cover) TextAlign.Center else null)
            if (index == 0) {
                if (s.subtitle.isNotBlank()) {
                    Txt(s.subtitle, size = fontSp.sp, color = Color.White, align = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
                val meta = listOf(
                    s.coverUniversity, s.coverFaculty, s.coverDepartment,
                    if (s.coverStudent.isNotBlank()) "الطالب: " + s.coverStudent else "",
                    if (s.coverSupervisor.isNotBlank()) "إشراف الأستاذ: " + s.coverSupervisor else "",
                    if (s.coverYear.isNotBlank()) "السنة الجامعية: " + s.coverYear else ""
                ).filter { it.isNotBlank() }
                meta.forEach { line ->
                    Txt(line, size = (fontSp - 2).coerceAtLeast(10).sp, color = Color(0xFFCBD5E1), align = TextAlign.Center, modifier = Modifier.fillMaxWidth())
                }
            }
            if (s.imageUri.isNotBlank()) {
                SlideImageView(s.imageUri, Modifier.fillMaxWidth())
            }
            val hasData = s.labels.isNotEmpty() || s.tableRows.isNotEmpty()
            when (s.style) {
                1 -> {
                    if (hasGraphic) SlideGraphic(s, fontSp, accent)
                    else s.bullets.chunked(2).forEach { rowItems ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            rowItems.forEach { b ->
                                Box(Modifier.weight(1f).border(2.dp, accent, RoundedCornerShape(14.dp)).padding(12.dp)) {
                                    Txt(b, size = fontSp.sp, color = Color.White)
                                }
                            }
                            if (rowItems.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
                2 -> {
                    if (hasData) SlideTable(s, fontSp, accent)
                    if (hasGraphic) SlideGraphic(s, fontSp, accent)
                    else s.bullets.forEach { Txt("• $it", size = fontSp.sp, color = Color.White) }
                }
                3 -> {
                    if (hasData) BarChart(s.labels, s.values, Modifier.fillMaxWidth().height(190.dp))
                    if (hasGraphic) SlideGraphic(s, fontSp, accent)
                    else s.bullets.forEach { Txt("• $it", size = fontSp.sp, color = Color.White) }
                }
                4 -> {
                    if (hasData) {
                        SlideTable(s, fontSp, accent)
                        BarChart(s.labels, s.values, Modifier.fillMaxWidth().height(170.dp))
                    }
                    if (hasGraphic) SlideGraphic(s, fontSp, accent)
                    else s.bullets.forEach { Txt("• $it", size = fontSp.sp, color = Color.White) }
                }
                5 -> {
                    if (hasData) PieChart(s.labels, s.values)
                    if (hasGraphic) SlideGraphic(s, fontSp, accent)
                    else s.bullets.forEach { Txt("• $it", size = fontSp.sp, color = Color.White) }
                }
                else -> {
                    if (hasGraphic) SlideGraphic(s, fontSp, accent)
                    else s.bullets.forEach {
                        Txt(if (cover) it else "• $it", size = fontSp.sp, color = Color.White, align = if (cover) TextAlign.Center else null)
                    }
                }
            }
            Dim("${index + 1} / $total", size = 11.sp)
        }
    }
}

@Composable
private fun SlideTable(s: Slide, fontSp: Int, accent: Color = GOLD) {
    if (s.tableRows.isNotEmpty() || s.tableHeaders.isNotEmpty()) {
        val cols = maxOf(s.tableHeaders.size, s.tableRows.maxOfOrNull { it.size } ?: 0)
        if (cols == 0) return
        Column(Modifier.fillMaxWidth().border(1.dp, Color.White, RoundedCornerShape(10.dp))) {
            if (s.tableHeaders.isNotEmpty()) {
                Row(Modifier.fillMaxWidth().background(accent.copy(alpha = 0.18f)).padding(8.dp)) {
                    (0 until cols).forEach { ci ->
                        Txt(s.tableHeaders.getOrElse(ci) { "" }, Modifier.weight(1f), (fontSp - 2).coerceAtLeast(9).sp, FontWeight.Bold, accent)
                    }
                }
            }
            s.tableRows.forEach { row ->
                Row(Modifier.fillMaxWidth().padding(8.dp)) {
                    (0 until cols).forEach { ci ->
                        Txt(row.getOrElse(ci) { "" }, Modifier.weight(1f), (fontSp - 2).coerceAtLeast(9).sp, color = Color.White)
                    }
                }
            }
        }
        return
    }
    Column(Modifier.fillMaxWidth().border(1.dp, Color.White, RoundedCornerShape(10.dp))) {
        s.labels.forEachIndexed { i, l ->
            Row(Modifier.fillMaxWidth().padding(8.dp)) {
                Txt(l, Modifier.weight(1f), (fontSp - 2).sp, FontWeight.Bold, accent)
                Txt(Util.fmt(s.values.getOrElse(i) { 0.0 }), size = (fontSp - 2).sp, color = Color.White)
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ExposeViewer(slides: List<Slide>, fontSize: Int, onFont: (Int) -> Unit, onClose: () -> Unit) {
    Dialog(onDismissRequest = onClose, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        val pager = rememberPagerState(pageCount = { slides.size })
        // Fullscreen auto-hides controls after 2.5s idle (spec Branch 6 — Mu'ridh)
        var controlsVisible by remember { mutableStateOf(true) }
        var idleTick by remember { mutableIntStateOf(0) }
        LaunchedEffect(idleTick) {
            controlsVisible = true
            delay(2500)
            controlsVisible = false
        }
        Box(Modifier.fillMaxSize().background(AAA_BG)) {
            // Tapping anything resets the idle timer
            Box(Modifier.fillMaxSize().clickable { idleTick = idleTick + 1 }) {
                HorizontalPager(state = pager, modifier = Modifier.fillMaxSize()) { page ->
                    Box(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).statusBarsPadding().padding(top = 56.dp, bottom = 70.dp)) {
                        SlideView(slides[page], page, slides.size, fontSize, Modifier.fillMaxWidth())
                    }
                }
            }
            if (controlsVisible) {
                Row(
                    Modifier.fillMaxWidth().statusBarsPadding().padding(10.dp).align(Alignment.TopCenter),
                    verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    IconBtn(Icons.Rounded.Close, onClose, Color.White)
                    Spacer(Modifier.weight(1f))
                    listOf(18, 20, 24).forEach { sz ->
                        Box(
                            Modifier.clip(RoundedCornerShape(50)).background(if (sz == fontSize) GOLD else Color(0xFF1B2230))
                                .clickable { onFont(sz) }.padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Txt("A $sz", size = 12.sp, weight = FontWeight.Bold, color = if (sz == fontSize) Color.Black else Color.White)
                        }
                    }
                }
                Box(Modifier.align(Alignment.BottomCenter).padding(16.dp)) {
                    Txt("${pager.currentPage + 1} / ${slides.size}", size = 14.sp, color = GOLD, weight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
fun ExposeScreen(state: AppState) {
    val d = state.data
    val ctx = LocalContext.current
    val c = LocalAurora.current
    val slides = d.slides
    var sel by remember { mutableIntStateOf(0) }
    if (sel >= slides.size) sel = slides.size - 1
    if (sel < 0) sel = 0
    val cur = slides[sel]
    var viewer by remember { mutableStateOf(false) }
    var rawText by remember { mutableStateOf("") }
    val editorScope = rememberCoroutineScope()
    var exposeAiBusy by remember { mutableStateOf(false) }
    var exposeAiError by remember { mutableStateOf<String?>(null) }
    val msgExposeMissingKey = t(
        "مفتاح Gemini مفقود — أضفه من أيقونة السحابة أعلى الشاشة",
        "Clé Gemini manquante — ajoutez-la via l'icône nuage en haut",
        "Missing Gemini key — add it via the cloud icon at the top"
    )
    val msgExposeFormat = t("تعذّر قراءة رد Gemini — حاول مجدداً", "Réponse Gemini illisible — réessayez", "Could not read Gemini's reply — try again")

    val styleNames = listOf(
        t("نقاط مركزة", "Points clés", "Focus bullets"),
        t("بطاقات", "Cartes", "Cards"),
        t("جدول", "Tableau", "Table"),
        t("رسم بياني", "Graphique", "Bar chart"),
        t("جدول + رسم", "Tableau + graph", "Table + chart"),
        t("مخطط دائري", "Camembert", "Pie chart")
    )
    val msgBinary = t("اختر ملفاً نصياً (txt/md/csv/html)", "Choisissez un fichier texte", "Choose a text file")
    val msgBuilt = t("تم توليد الشرائح تلقائياً ✅", "Diapositives générées ✅", "Slides generated ✅")
    val msgNoText = t("أدخل نصاً أولاً", "Saisissez du texte", "Enter some text first")
    val msgAiWorking = t("جارٍ التوليد الذكي عبر Gemini…", "Génération IA via Gemini…", "Generating with Gemini AI…")
    val msgImageFailed = t("تعذّر قراءة الصورة المختارة", "Impossible de lire l'image choisie", "Could not read the picked image")

    val importLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            try {
                val text = ctx.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() } ?: ""
                if (text.contains('\u0000')) toast(ctx, msgBinary) else rawText = text.take(200_000)
            } catch (e: Exception) {
                toast(ctx, msgBinary)
            }
        }
    }

    fun setSlide(n: Slide) {
        val at = sel
        state.update { copy(slides = this.slides.mapIndexed { i, s -> if (i == at) n else s }) }
    }

    val imagePicker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        if (uri != null) {
            editorScope.launch {
                val path = withContext(Dispatchers.IO) { savePickedImage(ctx, uri) }
                if (path == null) toast(ctx, msgImageFailed)
                else setSlide(slides[sel].copy(imageUri = path))
            }
        }
    }

    if (viewer) ExposeViewer(slides, d.fontSize, { f -> state.update { copy(fontSize = f) } }, { viewer = false })

    ScreenColumn {
        ScreenHeader(
            t("مُعرِض — صانع العروض", "Mu'ridh — Présentations", "Mu'ridh — Presentation maker"),
            t("حفظ تلقائي • WCAG AAA • تصدير HTML / PPTX / PDF", "Sauvegarde auto • WCAG AAA • export HTML / PPTX / PDF", "Auto-save • WCAG AAA • HTML / PPTX / PDF export"),
            "🎞️"
        )
        GlassCard {
            AField(d.presentationTitle, { v -> state.update { copy(presentationTitle = v) } }, t("عنوان العرض", "Titre", "Presentation title"))
            Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AuroraButton(t("عرض كامل", "Plein écran", "Full screen"), { viewer = true }, Modifier.weight(1f), Icons.Rounded.Fullscreen)
            }
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AuroraButton("HTML", { exportExposeToHtml(ctx, d.presentationTitle, slides) }, Modifier.weight(1f), Icons.Rounded.Share, filled = false)
                AuroraButton("PPTX", { exportExposeToPptx(ctx, d.presentationTitle, slides) }, Modifier.weight(1f), Icons.Rounded.Share, filled = false)
                AuroraButton("PDF", { printExposePdf(ctx, d.presentationTitle, slides) }, Modifier.weight(1f), Icons.Rounded.Print, filled = false)
            }
        }

        // Slide strip
        ChipRow(slides.mapIndexed { i, s -> "${i + 1}. " + s.title.take(14) }, sel, { sel = it })
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconBtn(Icons.Rounded.Add, {
                val at = sel + 1
                state.update {
                    val l = this.slides.toMutableList()
                    l.add(at, Slide(0, "شريحة جديدة", listOf("نقطة رئيسية"), emptyList(), emptyList()))
                    copy(slides = l)
                }
                sel = at
            })
            IconBtn(Icons.Rounded.ContentCopy, {
                val at = sel + 1
                state.update {
                    val l = this.slides.toMutableList()
                    l.add(at, this.slides[sel])
                    copy(slides = l)
                }
                sel = at
            })
            IconBtn(Icons.Rounded.ArrowUpward, {
                if (sel > 0) {
                    val at = sel
                    state.update {
                        val l = this.slides.toMutableList()
                        val tmp = l[at]; l[at] = l[at - 1]; l[at - 1] = tmp
                        copy(slides = l)
                    }
                    sel = at - 1
                }
            })
            IconBtn(Icons.Rounded.ArrowDownward, {
                if (sel < slides.size - 1) {
                    val at = sel
                    state.update {
                        val l = this.slides.toMutableList()
                        val tmp = l[at]; l[at] = l[at + 1]; l[at + 1] = tmp
                        copy(slides = l)
                    }
                    sel = at + 1
                }
            })
            IconBtn(Icons.Rounded.Delete, {
                if (slides.size > 1) {
                    val at = sel
                    state.update { copy(slides = this.slides.filterIndexed { i, _ -> i != at }) }
                    sel = (at - 1).coerceAtLeast(0)
                }
            }, c.bad)
        }

        // Preview (WCAG AAA)
        Box(Modifier.fillMaxWidth().clip(RoundedCornerShape(20.dp)).border(2.dp, GOLD, RoundedCornerShape(20.dp))) {
            SlideView(cur, sel, slides.size, d.fontSize, Modifier.fillMaxWidth())
        }

        // Editor (rich visual builder: cover metadata, design/themes, graphics, image, interactive table)
        key(sel, slides.size) {
            var title by remember { mutableStateOf(cur.title) }
            var bullets by remember { mutableStateOf(cur.bullets.joinToString("\n")) }
            var headers by remember {
                mutableStateOf(if (cur.tableHeaders.isNotEmpty()) cur.tableHeaders else listOf("البيان", "القيمة"))
            }
            var rows by remember {
                mutableStateOf(
                    if (cur.tableRows.isNotEmpty()) cur.tableRows
                    else cur.labels.mapIndexed { i, l -> listOf(l, Util.fmt(cur.values.getOrElse(i) { 0.0 })) }
                )
            }
            fun syncTable(h: List<String>, r: List<List<String>>) {
                headers = h; rows = r
                val labs = r.map { it.firstOrNull() ?: "" }
                val vals = r.map { row -> row.getOrNull(1)?.trim()?.replace(',', '.')?.toDoubleOrNull() ?: 0.0 }
                setSlide(cur.copy(tableHeaders = h, tableRows = r, labels = labs, values = vals))
            }
            val themeNames = listOf(
                t("كلاسيك أكاديمي", "Classique académique", "Classic Academic"),
                t("زجاج داكن", "Verre sombre", "Dark Glass"),
                t("تقسيم بصري", "Visuel partagé", "Split Visual"),
                t("بطاقات معلومات", "Cartes info", "Infographic Cards")
            )
            val themeKeys = listOf("classic", "dark", "split", "cards")
            val graphicNames = listOf(
                t("بدون رسم", "Sans graphique", "No graphic"),
                t("خطوات عملية", "Étapes", "Process steps"),
                t("مقارنة", "Comparaison", "Comparison cards"),
                t("خط زمني", "Chronologie", "Timeline"),
                t("أيقونات أكاديمية", "Icônes académiques", "Academic icons")
            )
            val graphicKeys = listOf("", "steps", "compare", "timeline", "icons")
            val accentPresets = listOf(
                "#FFD60A" to t("ذهبي", "Doré", "Gold"),
                "#7688F8" to t("نيلي", "Indigo", "Indigo"),
                "#EB8456" to t("مرجاني", "Corail", "Coral"),
                "#34D399" to t("أخضر", "Vert", "Green"),
                "#F87171" to t("أحمر", "Rouge", "Red"),
                "#A78BFA" to t("بنفسجي", "Violet", "Violet")
            )
            val badgeOptions = listOf("🎓", "🏛️", "📚", "🔬", "💡", "⭐")
            GlassCard {
                Txt(t("✏️ محرر الشريحة", "✏️ Éditeur", "✏️ Slide editor"), size = 16.sp, weight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                ChipRow(styleNames, cur.style, { i -> setSlide(cur.copy(style = i)) })
                Spacer(Modifier.height(8.dp))
                AField(title, { v -> title = v; setSlide(cur.copy(title = v)) }, t("عنوان الشريحة", "Titre", "Slide title"))
                if (sel == 0) {
                    Spacer(Modifier.height(12.dp))
                    Txt(t("بيانات الغلاف الكاملة", "Métadonnées de couverture", "Full cover metadata"), size = 15.sp, weight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    AField(d.presentationTitle, { v -> state.update { copy(presentationTitle = v) } }, t("العنوان الرئيسي للعرض", "Titre principal", "Presentation main title"))
                    Spacer(Modifier.height(6.dp))
                    AField(cur.subtitle, { v -> setSlide(cur.copy(subtitle = v)) }, t("العنوان الفرعي", "Sous-titre", "Subtitle"))
                    Spacer(Modifier.height(6.dp))
                    AField(cur.coverUniversity, { v -> setSlide(cur.copy(coverUniversity = v)) }, t("الجامعة", "Université", "University"))
                    Spacer(Modifier.height(6.dp))
                    AField(cur.coverFaculty, { v -> setSlide(cur.copy(coverFaculty = v)) }, t("الكلية", "Faculté", "Faculty"))
                    Spacer(Modifier.height(6.dp))
                    AField(cur.coverDepartment, { v -> setSlide(cur.copy(coverDepartment = v)) }, t("التخصص / القسم", "Spécialité / Département", "Department / Specialty"))
                    Spacer(Modifier.height(6.dp))
                    AField(cur.coverStudent, { v -> setSlide(cur.copy(coverStudent = v)) }, t("اسم الطالب", "Nom de l'étudiant", "Student name"))
                    Spacer(Modifier.height(6.dp))
                    AField(cur.coverSupervisor, { v -> setSlide(cur.copy(coverSupervisor = v)) }, t("إشراف الأستاذ", "Encadré par", "Supervisor"))
                    Spacer(Modifier.height(6.dp))
                    AField(cur.coverYear, { v -> setSlide(cur.copy(coverYear = v)) }, t("السنة الجامعية (مثال: 2025/2026)", "Année universitaire (ex: 2025/2026)", "Academic year (e.g. 2025/2026)"))
                    Spacer(Modifier.height(6.dp))
                    Txt(t("الشعار الأكاديمي", "Emblème académique", "Academic badge"), size = 13.sp, weight = FontWeight.Bold)
                    Spacer(Modifier.height(4.dp))
                    ChipRow(badgeOptions, badgeOptions.indexOf(cur.coverBadge).coerceAtLeast(0), { i -> setSlide(cur.copy(coverBadge = badgeOptions[i])) })
                }
                Spacer(Modifier.height(8.dp))
                AField(bullets, { v -> bullets = v; setSlide(cur.copy(bullets = v.split("\n").filter { it.isNotBlank() })) },
                    t("النقاط (سطر لكل نقطة)", "Points (une ligne chacun)", "Bullets (one per line)"), singleLine = false, minLines = 3)
                Spacer(Modifier.height(8.dp))
                AField(cur.notes.joinToString("\n"), { v -> setSlide(cur.copy(notes = v.split("\n").filter { it.isNotBlank() })) },
                    t("ملاحظات المتحدث (سطر لكل ملاحظة)", "Notes du conférencier", "Speaker notes (one line …)"), singleLine = false, minLines = 2)

                // ── AI enrichment of the active slide (Online mode, no fake fallback) ──
                var enrichBusy by remember { mutableStateOf(false) }
                var enrichError by remember { mutableStateOf<String?>(null) }
                val msgEnrichMissingKey = t(
                    "مفتاح Gemini مفقود — أضفه من أيقونة السحابة أعلى الشاشة",
                    "Clé Gemini manquante — ajoutez-la via l'icône nuage en haut",
                    "Missing Gemini key — add it via the cloud icon at the top"
                )
                val msgEnrichNeedsOnline = t(
                    "إثراء الشريحة بالذكاء الاصطناعي يتطلب وضع أونلاين",
                    "L'enrichissement IA nécessite le mode en ligne",
                    "AI slide enrichment requires Online mode"
                )
                val msgEnrichWorking = t("جارٍ إثراء الشريحة عبر Gemini…", "Enrichissement via Gemini…", "Enriching the slide via Gemini…")
                val msgEnrichFormat = t("تعذّر قراءة رد Gemini — حاول مجدداً", "Réponse Gemini illisible — réessayez", "Could not read Gemini's reply — try again")
                Spacer(Modifier.height(10.dp))
                AuroraButton(t("إثراء بالذكاء الاصطناعي", "Enrichir par l'IA", "Enrich with AI"), {
                    if (!state.isOnlineMode) {
                        enrichError = msgEnrichNeedsOnline
                    } else if (state.userGeminiApiKey.isBlank()) {
                        enrichError = msgEnrichMissingKey
                    } else {
                        enrichBusy = true; enrichError = null
                        editorScope.launch {
                            val reply = GeminiClient.enrichSlideOutcome(state.userGeminiApiKey, d.presentationTitle, cur)
                            enrichBusy = false
                            val enriched = reply.value
                            if (enriched == null) {
                                enrichError = reply.error ?: msgEnrichFormat
                            } else {
                                title = enriched.title
                                bullets = enriched.bullets.joinToString("\n")
                                if (enriched.tableHeaders.isNotEmpty()) headers = enriched.tableHeaders
                                if (enriched.tableRows.isNotEmpty()) rows = enriched.tableRows
                                setSlide(enriched)
                            }
                        }
                    }
                }, Modifier.fillMaxWidth(), Icons.Rounded.AutoAwesome, filled = false, enabled = !enrichBusy)
                if (enrichBusy) AiLoadingRow(msgEnrichWorking, Modifier.padding(top = 8.dp))
                enrichError?.let { AiErrorBanner(it, Modifier.padding(top = 8.dp)) }

                // ── Design & Theme bar ──
                Spacer(Modifier.height(12.dp))
                Txt(t("🎨 التصميم والثيم", "🎨 Design et thème", "🎨 Design & theme"), size = 15.sp, weight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                ChipRow(themeNames, themeKeys.indexOf(cur.theme).coerceAtLeast(0), { i -> setSlide(cur.copy(theme = themeKeys[i])) })
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    accentPresets.forEach { (hex, label) ->
                        val selected = cur.accent.equals(hex, ignoreCase = true)
                        Box(
                            Modifier.size(36.dp).clip(CircleShape).background(accentColorOf(hex))
                                .border(if (selected) 3.dp else 1.dp, if (selected) Color.White else Color(0xFF475569), CircleShape)
                                .clickable { setSlide(cur.copy(accent = hex)) },
                            contentAlignment = Alignment.Center
                        ) {
                            if (selected) Txt("✓", size = 14.sp, weight = FontWeight.ExtraBold, color = Color.Black)
                        }
                    }
                }
                Spacer(Modifier.height(4.dp))
                Dim(accentPresets.firstOrNull { it.first.equals(cur.accent, ignoreCase = true) }?.second ?: "", size = 11.sp)
                Spacer(Modifier.height(6.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Txt(t("حجم الخط", "Taille de police", "Font scale"), size = 13.sp, weight = FontWeight.Bold)
                    listOf(16, 20, 24, 28).forEach { sz ->
                        Box(
                            Modifier.clip(RoundedCornerShape(50))
                                .background(if (sz == d.fontSize) GOLD else Color(0xFF1B2230))
                                .border(1.dp, if (sz == d.fontSize) GOLD else Color.White.copy(alpha = 0.25f), RoundedCornerShape(50))
                                .clickable { state.update { copy(fontSize = sz) } }
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Txt("A $sz", size = 12.sp, weight = FontWeight.Bold, color = if (sz == d.fontSize) Color.Black else Color.White)
                        }
                    }
                }

                // ── Graphics / visuals picker + device image ──
                Spacer(Modifier.height(12.dp))
                Txt(t("🧩 الرسوم والعناصر البصرية", "🧩 Graphiques et visuels", "🧩 Graphics & visuals"), size = 15.sp, weight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                ChipRow(graphicNames, graphicKeys.indexOf(cur.graphicKind).coerceAtLeast(0), { i -> setSlide(cur.copy(graphicKind = graphicKeys[i])) })
                Spacer(Modifier.height(8.dp))
                if (cur.imageUri.isNotBlank()) {
                    SlideImageView(cur.imageUri, Modifier.fillMaxWidth(), 150)
                    Spacer(Modifier.height(8.dp))
                    AuroraButton(t("إزالة الصورة", "Supprimer l'image", "Remove image"), { setSlide(cur.copy(imageUri = "")) }, Modifier.fillMaxWidth(), Icons.Rounded.Delete, filled = false)
                    Spacer(Modifier.height(8.dp))
                }
                AuroraButton(t("اختر صورة من الجهاز", "Choisir une image", "Pick an image from device"), { imagePicker.launch("image/*") }, Modifier.fillMaxWidth(), Icons.Rounded.Add, filled = false)

                // ── Interactive visual table builder (replaces the raw label:value text field) ──
                if (cur.style == 2 || cur.style == 4) {
                    Spacer(Modifier.height(12.dp))
                    Txt(t("🧮 منشئ الجدول التفاعلي", "🧮 Éditeur de tableau visuel", "🧮 Interactive table builder"), size = 15.sp, weight = FontWeight.Bold)
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        headers.forEachIndexed { ci, h ->
                            Box(Modifier.weight(1f)) {
                                AField(h, { v -> syncTable(headers.mapIndexed { idx, old -> if (idx == ci) v else old }, rows) }, t("عمود ${ci + 1}", "Colonne ${ci + 1}", "Column ${ci + 1}"))
                            }
                            if (headers.size > 1) {
                                IconBtn(Icons.Rounded.Delete, {
                                    syncTable(
                                        headers.filterIndexed { idx, _ -> idx != ci },
                                        rows.map { row -> row.filterIndexed { idx, _ -> idx != ci } }
                                    )
                                }, c.bad, 36)
                            }
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    rows.forEachIndexed { ri, row ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                            row.forEachIndexed { ci, cell ->
                                Box(Modifier.weight(1f)) {
                                    AField(cell, { v ->
                                        syncTable(headers, rows.mapIndexed { rIdx, rOld ->
                                            if (rIdx == ri) rOld.mapIndexed { cIdx, cOld -> if (cIdx == ci) v else cOld } else rOld
                                        })
                                    }, t("خلية ${ri + 1}.${ci + 1}", "Cellule ${ri + 1}.${ci + 1}", "Cell ${ri + 1}.${ci + 1}"))
                                }
                            }
                            if (row.size < headers.size) {
                                repeat(headers.size - row.size) { Box(Modifier.weight(1f)) {} }
                            }
                            if (rows.size > 1) {
                                IconBtn(Icons.Rounded.Delete, {
                                    syncTable(headers, rows.filterIndexed { idx, _ -> idx != ri })
                                }, c.bad, 36)
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                    }
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AuroraButton(t("+ عمود", "+ Colonne", "+ Column"), {
                            syncTable(headers + "", rows.map { it + "" })
                        }, Modifier.weight(1f), Icons.Rounded.Add, filled = false)
                        AuroraButton(t("+ صف", "+ Ligne", "+ Row"), {
                            syncTable(headers, rows + listOf(List(headers.size) { "" }))
                        }, Modifier.weight(1f), Icons.Rounded.Add, filled = false)
                    }
                    Spacer(Modifier.height(6.dp))
                    Dim(t("تُزامَن الخلايا مباشرة مع بيانات الشريحة وتصدير HTML/PDF/PPTX.", "Les cellules se synchronisent avec les données et les exports HTML/PDF/PPTX.", "Cells sync directly with the slide data and HTML/PDF/PPTX exports."), size = 11.sp)
                }
            }
        }

        // Smart import
        GlassCard {
            Txt(t("📥 استيراد وتلخيص تلقائي إلى شرائح", "📥 Import & résumé automatique", "📥 Import & auto-summarize to slides"), size = 16.sp, weight = FontWeight.Bold)
            Dim(t("الغلاف • المقدمة • المحاور بـ6 أنماط • الخاتمة • المراجع", "Couverture • intro • axes (6 styles) • conclusion • références", "Cover • intro • axes (6 styles) • conclusion • references"), Modifier.padding(top = 2.dp))
            Spacer(Modifier.height(8.dp))
            AField(rawText, { rawText = it }, t("الصق نصاً أو استورد ملفاً", "Collez un texte ou importez", "Paste text or import a file"), singleLine = false, minLines = 4)
            Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AuroraButton(t("استيراد ملف", "Importer", "Import file"), { importLauncher.launch("*/*") }, Modifier.weight(1f), Icons.Rounded.FileOpen, filled = false)
                AuroraButton(t("ولّد الشرائح", "Générer", "Generate"), {
                    if (rawText.isBlank()) toast(ctx, msgNoText) else if (state.isOnlineMode) {
                        if (state.userGeminiApiKey.isBlank()) {
                            exposeAiError = msgExposeMissingKey
                        } else {
                            exposeAiBusy = true; exposeAiError = null
                            editorScope.launch {
                                val reply = GeminiClient.slidesOutcome(state.userGeminiApiKey, d.presentationTitle, rawText)
                                exposeAiBusy = false
                                val built = reply.value
                                if (built == null) {
                                    exposeAiError = reply.error ?: msgExposeFormat
                                } else {
                                    state.update { copy(slides = built) }
                                    sel = 0
                                    toast(ctx, msgBuilt)
                                }
                            }
                        }
                    } else {
                        val built = TextTools.buildSlides(d.presentationTitle, d.studentName, rawText)
                        state.update { copy(slides = built) }
                        sel = 0
                        toast(ctx, msgBuilt)
                    }
                }, Modifier.weight(1f), Icons.Rounded.Check, enabled = !exposeAiBusy)
            }
            if (exposeAiBusy) AiLoadingRow(msgAiWorking, Modifier.padding(top = 8.dp))
            exposeAiError?.let { AiErrorBanner(it, Modifier.padding(top = 8.dp)) }
        }
    }
}

// ═════════════════════════════════════════════════════════════
//  4) ACADEMIA (LMD, bank, QCM, researcher)
// ═════════════════════════════════════════════════════════════

@Composable
fun AcademiaScreen(state: AppState) {
    val d = state.data
    val ctx = LocalContext.current
    val c = LocalAurora.current
    val role = LocalRole.current
    var tab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        t("حاسبة LMD", "Calcul LMD", "LMD calculator"),
        t("بنك المحاضرات", "Banque", "UDL bank"),
        t("ملخص و QCM", "Résumé & QCM", "Summary & QCM"),
        t("حقيبة الباحث", "Chercheur", "Researcher"),
        t("مُجدِّل الامتحانات", "Planning", "Exam scheduler")
    )

    ScreenColumn {
        ScreenHeader(
            t("الحقيبة الأكاديمية", "Portefeuille académique", "Academic toolkit"),
            t("نظام LMD الجزائري • التعويض • الأرصدة", "Système LMD algérien • compensation • crédits", "Algerian LMD • compensation • credits"),
            "🎓"
        )
        ChipRow(tabs, tab, { tab = it })

        when (tab) {
            0 -> {
                var sem by remember { mutableIntStateOf(1) }
                var name by remember { mutableStateOf("") }
                var typeIdx by remember { mutableIntStateOf(0) }
                var coef by remember { mutableStateOf("2") }
                var credits by remember { mutableStateOf("4") }
                var td by remember { mutableStateOf("") }
                var exam by remember { mutableStateOf("") }
                var modeIdx by remember { mutableIntStateOf(0) }
                val types = listOf("UEF", "UEM", "UED", "UET")
                val modes = listOf("0.40", "0.50", "exam")
                val modeLabels = listOf(t("40٪ TD / 60٪ امتحان", "40% TD / 60% Ex.", "40% TD / 60% Exam"), t("50٪ / 50٪", "50% / 50%", "50% / 50%"), t("100% امتحان", "100% Examen", "100% Exam"))
                val msgName = t("أدخل اسم المقياس", "Saisissez le nom", "Enter module name")
                val mods = d.modules.filter { it.sem == sem }
                val res = LmdEngine.semester(mods)

                GlassCard {
                    ChipRow(listOf("S1", "S2"), sem - 1, { sem = it + 1 })
                    Spacer(Modifier.height(10.dp))
                    Txt(t("إضافة مقياس", "Ajouter un module", "Add a module"), size = 15.sp, weight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    AField(name, { name = it }, t("اسم المقياس", "Module", "Module name"))
                    Spacer(Modifier.height(6.dp))
                    ChipRow(types, typeIdx, { typeIdx = it })
                    Spacer(Modifier.height(6.dp))
                    ChipRow(modeLabels, modeIdx, { modeIdx = it })
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.weight(1f)) { AField(coef, { coef = it }, t("المعامل", "Coef", "Coef"), numeric = true) }
                        Box(Modifier.weight(1f)) { AField(credits, { credits = it }, t("الأرصدة", "Crédits", "Credits"), numeric = true) }
                    }
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.weight(1f)) { AField(td, { td = it }, "TD/TP /20", numeric = true) }
                        Box(Modifier.weight(1f)) { AField(exam, { exam = it }, t("الامتحان /20", "Examen /20", "Exam /20"), numeric = true) }
                    }
                    Txt(
                        when (modeIdx) {
                            1 -> "0.50 × TD/TP + 0.50 × Exam"
                            2 -> "100% × Exam"
                            else -> "0.40 × TD/TP + 0.60 × Exam"
                        }, Modifier.padding(top = 6.dp), 11.sp, color = c.gold
                    )
                    AuroraButton(t("إضافة", "Ajouter", "Add"), {
                        if (name.isBlank()) toast(ctx, msgName) else {
                            val m = LmdModule(
                                Util.uid("md"), name.trim(), sem, types[typeIdx],
                                toD(coef).toInt().coerceAtLeast(1), toD(credits).toInt().coerceAtLeast(0),
                                toD(td).coerceIn(0.0, 20.0), toD(exam).coerceIn(0.0, 20.0),
                                modes[modeIdx]
                            )
                            state.update { copy(modules = modules + m) }
                            name = ""; td = ""; exam = ""
                        }
                    }, Modifier.fillMaxWidth().padding(top = 10.dp), Icons.Rounded.Add)
                }

                GlassCard {
                    Txt(t("نتيجة السداسي S", "Résultat du semestre S", "Semester S result") + sem, size = 15.sp, weight = FontWeight.Bold)
                    Txt(Util.fmt2(res.average) + " / 20", Modifier.padding(top = 4.dp), 30.sp, FontWeight.ExtraBold, color = if (res.validated) c.good else c.coral)
                    Dim(t("الأرصدة المكتسبة: ", "Crédits acquis: ", "Credits earned: ") + res.earnedCredits + " / " + res.totalCredits)
                    Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (mods.isNotEmpty()) {
                            Pill(if (res.validated) t("سداسي مُحقَّق", "Semestre validé", "Semester validated") else t("غير مُحقَّق", "Non validé", "Not validated"), if (res.validated) c.good else c.bad)
                            if (res.compensated) Pill(t("تعويض تلقائي", "Compensation", "Compensation"), c.gold)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    val annual = LmdEngine.annualAverage(d.modules)
                    Dim(t("المعدل السنوي المربوط بمحور الكفاءة الأكاديمية: ", "Moyenne annuelle liée à l'axe académique: ", "Annual average linked to the academic axis: ") + Util.fmt2(annual) + "/20")
                    ProgressBar((annual / 20.0).toFloat(), Modifier.padding(top = 4.dp))
                }

                mods.forEach { m ->
                    val avg = LmdEngine.moduleAverage(m)
                    GlassCard(padding = 12.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Txt(m.name, size = 14.sp, weight = FontWeight.Bold)
                                Dim(m.type + " • coef " + m.coef + " • " + m.credits + " cr • TD " + Util.fmt(m.td) + " • Ex " + Util.fmt(m.exam))
                            }
                            Pill(Util.fmt2(avg), if (avg >= 10) c.good else c.bad)
                            Spacer(Modifier.width(6.dp))
                            IconBtn(Icons.Rounded.Delete, { state.update { copy(modules = modules.filter { it.id != m.id }) } }, c.bad, 34)
                        }
                    }
                }
            }

            1 -> {
                var cat by remember { mutableIntStateOf(0) }
                val cats = listOf("Cours", "TD/TP", "Examens")
                var title by remember { mutableStateOf("") }
                var catNew by remember { mutableIntStateOf(0) }
                var content by remember { mutableStateOf("") }
                var open by remember { mutableStateOf<String?>(null) }
                val canPublish = role == AppRole.STUDENT || role == AppRole.SUPERVISOR
                val msgMissing = t("أكمل العنوان والمحتوى", "Complétez les champs", "Fill title and content")
                val msgOk = t("تم النشر في بنك UDL ✅", "Publié ✅", "Published ✅")
                ChipRow(listOf(t("الكل", "Tous", "All")) + cats, cat, { cat = it })
                val all = UdlDataset.seedBank + d.userBank
                all.filter { cat == 0 || it.category == cats[cat - 1] }.forEach { f ->
                    GlassCard(padding = 14.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Txt(f.title, size = 14.sp, weight = FontWeight.Bold)
                                Dim(f.author)
                            }
                            Pill(f.category, c.indigo)
                        }
                        if (open == f.id) Txt(f.content, Modifier.padding(top = 8.dp), 13.sp)
                        Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            AuroraButton(if (open == f.id) t("إخفاء", "Masquer", "Hide") else t("عرض", "Voir", "View"), { open = if (open == f.id) null else f.id }, Modifier.weight(1f), filled = false)
                            AuroraButton(t("تنزيل", "Télécharger", "Download"), { exportTextFile(ctx, f.title, f.title + "\n" + f.author + "\n\n" + f.content) }, Modifier.weight(1f), Icons.Rounded.Download)
                            if (f.id in d.userBank.map { it.id }) {
                                IconBtn(Icons.Rounded.Delete, { state.update { copy(userBank = userBank.filter { it.id != f.id }) } }, c.bad)
                            }
                        }
                    }
                }
                if (canPublish) {
                    GlassCard {
                        Txt(t("نشر ملف جديد", "Publier un fichier", "Publish a file"), size = 15.sp, weight = FontWeight.Bold)
                        Spacer(Modifier.height(6.dp))
                        AField(title, { title = it }, t("العنوان", "Titre", "Title"))
                        Spacer(Modifier.height(6.dp))
                        ChipRow(cats, catNew, { catNew = it })
                        Spacer(Modifier.height(6.dp))
                        AField(content, { content = it }, t("المحتوى", "Contenu", "Content"), singleLine = false, minLines = 4)
                        AuroraButton(t("نشر", "Publier", "Publish"), {
                            if (title.isBlank() || content.isBlank()) toast(ctx, msgMissing) else {
                                val author = if (role == AppRole.SUPERVISOR) d.supervisorName.ifBlank { "أستاذ" } else d.studentName.ifBlank { "طالب" }
                                state.update { copy(userBank = userBank + BankFile(Util.uid("bk"), title.trim(), cats[catNew], author, content.trim())) }
                                title = ""; content = ""
                                toast(ctx, msgOk)
                            }
                        }, Modifier.fillMaxWidth().padding(top = 10.dp), Icons.Rounded.Upload)
                    }
                } else RoleNote(t("النشر متاح للطالب والأستاذ المشرف فقط", "Publication réservée aux étudiants et encadreurs", "Publishing is for students and supervisors only"))
            }

            2 -> {
                var text by remember { mutableStateOf("") }
                var summary by remember { mutableStateOf<List<String>>(emptyList()) }
                var qcm by remember { mutableStateOf<List<com.udl.rafiqstudent.domain.Qcm>>(emptyList()) }
                var answers by remember { mutableStateOf<Map<Int, Int>>(emptyMap()) }
                var graded by remember { mutableStateOf(false) }
                var flashcards by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
                val msgEmpty = t("الصق نصاً أطول (عدة جمل) أولاً", "Collez un texte plus long", "Paste a longer text first")
                val msgGenWorking = t("جارٍ التوليد عبر Gemini…", "Génération via Gemini…", "Generating via Gemini…")
                val academiaScope = rememberCoroutineScope()
                var aiBusy by remember { mutableStateOf(false) }
                var aiError by remember { mutableStateOf<String?>(null) }
                val msgMissingKey = t(
                    "مفتاح Gemini مفقود — أضفه من أيقونة السحابة أعلى الشاشة",
                    "Clé Gemini manquante — ajoutez-la via l'icône nuage en haut",
                    "Missing Gemini key — add it via the cloud icon at the top"
                )
                val msgAiFormat = t("تعذّر قراءة رد Gemini — حاول مجدداً", "Réponse Gemini illisible — réessayez", "Could not read Gemini's reply — try again")
                fun flashcardsFrom(raw: String): List<Pair<String, String>> {
                    val sents = com.udl.rafiqstudent.domain.TextTools.sentences(raw)
                    return sents.take(12).mapNotNull { s ->
                        val term = com.udl.rafiqstudent.domain.TextTools.keywordFreq(s, 1).firstOrNull()?.first
                        if (term == null) null else Pair("? ما معنى «$term»؟", s)
                    }
                }
                GlassCard {
                    AField(text, { text = it }, t("الصق نص المحاضرة", "Collez le cours", "Paste lecture text"), singleLine = false, minLines = 6)
                    Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AuroraButton(t("لخّص", "Résumer", "Summarize"), {
                            if (text.isBlank()) toast(ctx, msgEmpty) else if (state.isOnlineMode) {
                                if (state.userGeminiApiKey.isBlank()) {
                                    aiError = msgMissingKey
                                } else {
                                    aiBusy = true; aiError = null
                                    academiaScope.launch {
                                        val reply = GeminiClient.summarizeOutcome(state.userGeminiApiKey, text)
                                        aiBusy = false
                                        val v = reply.value
                                        if (v == null) aiError = reply.error ?: msgAiFormat else summary = v
                                    }
                                }
                            } else {
                                val v = TextTools.summarize(text, 5)
                                if (v.isEmpty()) toast(ctx, msgEmpty) else summary = v
                            }
                        }, Modifier.weight(1f), Icons.Rounded.Check, enabled = !aiBusy)
                        AuroraButton(t("ولّد خرائط تكرار", "Flashcards", "Generate flashcards"), {
                            if (text.isBlank()) toast(ctx, msgEmpty) else if (state.isOnlineMode) {
                                if (state.userGeminiApiKey.isBlank()) {
                                    aiError = msgMissingKey
                                } else {
                                    aiBusy = true; aiError = null
                                    academiaScope.launch {
                                        val reply = GeminiClient.flashcardsOutcome(state.userGeminiApiKey, text)
                                        aiBusy = false
                                        val v = reply.value
                                        if (v == null) aiError = reply.error ?: msgAiFormat else flashcards = v
                                    }
                                }
                            } else {
                                val v = flashcardsFrom(text)
                                if (v.isEmpty()) toast(ctx, msgEmpty) else flashcards = v
                            }
                        }, Modifier.weight(1f), Icons.Rounded.Check, filled = false, enabled = !aiBusy)
                        AuroraButton(t("ولّد 5 QCM", "5 QCM", "5 MCQs"), {
                            if (text.isBlank()) toast(ctx, msgEmpty) else if (state.isOnlineMode) {
                                if (state.userGeminiApiKey.isBlank()) {
                                    aiError = msgMissingKey
                                } else {
                                    aiBusy = true; aiError = null
                                    academiaScope.launch {
                                        val reply = GeminiClient.generateQcmOutcome(state.userGeminiApiKey, text, 5)
                                        aiBusy = false
                                        val v = reply.value
                                        if (v == null) aiError = reply.error ?: msgAiFormat else { qcm = v; answers = emptyMap(); graded = false }
                                    }
                                }
                            } else {
                                val v = TextTools.generateQcm(text, 5)
                                if (v.isEmpty()) toast(ctx, msgEmpty) else { qcm = v; answers = emptyMap(); graded = false }
                            }
                        }, Modifier.weight(1f), Icons.Rounded.Check, filled = false, enabled = !aiBusy)
                    }
                    if (aiBusy) AiLoadingRow(msgGenWorking, Modifier.padding(top = 8.dp))
                    aiError?.let { AiErrorBanner(it, Modifier.padding(top = 8.dp)) }
                }
                if (summary.isNotEmpty()) {
                    GlassCard {
                        Txt(t("📝 الملخص المركّز", "📝 Résumé", "📝 Focused summary"), size = 15.sp, weight = FontWeight.Bold)
                        summary.forEach { Txt("• $it", Modifier.padding(top = 6.dp), 13.sp) }
                        AuroraButton(t("نسخ", "Copier", "Copy"), { copyToClipboard(ctx, summary.joinToString("\n") { "• $it" }); toast(ctx, "✓") }, Modifier.fillMaxWidth().padding(top = 8.dp), Icons.Rounded.ContentCopy, filled = false)
                    }
                }
                if (flashcards.isNotEmpty()) {
                    GlassCard {
                        Txt(t("🃏 خرائط التكرار (دوس لاستعراض الخلف)", "🃏 Flashcards (touchez pour retourner)", "🃏 Flashcards (tap to flip)"), size = 15.sp, weight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        flashcards.forEach { (front, back) ->
                            FlashCard(front, back)
                            Spacer(Modifier.height(8.dp))
                        }
                    }
                }
                if (qcm.isNotEmpty()) {
                    qcm.forEachIndexed { qi, q ->
                        GlassCard {
                            Txt("${qi + 1}. ${q.question}", size = 14.sp, weight = FontWeight.Bold)
                            q.options.forEachIndexed { oi, opt ->
                                val chosen = answers[qi] == oi
                                val color = when {
                                    graded && oi == q.answer -> c.good
                                    graded && chosen -> c.bad
                                    chosen -> c.coral
                                    else -> c.border
                                }
                                Box(
                                    Modifier.padding(top = 6.dp).fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                        .border(1.5.dp, color, RoundedCornerShape(12.dp))
                                        .clickable(enabled = !graded) { answers = answers + (qi to oi) }.padding(10.dp)
                                ) { Txt(opt, size = 13.sp) }
                            }
                            if (graded && q.explanation.isNotBlank()) {
                                Box(
                                    Modifier.padding(top = 8.dp).fillMaxWidth().clip(RoundedCornerShape(12.dp))
                                        .background(c.indigo.copy(alpha = 0.13f))
                                        .border(1.dp, c.indigo.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                                        .padding(10.dp)
                                ) {
                                    Column {
                                        Txt(t("💡 الشرح", "💡 Explication", "💡 Explanation"), size = 12.sp, weight = FontWeight.Bold, color = c.indigo)
                                        Txt(q.explanation, Modifier.padding(top = 2.dp), 13.sp)
                                    }
                                }
                            }
                        }
                    }
                    if (!graded) {
                        AuroraButton(t("صحّح", "Corriger", "Grade"), { graded = true }, Modifier.fillMaxWidth(), Icons.Rounded.Check)
                    } else {
                        val score = qcm.indices.count { answers[it] == qcm[it].answer }
                        GlassCard {
                            Txt(t("النتيجة: ", "Score: ", "Score: ") + score + " / " + qcm.size, size = 20.sp, weight = FontWeight.ExtraBold, color = if (score * 2 >= qcm.size) c.good else c.bad)
                        }
                    }
                }
            }


            4 -> {
                val targets = LmdEngine.scheduler(d.modules)
                val hourly = LmdEngine.dailyHours(targets, 5.0)
                val totalDaily = hourly.sumOf { it.second }
                var aiPlan by remember { mutableStateOf("") }
                var aiPlanBusy by remember { mutableStateOf(false) }
                var aiPlanError by remember { mutableStateOf<String?>(null) }
                val planScope = rememberCoroutineScope()
                val msgPlanMissingKey = t(
                    "مفتاح Gemini مفقود — أضفه من أيقونة السحابة أعلى الشاشة",
                    "Clé Gemini manquante — ajoutez-la via l'icône nuage en haut",
                    "Missing Gemini key — add it via the cloud icon at the top"
                )
                val msgPlanWorking = t("جارٍ إعداد خطة مراجعة ذكية عبر Gemini…", "Plan de révision via Gemini…", "Building your smart revision plan via Gemini…")
                val msgPlanFormat = t("تعذّر قراءة رد Gemini — حاول مجدداً", "Réponse Gemini illisible — réessayez", "Could not read Gemini's reply — try again")

                Txt(t("مُجدِّل الامتحانات بالفهرس الموزون", "Planning pondéré des examens", "Priority-weighted exam scheduler"), size = 17.sp, weight = FontWeight.ExtraBold)
                Dim(t("ترتيب الأولوية = المعامل × Exam_Target • Exam_Target = (10 − TD×0.40) ÷ 0.60", "Priorité = Coef × Exam_Target • Exam_Target = (10 − TD×0.40) ÷ 0.60", "Priority = Coeff × Exam_Target • Exam_Target = (10 − TD×0.40) ÷ 0.60"), Modifier.padding(top = 4.dp, bottom = 10.dp), 11.sp)

                if (state.isOnlineMode) {
                    GlassCard(padding = 14.dp) {
                        Txt(t("🤖 خطة مراجعة ذكية (Gemini)", "🤖 Plan de révision IA", "🤖 Smart revision plan (Gemini)"), size = 15.sp, weight = FontWeight.Bold)
                        Dim(t("خطة مخصصة لمقاييسك الحقيقية: أولويات، جدول يومي، ونقاط الضعف.", "Plan sur mesure pour vos modules : priorités, emploi du temps, points faibles.", "A plan tailored to your real modules: priorities, daily schedule, weak spots."), Modifier.padding(top = 4.dp), 12.sp)
                        Spacer(Modifier.height(10.dp))
                        AuroraButton(t("ولّد خطتي الذكية", "Générer mon plan IA", "Generate my smart plan"), {
                            if (state.userGeminiApiKey.isBlank()) {
                                aiPlanError = msgPlanMissingKey
                            } else {
                                aiPlanBusy = true; aiPlanError = null
                                planScope.launch {
                                    val modsText = d.modules.joinToString("\n") { m ->
                                        val tgt = targets.firstOrNull { it.module.id == m.id }
                                        "- " + m.name + " (S" + m.sem + ", " + m.type + ", coef " + m.coef + ", TD " + Util.fmt(m.td) + ", Exam " + Util.fmt(m.exam) +
                                            (if (tgt != null) ", Exam_Target " + Util.fmt2(tgt.target) + "/20, priority " + Util.fmt2(tgt.priority) else ", already >= 10") + ")"
                                    }
                                    val prompt = "You are an Algerian LMD study coach. Student modules and scores:\n" + modsText +
                                        "\nBuild a concrete revision plan: priority order of topics, a realistic daily schedule (about 5 hours/day), " +
                                        "what to revise first in each weak module and why, and short checkpoints before the exams. " +
                                        "Write in the same language as the module names. Be specific to these modules, no generic advice."
                                    val outcome = GeminiClient.askOutcome(state.userGeminiApiKey, prompt, maxOutputTokens = 2048)
                                    aiPlanBusy = false
                                    val text = outcome.text
                                    if (text.isNullOrBlank()) aiPlanError = outcome.error ?: msgPlanFormat else aiPlan = text.trim()
                                }
                            }
                        }, Modifier.fillMaxWidth(), Icons.Rounded.AutoAwesome, enabled = !aiPlanBusy)
                        if (aiPlanBusy) AiLoadingRow(msgPlanWorking, Modifier.padding(top = 10.dp))
                        aiPlanError?.let { AiErrorBanner(it, Modifier.padding(top = 10.dp)) }
                        if (aiPlan.isNotBlank()) {
                            Spacer(Modifier.height(10.dp))
                            Txt(aiPlan, size = 13.sp)
                        }
                    }
                }

                if (targets.isEmpty()) {
                    GlassCard {
                        Txt(t("🎉 كل المقاييس معروفة بمعدل ≥ 10 — لا يوجد ضغط على امتحان", "🎉 Tous les modules ≥ 10", "🎉 All modules ≥ 10 — no exam pressure"), size = 14.sp, weight = FontWeight.Bold)
                    }
                } else {
                    targets.forEachIndexed { i, target ->
                        val m = target.module
                        val hours = hourly.firstOrNull { it.first == target }?.second ?: 0.0
                        val share = if (hourly.isEmpty()) 0f else (target.priority / hourly.sumOf { it.first.priority }).toFloat()
                        GlassCard(padding = 14.dp) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Pill("#${i + 1}", c.coral)
                                Spacer(Modifier.width(8.dp))
                                Column(Modifier.weight(1f)) {
                                    Txt(m.name, size = 14.sp, weight = FontWeight.Bold)
                                    Dim("${m.type} • coef ${m.coef} • S${m.sem}", size = 11.sp)
                                }
                                Pill(t("Target: ", "Objectif: ", "Target: ") + Util.fmt2(target.target) + "/20", c.gold)
                            }
                            Spacer(Modifier.height(8.dp))
                            Txt(t("الأولوية = ${m.coef} × ${Util.fmt2(target.target)} = ${Util.fmt2(target.priority)}", "Priorité = ${m.coef} × ${Util.fmt2(target.target)} = ${Util.fmt2(target.priority)}", "Priority = ${m.coef} × ${Util.fmt2(target.target)} = ${Util.fmt2(target.priority)}"), size = 11.sp)
                            Spacer(Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Txt(t("ساعات المراجعة/اليوم", "Heures/jour", "Daily review hours"), Modifier.weight(1f), 12.sp)
                                Txt(Util.fmt(hours) + " ℎ", size = 14.sp, weight = FontWeight.ExtraBold, color = c.coral)
                            }
                            Spacer(Modifier.height(4.dp))
                            ProgressBar(share, Modifier.fillMaxWidth(), c.coral)
                        }
                    }
                    GlassCard(padding = 14.dp) {
                        Txt(t("إجمالي ساعات المراجعة/اليوم", "Total/jour", "Total daily hours"), size = 14.sp, weight = FontWeight.Bold)
                        Txt(Util.fmt(totalDaily) + " ح " + t("موزعة حسب الأولوية", "réparties selon la priorité", "allocated by priority"), Modifier.padding(top = 4.dp), 18.sp, FontWeight.ExtraBold, color = c.good)
                    }
                }
            }

            else -> {
                var authors by remember { mutableStateOf("") }
                var year by remember { mutableStateOf("") }
                var rTitle by remember { mutableStateOf("") }
                var source by remember { mutableStateOf("") }
                var url by remember { mutableStateOf("") }
                var styleIdx by remember { mutableIntStateOf(0) }
                var tool by remember { mutableIntStateOf(0) }
                var when_ by remember { mutableStateOf("") }
                var topic by remember { mutableStateOf("") }
                val tools = listOf("SPSS", "R", "Excel")
                val citation = if (styleIdx == 0) TextTools.apa(authors, year, rTitle, source, url) else TextTools.harvard(authors, year, rTitle, source, url)
                var researchTopic by remember { mutableStateOf("") }
                var aiResearch by remember { mutableStateOf("") }
                var researchBusy by remember { mutableStateOf(false) }
                var researchError by remember { mutableStateOf<String?>(null) }
                val researchScope = rememberCoroutineScope()
                val msgResearchMissingKey = t(
                    "مفتاح Gemini مفقود — أضفه من أيقونة السحابة أعلى الشاشة",
                    "Clé Gemini manquante — ajoutez-la via l'icône nuage en haut",
                    "Missing Gemini key — add it via the cloud icon at the top"
                )
                val msgResearchNeedsOnline = t(
                    "الصياغة البحثية الذكية تتطلب وضع أونلاين",
                    "La formulation IA nécessite le mode en ligne",
                    "Smart research formulation requires Online mode"
                )
                val msgResearchWorking = t("جارٍ الصياغة البحثية عبر Gemini…", "Formulation via Gemini…", "Formulating via Gemini…")
                val msgResearchFormat = t("تعذّر قراءة رد Gemini — حاول مجدداً", "Réponse Gemini illisible — réessayez", "Could not read Gemini's reply — try again")
                val msgResearchTopicFirst = t("اكتب موضوع البحث أولاً", "Écrivez d'abord le sujet", "Type the research topic first")
                val msgBook = t("تم حجز الاستشارة ✅", "Consultation réservée ✅", "Consultation booked ✅")
                val msgMissing = t("حدد الموعد والموضوع", "Précisez date et sujet", "Provide date and topic")

                GlassCard {
                    Txt(t("📚 منسّق المراجع", "📚 Formateur de références", "📚 Reference formatter"), size = 15.sp, weight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    ChipRow(listOf("APA 7th", "Harvard"), styleIdx, { styleIdx = it })
                    Spacer(Modifier.height(6.dp))
                    AField(authors, { authors = it }, t("المؤلفون (Nom, P.)", "Auteurs (Nom, P.)", "Authors (Last, F.)"))
                    Spacer(Modifier.height(6.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Box(Modifier.weight(1f)) { AField(year, { year = it }, t("السنة", "Année", "Year"), numeric = true) }
                        Box(Modifier.weight(2f)) { AField(source, { source = it }, t("المصدر / الناشر", "Source / éditeur", "Source / publisher")) }
                    }
                    Spacer(Modifier.height(6.dp))
                    AField(rTitle, { rTitle = it }, t("العنوان", "Titre", "Title"))
                    Spacer(Modifier.height(6.dp))
                    AField(url, { url = it }, "URL / DOI")
                    Spacer(Modifier.height(8.dp))
                    Txt(citation.ifBlank { "—" }, size = 13.sp, color = c.gold)
                    AuroraButton(t("نسخ المرجع", "Copier", "Copy reference"), { copyToClipboard(ctx, citation); toast(ctx, "✓") }, Modifier.fillMaxWidth().padding(top = 8.dp), Icons.Rounded.ContentCopy)
                }

                GlassCard {
                    Txt(t("🔬 باحث أكاديمي ذكي (Gemini)", "🔬 Chercheur académique IA", "🔬 Academic researcher (Gemini)"), size = 15.sp, weight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    AField(researchTopic, { researchTopic = it }, t("موضوع أو فكرة البحث", "Sujet ou idée de recherche", "Research topic or idea"), singleLine = false, minLines = 3)
                    Spacer(Modifier.height(10.dp))
                    AuroraButton(t("صياغة بحثية ذكية", "Formuler via l'IA", "Smart formulation"), {
                        if (!state.isOnlineMode) {
                            researchError = msgResearchNeedsOnline
                        } else if (researchTopic.isBlank()) {
                            researchError = msgResearchTopicFirst
                        } else if (state.userGeminiApiKey.isBlank()) {
                            researchError = msgResearchMissingKey
                        } else {
                            researchBusy = true; researchError = null
                            researchScope.launch {
                                val prompt = "You are an academic research supervisor. Research idea: \"" + researchTopic.trim() + "\". " +
                                    "Student specialty: " + d.specialty.ifBlank { "(not specified)" } + ", faculty " + d.faculty.ifBlank { "-" } + ". " +
                                    "Deliver, in the same language as the idea: (1) a precise research problem formulation, (2) 2-3 research questions, " +
                                    "(3) 2 testable hypotheses, (4) a thesis outline (chapters with sub-points), " +
                                    "(5) 5 realistic references formatted in APA 7th and then the same 5 in IEEE style. " +
                                    "Separate the APA and IEEE lists with a line containing only IEEE:"
                                val outcome = GeminiClient.askOutcome(state.userGeminiApiKey, prompt, maxOutputTokens = 3072)
                                researchBusy = false
                                val text = outcome.text
                                if (text.isNullOrBlank()) researchError = outcome.error ?: msgResearchFormat else aiResearch = text.trim()
                            }
                        }
                    }, Modifier.fillMaxWidth(), Icons.Rounded.AutoAwesome, filled = false, enabled = !researchBusy)
                    if (researchBusy) AiLoadingRow(msgResearchWorking, Modifier.padding(top = 10.dp))
                    researchError?.let { AiErrorBanner(it, Modifier.padding(top = 10.dp)) }
                    if (aiResearch.isNotBlank()) {
                        Spacer(Modifier.height(10.dp))
                        Txt(aiResearch, size = 13.sp)
                        Spacer(Modifier.height(10.dp))
                        AuroraButton(t("نسخ الناتج", "Copier", "Copy result"), { copyToClipboard(ctx, aiResearch); toast(ctx, "✓") }, Modifier.fillMaxWidth(), Icons.Rounded.ContentCopy, filled = false)
                    }
                }

                GlassCard {
                    Txt(t("📈 حجز استشارة إحصائية", "📈 Consultation statistique", "📈 Statistical consultation"), size = 15.sp, weight = FontWeight.Bold)
                    Spacer(Modifier.height(6.dp))
                    ChipRow(tools, tool, { tool = it })
                    Spacer(Modifier.height(6.dp))
                    AField(when_, { when_ = it }, t("الموعد (مثال: 2026-03-12 10:00)", "Date (ex: 2026-03-12 10:00)", "Date (e.g. 2026-03-12 10:00)"))
                    Spacer(Modifier.height(6.dp))
                    AField(topic, { topic = it }, t("الموضوع", "Sujet", "Topic"))
                    AuroraButton(t("احجز", "Réserver", "Book"), {
                        if (when_.isBlank() || topic.isBlank()) toast(ctx, msgMissing) else {
                            state.update { copy(consultations = consultations + (tools[tool] + " • " + when_.trim() + " • " + topic.trim())) }
                            when_ = ""; topic = ""
                            toast(ctx, msgBook)
                        }
                    }, Modifier.fillMaxWidth().padding(top = 10.dp), Icons.Rounded.CalendarMonth)
                    d.consultations.forEachIndexed { i, s ->
                        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Txt(s, Modifier.weight(1f), 12.sp)
                            IconBtn(Icons.Rounded.Close, { state.update { copy(consultations = consultations.filterIndexed { j, _ -> j != i }) } }, c.bad, 30)
                        }
                    }
                }

                GlassCard {
                    Txt(t("🤝 الدعم البيداغوجي (Peer Tutoring)", "🤝 Tutorat entre pairs", "🤝 Peer tutoring"), size = 15.sp, weight = FontWeight.Bold)
                    UdlDataset.tutoringGroups.forEach { (id, label) ->
                        val joined = id in d.tutoringJoined
                        Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                            Txt(label, Modifier.weight(1f), 13.sp)
                            AuroraButton(
                                if (joined) t("مغادرة", "Quitter", "Leave") else t("انضمام", "Rejoindre", "Join"),
                                { state.update { copy(tutoringJoined = if (joined) tutoringJoined - id else tutoringJoined + id) } },
                                Modifier.width(100.dp), filled = !joined
                            )
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
//  Flip flashcard (lecture converter — Branch 3)
// ─────────────────────────────────────────────────────────────

@Composable
private fun FlashCard(front: String, back: String) {
    val c = LocalAurora.current
    var flipped by remember { mutableStateOf(false) }
    val rot by androidx.compose.animation.core.animateFloatAsState(
        if (flipped) 180f else 0f,
        androidx.compose.animation.core.spring(dampingRatio = 0.7f, stiffness = androidx.compose.animation.core.Spring.StiffnessMedium),
        label = "flip"
    )
    Box(
        Modifier
            .fillMaxWidth()
            .height(140.dp)
            .graphicsLayer { rotationY = rot; cameraDistance = 1200f }
            .clickable { flipped = !flipped }
            .clip(RoundedCornerShape(16.dp))
            .background(if (flipped) c.coral.copy(alpha = 0.15f) else c.card)
            .border(1.dp, if (flipped) c.coral else c.border, RoundedCornerShape(16.dp))
            .padding(16.dp),
        contentAlignment = Alignment.Center
    ) {
        Txt(if (rot > 90f) back else front, size = 13.sp, weight = FontWeight.Medium, align = TextAlign.Center, color = if (rot > 90f) c.text else c.text)
    }
}
