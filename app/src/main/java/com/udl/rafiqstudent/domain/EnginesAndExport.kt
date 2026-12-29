package com.udl.rafiqstudent.domain

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.FileProvider
import com.google.zxing.BarcodeFormat
import com.google.zxing.EncodeHintType
import com.google.zxing.qrcode.QRCodeWriter
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel
import com.udl.rafiqstudent.data.AppData
import com.udl.rafiqstudent.data.AppLang
import com.udl.rafiqstudent.data.Commune
import com.udl.rafiqstudent.data.LmdModule
import com.udl.rafiqstudent.data.Slide
import com.udl.rafiqstudent.data.UdlDataset
import java.io.ByteArrayOutputStream
import java.io.File
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.Random
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

// ═════════════════════════════════════════════════════════════
//  Utilities
// ═════════════════════════════════════════════════════════════

object Util {
    fun sha256Hex(input: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        val sb = StringBuilder()
        for (b in bytes) sb.append(String.format("%02x", b))
        return sb.toString()
    }

    fun today(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    fun nowStamp(): String = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US).format(Date())

    fun uid(prefix: String): String = prefix + System.currentTimeMillis().toString(36) + Random().nextInt(999)

    fun esc(s: String): String = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;")

    fun fmt(d: Double): String =
        if (d == Math.floor(d) && abs(d) < 1e12) d.toLong().toString() else String.format(Locale.US, "%.1f", d)

    fun fmt2(d: Double): String = String.format(Locale.US, "%.2f", d)

    fun isArabic(s: String): Boolean = s.any { it in '\u0600'..'\u06FF' }

    /** Parses "label:value" pairs separated by ; or new lines. */
    fun parsePairs(raw: String): Pair<List<String>, List<Double>> {
        val labels = ArrayList<String>()
        val values = ArrayList<Double>()
        raw.split(';', '\n', '،').forEach { part ->
            val p = part.trim()
            if (p.isNotEmpty() && p.contains(':')) {
                val label = p.substringBeforeLast(':').trim()
                val v = p.substringAfterLast(':').trim().replace(',', '.').toDoubleOrNull()
                if (label.isNotEmpty() && v != null) {
                    labels.add(label); values.add(v)
                }
            }
        }
        return Pair(labels, values)
    }

    fun pairsToText(labels: List<String>, values: List<Double>): String =
        labels.indices.joinToString("; ") { labels[it] + ": " + fmt(values.getOrElse(it) { 0.0 }) }
}

// ═════════════════════════════════════════════════════════════
//  LMD engine (Algerian system) with compensation
// ═════════════════════════════════════════════════════════════

data class SemesterResult(
    val average: Double,
    val earnedCredits: Int,
    val totalCredits: Int,
    val compensated: Boolean,
    val validated: Boolean
)

object LmdEngine {
    /** TD/TP weight + Exam weight per mode. mode: "0.40" | "0.50" | "exam" */
    fun weightsFor(mode: String): Pair<Double, Double> = when (mode) {
        "0.50" -> 0.50 to 0.50
        "exam" -> 0.0 to 1.0
        else -> 0.40 to 0.60
    }

    fun moduleAverage(td: Double, exam: Double, mode: String = "0.40"): Double {
        val (wtd, wex) = weightsFor(mode)
        return wtd * td + wex * exam
    }

    fun moduleAverage(m: LmdModule): Double = moduleAverage(m.td, m.exam, m.mode)

    /** Minimum exam score needed to reach a passing note (>= 10). */
    fun examTarget(m: LmdModule): Double {
        val (wtd, wex) = weightsFor(m.mode)
        if (wex <= 0.0) return 10.0
        return ((10.0 - wtd * m.td) / wex).coerceIn(0.0, 20.0)
    }

    /**
     * Coefficient-weighted exam scheduler (مُجدوِّل الامتحانات الذكي).
     * Returns failing modules (note < 10) ranked by Priority = Coeff × Exam_Target.
     */
    data class ExamTarget(val module: LmdModule, val target: Double, val priority: Double)

    fun scheduler(mods: List<LmdModule>): List<ExamTarget> =
        mods.filter { moduleAverage(it) < 10.0 }.map { m ->
            val t = examTarget(m)
            ExamTarget(m, t, m.coef * t)
        }.sortedByDescending { it.priority }

    /** Daily revision hours per module, proportional to Priority. */
    fun dailyHours(targets: List<ExamTarget>, hoursPerDay: Double = 5.0): List<Pair<ExamTarget, Double>> {
        val total = targets.sumOf { it.priority }
        if (total <= 0.0) return emptyList()
        return targets.map { it to (hoursPerDay * it.priority / total) }
    }

    fun semester(mods: List<LmdModule>): SemesterResult {
        if (mods.isEmpty()) return SemesterResult(0.0, 0, 0, false, false)
        val coefSum = mods.sumOf { it.coef }.toDouble()
        val avg = if (coefSum == 0.0) 0.0 else mods.sumOf { moduleAverage(it) * it.coef } / coefSum
        val total = mods.sumOf { it.credits }
        val direct = mods.filter { moduleAverage(it) >= 10.0 }.sumOf { it.credits }
        val validated = avg >= 10.0
        val earned = if (validated) total else direct
        return SemesterResult(avg, earned, total, validated && direct < total, validated)
    }

    fun annualAverage(all: List<LmdModule>): Double {
        val s1 = all.filter { it.sem == 1 }
        val s2 = all.filter { it.sem == 2 }
        return when {
            s1.isNotEmpty() && s2.isNotEmpty() -> (semester(s1).average + semester(s2).average) / 2.0
            s1.isNotEmpty() -> semester(s1).average
            s2.isNotEmpty() -> semester(s2).average
            else -> 0.0
        }
    }
}

// ═════════════════════════════════════════════════════════════
//  Adaptive assessment engine
// ═════════════════════════════════════════════════════════════

enum class Dim(val weight: Double, val ar: String, val fr: String, val en: String) {
    TECH(0.40, "التقني", "Technique", "Technical"),
    SJT(0.30, "المواقف المهنية", "Situations pro", "Situational"),
    DIGITAL(0.20, "الرقمي", "Numérique", "Digital")
}

data class Question(
    val id: Int,
    val track: Int,
    val level: Int,
    val dim: Dim,
    val text: String,
    val options: List<String>,
    val answer: Int
)

data class QuizResult(
    val tech: Double,
    val sjt: Double,
    val digital: Double,
    val academic: Double,
    val score: Double
)

object QuestionBank {
    private fun q(id: Int, track: Int, level: Int, dim: Dim, text: String, correct: String, w1: String, w2: String, w3: String): Question {
        val base = listOf(correct, w1, w2, w3)
        val rot = id % 4
        val opts = (0 until 4).map { i -> base[(i - rot + 4) % 4] }
        return Question(id, track, level, dim, text, opts, rot)
    }

    val all: List<Question> = listOf(
        // ───────── Track 0 : GRH / Finance ─────────
        q(1, 0, 1, Dim.TECH, "ما هي المعادلة المحاسبية الأساسية للميزانية؟",
            "الأصول = الخصوم + الأموال الخاصة", "الأصول = الإيرادات − النفقات", "الأصول = رقم الأعمال × 2", "الخصوم = الأصول + الأرباح"),
        q(2, 0, 1, Dim.SJT, "زميل متأخر في تسليم تقرير مشترك قبل الموعد بيوم. ما التصرف الأنسب؟",
            "أتحدث معه لفهم العائق وأعرض المساعدة ثم أبلغ المسؤول إن لزم", "أبلغ المسؤول فوراً دون محادثته", "أنجز جزئي وأترك الباقي", "أنسب العمل لنفسي"),
        q(3, 0, 1, Dim.DIGITAL, "أي نوع من البرامج هو الأنسب لإنجاز جدول حسابات ومعادلات؟",
            "جداول البيانات (Excel / Calc)", "معالج النصوص", "برنامج العروض التقديمية", "متصفح الويب"),
        q(4, 0, 2, Dim.TECH, "رقم الأعمال 1,000,000 دج والتكاليف الكلية 850,000 دج. ما هو هامش الربح؟",
            "15%", "10%", "85%", "150%"),
        q(5, 0, 2, Dim.SJT, "طلب منك أحدهم معلومة سرية عن راتب زميل لغرض غير مهني. ماذا تفعل؟",
            "أرفض بلباقة وأحيل الطلب إلى الجهة المخولة", "أعطيه المعلومة إن كان صديقاً", "أعطيه المعلومة مقابل خدمة", "أتجاهل الطلب دون رد"),
        q(6, 0, 2, Dim.DIGITAL, "ما أفضل ممارسة لحماية ملفات الموظفين الحساسة؟",
            "كلمات مرور قوية ونسخ احتياطية مشفرة وصلاحيات محدودة", "حفظها على سطح المكتب", "إرسالها عبر مجموعات التواصل", "مشاركة كلمة المرور مع الجميع"),
        q(7, 0, 3, Dim.TECH, "إذا كانت القيمة الحالية الصافية (VAN) لمشروع موجبة فهذا يعني:",
            "المشروع مربح ويحقق عائداً يفوق معدل الخصم", "المشروع خاسر حتماً", "لا علاقة لها بالربحية", "المشروع يستردّ رأس المال في سنة واحدة"),
        q(8, 0, 3, Dim.SJT, "تعارض مصالح: مورد قريبك يقدم أقل سعر ضمن مناقصة تشرف عليها. ما الأنسب؟",
            "أصرّح بالعلاقة وأنسحب من قرار الاختيار", "أختاره دون إعلان", "ألغي المناقصة بصمت", "أطلب منه رفع سعره"),
        q(9, 0, 3, Dim.DIGITAL, "ما الدالة الأنسب في Excel للبحث عن قيمة في جدول وإرجاع القيمة المقابلة؟",
            "RECHERCHEV / VLOOKUP", "SOMME / SUM", "ARRONDI / ROUND", "NB.SI / COUNTIF"),
        // ───────── Track 1 : Informatics ─────────
        q(10, 1, 1, Dim.TECH, "ما هو تعقيد البحث الثنائي في مصفوفة مرتبة؟",
            "O(log n)", "O(n)", "O(n²)", "O(1) دائماً"),
        q(11, 1, 1, Dim.SJT, "اكتشفت خطأ في شيفرتك بعد دمجها مع مشروع الفريق. ما التصرف؟",
            "أبلغ الفريق فوراً وأصلحه وأضيف اختباراً", "أصمت وأنتظر أن يكتشفه غيري", "أحذف سجل التغييرات", "ألوم زميلاً آخر"),
        q(12, 1, 1, Dim.DIGITAL, "ما وظيفة نظام Git؟",
            "إدارة إصدارات الشيفرة والتعاون عليها", "ضغط الصور", "تشغيل قواعد البيانات", "تصميم الواجهات فقط"),
        q(13, 1, 2, Dim.TECH, "أي استعلام SQL يعيد عدد الصفوف في جدول؟",
            "SELECT COUNT(*) FROM table", "SELECT SUM(*) FROM table", "COUNT table", "SELECT ROWS FROM table"),
        q(14, 1, 2, Dim.SJT, "طلب العميل ميزة جديدة قبل التسليم بيومين وهي تحتاج أسبوعاً. ما الأنسب؟",
            "أشرح الأثر على الجدول الزمني وأقترح تأجيلها لإصدار لاحق", "أوافق وأعمل ليلاً دون إبلاغ أحد", "أرفض دون شرح", "أنفذها بسرعة دون اختبار"),
        q(15, 1, 2, Dim.DIGITAL, "أي بروتوكول يوفر اتصال ويب مشفراً؟",
            "HTTPS", "HTTP", "FTP", "Telnet"),
        q(16, 1, 3, Dim.TECH, "ما الفرق الجوهري بين المكدس (Stack) والطابور (Queue)؟",
            "Stack: آخر داخل أول خارج (LIFO) و Queue: أول داخل أول خارج (FIFO)", "Stack: FIFO و Queue: LIFO", "لا فرق بينهما", "Stack للنصوص و Queue للأرقام فقط"),
        q(17, 1, 3, Dim.SJT, "وجدت ثغرة أمنية في نظام المؤسسة أثناء تربصك. ما التصرف الصحيح؟",
            "أبلغ المسؤول المعني بسرية وأوثقها دون استغلالها", "أنشرها على مواقع التواصل", "أستغلها لإثبات مهارتي", "أتجاهلها تماماً"),
        q(18, 1, 3, Dim.DIGITAL, "ما أفضل طريقة لتخزين كلمات مرور المستخدمين في قاعدة البيانات؟",
            "تجزئة مع ملح باستخدام bcrypt أو Argon2", "تخزينها كنص عادي", "تشفيرها بـ Base64", "تخزينها في ملف نصي مفتوح"),
        // ───────── Track 2 : ST / Engineering ─────────
        q(19, 2, 1, Dim.TECH, "ما وحدة قياس المقاومة الكهربائية؟",
            "الأوم (Ω)", "الفولت (V)", "الأمبير (A)", "الواط (W)"),
        q(20, 2, 1, Dim.SJT, "لاحظت في الورشة زميلاً يعمل دون معدات الحماية. ما التصرف؟",
            "أنبهه فوراً وأذكّره بإجراءات السلامة", "أتجاهل الأمر", "أصوّره وأنشر الصورة", "أنتظر وقوع حادث"),
        q(21, 2, 1, Dim.DIGITAL, "أي برنامج يُستخدم عادة للرسم الهندسي ثنائي الأبعاد؟",
            "AutoCAD", "Photoshop", "Excel", "Notepad"),
        q(22, 2, 2, Dim.TECH, "وفق قانون أوم، إذا كان الجهد 12 فولت والمقاومة 4 أوم فما شدة التيار؟",
            "3 أمبير", "48 أمبير", "0.33 أمبير", "8 أمبير"),
        q(23, 2, 2, Dim.SJT, "تعطل جهاز أثناء إنتاج حرج وأنت متربص. ما التصرف؟",
            "أوقفه بأمان وأبلغ المشرف دون إصلاح خارج صلاحياتي", "أفتحه وأحاول إصلاحه بنفسي", "أتركه يعمل رغم العطل", "أغادر الورشة"),
        q(24, 2, 2, Dim.DIGITAL, "ما فائدة المحاكاة (Simulation) قبل التصنيع؟",
            "اختبار التصميم وتقليل التكلفة والأخطاء", "إلغاء الحاجة للاختبار الفعلي نهائياً", "تزيين العرض فقط", "زيادة زمن المشروع دون فائدة"),
        q(25, 2, 3, Dim.TECH, "انخفاض معامل القدرة (cos φ) في شبكة كهربائية يعني:",
            "ارتفاع القدرة غير الفعالة وزيادة التيار والضياعات", "تحسن كفاءة الشبكة", "انعدام الأحمال", "ارتفاع الجهد تلقائياً"),
        q(26, 2, 3, Dim.SJT, "طلب منك المشرف تجاوز فحص الجودة لإنهاء الشحنة في موعدها. ما الأنسب؟",
            "أوضح مخاطر التجاوز كتابياً وأقترح حلاً بديلاً دون تجاوز المعيار", "أنفذ الطلب بصمت", "أزوّر نتائج الفحص", "أترك العمل فوراً"),
        q(27, 2, 3, Dim.DIGITAL, "ما دور المتحكم المنطقي القابل للبرمجة (PLC) في الأتمتة الصناعية؟",
            "التحكم في الآلات وفق برنامج ومداخل/مخارج", "تخزين الملفات المكتبية", "تصميم الواجهات الرسومية", "توليد الطاقة الكهربائية")
    )

    fun forTrack(track: Int): List<Question> = all.filter { it.track == track }
}

/**
 * Adaptive 3-tier competence test (Branch 4):
 * مبتدئ (1) → متوسط (2) → متقدم (3). Two consecutive correct answers raise
 * the tier; a wrong answer drops it one level (never below 1).
 */
class QuizSession(val track: Int, val secondsPerQuestion: Int = 45) {
    private val pool = QuestionBank.forTrack(track)
    private val history = ArrayList<Pair<Question, Boolean>>()

    var level by mutableIntStateOf(1)
        private set
    var current by mutableStateOf<Question?>(null)
        private set
    var finished by mutableStateOf(false)
        private set
    var answeredCount by mutableIntStateOf(0)
        private set
    private var consecutiveCorrect = 0

    init {
        advance()
    }

    val total: Int get() = pool.size

    private fun points(level: Int): Double = when (level) {
        1 -> 1.0
        2 -> 1.5
        else -> 2.0
    }

    private fun advance() {
        val remaining = pool.filter { p -> history.none { it.first.id == p.id } }
        if (remaining.isEmpty()) {
            current = null
            finished = true
            return
        }
        current = remaining.firstOrNull { it.level == level } ?: remaining.minByOrNull { abs(it.level - level) }
    }

    fun answer(choice: Int) {
        val q = current ?: return
        val ok = choice == q.answer
        history.add(Pair(q, ok))
        answeredCount = history.size
        if (ok) {
            consecutiveCorrect++
            if (consecutiveCorrect >= 2) {
                level = min(3, level + 1)
                consecutiveCorrect = 0
            }
        } else {
            consecutiveCorrect = 0
            level = max(1, level - 1)
        }
        advance()
    }

    fun timeout() = answer(-1)

    fun result(academicAverage20: Double): QuizResult {
        fun frac(d: Dim): Double {
            val items = history.filter { it.first.dim == d }
            val tot = items.sumOf { points(it.first.level) }
            if (tot == 0.0) return 0.0
            return items.filter { it.second }.sumOf { points(it.first.level) } / tot * 100.0
        }
        val tech = frac(Dim.TECH)
        val sjt = frac(Dim.SJT)
        val dig = frac(Dim.DIGITAL)
        val acad = (academicAverage20 / 20.0 * 100.0).coerceIn(0.0, 100.0)
        val score = 0.40 * tech + 0.30 * sjt + 0.20 * dig + 0.10 * acad
        return QuizResult(tech, sjt, dig, acad, score)
    }
}

/** Economic-institution benchmark used by the radar chart (Tech, SJT, Digital, Academic). */
val INSTITUTION_BENCHMARK = listOf(75.0, 70.0, 65.0, 60.0)

// ═════════════════════════════════════════════════════════════
//  Certificate code (mathematically verifiable)
// ═════════════════════════════════════════════════════════════

object CertEngine {
    private fun check(payload: String): String = Util.sha256Hex("UDL1275-$payload").take(4).uppercase()

    fun issue(matricule: String, name: String, track: Int, score: Double): String {
        val payload = Util.sha256Hex("$matricule|$name|$track|${Util.fmt2(score)}|${System.currentTimeMillis()}").take(12).uppercase()
        return "UDL-1275-$payload-${check(payload)}"
    }

    /** Verifies the structure + checksum of a certificate code instantly (no network needed). */
    fun verify(code: String): Boolean {
        val m = Regex("^UDL-1275-([0-9A-F]{12})-([0-9A-F]{4})$").matchEntire(code.trim().uppercase()) ?: return false
        return check(m.groupValues[1]) == m.groupValues[2]
    }
}

// ═════════════════════════════════════════════════════════════
//  Scholarship / housing / transport eligibility
// ═════════════════════════════════════════════════════════════

const val MONTHLY_SCHOLARSHIP_DA = 2000

data class Eligibility(
    val km: Int,
    val housingThreshold: Int,
    val housing: Boolean,
    val transport: Boolean,
    val scholarship: Boolean
)

object EligibilityEngine {
    /** Scholarship income ceiling (illustrative, per spec: income ceiling check). */
    const val INCOME_CEILING = 1_500_000

    fun compute(commune: Commune, female: Boolean, repeatedYears: Int): Eligibility =
        compute(commune.km, female, repeatedYears, 0)

    fun compute(distanceKm: Int, female: Boolean, repeatedYears: Int, income: Int): Eligibility {
        val threshold = if (female) 30 else 50
        return Eligibility(
            km = distanceKm,
            housingThreshold = threshold,
            housing = distanceKm >= threshold,
            transport = distanceKm >= 5,
            scholarship = repeatedYears <= 1 && income <= INCOME_CEILING
        )
    }
}

// ═════════════════════════════════════════════════════════════
//  Text tools: summary, QCM, presentation builder, citations
// ═════════════════════════════════════════════════════════════

data class Qcm(val question: String, val options: List<String>, val answer: Int, val explanation: String = "")

object TextTools {
    private val stop = setOf(
        "هذا", "هذه", "ذلك", "التي", "الذي", "الذين", "على", "إلى", "عند", "عن", "التى", "كان", "كانت", "يكون", "أيضا", "أيضاً",
        "لكن", "حيث", "بعد", "قبل", "بين", "كما", "ومن", "وفي", "وقد", "التي", "أو", "ثم", "هناك", "منذ", "خلال", "أكثر",
        "the", "and", "for", "that", "with", "this", "from", "are", "was", "les", "des", "une", "dans", "pour", "que", "qui", "est"
    )

    fun sentences(text: String): List<String> =
        text.replace("\r", "\n").split(Regex("(?<=[.!?؟۔])\\s+|\\n+")).map { it.trim() }.filter { it.length > 12 }

    private fun words(s: String): List<String> =
        Regex("[\\p{L}\\p{N}]+").findAll(s.lowercase()).map { it.value }.filter { it.length >= 4 && it !in stop }.toList()

    fun keywordFreq(text: String, top: Int): List<Pair<String, Int>> =
        words(text).groupingBy { it }.eachCount().entries.sortedByDescending { it.value }.take(top).map { Pair(it.key, it.value) }

    private fun scored(text: String): List<Pair<String, Double>> {
        val freq = words(text).groupingBy { it }.eachCount()
        return sentences(text).map { s ->
            val w = words(s)
            val sc = if (w.isEmpty()) 0.0 else w.sumOf { (freq[it] ?: 0).toDouble() } / sqrt(w.size.toDouble())
            Pair(s, sc)
        }
    }

    fun summarize(text: String, count: Int = 5): List<String> {
        val all = scored(text)
        val keep = all.sortedByDescending { it.second }.take(count).map { it.first }.toSet()
        return all.map { it.first }.filter { it in keep }
    }

    fun generateQcm(text: String, n: Int = 5): List<Qcm> {
        val cands = scored(text).filter { words(it.first).size >= 3 }.sortedByDescending { it.second }
        val pool = keywordFreq(text, 30).map { it.first }
        val out = ArrayList<Qcm>()
        for ((sentence, _) in cands) {
            if (out.size >= n) break
            val sw = words(sentence)
            val key = sw.maxByOrNull { w -> pool.indexOf(w).let { if (it < 0) Int.MAX_VALUE else it }.let { idx -> -idx } } ?: continue
            val idx = sentence.lowercase().indexOf(key)
            if (idx < 0) continue
            val blanked = sentence.substring(0, idx) + "_____" + sentence.substring(idx + key.length)
            val distract = pool.filter { it != key }.shuffled(Random(sentence.hashCode().toLong())).take(3).toMutableList()
            while (distract.size < 3) distract.add("—".repeat(distract.size + 1))
            val opts = (distract + key).shuffled(Random((sentence.hashCode() * 31).toLong()))
            out.add(Qcm(blanked, opts, opts.indexOf(key)))
        }
        return out
    }

    fun buildSlides(title: String, author: String, text: String): List<Slide> {
        val slides = ArrayList<Slide>()
        val authorLine = if (author.isBlank()) "جامعة جيلالي ليابس - سيدي بلعباس" else "$author • جامعة جيلالي ليابس - سيدي بلعباس"
        slides.add(Slide(0, title.ifBlank { "عرض تقديمي" }, listOf(authorLine), emptyList(), emptyList(), coverStudent = author))
        val paragraphs = text.replace("\r", "").split(Regex("\\n\\s*\\n")).map { it.trim() }.filter { it.length > 20 }
        val sents = sentences(text)
        if (sents.isEmpty()) return slides

        // Introduction: split evenly into balanced slides
        val introSents = sents.take(min(6, sents.size))
        val introChunks = introSents.chunked(3)
        introChunks.forEachIndexed { i, c ->
            val t = if (introChunks.size > 1) "مقدمة (${i + 1}/${introChunks.size})" else "مقدمة"
            slides.add(Slide(0, t, c.map { it.take(140) }, emptyList(), emptyList()))
        }

        // Axes: 6 styles
        val axesSource = if (paragraphs.size >= 2) paragraphs.drop(1) else sents.drop(introSents.size).chunked(3).map { it.joinToString(" ") }
        axesSource.take(6).forEachIndexed { i, p ->
            val style = i % 6
            val ps = sentences(p)
            val head = (ps.firstOrNull() ?: p).split(" ").take(6).joinToString(" ")
            val nums = Regex("([\\p{L}]+)\\s*[:=]?\\s*(\\d+(?:[.,]\\d+)?)").findAll(p).toList()
            val labels: List<String>
            val values: List<Double>
            if (nums.size >= 2) {
                labels = nums.take(6).map { it.groupValues[1] }
                values = nums.take(6).map { it.groupValues[2].replace(',', '.').toDouble() }
            } else {
                val kf = keywordFreq(p, 4)
                labels = kf.map { it.first }
                values = kf.map { it.second.toDouble() }
            }
            slides.add(Slide(style, "المحور ${i + 1}: $head", ps.take(5).map { it.take(130) }.ifEmpty { listOf(p.take(130)) }, labels, values))
        }

        // Conclusion
        val concl = sents.takeLast(min(2, sents.size)).map { it.take(140) }
        slides.add(Slide(0, "الخاتمة: النتائج", concl, emptyList(), emptyList()))
        val recs = sents.filter { Regex("نوصي|يجب|ينبغي|recommand|recommend|doit").containsMatchIn(it.lowercase()) }.take(4).map { it.take(140) }
        slides.add(Slide(1, "التوصيات", recs.ifEmpty { listOf("مواصلة البحث وتعميق الدراسة", "تبني النتائج في الميدان", "تقييم دوري للأثر") }, emptyList(), emptyList()))

        // References
        val refs = text.lines().map { it.trim() }.filter { it.startsWith("[") || it.contains("http") || Regex("\\(\\d{4}\\)").containsMatchIn(it) }.take(6)
        slides.add(Slide(0, "المراجع", refs.ifEmpty { listOf("أضف مراجعك عبر حقيبة الباحث (APA 7 / Harvard)") }, emptyList(), emptyList()))
        return slides.take(16)
    }

    fun apa(authors: String, year: String, title: String, source: String, url: String): String =
        buildString {
            append(authors.trim()); append(" ("); append(year.trim().ifBlank { "n.d." }); append("). ")
            append(title.trim().trimEnd('.')); append(". ")
            if (source.isNotBlank()) { append(source.trim().trimEnd('.')); append(". ") }
            if (url.isNotBlank()) append(url.trim())
        }.trim()

    fun harvard(authors: String, year: String, title: String, source: String, url: String): String =
        buildString {
            append(authors.trim()); append(" ("); append(year.trim().ifBlank { "n.d." }); append(") ")
            append("'"); append(title.trim().trimEnd('.')); append("', ")
            if (source.isNotBlank()) { append(source.trim().trimEnd('.')); append(". ") }
            if (url.isNotBlank()) { append("Available at: "); append(url.trim()); append(".") }
        }.trim()
}

// ═════════════════════════════════════════════════════════════
//  Smart offline advisor (rule-based, reads saved student data)
// ═════════════════════════════════════════════════════════════

object Advisor {
    private fun norm(s: String): String =
        s.lowercase().replace(Regex("[\\u064B-\\u0652\\u0640]"), "").replace('أ', 'ا').replace('إ', 'ا').replace('آ', 'ا').replace('ة', 'ه').replace('ى', 'ي')

    fun reply(question: String, d: AppData): String {
        val lang = AppLang.from(d.lang)
        fun l(ar: String, fr: String, en: String) = when (lang) { AppLang.AR -> ar; AppLang.FR -> fr; AppLang.EN -> en }
        val q = norm(question)
        fun has(vararg k: String) = k.any { q.contains(norm(it)) }

        val s1 = LmdEngine.semester(d.modules.filter { it.sem == 1 })
        val s2 = LmdEngine.semester(d.modules.filter { it.sem == 2 })
        val commune = UdlDataset.communeByName(d.commune)

        return when {
            has("معدل", "lmd", "moyenne", "average", "gpa", "نقاط") -> {
                if (d.modules.isEmpty()) l(
                    "لم تُدخل أي مقياس بعد. افتح تبويب «الأكاديميا» وأضف مقاييسك لأحسب لك معدل السداسي والتعويض.",
                    "Aucun module saisi. Ouvrez « Académie » pour calculer votre moyenne.",
                    "No modules entered yet. Open the Academia tab to compute your average."
                ) else l(
                    "معدل S1: ${Util.fmt2(s1.average)}/20 (${s1.earnedCredits}/${s1.totalCredits} رصيد)\nمعدل S2: ${Util.fmt2(s2.average)}/20 (${s2.earnedCredits}/${s2.totalCredits} رصيد)\nالمعدل السنوي: ${Util.fmt2(LmdEngine.annualAverage(d.modules))}/20" +
                        (if (s1.compensated || s2.compensated) "\n✅ استفدت من التعويض في أحد السداسيين." else ""),
                    "Moyenne S1: ${Util.fmt2(s1.average)}/20 • S2: ${Util.fmt2(s2.average)}/20 • Annuelle: ${Util.fmt2(LmdEngine.annualAverage(d.modules))}/20",
                    "S1 average: ${Util.fmt2(s1.average)}/20 • S2: ${Util.fmt2(s2.average)}/20 • Annual: ${Util.fmt2(LmdEngine.annualAverage(d.modules))}/20"
                )
            }
            has("تعويض", "compensation", "compens") -> l(
                "التعويض: إذا بلغ معدل السداسي 10/20 فأكثر تُكتسب جميع أرصدة السداسي (30 رصيداً) حتى لو كان بعض المقاييس أقل من 10. معدل المقياس = 0.40×TD/TP + 0.60×الامتحان.",
                "Compensation : si la moyenne du semestre ≥ 10/20, tous les crédits (30) sont acquis. Moyenne du module = 0,40×TD/TP + 0,60×Examen.",
                "Compensation: if the semester average is ≥ 10/20, all 30 credits are earned. Module average = 0.40×TD/TP + 0.60×Exam."
            )
            has("منحه", "منحة", "bourse", "scholarship") -> {
                val extra = if (commune != null) {
                    val e = EligibilityEngine.compute(commune, d.female, 0)
                    l("\nبلديتك المحفوظة: ${commune.nameAr} (${commune.km} كم) — الإيواء: ${if (e.housing) "مؤهل ✅" else "غير مؤهل ❌"}، النقل: ${if (e.transport) "مؤهل ✅" else "غير مؤهل ❌"}.",
                        "\nCommune: ${commune.nameFr} (${commune.km} km) — Hébergement: ${if (e.housing) "oui" else "non"}, Transport: ${if (e.transport) "oui" else "non"}.",
                        "\nYour commune: ${commune.nameFr} (${commune.km} km) — Housing: ${if (e.housing) "yes" else "no"}, Transport: ${if (e.transport) "yes" else "no"}.")
                } else ""
                l("المنحة الجامعية: $MONTHLY_SCHOLARSHIP_DA دج/شهر. شروط الإيواء: ≥30 كم للإناث و≥50 كم للذكور، والنقل الجامعي ≥5 كم. استعمل «المنحة» لحساب أهليتك." + extra,
                    "Bourse: $MONTHLY_SCHOLARSHIP_DA DA/mois. Hébergement: ≥30 km (filles), ≥50 km (garçons). Transport: ≥5 km." + extra,
                    "Scholarship: $MONTHLY_SCHOLARSHIP_DA DZD/month. Housing: ≥30 km (female), ≥50 km (male). Transport: ≥5 km." + extra)
            }
            has("ايواء", "اقامه", "سكن", "résidence", "residence", "housing", "hebergement") -> l(
                "الإيواء الجامعي: تقدّم ملف ONOU (شهادة إقامة، شهادة طبية، شهادة ميلاد). الشرط: المسافة ≥30 كم للإناث و≥50 كم للذكور. في سيدي بلعباس 10 إقامات (5 ذكور و5 إناث) — راجع تبويب «المرافق».",
                "Hébergement: dossier ONOU. Condition: ≥30 km (filles), ≥50 km (garçons). 10 résidences à SBA — voir l'onglet Services.",
                "Housing: ONOU file. Condition: ≥30 km (female), ≥50 km (male). 10 residences in SBA — see the Services tab."
            )
            has("ترامواي", "tram", "tramway", "محطه", "محطات") -> l(
                "خط ترامواي سيدي بلعباس (${UdlDataset.TRAM_LENGTH_KM} كم): " + UdlDataset.tramLine.joinToString(" ⬅ ") { it.nameAr },
                "Tramway SBA (${UdlDataset.TRAM_LENGTH_KM} km): " + UdlDataset.tramLine.joinToString(" → ") { it.nameFr },
                "SBA tram line (${UdlDataset.TRAM_LENGTH_KM} km): " + UdlDataset.tramLine.joinToString(" → ") { it.nameFr }
            )
            has("1275", "مؤسسه ناشئه", "startup", "حاضنه", "incubat") -> l(
                "القرار الوزاري 1275 ينظّم مشاريع التخرج «شهادة مؤسسة ناشئة / براءة اختراع» لطلبة التعليم العالي. يمكنك إعداد ملفك عبر تبويب «المنحة» ثم شاشة «القرار 1275» لعرض نموذج العمل (BMC) أمام لجنة الحاضنة.",
                "L'arrêté 1275 encadre les projets de fin d'études « diplôme-startup / brevet ». Préparez votre BMC dans l'écran « Décision 1275 ».",
                "Ministerial decision 1275 governs graduation projects as a start-up / patent. Prepare your Business Model Canvas in the 1275 screen."
            )
            has("تربص", "stage", "internship", "شهاده", "certificat", "certificate") -> {
                val c = d.cert
                if (c == null) l(
                    "لم تجتز اختبار الكفاءة بعد. افتح «التربصات» واختر مسارك (45 ثانية لكل سؤال) لتحصل على شهادة موثقة.",
                    "Pas encore de certificat. Passez le test adaptatif dans « Stages ».",
                    "No certificate yet. Take the adaptive test in the Internships tab."
                ) else l(
                    "شهادتك: ${c.code}\nالنتيجة: ${Util.fmt2(c.score)}/100 • عروض محفوظة: ${d.savedOffers.size}",
                    "Votre certificat: ${c.code}\nScore: ${Util.fmt2(c.score)}/100 • Offres: ${d.savedOffers.size}",
                    "Your certificate: ${c.code}\nScore: ${Util.fmt2(c.score)}/100 • Saved offers: ${d.savedOffers.size}"
                )
            }
            has("نقل", "transport", "حافله", "autobus") -> l(
                "النقل الجامعي (ONOU): متاح للطلبة الذين تبعد بلدياتهم ≥5 كم، وتنطلق حافلات البلديات من محطة النقل الجامعي بسيدي الجيلالي.",
                "Transport universitaire: pour les communes à ≥5 km, départ depuis la gare ONOU (Sidi Djillali).",
                "University transport: for communes ≥5 km away, buses leave from the ONOU station (Sidi Djillali)."
            )
            has("سوق", "market", "marché", "80", "ارباح") -> l(
                "السوق الجامعي: عند بيع ملخصك يحصل المؤلف على 80% والمنصة 20%. أرباحك الحالية: ${d.earnings} نقطة.",
                "Marché: 80% pour l'auteur, 20% pour la plateforme. Vos gains: ${d.earnings}.",
                "Market: 80% to the author, 20% to the platform. Your earnings: ${d.earnings}."
            )
            has("مرحبا", "سلام", "bonjour", "hello", "salut", "hey") -> l(
                "مرحباً ${d.studentName.ifBlank { "بك" }} 👋 اسألني عن المعدل، المنحة، الإيواء، الترامواي، التربصات أو القرار 1275.",
                "Bonjour ${d.studentName} 👋 Posez-moi vos questions: moyenne, bourse, hébergement, tramway, stages, 1275.",
                "Hello ${d.studentName} 👋 Ask me about averages, scholarship, housing, tram, internships or decision 1275."
            )
            else -> {
                val tokens = Regex("[\\p{L}\\p{N}]{3,}").findAll(q).map { it.value }.toList()
                val hit = UdlDataset.facilities.filter { f ->
                    tokens.any { t -> norm(f.nameAr).contains(t) || f.nameFr.lowercase().contains(t) }
                }.take(3)
                if (hit.isNotEmpty()) hit.joinToString("\n\n") { f ->
                    l("📍 ${f.nameAr}\nالموقع: ${f.place}\nأقرب محطة ترامواي: ${f.tram}",
                        "📍 ${f.nameFr}\nLieu: ${f.place}\nStation tram: ${f.tram}",
                        "📍 ${f.nameFr}\nLocation: ${f.place}\nNearest tram stop: ${f.tram}")
                } else l(
                    "يمكنني الإجابة عن: المعدل والتعويض، المنحة، الإيواء، النقل، الترامواي، التربصات، السوق، القرار 1275، وأماكن الكليات والمرافق. جرّب صياغة سؤالك بكلمات مفتاحية.",
                    "Je peux répondre sur: moyenne, compensation, bourse, hébergement, transport, tramway, stages, 1275 et lieux des facultés.",
                    "I can answer about averages, compensation, scholarship, housing, transport, tram, internships, 1275 and campus locations."
                )
            }
        }
    }
}

// ═════════════════════════════════════════════════════════════
//  QR (real, via ZXing) → inline SVG
// ═════════════════════════════════════════════════════════════

object QrSvg {
    fun create(text: String, sizePx: Int = 120): String {
        val hints = mapOf<EncodeHintType, Any>(
            EncodeHintType.CHARACTER_SET to "UTF-8",
            EncodeHintType.MARGIN to 0,
            EncodeHintType.ERROR_CORRECTION to ErrorCorrectionLevel.M
        )
        val m = QRCodeWriter().encode(text, BarcodeFormat.QR_CODE, 1, 1, hints)
        val w = m.width
        val h = m.height
        val path = StringBuilder()
        for (y in 0 until h) {
            for (x in 0 until w) {
                if (m.get(x, y)) path.append("M").append(x).append(",").append(y).append("h1v1h-1z")
            }
        }
        val vb = w + 4
        return "<svg xmlns=\"http://www.w3.org/2000/svg\" width=\"" + sizePx + "\" height=\"" + sizePx +
            "\" viewBox=\"-2 -2 " + vb + " " + (h + 4) + "\" shape-rendering=\"crispEdges\">" +
            "<rect x=\"-2\" y=\"-2\" width=\"" + vb + "\" height=\"" + (h + 4) + "\" fill=\"#ffffff\"/>" +
            "<path d=\"" + path + "\" fill=\"#000000\"/></svg>"
    }
}

// ═════════════════════════════════════════════════════════════
//  Printing (WebView + PrintManager) and file sharing
// ═════════════════════════════════════════════════════════════

private var activePrintView: WebView? = null

fun printHtml(context: Context, html: String, jobName: String, landscape: Boolean = false) {
    val webView = WebView(context)
    activePrintView = webView
    webView.settings.javaScriptEnabled = false
    webView.webViewClient = object : WebViewClient() {
        override fun onPageFinished(view: WebView, url: String?) {
            val pm = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
            val builder = PrintAttributes.Builder().setMediaSize(
                if (landscape) PrintAttributes.MediaSize.ISO_A4.asLandscape() else PrintAttributes.MediaSize.ISO_A4
            ).setMinMargins(PrintAttributes.Margins.NO_MARGINS)
            pm.print(jobName, view.createPrintDocumentAdapter(jobName), builder.build())
        }
    }
    webView.loadDataWithBaseURL(null, html, "text/html", "UTF-8", null)
}

fun shareFile(context: Context, file: File, mime: String, chooserTitle: String) {
    val uri: Uri = FileProvider.getUriForFile(context, context.packageName + ".fileprovider", file)
    val send = Intent(Intent.ACTION_SEND).apply {
        type = mime
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, file.name)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    context.startActivity(Intent.createChooser(send, chooserTitle))
}

private fun exportsDir(context: Context): File {
    val dir = File(context.cacheDir, "exports")
    if (!dir.exists()) dir.mkdirs()
    return dir
}

data class InternshipRequestData(
    val studentName: String,
    val matricule: String,
    val faculty: String,
    val specialty: String,
    val level: String,
    val company: String,
    val offerTitle: String,
    val duration: String,
    val certCode: String,
    val certScore: Double,
    val supervisor: String
)

fun buildInternshipRequestHtml(r: InternshipRequestData): String {
    val date = Util.today()
    val fingerprint = "UDL-1275-" + Util.sha256Hex(r.matricule + "|" + r.studentName + "|" + r.company + "|" + r.certCode + "|" + date).take(24).uppercase()
    val qr = QrSvg.create("UDL1275|" + r.certCode + "|" + r.matricule + "|" + fingerprint, 110)
    val x = { s: String -> Util.esc(s.ifBlank { "............" }) }
    return """<!DOCTYPE html>
<html lang="ar" dir="rtl"><head><meta charset="UTF-8">
<style>
@page { size: A4 portrait; margin: 15mm; }
* { box-sizing: border-box; }
body { font-family: 'Noto Naskh Arabic','Noto Sans Arabic','Droid Arabic Naskh',sans-serif; color:#111; font-size:13pt; line-height:1.9; margin:0; }
.head { text-align:center; border-bottom:2px solid #111; padding-bottom:6px; margin-bottom:14px; }
.head div { font-size:11pt; }
.head .uni { font-size:14pt; font-weight:bold; }
h1 { text-align:center; font-size:20pt; margin:12px 0; border:2px solid #111; padding:6px; }
table { width:100%; border-collapse:collapse; margin:8px 0 14px; }
td { border:1px solid #444; padding:5px 9px; font-size:12pt; }
td.k { background:#eee; width:32%; font-weight:bold; }
p { text-align:justify; margin:8px 0; }
.sign { display:table; width:100%; margin-top:24px; }
.sign div { display:table-cell; width:50%; text-align:center; font-weight:bold; }
.foot { margin-top:22px; border-top:1px dashed #555; padding-top:10px; display:table; width:100%; }
.foot .l { display:table-cell; vertical-align:middle; font-size:9.5pt; direction:ltr; text-align:left; word-break:break-all; }
.foot .r { display:table-cell; width:125px; vertical-align:middle; text-align:center; }
.page2 { page-break-before: always; }
.foot .uni { font-size:14pt; font-weight:bold; }
</style></head><body>
<div class="head">
<div>الجمهورية الجزائرية الديمقراطية الشعبية</div>
<div>وزارة التعليم العالي والبحث العلمي</div>
<div class="uni">جامعة جيلالي ليابس - سيدي بلعباس</div>
</div>
<h1>طلب تربص ميداني</h1>
<p>التاريخ: ${date}</p>
<p><b>معطيات الطالب</b></p>
<table>
<tr><td class="k">الاسم واللقب</td><td>${x(r.studentName)}</td></tr>
<tr><td class="k">رقم التسجيل</td><td>${x(r.matricule)}</td></tr>
<tr><td class="k">الكلية / التخصص</td><td>${x(r.faculty)} / ${x(r.specialty)}</td></tr>
<tr><td class="k">المستوى</td><td>${x(r.level)}</td></tr>
</table>
<p><b>المؤسسة المستقبلة</b></p>
<table>
<tr><td class="k">المؤسسة</td><td>${x(r.company)}</td></tr>
<tr><td class="k">موضوع التربص</td><td>${x(r.offerTitle)}</td></tr>
<tr><td class="k">المدة</td><td>${x(r.duration)}</td></tr>
</table>
<p><b>شهادة الكفاءة الموثقة</b></p>
<table>
<tr><td class="k">رمز الشهادة</td><td style="direction:ltr;text-align:right">${x(r.certCode)}</td></tr>
<tr><td class="k">النتيجة الموزونة</td><td>${Util.fmt2(r.certScore)} / 100</td></tr>
</table>
<p>يتشرف الطالب(ة) المذكور(ة) أعلاه بأن يطلب من سيادتكم الموافقة على استقباله(ا) لإجراء تربص ميداني في إطار تكوينه الجامعي وفق نظام LMD، وتقبلوا فائق الاحترام والتقدير.</p>
<div class="sign"><div>توقيع الطالب<br><br>..................</div><div>الأستاذ المشرف: ${x(r.supervisor)}<br>الإمضاء والختم<br>..................</div></div>
<div class="foot"><div class="l">SHA-256 FINGERPRINT<br>${fingerprint}<br>Verify: ${Util.esc(r.certCode)}</div><div class="r">${qr}</div></div>
<div class="page2">
<div class="foot">
<div style="text-align:center"><div class="uni">ملحق تقني</div><div>Annexe technique</div></div>
</div>
<p style="text-align:center;font-size:9pt;color:#555;margin:0">صفحة 2 — طلب التربص وفق الضوابط تقنية المعترف بها (LMD)</p>
<table>
<tr><td class="k">اسم الطالب</td><td>${x(r.studentName)}</td></tr>
<tr><td class="k">رقم التسجيل</td><td>${x(r.matricule)}</td></tr>
<tr><td class="k">التخصص</td><td>${x(r.specialty)}</td></tr>
<tr><td class="k">المستوى</td><td>${x(r.level)}</td></tr>
<tr><td class="k">المؤسسة</td><td>${x(r.company)}</td></tr>
<tr><td class="k">موضوع التربص</td><td>${x(r.offerTitle)}</td></tr>
<tr><td class="k">المدة</td><td>${x(r.duration)}</td></tr>
</table>
<p><b>شهادة الكفاءة</b></p>
<table>
<tr><td class="k">رمز الشهادة</td><td style="direction:ltr">${x(r.certCode)}</td></tr>
<tr><td class="k">النتيجة الموزونة</td><td>${Util.fmt2(r.certScore)} / 100</td></tr>
</table>
<p><b>الأستاذ المشرف</b></p>
<p>${x(r.supervisor)}</p>
<p>ختم المؤسسة والمصادقة:</p>
<div class="sign"><div>الأستاذ المشرف<br><br>..................</div><div>ختم المؤسسة<br><br>..................</div></div>
<p style="font-size:9pt;color:#555;border-top:1px dashed #555;padding-top:8px">ملحق تقني — يُعاد تحديده مع الطلب. هذه الصفحة مرتبطة بصفحة الطلب الأولى عبر بصمة SHA-256 ${fingerprint.take(16)}…</p>
</div>
</body></html>"""
}

fun printInternshipRequestA4(context: Context, requestData: InternshipRequestData) {
    printHtml(context, buildInternshipRequestHtml(requestData), "طلب_تربص_" + requestData.matricule)
}

/** Protected (ONDA-stamped) purchase document. */
fun printProtectedDocument(context: Context, title: String, author: String, content: String, buyer: String) {
    val tx = Util.sha256Hex(title + "|" + author + "|" + buyer + "|" + System.currentTimeMillis()).take(32).uppercase()
    val qr = QrSvg.create("ONDA|UDL-RAFIQ|" + tx, 90)
    val body = Util.esc(content).replace("\n", "<br>")
    val wm = (1..14).joinToString("") { "<div class=\"wm\">ONDA © " + Util.esc(buyer) + " • وثيقة محمية</div>" }
    val html = """<!DOCTYPE html><html lang="ar" dir="rtl"><head><meta charset="UTF-8"><style>
@page { size: A4 portrait; margin: 15mm; }
body { font-family: 'Noto Naskh Arabic','Noto Sans Arabic',sans-serif; font-size:13pt; line-height:1.9; color:#111; position:relative; }
.wmbox { position:fixed; top:0; left:0; right:0; bottom:0; overflow:hidden; z-index:0; }
.wm { transform:rotate(-30deg); color:rgba(180,0,0,0.10); font-size:20pt; font-weight:bold; margin:50px 0; white-space:nowrap; }
.c { position:relative; z-index:1; }
h1 { text-align:center; border-bottom:2px solid #111; padding-bottom:8px; }
.stamp { display:inline-block; border:4px double #b00020; color:#b00020; border-radius:50%; width:130px; height:130px; text-align:center; padding-top:34px; font-weight:bold; font-size:11pt; transform:rotate(-12deg); }
.meta { font-size:11pt; background:#f3f3f3; padding:8px; border-radius:6px; }
.foot { margin-top:20px; border-top:1px dashed #555; padding-top:8px; display:table; width:100%; }
.foot div { display:table-cell; vertical-align:middle; }
</style></head><body>
<div class="wmbox">${wm}</div>
<div class="c">
<h1>${Util.esc(title)}</h1>
<div class="meta">المؤلف: ${Util.esc(author)} &nbsp;|&nbsp; المشتري: ${Util.esc(buyer)} &nbsp;|&nbsp; التاريخ: ${Util.nowStamp()}</div>
<p>${body}</p>
<div class="foot">
<div><span class="stamp">ختم الملكية الفكرية<br>ONDA<br>©</span></div>
<div style="direction:ltr;text-align:left;font-size:9pt;word-break:break-all">TX SHA-256:<br>${tx}</div>
<div style="width:100px;text-align:center">${qr}</div>
</div>
<p style="font-size:9pt;color:#555">يُمنع النسخ أو إعادة التوزيع. هذه النسخة مرخّصة حصرياً للمشتري المذكور أعلاه.</p>
</div></body></html>"""
    printHtml(context, html, "ONDA_" + tx.take(8))
}

// ═════════════════════════════════════════════════════════════
//  «مُعرِض» exports: standalone HTML, PPTX (OpenXML), PDF
// ═════════════════════════════════════════════════════════════

private val PALETTE = listOf("#FFD60A", "#7688F8", "#EB8456", "#34D399", "#F87171", "#A78BFA")

private fun slideBodyHtml(s: Slide, index: Int): String {
    val sb = StringBuilder()
    val isCover = index == 0
    val hasGraphic = s.graphicKind.isNotBlank()
    if (isCover && s.coverBadge.isNotBlank()) {
        sb.append("<div class=\"badge\">").append(Util.esc(s.coverBadge)).append("</div>")
    }
    sb.append("<h1>").append(Util.esc(s.title)).append("</h1>")
    if (isCover) {
        if (s.subtitle.isNotBlank()) sb.append("<p class=\"sub\">").append(Util.esc(s.subtitle)).append("</p>")
        val meta = listOf(
            s.coverUniversity, s.coverFaculty, s.coverDepartment,
            if (s.coverStudent.isNotBlank()) "الطالب: " + s.coverStudent else "",
            if (s.coverSupervisor.isNotBlank()) "إشراف الأستاذ: " + s.coverSupervisor else "",
            if (s.coverYear.isNotBlank()) "السنة الجامعية: " + s.coverYear else ""
        ).filter { it.isNotBlank() }
        if (meta.isNotEmpty()) {
            sb.append("<div class=\"cover-meta\">")
            meta.forEach { sb.append("<p>").append(Util.esc(it)).append("</p>") }
            sb.append("</div>")
        }
    }
    sb.append(imageHtml(s))
    when (s.style) {
        1 -> {
            if (hasGraphic) sb.append(graphicHtml(s)) else {
                sb.append("<div class=\"grid\">")
                s.bullets.forEach { sb.append("<div class=\"card\">").append(Util.esc(it)).append("</div>") }
                sb.append("</div>")
            }
        }
        2 -> {
            sb.append(tableHtml(s))
            if (hasGraphic) sb.append(graphicHtml(s)) else if (s.bullets.isNotEmpty()) sb.append(bulletsHtml(s))
        }
        3 -> {
            sb.append(barsHtml(s))
            if (hasGraphic) sb.append(graphicHtml(s)) else if (s.bullets.isNotEmpty()) sb.append(bulletsHtml(s))
        }
        4 -> {
            sb.append(tableHtml(s))
            sb.append(barsHtml(s))
            if (hasGraphic) sb.append(graphicHtml(s))
        }
        5 -> {
            sb.append(pieHtml(s))
            if (hasGraphic) sb.append(graphicHtml(s)) else if (s.bullets.isNotEmpty()) sb.append(bulletsHtml(s))
        }
        else -> {
            if (hasGraphic) sb.append(graphicHtml(s))
            else if (isCover) {
                s.bullets.forEach { sb.append("<p class=\"sub\">").append(Util.esc(it)).append("</p>") }
            } else sb.append(bulletsHtml(s))
        }
    }
    return sb.toString()
}

/** Picked slide image (app-private file) embedded as a data URI so HTML, the WebView PDF print and offline sharing all render it. */
private fun imageHtml(s: Slide): String {
    val path = s.imageUri.trim()
    if (path.isEmpty()) return ""
    return try {
        val f = java.io.File(path)
        if (!f.isFile || f.length() == 0L || f.length() > 4_000_000L) return ""
        val mime = if (path.lowercase().endsWith(".png")) "image/png" else "image/jpeg"
        val b64 = java.util.Base64.getEncoder().encodeToString(f.readBytes())
        "<img class=\"slide-img\" alt=\"\" src=\"data:" + mime + ";base64," + b64 + "\"/>"
    } catch (e: Exception) {
        ""
    }
}

/** Built-in vector diagram kinds rendered from the slide bullets (HTML/PDF). */
private fun graphicHtml(s: Slide): String {
    val items = s.bullets.filter { it.isNotBlank() }
    if (items.isEmpty()) return ""
    return when (s.graphicKind) {
        "compare" -> {
            val half = (items.size + 1) / 2
            "<div class=\"compare\">" +
                "<div class=\"compare-col\">" + items.take(half).joinToString("") { "<div class=\"card\">" + Util.esc(it) + "</div>" } + "</div>" +
                "<div class=\"compare-col\">" + items.drop(half).joinToString("") { "<div class=\"card\">" + Util.esc(it) + "</div>" } + "</div></div>"
        }
        "timeline" -> "<div class=\"timeline\">" + items.mapIndexed { i, t ->
            "<div class=\"tl-item\"><span class=\"tl-dot\">" + (i + 1) + "</span><div>" + Util.esc(t) + "</div></div>"
        }.joinToString("") + "</div>"
        "icons" -> {
            val glyphs = listOf("🎓", "📚", "🔬", "💡", "🏛️", "⭐")
            "<div class=\"grid\">" + items.mapIndexed { i, t ->
                "<div class=\"card icon-card\"><div class=\"icon-glyph\">" + glyphs[i % glyphs.size] + "</div><div>" + Util.esc(t) + "</div></div>"
            }.joinToString("") + "</div>"
        }
        else -> "<div class=\"steps\">" + items.mapIndexed { i, t ->
            "<div class=\"step\"><span class=\"step-n\">" + (i + 1) + "</span><div>" + Util.esc(t) + "</div>" +
                (if (i < items.size - 1) "<span class=\"step-arrow\">←</span>" else "") + "</div>"
        }.joinToString("") + "</div>"
    }
}

private fun bulletsHtml(s: Slide): String =
    "<ul>" + s.bullets.joinToString("") { "<li>" + Util.esc(it) + "</li>" } + "</ul>"

private fun tableHtml(s: Slide): String {
    if (s.tableRows.isNotEmpty() || s.tableHeaders.isNotEmpty()) {
        val cols = s.tableHeaders.size.coerceAtLeast(s.tableRows.maxOfOrNull { it.size } ?: 0)
        if (cols == 0) return ""
        val head = if (s.tableHeaders.isNotEmpty())
            "<thead><tr>" + (0 until cols).joinToString("") { "<th>" + Util.esc(s.tableHeaders.getOrElse(it) { "" }) + "</th>" } + "</tr></thead>"
        else ""
        val body = s.tableRows.joinToString("") { row ->
            "<tr>" + (0 until cols).joinToString("") { "<td>" + Util.esc(row.getOrElse(it) { "" }) + "</td>" } + "</tr>"
        }
        return "<table>" + head + "<tbody>" + body + "</tbody></table>"
    }
    if (s.labels.isEmpty()) return ""
    return "<table>" + s.labels.indices.joinToString("") {
        "<tr><th>" + Util.esc(s.labels[it]) + "</th><td>" + Util.fmt(s.values.getOrElse(it) { 0.0 }) + "</td></tr>"
    } + "</table>"
}

private fun barsHtml(s: Slide): String {
    if (s.labels.isEmpty()) return ""
    val mx = max(1.0, s.values.maxOrNull() ?: 1.0)
    return "<div class=\"bars\">" + s.labels.indices.joinToString("") { i ->
        val v = s.values.getOrElse(i) { 0.0 }
        val pct = (v / mx * 100.0).coerceIn(2.0, 100.0)
        "<div class=\"bar\"><span>" + Util.esc(s.labels[i]) + "</span><div class=\"track\"><i style=\"width:" +
            Util.fmt2(pct) + "%;background:" + PALETTE[i % PALETTE.size] + "\"></i></div><b>" + Util.fmt(v) + "</b></div>"
    } + "</div>"
}

private fun pieHtml(s: Slide): String {
    if (s.labels.isEmpty()) return ""
    val total = max(0.0001, s.values.sum())
    var acc = 0.0
    val stops = ArrayList<String>()
    s.labels.indices.forEach { i ->
        val p = s.values.getOrElse(i) { 0.0 } / total * 100.0
        stops.add(PALETTE[i % PALETTE.size] + " " + Util.fmt2(acc) + "% " + Util.fmt2(acc + p) + "%")
        acc += p
    }
    val legend = s.labels.indices.joinToString("") { i ->
        val p = s.values.getOrElse(i) { 0.0 } / total * 100.0
        "<div class=\"lg\"><i style=\"background:" + PALETTE[i % PALETTE.size] + "\"></i>" + Util.esc(s.labels[i]) + " — " + Util.fmt(p) + "%</div>"
    }
    return "<div class=\"pie-wrap\"><div class=\"pie\" style=\"background:conic-gradient(" + stops.joinToString(",") + ")\"></div><div>" + legend + "</div></div>"
}

fun buildExposeHtml(title: String, slides: List<Slide>, printMode: Boolean): String {
    val sections = slides.mapIndexed { i, s ->
        val accentCss = if (Regex("^#[0-9A-Fa-f]{6}$").matches(s.accent)) s.accent else "#FFD60A"
        val bgCss = when (s.theme) {
            "dark" -> "#0B1220"; "split" -> "#101826"; "cards" -> "#151A2A"; else -> "#05070A"
        }
        "<section class=\"slide" + (if (i == 0 && !printMode) " active" else "") + (if (i == 0) " cover" else "") +
            "\" style=\"border-top:10px solid " + accentCss + ";background:" + bgCss + "\">" +
            slideBodyHtml(s, i) + "<footer>" + (i + 1) + " / " + slides.size + " • " + Util.esc(title) + "</footer></section>"
    }.joinToString("\n")
    val css = """
:root { color-scheme: dark; }
* { box-sizing:border-box; }
html,body { margin:0; height:100%; background:#05070A; color:#FFFFFF; font-family: 'Noto Naskh Arabic','Noto Sans Arabic',Arial,sans-serif; }
.slide { min-height:100vh; padding:6vh 7vw 9vh; background:#05070A; color:#FFFFFF; display:none; position:relative; }
.slide.active { display:block; }
h1 { color:#FFD60A; font-size:clamp(26px,5vw,52px); margin:0 0 4vh; line-height:1.3; }
.cover { text-align:center; padding-top:25vh; }
.sub { font-size:clamp(18px,3vw,30px); color:#FFFFFF; }
ul { font-size:clamp(20px,3.2vw,34px); line-height:1.8; padding-inline-start:1.2em; }
li { margin-bottom:1.2vh; }
.grid { display:grid; grid-template-columns:repeat(auto-fit,minmax(240px,1fr)); gap:16px; }
.card { border:2px solid #FFD60A; border-radius:16px; padding:18px; font-size:clamp(18px,2.6vw,28px); line-height:1.6; }
table { border-collapse:collapse; width:100%; font-size:clamp(18px,2.8vw,30px); margin-bottom:3vh; }
th,td { border:2px solid #FFFFFF; padding:10px 14px; text-align:start; }
th { color:#FFD60A; }
.bars { margin:2vh 0; }
.bar { display:flex; align-items:center; gap:12px; margin:10px 0; font-size:clamp(16px,2.4vw,26px); }
.bar span { width:28%; }
.track { flex:1; background:#1b2230; height:28px; border-radius:14px; overflow:hidden; }
.track i { display:block; height:100%; border-radius:14px; }
.pie-wrap { display:flex; flex-wrap:wrap; gap:30px; align-items:center; }
.pie { width:min(60vw,320px); height:min(60vw,320px); border-radius:50%; border:3px solid #FFFFFF; }
.lg { font-size:clamp(16px,2.4vw,26px); margin:8px 0; }
.lg i { display:inline-block; width:18px; height:18px; border-radius:4px; margin-inline-end:10px; vertical-align:middle; }
footer { position:absolute; bottom:2vh; inset-inline:7vw; font-size:14px; color:#FFD60A; opacity:.9; }
.badge { font-size:64px; line-height:1.2; }
.cover-meta { margin-top:2vh; font-size:clamp(18px,2.8vw,30px); }
.cover-meta p { margin:.4em 0; }
.slide-img { display:block; max-width:100%; max-height:38vh; object-fit:cover; border-radius:16px; border:2px solid #FFD60A; margin:2vh auto; }
.steps { display:flex; flex-direction:column; gap:12px; margin:2vh 0; }
.step { display:flex; align-items:flex-start; gap:12px; font-size:clamp(18px,2.6vw,28px); }
.step-n { flex:0 0 auto; width:1.7em; height:1.7em; border-radius:50%; background:#FFD60A; color:#000; font-weight:bold; display:flex; align-items:center; justify-content:center; }
.step-arrow { color:#FFD60A; }
.compare { display:grid; grid-template-columns:1fr 1fr; gap:16px; margin:2vh 0; }
.compare-col { display:flex; flex-direction:column; gap:12px; }
.timeline { margin:2vh 0; border-inline-start:3px solid #FFD60A; padding-inline-start:18px; }
.tl-item { display:flex; gap:12px; align-items:flex-start; margin:0 0 16px; font-size:clamp(18px,2.6vw,28px); }
.tl-dot { flex:0 0 auto; width:1.6em; height:1.6em; border-radius:50%; background:#FFD60A; color:#000; font-weight:bold; display:flex; align-items:center; justify-content:center; }
.icon-card { text-align:center; }
.icon-glyph { font-size:44px; margin-bottom:8px; }
.nav { position:fixed; bottom:12px; left:50%; transform:translateX(-50%); display:flex; gap:12px; align-items:center; z-index:9; background:#000; border:2px solid #FFD60A; border-radius:30px; padding:6px 14px; }
.nav button { background:#FFD60A; color:#000; border:0; border-radius:20px; font-size:20px; font-weight:bold; padding:4px 16px; cursor:pointer; }
.nav span { color:#FFF; font-size:16px; min-width:64px; text-align:center; }
"""
    val printCss = """
@page { size: A4 landscape; margin: 0; }
.slide { display:block !important; page-break-after:always; height:100vh; min-height:0; -webkit-print-color-adjust:exact; print-color-adjust:exact; overflow:hidden; }
.nav { display:none !important; }
"""
    val js = """
(function(){
 var s=document.querySelectorAll('.slide'),i=0,rtl=document.documentElement.dir==='rtl';
 function show(n){ if(n<0||n>=s.length) return; s[i].classList.remove('active'); i=n; s[i].classList.add('active'); document.getElementById('pos').textContent=(i+1)+' / '+s.length; window.scrollTo(0,0); }
 document.getElementById('next').onclick=function(){show(i+1)};
 document.getElementById('prev').onclick=function(){show(i-1)};
 document.addEventListener('keydown',function(e){
  if(e.key==='ArrowRight') show(rtl?i-1:i+1);
  else if(e.key==='ArrowLeft') show(rtl?i+1:i-1);
  else if(e.key===' '||e.key==='PageDown') show(i+1);
  else if(e.key==='PageUp') show(i-1);
 });
 var x0=null;
 document.addEventListener('touchstart',function(e){x0=e.touches[0].clientX},{passive:true});
 document.addEventListener('touchend',function(e){ if(x0===null) return; var dx=e.changedTouches[0].clientX-x0; if(Math.abs(dx)>50){ if(dx<0) show(rtl?i-1:i+1); else show(rtl?i+1:i-1);} x0=null; });
 show(0);
})();
"""
    val nav = if (printMode) "" else "<div class=\"nav\"><button id=\"next\">‹</button><span id=\"pos\"></span><button id=\"prev\">›</button></div><script>$js</script>"
    val dir = if (slides.any { Util.isArabic(it.title) }) "rtl" else "ltr"
    return "<!DOCTYPE html><html lang=\"ar\" dir=\"$dir\"><head><meta charset=\"UTF-8\"><meta name=\"viewport\" content=\"width=device-width,initial-scale=1\"><title>" +
        Util.esc(title) + "</title><style>" + css + (if (printMode) printCss else "") + "</style></head><body>" + sections + nav + "</body></html>"
}

fun exportExposeToHtml(context: Context, title: String, slides: List<Slide>) {
    val file = File(exportsDir(context), "expose_" + System.currentTimeMillis() + ".html")
    file.writeText(buildExposeHtml(title, slides, false), Charsets.UTF_8)
    shareFile(context, file, "text/html", title)
}

fun printExposePdf(context: Context, title: String, slides: List<Slide>) {
    printHtml(context, buildExposeHtml(title, slides, true), "Expose_" + title.take(20), landscape = true)
}

// ── PPTX (OpenXML, built with java.util.zip only) ──

private const val NS_A = "http://schemas.openxmlformats.org/drawingml/2006/main"
private const val NS_R = "http://schemas.openxmlformats.org/officeDocument/2006/relationships"
private const val NS_P = "http://schemas.openxmlformats.org/presentationml/2006/main"
private const val XML_HEAD = "<?xml version=\"1.0\" encoding=\"UTF-8\" standalone=\"yes\"?>\n"
private const val GROUP_PROPS = "<p:nvGrpSpPr><p:cNvPr id=\"1\" name=\"\"/><p:cNvGrpSpPr/><p:nvPr/></p:nvGrpSpPr>" +
    "<p:grpSpPr><a:xfrm><a:off x=\"0\" y=\"0\"/><a:ext cx=\"0\" cy=\"0\"/><a:chOff x=\"0\" y=\"0\"/><a:chExt cx=\"0\" cy=\"0\"/></a:xfrm></p:grpSpPr>"

private fun pptxPara(text: String, size: Int, color: String, bold: Boolean, center: Boolean = false): String {
    val rtl = Util.isArabic(text)
    val algn = if (center) "ctr" else if (rtl) "r" else "l"
    val lang = if (rtl) "ar-DZ" else "en-US"
    return "<a:p><a:pPr algn=\"" + algn + "\" rtl=\"" + (if (rtl) 1 else 0) + "\"/><a:r><a:rPr lang=\"" + lang + "\" sz=\"" + size +
        "\" b=\"" + (if (bold) 1 else 0) + "\" dirty=\"0\"><a:solidFill><a:srgbClr val=\"" + color + "\"/></a:solidFill>" +
        "<a:latin typeface=\"Arial\"/><a:cs typeface=\"Arial\"/></a:rPr><a:t>" + Util.esc(text) + "</a:t></a:r></a:p>"
}

private fun pptxTextBox(id: Int, name: String, x: Int, y: Int, w: Int, h: Int, paras: String, anchor: String = "t"): String =
    "<p:sp><p:nvSpPr><p:cNvPr id=\"" + id + "\" name=\"" + name + "\"/><p:cNvSpPr txBox=\"1\"/><p:nvPr/></p:nvSpPr>" +
        "<p:spPr><a:xfrm><a:off x=\"" + x + "\" y=\"" + y + "\"/><a:ext cx=\"" + w + "\" cy=\"" + h + "\"/></a:xfrm>" +
        "<a:prstGeom prst=\"rect\"><a:avLst/></a:prstGeom><a:noFill/></p:spPr>" +
        "<p:txBody><a:bodyPr wrap=\"square\" rtlCol=\"1\" anchor=\"" + anchor + "\"><a:normAutofit/></a:bodyPr><a:lstStyle/>" + paras + "</p:txBody></p:sp>"

private fun pptxRect(id: Int, x: Int, y: Int, w: Int, h: Int, color: String): String =
    "<p:sp><p:nvSpPr><p:cNvPr id=\"" + id + "\" name=\"Bar" + id + "\"/><p:cNvSpPr/><p:nvPr/></p:nvSpPr>" +
        "<p:spPr><a:xfrm><a:off x=\"" + x + "\" y=\"" + y + "\"/><a:ext cx=\"" + w + "\" cy=\"" + h + "\"/></a:xfrm>" +
        "<a:prstGeom prst=\"roundRect\"><a:avLst/></a:prstGeom><a:solidFill><a:srgbClr val=\"" + color + "\"/></a:solidFill><a:ln><a:noFill/></a:ln></p:spPr>" +
        "<p:txBody><a:bodyPr/><a:lstStyle/><a:p><a:endParaRPr lang=\"en-US\"/></a:p></p:txBody></p:sp>"

private fun pptxPic(id: Int, relId: String, x: Int, y: Int, w: Int, h: Int): String =
    "<p:pic><p:nvPicPr><p:cNvPr id=\"" + id + "\" name=\"SlideImage\"/><p:cNvPicPr><a:picLocks noChangeAspect=\"1\"/></p:cNvPicPr></p:nvPicPr>" +
        "<p:spPr><a:xfrm><a:off x=\"" + x + "\" y=\"" + y + "\"/><a:ext cx=\"" + w + "\" cy=\"" + h + "\"/></a:xfrm>" +
        "<a:prstGeom prst=\"rect\"><a:avLst/></a:prstGeom></p:spPr>" +
        "<p:blipFill><a:blip r:embed=\"" + relId + "\"/><a:stretch><a:fillRect/></a:stretch></p:blipFill></p:pic>"

private fun pptxSlideXml(s: Slide, index: Int, imageRelId: String? = null): String {
    val shapes = StringBuilder()
    var id = 2
    val cover = index == 0
    val accentHex = s.accent.removePrefix("#").uppercase().let { if (Regex("^[0-9A-F]{6}$").matches(it)) it else "FFD60A" }
    val bgHex = when (s.theme) {
        "dark" -> "0B1220"; "split" -> "101826"; "cards" -> "151A2A"; else -> "05070A"
    }
    val titleSize = if (cover) 5400 else 4000
    shapes.append(
        pptxTextBox(
            id++, "Title", 600000, if (cover) 2200000 else 350000, 10992000, if (cover) 1500000 else 1100000,
            pptxPara(s.title, titleSize, accentHex, true, cover), if (cover) "ctr" else "t"
        )
    )
    if (imageRelId != null) {
        if (cover) shapes.append(pptxPic(id++, imageRelId, 4100000, 3800000, 4000000, 1800000))
        else shapes.append(pptxPic(id++, imageRelId, 7300000, 1700000, 3700000, 1900000))
    }
    val chartStyles = s.style in 3..5 && s.labels.isNotEmpty()
    val bodyTop = if (cover) 3800000 else 1600000
    if (chartStyles) {
        val mx = max(1.0, s.values.maxOrNull() ?: 1.0)
        val total = max(0.0001, s.values.sum())
        val n = min(s.labels.size, 8)
        val rowH = min(620000, 3600000 / max(1, n))
        for (i in 0 until n) {
            val v = s.values.getOrElse(i) { 0.0 }
            val y = bodyTop + i * (rowH + 60000)
            val ratio = if (s.style == 5) v / total else v / mx
            val barW = max(200000, (6200000 * ratio).toInt())
            val txt = if (s.style == 5) s.labels[i] + " — " + Util.fmt(ratio * 100.0) + "%" else s.labels[i] + " — " + Util.fmt(v)
            shapes.append(pptxTextBox(id++, "Label", 5400000, y, 6192000, rowH, pptxPara(txt, 2000, "FFFFFF", false), "ctr"))
            shapes.append(pptxRect(id++, 600000, y + rowH / 6, barW, rowH * 2 / 3, PALETTE[i % PALETTE.size].removePrefix("#")))
        }
        val noteTexts = ArrayList<String>()
        if (s.bullets.isNotEmpty() && (s.style != 4 || s.graphicKind.isNotBlank())) noteTexts.addAll(s.bullets.take(3))
        if (s.tableRows.isNotEmpty()) s.tableRows.take(4).forEach { row -> noteTexts.add(row.joinToString(" | ")) }
        if (noteTexts.isNotEmpty()) {
            val by = bodyTop + n * (rowH + 60000) + 100000
            shapes.append(pptxTextBox(id++, "Notes", 600000, by, 10992000, max(500000, 6858000 - by - 300000),
                noteTexts.joinToString("") { pptxPara("• $it", 1800, "FFFFFF", false) }))
        }
    } else {
        val paras = StringBuilder()
        if (cover) {
            val meta = listOf(
                s.subtitle, s.coverUniversity, s.coverFaculty, s.coverDepartment,
                if (s.coverStudent.isNotBlank()) "الطالب: " + s.coverStudent else "",
                if (s.coverSupervisor.isNotBlank()) "إشراف الأستاذ: " + s.coverSupervisor else "",
                if (s.coverYear.isNotBlank()) "السنة الجامعية: " + s.coverYear else ""
            ).filter { it.isNotBlank() }
            meta.forEach { paras.append(pptxPara(it, 2400, "FFFFFF", false, true)) }
            s.bullets.forEach { paras.append(pptxPara(it, 2400, "FFFFFF", false, true)) }
        } else if (s.style == 2 && (s.labels.isNotEmpty() || s.tableRows.isNotEmpty())) {
            if (s.tableRows.isNotEmpty() || s.tableHeaders.isNotEmpty()) {
                if (s.tableHeaders.isNotEmpty()) paras.append(pptxPara(s.tableHeaders.joinToString(" | "), 2200, accentHex, true))
                s.tableRows.forEach { row -> paras.append(pptxPara(row.joinToString(" | "), 2200, "FFFFFF", false)) }
            } else {
                s.labels.indices.forEach { i ->
                    paras.append(pptxPara(s.labels[i] + ":  " + Util.fmt(s.values.getOrElse(i) { 0.0 }), 2400, accentHex, true))
                }
            }
            if (s.graphicKind.isBlank()) s.bullets.forEach { paras.append(pptxPara("• $it", 2000, "FFFFFF", false)) }
            else s.bullets.forEach { paras.append(pptxPara("◆ $it", 2000, "FFFFFF", false)) }
        } else {
            val mark = if (s.graphicKind.isNotBlank()) "◆ " else if (s.style == 1) "▪ " else "• "
            s.bullets.forEach { paras.append(pptxPara(mark + it, 2600, "FFFFFF", false)) }
        }
        shapes.append(pptxTextBox(id++, "Body", 600000, bodyTop, 10992000, 6858000 - bodyTop - 400000, paras.toString()))
    }
    return XML_HEAD + "<p:sld xmlns:a=\"" + NS_A + "\" xmlns:r=\"" + NS_R + "\" xmlns:p=\"" + NS_P + "\">" +
        "<p:cSld><p:bg><p:bgPr><a:solidFill><a:srgbClr val=\"" + bgHex + "\"/></a:solidFill><a:effectLst/></p:bgPr></p:bg>" +
        "<p:spTree>" + GROUP_PROPS + shapes + "</p:spTree></p:cSld><p:clrMapOvr><a:masterClrMapping/></p:clrMapOvr></p:sld>"
}

private fun pptxTheme(): String {
    val fill3 = "<a:solidFill><a:schemeClr val=\"phClr\"/></a:solidFill>".repeat(3)
    val ln3 = "<a:ln w=\"6350\"><a:solidFill><a:schemeClr val=\"phClr\"/></a:solidFill></a:ln>".repeat(3)
    val eff3 = "<a:effectStyle><a:effectLst/></a:effectStyle>".repeat(3)
    val font = "<a:latin typeface=\"Arial\"/><a:ea typeface=\"\"/><a:cs typeface=\"Arial\"/>"
    return XML_HEAD + "<a:theme xmlns:a=\"" + NS_A + "\" name=\"Rafiq\"><a:themeElements>" +
        "<a:clrScheme name=\"Rafiq\">" +
        "<a:dk1><a:srgbClr val=\"000000\"/></a:dk1><a:lt1><a:srgbClr val=\"FFFFFF\"/></a:lt1>" +
        "<a:dk2><a:srgbClr val=\"05070A\"/></a:dk2><a:lt2><a:srgbClr val=\"FFD60A\"/></a:lt2>" +
        "<a:accent1><a:srgbClr val=\"EB8456\"/></a:accent1><a:accent2><a:srgbClr val=\"7688F8\"/></a:accent2>" +
        "<a:accent3><a:srgbClr val=\"FFD60A\"/></a:accent3><a:accent4><a:srgbClr val=\"34D399\"/></a:accent4>" +
        "<a:accent5><a:srgbClr val=\"F87171\"/></a:accent5><a:accent6><a:srgbClr val=\"A78BFA\"/></a:accent6>" +
        "<a:hlink><a:srgbClr val=\"7688F8\"/></a:hlink><a:folHlink><a:srgbClr val=\"A78BFA\"/></a:folHlink></a:clrScheme>" +
        "<a:fontScheme name=\"Rafiq\"><a:majorFont>" + font + "</a:majorFont><a:minorFont>" + font + "</a:minorFont></a:fontScheme>" +
        "<a:fmtScheme name=\"Rafiq\"><a:fillStyleLst>" + fill3 + "</a:fillStyleLst><a:lnStyleLst>" + ln3 +
        "</a:lnStyleLst><a:effectStyleLst>" + eff3 + "</a:effectStyleLst><a:bgFillStyleLst>" + fill3 + "</a:bgFillStyleLst></a:fmtScheme>" +
        "</a:themeElements></a:theme>"
}

fun buildPptxBytes(title: String, slides: List<Slide>): ByteArray {
    val bos = ByteArrayOutputStream()
    val relNs = "http://schemas.openxmlformats.org/package/2006/relationships"
    val relType = "http://schemas.openxmlformats.org/officeDocument/2006/relationships/"
    ZipOutputStream(bos).use { zip ->
        fun put(name: String, content: String) {
            zip.putNextEntry(ZipEntry(name))
            zip.write(content.toByteArray(Charsets.UTF_8))
            zip.closeEntry()
        }

        // Embedded slide images (app-private files picked in the visual editor).
        val mediaBySlide = LinkedHashMap<Int, String>()
        slides.forEachIndexed { i, s ->
            try {
                val f = java.io.File(s.imageUri)
                if (f.isFile && f.length() > 0L) mediaBySlide[i] = "image" + (mediaBySlide.size + 1) + ".jpg"
            } catch (_: Exception) { }
        }

        val overrides = StringBuilder()
        slides.indices.forEach { i ->
            overrides.append("<Override PartName=\"/ppt/slides/slide").append(i + 1)
                .append(".xml\" ContentType=\"application/vnd.openxmlformats-officedocument.presentationml.slide+xml\"/>")
        }
        put("[Content_Types].xml", XML_HEAD +
            "<Types xmlns=\"http://schemas.openxmlformats.org/package/2006/content-types\">" +
            "<Default Extension=\"rels\" ContentType=\"application/vnd.openxmlformats-package.relationships+xml\"/>" +
            "<Default Extension=\"xml\" ContentType=\"application/xml\"/>" +
            "<Default Extension=\"jpg\" ContentType=\"image/jpeg\"/>" +
            "<Default Extension=\"png\" ContentType=\"image/png\"/>" +
            "<Override PartName=\"/ppt/presentation.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.presentationml.presentation.main+xml\"/>" +
            "<Override PartName=\"/ppt/slideMasters/slideMaster1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.presentationml.slideMaster+xml\"/>" +
            "<Override PartName=\"/ppt/slideLayouts/slideLayout1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.presentationml.slideLayout+xml\"/>" +
            "<Override PartName=\"/ppt/theme/theme1.xml\" ContentType=\"application/vnd.openxmlformats-officedocument.theme+xml\"/>" +
            overrides + "</Types>")

        put("_rels/.rels", XML_HEAD + "<Relationships xmlns=\"" + relNs + "\">" +
            "<Relationship Id=\"rId1\" Type=\"" + relType + "officeDocument\" Target=\"ppt/presentation.xml\"/></Relationships>")

        val sldIds = StringBuilder()
        val presRels = StringBuilder()
        presRels.append("<Relationship Id=\"rId1\" Type=\"").append(relType).append("slideMaster\" Target=\"slideMasters/slideMaster1.xml\"/>")
        presRels.append("<Relationship Id=\"rId2\" Type=\"").append(relType).append("theme\" Target=\"theme/theme1.xml\"/>")
        slides.indices.forEach { i ->
            sldIds.append("<p:sldId id=\"").append(256 + i).append("\" r:id=\"rId").append(i + 3).append("\"/>")
            presRels.append("<Relationship Id=\"rId").append(i + 3).append("\" Type=\"").append(relType)
                .append("slide\" Target=\"slides/slide").append(i + 1).append(".xml\"/>")
        }
        put("ppt/presentation.xml", XML_HEAD + "<p:presentation xmlns:a=\"" + NS_A + "\" xmlns:r=\"" + NS_R + "\" xmlns:p=\"" + NS_P +
            "\" rtl=\"1\" saveSubsetFonts=\"1\"><p:sldMasterIdLst><p:sldMasterId id=\"2147483648\" r:id=\"rId1\"/></p:sldMasterIdLst>" +
            "<p:sldIdLst>" + sldIds + "</p:sldIdLst><p:sldSz cx=\"12192000\" cy=\"6858000\"/><p:notesSz cx=\"6858000\" cy=\"9144000\"/></p:presentation>")
        put("ppt/_rels/presentation.xml.rels", XML_HEAD + "<Relationships xmlns=\"" + relNs + "\">" + presRels + "</Relationships>")

        put("ppt/slideMasters/slideMaster1.xml", XML_HEAD + "<p:sldMaster xmlns:a=\"" + NS_A + "\" xmlns:r=\"" + NS_R + "\" xmlns:p=\"" + NS_P + "\">" +
            "<p:cSld><p:bg><p:bgPr><a:solidFill><a:srgbClr val=\"05070A\"/></a:solidFill><a:effectLst/></p:bgPr></p:bg>" +
            "<p:spTree>" + GROUP_PROPS + "</p:spTree></p:cSld>" +
            "<p:clrMap bg1=\"dk2\" tx1=\"lt1\" bg2=\"dk1\" tx2=\"lt2\" accent1=\"accent1\" accent2=\"accent2\" accent3=\"accent3\" accent4=\"accent4\" accent5=\"accent5\" accent6=\"accent6\" hlink=\"hlink\" folHlink=\"folHlink\"/>" +
            "<p:sldLayoutIdLst><p:sldLayoutId id=\"2147483649\" r:id=\"rId1\"/></p:sldLayoutIdLst></p:sldMaster>")
        put("ppt/slideMasters/_rels/slideMaster1.xml.rels", XML_HEAD + "<Relationships xmlns=\"" + relNs + "\">" +
            "<Relationship Id=\"rId1\" Type=\"" + relType + "slideLayout\" Target=\"../slideLayouts/slideLayout1.xml\"/>" +
            "<Relationship Id=\"rId2\" Type=\"" + relType + "theme\" Target=\"../theme/theme1.xml\"/></Relationships>")

        put("ppt/slideLayouts/slideLayout1.xml", XML_HEAD + "<p:sldLayout xmlns:a=\"" + NS_A + "\" xmlns:r=\"" + NS_R + "\" xmlns:p=\"" + NS_P +
            "\" type=\"blank\" preserve=\"1\"><p:cSld name=\"Blank\"><p:spTree>" + GROUP_PROPS + "</p:spTree></p:cSld>" +
            "<p:clrMapOvr><a:masterClrMapping/></p:clrMapOvr></p:sldLayout>")
        put("ppt/slideLayouts/_rels/slideLayout1.xml.rels", XML_HEAD + "<Relationships xmlns=\"" + relNs + "\">" +
            "<Relationship Id=\"rId1\" Type=\"" + relType + "slideMaster\" Target=\"../slideMasters/slideMaster1.xml\"/></Relationships>")

        put("ppt/theme/theme1.xml", pptxTheme())

        slides.forEachIndexed { i, s ->
            val media = mediaBySlide[i]
            put("ppt/slides/slide" + (i + 1) + ".xml", pptxSlideXml(s, i, if (media != null) "rId2" else null))
            val rels = StringBuilder()
            rels.append("<Relationship Id=\"rId1\" Type=\"").append(relType)
                .append("slideLayout\" Target=\"../slideLayouts/slideLayout1.xml\"/>")
            if (media != null) {
                rels.append("<Relationship Id=\"rId2\" Type=\"").append(relType)
                    .append("image\" Target=\"../media/").append(media).append("\"/>")
            }
            put("ppt/slides/_rels/slide" + (i + 1) + ".xml.rels", XML_HEAD + "<Relationships xmlns=\"" + relNs + "\">" + rels + "</Relationships>")
            if (media != null) {
                val bytes = try { java.io.File(s.imageUri).readBytes() } catch (_: Exception) { null }
                if (bytes != null) {
                    zip.putNextEntry(ZipEntry("ppt/media/" + media))
                    zip.write(bytes)
                    zip.closeEntry()
                }
            }
        }
    }
    return bos.toByteArray()
}

fun exportExposeToPptx(context: Context, title: String, slides: List<Slide>) {
    val file = File(exportsDir(context), "expose_" + System.currentTimeMillis() + ".pptx")
    file.writeBytes(buildPptxBytes(title, slides))
    shareFile(context, file, "application/vnd.openxmlformats-officedocument.presentationml.presentation", title)
}

fun exportBackupFile(context: Context, json: String) {
    val file = File(exportsDir(context), "rafiq_backup_" + Util.today() + ".json")
    file.writeText(json, Charsets.UTF_8)
    shareFile(context, file, "application/json", "Backup")
}

fun exportTextFile(context: Context, baseName: String, text: String) {
    val safe = baseName.replace(Regex("[^\\p{L}\\p{N}]+"), "_").take(40).ifBlank { "file" }
    val file = File(exportsDir(context), safe + ".txt")
    file.writeText(text, Charsets.UTF_8)
    shareFile(context, file, "text/plain", baseName)
}

// ═════════════════════════════════════════════════════════════
//  INAPI invention legal document (Branch 2 — inventor)
// ═════════════════════════════════════════════════════════════

fun buildInventionDocHtml(
    title: String,
    field: String,
    problem: String,
    innovation: String,
    description: String,
    claims: List<String>
): String {
    val date = Util.today()
    val tx = Util.sha256Hex(title + "|" + problem + "|" + date).take(32).uppercase()
    val fingerprint = "INAPI-UDL-" + tx.take(24)
    val x = { s: String -> Util.esc(s.ifBlank { "............" }) }
    val claimsHtml = claims.mapIndexed { i, cl -> "<li><b>${i + 1}.</b> ${x(cl)}</li>" }.joinToString("")
    return """<!DOCTYPE html>
<html lang="ar" dir="rtl"><head><meta charset="UTF-8">
<style>
@page { size: A4 portrait; margin: 18mm; }
body { font-family: 'Noto Naskh Arabic','Noto Sans Arabic',sans-serif; color:#111; font-size:12pt; line-height:1.95; margin:0; }
.head { text-align:center; border-bottom:3px double #111; padding-bottom:10px; margin-bottom:14px; }
.head div { font-size:11pt; }
.head .uni { font-size:13pt; font-weight:bold; }
h1 { text-align:center; font-size:18pt; border:2px solid #111; padding:10px 8px; margin:10px 0 14px; }
h2 { font-size:13pt; border-bottom:1px solid #666; padding-bottom:2px; background:#eee; padding:6px 10px; margin:18px 0 8px; }
table { width:100%; border-collapse:collapse; margin:8px 0; }
td { border:1px solid #444; padding:6px 9px; font-size:11.5pt; }
td.k { background:#eee; width:32%; font-weight:bold; }
ul { padding-inline-start: 22px; margin: 6px 0 10px; }
ul li { margin: 8px 0; }
.foot { margin-top:22px; border-top:1px dashed #555; padding-top:12px; font-size:9pt; direction:ltr; text-align:left; }
</style></head><body>
<div class="head">
<div>الجمهورية الجزائرية الديمقراطية الشعبية</div>
<div>وزارة الثقافة والفنون</div>
<div class="uni">جامعة جيلالي ليابس - سيدي بلعباس • مختبر المخترع الذكي</div>
</div>
<h1>ملف براءة اختراع — INAPI</h1>
<p style="text-align:center">التاريخ: ${date}</p>
<h2>عنوان الاختراع</h2>
<table><tr><td class="k">العنوان</td><td>${x(title)}</td></tr></table>
<h2>المجال التقني</h2>
<table><tr><td class="k">المجال</td><td>${x(field)}</td></tr></table>
<h2>المشكلة التقنية</h2>
<p>${x(problem)}</p>
<h2>الوصف والابتكار</h2>
<p>${x(description)}</p>
<p><b>الابتكار:</b> ${x(innovation)}</p>
<h2>عناصر الحماية (Claims)</h2>
<ol style="padding-inline-start:22px">${claimsHtml}</ol>
<div class="foot">INAPI FINGERPRINT<br>${fingerprint}<br>Verify: ${Util.esc(title)}</div>
</body></html>"""
}

fun printInventionDoc(context: Context, title: String, field: String, problem: String, innovation: String, description: String, claims: List<String>) {
    printHtml(context, buildInventionDocHtml(title, field, problem, innovation, description, claims), "INAPI_" + title.take(16).replace(Regex("[^\\p{L}\\p{N}]+"), "_").ifBlank { "patent" })
}
