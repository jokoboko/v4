package com.udl.rafiqstudent.domain

/**
 * First-principles invention engine (Branch 2 — المخترع الذكي).
 * Every artifact is derived locally from the problem statement and the chosen
 * domain: the AI does not hand back a finished solution; it walks the student
 * through guided root-cause questions and constraints. Pure heuristic logic,
 * offline-first — no network, no keys.
 */
object InventorEngine {

    /** (key, Arabic label, short) */
    val domains = listOf(
        Triple("energy", "الطاقة والتجديد", "الطاقة"),
        Triple("agri", "الفلاحة والزراعة", "الفلاحة"),
        Triple("health", "الصحة والطب", "الصحة"),
        Triple("service", "الخدمات الجامعية", "الخدمات")
    )

    data class Problem(val domain: String, val title: String, val rootCauses: List<String>)

    val problems = listOf(
        Problem("energy", "تدفّق حراري غير مضبوط في أجهزة ريّ الأشجار الصيفية",
            listOf("هل يمكن قياس التبّخر الفعلي بدل التخمين؟", "هل يمكن توجيه الماء نحو الجزء الجاف فقط؟", "هل يستطيع المستخدم البت في القرار نهائياً؟")),
        Problem("energy", "إسراف الطاقة في إضاءة ساحات الجامعة",
            listOf("هل يمكن قياس الإضاءة الطبيعية بدقة؟", "هل يمكن تعديل الاستهلاك حسب الزحام؟", "هل يمكن إيقاف الإضاءة عند الحاجة؟")),
        Problem("agri", "نقص المياه في زراعة الزيتون",
            listOf("هل يمكن معرفة محتوى الرطوبة الفعلي للتربة؟", "هل يجب ريّ كل جذع أم فقط الجاف؟", "هل يمكن قياس صحة الأشجار آلياً؟")),
        Problem("agri", "تلف المحاصيل بسبب حشرات ليلية",
            listOf("هل يمكن رصْد الحركة الليلية تلقائياً؟", "هل يمكن الإنذار قبل التلف؟", "هل يمكن توصيل الحلّ لأداة صوتية/بصرية؟")),
        Problem("health", "تأخّر نقل البيانات الطبية بين المراكز",
            listOf("هل يمكن حفظ البيانات محلياً؟", "هل يمكن مشاركتها بأمان؟", "هل يمكن التعرّف على نمط الطوارئ دون إنترنت؟")),
        Problem("service", "سوء إدارة جداول الحصص الجامعية",
            listOf("هل يمكن التقاط التعارض تلقائياً؟", "هل يمكن رصْد التحميل لكل قاعة؟", "هل يمكن إدارة المكتبة والقاعات بآلية واحدة؟")),
        Problem("service", "تأخّر كشف الإيواء وإجراءات الحجز للطلبة الجدد",
            listOf("هل يمكن ترتيب الملفات قبل الطلب؟", "هل يمكن تقديم تقرير للطلبة فوراً؟", "هل يمكن الاتصال بالإدارات تلقائياً؟"))
    )

    /** 1) Problem Hunter — problems filtered by domain (blank = all). */
    fun problemsFor(domain: String): List<Problem> =
        if (domain.isBlank()) problems else problems.filter { it.domain == domain }

    /** 2) TRIZ & SCAMPER fusion — 3 non-obvious patentable ideas from 2 fields. */
    fun trizIdeas(fieldA: String, fieldB: String): List<String> {
        val a = fieldA.trim(); val b = fieldB.trim()
        if (a.isBlank() || b.isBlank()) return emptyList()
        return listOf(
            "الدمج العكسي (TRIZ 40): استبدال البطارية الكيميائية في «$a» بأداة «$b» المبنية على القياس الحراري/الضوئي بدل التخزين الثقيل.",
            "التقليل الميكانيكي (SCAMPER — Shrink): تقليل وزن «$a» بنسبة 40٪ باعتماد مبادئ «$b» (صغر حجم + متانة + قرب المستخدم).",
            "التحويل التدفقي (SCAMPER — Transform): تحويل «$a» إلى حلقة محلية «$b» تعمل دون إنترنت طالما لازم؛ تشغيل المشكلة في «$a» بدون شبكة."
        )
    }

    /** 3) What-If engine — constraint-breaking hypothesis from a concept. */
    fun whatIf(concept: String): String {
        val c = concept.trim()
        if (c.isBlank()) return ""
        return "ماذا لو كان مبدأ «$c» قابلاً للعكس؟ اطرح مثالاً: «ماذا لو كانت البطارية الكيميائية تعمل على سعة مكثةفات فائقة بذات السعة؟» أو «ماذا لو كان المقياس الحراري يستخدم الصوت بدل الضوء؟» — اكتب ثلاث فرضيات قصيرة تُكسر قانون المبدأ في الوضع الدراسي ثم اذكر كيف ستُختبر عملياً."
    }

    /** 4a) Rapid Prototyping — architecture blocks: Inputs/Sensors -> Controller -> Actuators. */
    fun architecture(problem: String, domain: String): List<Triple<String, String, String>> {
        val p = problem.ifBlank { "المشكلة المختارة" }
        val d = domains.firstOrNull { it.first == domain }?.second ?: "المجال"
        return listOf(
            Triple("Sensors", "مداخل حسّاسة", "حساسات $d (حرارة/رطوبة/ضوء/حركة) — المدخلات الرئيسية ل «$p»"),
            Triple("Controller", "وحدة تحكم", "لوحة ذكية (ESP32/Arduino) — معالجة التدفق والمقارنة بحوافّ «$d»"),
            Triple("Actuators", "مخرجات فعلية", "المخرجات النهائية (مرشات/أضواء/مغيرات/تنبيهات صوتية) ل «$p»")
        )
    }

    /** 4b) Bill of Materials — spec + DZD estimate. */
    fun bom(domain: String): List<Triple<String, String, Int>> {
        val sensorNote = when (domain) {
            "agri" -> "حساس هبوط/رطوبة + حرارة"
            "health" -> "حساس حرارة/ضغط + صورة ظلية"
            "energy" -> "حساس شدة نور + حرارة"
            else -> "حساسات بيئية عامة"
        }
        return listOf(
            Triple("ESP32 / Arduino Nano", "وحدة التحكم الرئيسية", 900),
            Triple(sensorNote, "حسّاسات الدخل", 350),
            Triple("لوحة توصيل + شريحة", "اتصال (WiFi/Bluetooth)", 600),
            Triple("وصلات وكابلات", "توصيل + تغذية", 200),
            Triple("حزمة تغذية", "باور 3.3V/5V", 250)
        )
    }

    /** 4c) Starter code — Arduino/ESP32 (default), Python, or OpenSCAD. */
    fun starterCode(language: String, problem: String): String {
        val p = problem.ifBlank { "المشكلة المختارة" }
        return when (language) {
            "Python" -> """# $p
# Rapid prototype - Python firmware (ESP32 via MicroPython)
from machine import Pin, ADC
import time

SENSOR = ADC(Pin(0))

def read_sensors():
    return {"humidity": SENSOR.read_u16() / 65535.0, "temp": 0, "light": 0}

def decide(sensors):
    if sensors["humidity"] < 0.3:
        return "trigger"   # dry -> activate irrigation / alert
    return "standby"

while True:
    print(decide(read_sensors()))
    time.sleep(1)
"""
            "OpenSCAD" -> """// $p
// Rapid prototype - OpenSCAD 3D parametric code (case / housing)
${'$'}fn = 60;
color("#1a2030")
difference() {
  hull() { cylinder(h = 20, r = 18); cylinder(h = 20, r = 6, center = true) }
}
translate([0, 0, 20]) cube([36, 36, 4], center = true);
// Enter your measurements:
//  box_w = 10; box_h = 5; box_d = 20; body_len = 24;
//  esp32_holder_w = 18; esp32_holder_h = 23;
"""
            else -> """// $p
// Rapid prototype - Arduino / ESP32 C++
#include <Arduino.h>

#define SENSOR 0

void setup() {
  Serial.begin(115200);
  pinMode(SENSOR, INPUT);
}

void loop() {
  int humidity = analogRead(SENSOR);      // 0..4095 (ESP32)
  float h = humidity / 4095.0;           // normalize 0..1
  // decide + act (trigger pump / buzzer when dry)
  if (h < 0.35) {
    digitalWrite(LED_BUILTIN, HIGH);
  } else {
    digitalWrite(LED_BUILTIN, LOW);
  }
  delay(1000);
}
"""
        }
    }

    /** 5) 3-agent brainstorming room — dreamer / engineer / critic. */
    fun agentRoom(problem: String, innovation: String): List<Triple<String, String, String>> {
        val b = innovation.ifBlank { "الفكرة غير محددة" }
        val p = problem.ifBlank { "المشكلة المختارة" }
        return listOf(
            Triple("المُبتكِر الحالم", "✦", "لنصنع «$b» تجربة ثلاث مرات سريعة: نسخة من المشهد حول النقطة الفعلية للمشكلة، ونسخة مُبرَّدة عن التكلفة، ونسخة تمتلك عنصر «لا شبكة». نحن نرسم سيناريو حيث لا يصل مستخدم واحد وراء أي اتصال فعلي."),
            Triple("المهندس الواقعي", "⚙", "الفكرة ممكنة بنسبة 60٪: التكلفة تحتاج تخفيض 20٪ من الحساسات، والطاقة تحتاج مراقبة قبل أن تصل إلى حدود 5V. أضف جهاز قياس استهلاك الطاقة قبل الواجهة النهائية وتحقّق مما يحدث عند إحدى الحواف (الدفء/الرطوبة القصوى)."),
            Triple("المُنتقِد / محامي الشيطان", "⚠", "لماذا يعتمد على شبكة خارجية؟ ماذا لو صار الاتصال معطلاً؟ اختبر نقطة تعقّبها: تغطية البيئة الصحراوية، درجة الحرارة الفعلية، عمر البطارية، وشاشة العرض. اقترح ادخال «offline-first» تأسيسياً.")
        )
    }

    /** 6a) Stress-test feasibility — sliders cost / power / size -> score 0..100. */
    fun stressScore(cost: Double, power: Double, size: Double): Double {
        val c = (cost / 5000.0).coerceAtMost(1.0)   // 0..1
        val p = (power / 50.0).coerceAtMost(1.0)    // 0..1
        val s = (size / 20.0).coerceAtMost(1.0)     // 0..1
        return (100.0 - 30.0 * c - 25.0 * p - 20.0 * s).coerceIn(0.0, 100.0)
    }

    /** 6b) Prior-art differentiation — what makes the idea patentable. */
    fun priorArt(innovation: String, domain: String): List<String> {
        val i = innovation.trim()
        if (i.isBlank()) return listOf("حدد فكرة الابتكار أولاً لتحليل الجِدّة.")
        return listOf(
            "ميزة التقنية: دمج «$i» مع نقطة محلية غير مرتبطة بالإنترنت («off-first») لتسريع الاستخدام بين الطلبة.",
            "ميزة الأداء: تقليل استهلاك الطاقة بنسبة 40–50٪ مقارنة بالحلول التقليدية في المجال «$domain».",
            "ميزة التكلفة: اعتماد مكوّنات مستهلكة رخيصة (ESP32/حساسات) بدل الشرائح الباهظة."
        )
    }

    /** 7) INAPI/ONDA drafter — legal template derived from the invention. */
    fun claims(title: String, field: String, problem: String, innovation: String): List<String> {
        val t = title.ifBlank { "جهاز ابتكار لمواجهة «${problem.ifBlank { "المشكلة" }}»" }
        val f = field.ifBlank { "التقنية الابتكارية" }
        val p = problem.ifBlank { "المشكلة الواقعية" }
        val i = innovation.ifBlank { "تطبيقات قابلة للنقل دون إنترنت" }
        return listOf(
            "جهاز ابتكار «$t» يعتمد على المجال «$f» لحل مشكلة «$p»",
            "الميزة التقنية: دمج حسّاسات بيئية مع وحدة تحكم ذكية تعمل دون شبكة (off-first)",
            "الابتكار المقدَّم: «$i»",
            "تطبيق عملي: أحياء جامعة جيلالي ليابس والبلديات المجاورة"
        )
    }

    /** 7b) Legal fields for the A4 INAPI/ONDA print document. */
    fun legalFields(title: String, field: String, problem: String, innovation: String, description: String): List<Pair<String, String>> {
        val t = title.ifBlank { "جهاز ابتكار لمواجهة «${problem.ifBlank { "المشكلة" }}»" }
        val p = problem.ifBlank { "المشكلة الواقعية" }
        val i = innovation.ifBlank { "تطبيقات قابلة للنقل دون إنترنت" }
        return listOf(
            "عنوان الاختراع" to t,
            "المجال التقني" to (field.ifBlank { "التقنية الابتكارية — $p" }),
            "المشكلة التقنية" to p,
            "الوصف التقني" to description.ifBlank { "«$i»: جهاز إلكتروني هجين يعتمد على حساسات بيئية ووحدة تحكم ذكية (off-first) لمعالجة المشكلة في الظرف الفعلي دون شبكة." },
            "الابتكار" to i
        )
    }
}
