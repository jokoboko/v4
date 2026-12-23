package com.udl.rafiqstudent.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Print
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.udl.rafiqstudent.data.AppLang
import com.udl.rafiqstudent.data.AppRole
import com.udl.rafiqstudent.data.AppState
import com.udl.rafiqstudent.data.Facility
import com.udl.rafiqstudent.data.FacilityCategory
import com.udl.rafiqstudent.data.Listing
import com.udl.rafiqstudent.data.MarketItem
import com.udl.rafiqstudent.data.UdlDataset
import com.udl.rafiqstudent.domain.Advisor
import com.udl.rafiqstudent.domain.EligibilityEngine
import com.udl.rafiqstudent.domain.LmdEngine
import com.udl.rafiqstudent.domain.MONTHLY_SCHOLARSHIP_DA
import com.udl.rafiqstudent.domain.Util
import com.udl.rafiqstudent.domain.printHtml
import com.udl.rafiqstudent.domain.printProtectedDocument
import com.udl.rafiqstudent.ui.theme.AField
import com.udl.rafiqstudent.ui.theme.AuroraButton
import com.udl.rafiqstudent.ui.theme.BarChart
import com.udl.rafiqstudent.ui.theme.ChipRow
import com.udl.rafiqstudent.ui.theme.Dim
import com.udl.rafiqstudent.ui.theme.GlassCard
import com.udl.rafiqstudent.ui.theme.LocalAurora
import com.udl.rafiqstudent.ui.theme.LocalLang
import com.udl.rafiqstudent.ui.theme.LocalRole
import com.udl.rafiqstudent.ui.theme.PieChart
import com.udl.rafiqstudent.ui.theme.Pill
import com.udl.rafiqstudent.ui.theme.ProgressBar
import com.udl.rafiqstudent.ui.theme.RoleNote
import com.udl.rafiqstudent.ui.theme.ScreenHeader
import com.udl.rafiqstudent.ui.theme.SectionTitle
import com.udl.rafiqstudent.ui.theme.Txt
import com.udl.rafiqstudent.ui.theme.copyToClipboard
import com.udl.rafiqstudent.ui.theme.t
import com.udl.rafiqstudent.ui.theme.toast

private fun toD2(s: String): Double = s.trim().replace(',', '.').toDoubleOrNull() ?: 0.0

// ═════════════════════════════════════════════════════════════
//  5) MARKET (80 / 20 model)
// ═════════════════════════════════════════════════════════════

private val seedDocs: Map<String, String> = mapOf(
    "m_lmd" to "ملخص: حساب المعدل والتعويض في نظام LMD\n\n" +
        "1) معدل المقياس = 0.40 × (TD/TP) + 0.60 × الامتحان.\n" +
        "2) معدل الوحدة = Σ(معدل المقياس × معامل المقياس) ÷ Σ المعاملات.\n" +
        "3) معدل السداسي = Σ(معدل الوحدة × معامل الوحدة) ÷ Σ المعاملات.\n" +
        "4) تُكتسب الوحدة بمعدل 10/20 فأكثر وتُمنح أرصدتها كاملة.\n" +
        "5) التعويض: إذا كان معدل السداسي 10/20 فأكثر تُكتسب جميع أرصدة السداسي (30 رصيداً).\n" +
        "6) السنة تُحقَّق باكتساب 60 رصيداً (سداسيان) ويُحسب المعدل السنوي بمتوسط السداسيين.\n\n" +
        "مثال: مقياس TD = 14، امتحان = 9 → المعدل = 0.4×14 + 0.6×9 = 5.6 + 5.4 = 11.00 ✔",
    "m_cv" to "دليل إعداد السيرة الذاتية وطلب التربص\n\n" +
        "السيرة الذاتية (صفحة واحدة): البيانات الشخصية، التكوين (الأحدث أولاً)، التربصات والمشاريع، المهارات التقنية واللغات، الاهتمامات.\n\n" +
        "رسالة طلب التربص: 1) تحية رسمية، 2) من أنت وما تخصصك، 3) لماذا هذه المؤسسة، 4) ما تقدمه وما تتعلمه، 5) مدة التربص، 6) شكر وتوقيع.\n\n" +
        "المقابلة: ابحث عن المؤسسة، جهّز 3 أمثلة عن مشاريعك، اسأل عن مهام التربص، والتزم بالوقت.",
    "m_stat" to "مدخل إلى التحليل الإحصائي\n\n" +
        "• الإحصاء الوصفي: المتوسط، الوسيط، الانحراف المعياري، التكرارات والنسب.\n" +
        "• الارتباط (Pearson): قيمة r بين -1 و +1؛ |r| قريب من 1 يعني ارتباطاً قوياً.\n" +
        "• اختبار T: لمقارنة متوسطين؛ إذا كانت p < 0.05 فالفرق دالّ إحصائياً.\n" +
        "• في SPSS: Analyze ← Descriptive Statistics / Compare Means / Correlate.\n" +
        "• في R: summary(x) و t.test(x, y) و cor.test(x, y).\n" +
        "• في Excel: AVERAGE و STDEV.S و CORREL و T.TEST."
)

@Composable
fun MarketScreen(state: AppState) {
    val d = state.data
    val ctx = LocalContext.current
    val c = LocalAurora.current
    val role = LocalRole.current
    val items = UdlDataset.seedMarket + d.userMarket
    val buyer = if (role == AppRole.COMPANY) d.companyName.ifBlank { role.ar } else d.studentName.ifBlank { role.ar }
    val msgOwn = t("لا يمكنك شراء منشورك الخاص", "Vous ne pouvez pas acheter votre propre document", "You cannot buy your own item")
    val msgFunds = t("الرصيد غير كافٍ — اشحن محفظتك", "Solde insuffisant", "Insufficient balance — top up your wallet")
    val msgBought = t("تم الشراء ✅ يمكنك الآن طباعة الوثيقة المحمية", "Achat réussi ✅", "Purchased ✅ You can now print the protected document")
    val msgMissing = t("أكمل العنوان والسعر والمحتوى", "Complétez les champs", "Fill title, price and content")
    val msgPub = t("تم النشر في السوق ✅", "Publié ✅", "Published ✅")

    fun buy(item: MarketItem) {
        if (item.mine && role == AppRole.STUDENT) { toast(ctx, msgOwn); return }
        if (d.wallet < item.price) { toast(ctx, msgFunds); return }
        val authorShare = if (item.mine) item.price * 80 / 100 else 0
        state.update { copy(wallet = wallet - item.price, purchased = purchased + item.id, earnings = earnings + authorShare) }
        toast(ctx, msgBought)
    }

    ScreenColumn {
        ScreenHeader(
            t("السوق الجامعي", "Marché universitaire", "University market"),
            t("نموذج 80% للمؤلف / 20% للمنصة • وثائق مختومة ONDA", "80% auteur / 20% plateforme • documents ONDA", "80% author / 20% platform • ONDA-stamped documents"),
            "🛒"
        )
        GlassCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Payments, null, tint = c.gold)
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Txt(t("محفظتي الرقمية", "Mon portefeuille", "My wallet"), size = 15.sp, weight = FontWeight.Bold)
                    Txt("${d.wallet} " + t("دج", "DA", "DZD"), size = 26.sp, weight = FontWeight.ExtraBold, color = c.coral)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Dim(t("أرباح المؤلف (80%)", "Gains auteur (80%)", "Author earnings (80%)"))
                    Txt("${d.earnings} " + t("دج", "DA", "DZD"), size = 18.sp, weight = FontWeight.Bold, color = c.good)
                }
            }
            Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(500, 1000, 2000).forEach { amt ->
                    AuroraButton("+$amt", { state.update { copy(wallet = wallet + amt) } }, Modifier.weight(1f), filled = false)
                }
            }
            if (d.earnings > 0) {
                AuroraButton(t("تحويل الأرباح إلى المحفظة", "Transférer les gains", "Move earnings to wallet"), {
                    state.update { copy(wallet = wallet + earnings, earnings = 0) }
                }, Modifier.fillMaxWidth().padding(top = 8.dp))
            }
        }

        items.forEach { item ->
            val owned = item.id in d.purchased
            GlassCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Txt(item.title, size = 15.sp, weight = FontWeight.Bold)
                        Dim(item.author)
                    }
                    Pill("${item.price} " + t("دج", "DA", "DZD"), c.gold)
                }
                Txt(item.summary, Modifier.padding(top = 6.dp), 13.sp)
                Dim(
                    t("المؤلف ${item.price * 80 / 100} • المنصة ${item.price * 20 / 100}", "Auteur ${item.price * 80 / 100} • Plateforme ${item.price * 20 / 100}", "Author ${item.price * 80 / 100} • Platform ${item.price * 20 / 100}"),
                    Modifier.padding(top = 4.dp), 11.sp
                )
                Row(Modifier.fillMaxWidth().padding(top = 10.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (owned) {
                        AuroraButton(t("طباعة وثيقة ONDA", "Imprimer (ONDA)", "Print ONDA document"), {
                            printProtectedDocument(ctx, item.title, item.author, seedDocs[item.id] ?: item.summary, buyer)
                        }, Modifier.weight(1f), Icons.Rounded.Print)
                    } else {
                        AuroraButton(t("شراء", "Acheter", "Buy"), { buy(item) }, Modifier.weight(1f), Icons.Rounded.ShoppingBag)
                    }
                    if (item.mine) {
                        AuroraButton(t("حذف", "Supprimer", "Delete"), {
                            state.update { copy(userMarket = userMarket.filter { it.id != item.id }) }
                        }, Modifier.weight(1f), Icons.Rounded.Delete, filled = false)
                    }
                }
            }
        }

        if (role == AppRole.STUDENT || role == AppRole.SUPERVISOR) {
            var title by remember { mutableStateOf("") }
            var price by remember { mutableStateOf("200") }
            var body by remember { mutableStateOf("") }
            val p = toD2(price).toInt()
            GlassCard {
                Txt(t("نشر ملخص للبيع", "Publier un résumé", "Publish a summary for sale"), size = 16.sp, weight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                AField(title, { title = it }, t("العنوان", "Titre", "Title"))
                Spacer(Modifier.height(6.dp))
                AField(price, { price = it }, t("السعر (دج)", "Prix (DA)", "Price (DZD)"), numeric = true)
                Spacer(Modifier.height(6.dp))
                AField(body, { body = it }, t("المحتوى الكامل", "Contenu complet", "Full content"), singleLine = false, minLines = 5)
                Dim(t("ستحصل على ${p * 80 / 100} دج (80%) والمنصة ${p * 20 / 100} دج (20%)", "Vous recevez ${p * 80 / 100} DA (80%)", "You receive ${p * 80 / 100} DZD (80%), platform ${p * 20 / 100} DZD (20%)"), Modifier.padding(top = 6.dp))
                AuroraButton(t("نشر", "Publier", "Publish"), {
                    if (title.isBlank() || body.isBlank() || p <= 0) toast(ctx, msgMissing) else {
                        val author = if (role == AppRole.SUPERVISOR) d.supervisorName.ifBlank { role.ar } else d.studentName.ifBlank { role.ar }
                        state.update { copy(userMarket = userMarket + MarketItem(Util.uid("mk"), title.trim(), author, p, body.trim(), true)) }
                        title = ""; body = ""
                        toast(ctx, msgPub)
                    }
                }, Modifier.fillMaxWidth().padding(top = 10.dp), Icons.Rounded.Upload)
            }
        } else {
            RoleNote(t("النشر في السوق متاح للطالب والأستاذ المشرف. دورك الحالي: شراء فقط.", "Publication réservée aux étudiants/encadreurs.", "Publishing is for students and supervisors. Your role can only buy."))
        }
    }
}

// ═════════════════════════════════════════════════════════════
//  6) ROADMAP + scholarship calculator
// ═════════════════════════════════════════════════════════════

@Composable
fun RoadmapScreen(state: AppState) {
    val d = state.data
    val c = LocalAurora.current
    val lang = LocalLang.current
    val steps = UdlDataset.roadmap
    var openStep by remember { mutableIntStateOf(-1) }
    var repeated by remember { mutableIntStateOf(0) }
    val communes = UdlDataset.communes
    val selCommune = communes.indexOfFirst { it.nameAr == d.commune }

    ScreenColumn {
        ScreenHeader(
            t("مسار الطالب الجديد", "Parcours du nouvel étudiant", "New student roadmap"),
            t("قائمة تفقدية • أهلية الإيواء والنقل والمنحة", "Check-list • éligibilité hébergement, transport, bourse", "Checklist • housing, transport & scholarship eligibility"),
            "🗺️"
        )
        GlassCard {
            Txt(t("التقدم: ", "Progression: ", "Progress: ") + d.roadmapDone.size + " / " + steps.size, size = 15.sp, weight = FontWeight.Bold)
            ProgressBar(d.roadmapDone.size / steps.size.toFloat(), Modifier.padding(top = 8.dp))
        }
        steps.forEachIndexed { i, s ->
            val done = i in d.roadmapDone
            GlassCard(padding = 14.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (done) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked, null,
                        tint = if (done) c.good else c.textDim,
                        modifier = Modifier.size(28.dp).clickable { state.update { copy(roadmapDone = if (done) roadmapDone - i else roadmapDone + i) } }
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

        GlassCard {
            Txt(t("🧮 حاسبة الأهلية (15 بلدية)", "🧮 Calculateur d'éligibilité (15 communes)", "🧮 Eligibility calculator (15 municipalities)"), size = 16.sp, weight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            ChipRow(
                communes.map { (if (lang == AppLang.AR) it.nameAr else it.nameFr) + " • " + it.km },
                selCommune, { i -> state.update { copy(commune = communes[i].nameAr) } }
            )
            Spacer(Modifier.height(8.dp))
            ChipRow(listOf(t("ذكر", "Garçon", "Male"), t("أنثى", "Fille", "Female")), if (d.female) 1 else 0, { i -> state.update { copy(female = i == 1) } })
            Spacer(Modifier.height(8.dp))
            Dim(t("سنوات الإعادة", "Redoublements", "Repeated years"))
            ChipRow(listOf("0", "1", "2+"), repeated, { repeated = it })
        }

        val cm = communes.getOrNull(selCommune)
        if (cm == null) {
            Dim(t("اختر بلديتك لعرض النتيجة.", "Choisissez votre commune.", "Pick your municipality to see results."))
        } else {
            val e = EligibilityEngine.compute(cm, d.female, repeated)
            GlassCard {
                Txt((if (lang == AppLang.AR) cm.nameAr else cm.nameFr) + " — " + cm.km + " km", size = 16.sp, weight = FontWeight.Bold)
                Spacer(Modifier.height(8.dp))
                EligRow(
                    t("الإيواء الجامعي (≥ ${e.housingThreshold} كم)", "Hébergement (≥ ${e.housingThreshold} km)", "Housing (≥ ${e.housingThreshold} km)"),
                    e.housing
                )
                EligRow(t("النقل الجامعي (≥ 5 كم)", "Transport (≥ 5 km)", "University transport (≥ 5 km)"), e.transport)
                EligRow(t("المنحة الجامعية", "Bourse universitaire", "University scholarship"), e.scholarship)
                if (e.scholarship) {
                    Txt(
                        t("💰 $MONTHLY_SCHOLARSHIP_DA دج / شهر • ${MONTHLY_SCHOLARSHIP_DA * 10} دج لسنة من 10 أشهر",
                            "💰 $MONTHLY_SCHOLARSHIP_DA DA / mois • ${MONTHLY_SCHOLARSHIP_DA * 10} DA / 10 mois",
                            "💰 $MONTHLY_SCHOLARSHIP_DA DZD / month • ${MONTHLY_SCHOLARSHIP_DA * 10} DZD over 10 months"),
                        Modifier.padding(top = 8.dp), 15.sp, FontWeight.Bold, color = c.gold
                    )
                }
            }
        }
    }
}

@Composable
private fun EligRow(label: String, ok: Boolean) {
    val c = LocalAurora.current
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        Txt(label, Modifier.weight(1f), 13.sp)
        Pill(if (ok) t("مؤهل ✅", "Éligible ✅", "Eligible ✅") else t("غير مؤهل ❌", "Non éligible ❌", "Not eligible ❌"), if (ok) c.good else c.bad)
    }
}

// ═════════════════════════════════════════════════════════════
//  7) LOGISTICS (facilities, apartments, cars, carpooling)
// ═════════════════════════════════════════════════════════════

private fun openMaps(ctx: Context, f: Facility, failMsg: String) {
    val label = Uri.encode(f.nameFr)
    val geo = Intent(Intent.ACTION_VIEW, Uri.parse("geo:${f.lat},${f.lng}?q=${f.lat},${f.lng}($label)"))
    geo.setPackage("com.google.android.apps.maps")
    try {
        ctx.startActivity(geo)
    } catch (e: Exception) {
        try {
            ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://www.google.com/maps/search/?api=1&query=${f.lat},${f.lng}")))
        } catch (e2: Exception) {
            toast(ctx, failMsg)
        }
    }
}

@Composable
fun LogisticsScreen(state: AppState) {
    val d = state.data
    val ctx = LocalContext.current
    val c = LocalAurora.current
    val lang = LocalLang.current
    var tab by remember { mutableIntStateOf(0) }
    val tabs = listOf(
        t("المرافق (28)", "Services (28)", "Facilities (28)"),
        t("كراء الشقق", "Colocation SBA", "Apartments"),
        t("كراء السيارات", "Location voitures", "Car rental"),
        t("التنقل التشاركي", "Covoiturage SBA", "Carpooling")
    )
    ScreenColumn {
        ScreenHeader(
            t("المنظومة اللوجستية", "Logistique & mobilité", "Logistics & mobility"),
            t("28 مرفقاً • سكن • سيارات • تنقل تشاركي", "28 services • logement • voitures • covoiturage", "28 facilities • housing • cars • carpooling"),
            "📍"
        )
        ChipRow(tabs, tab, { tab = it })
        when (tab) {
            0 -> {
                var query by remember { mutableStateOf("") }
                var cat by remember { mutableIntStateOf(0) }
                val cats = listOf(null, FacilityCategory.FACULTY, FacilityCategory.RESIDENCE, FacilityCategory.VITAL)
                val failMsg = t("تعذر فتح الخرائط", "Impossible d'ouvrir Maps", "Could not open Maps")
                GlassCard(padding = 12.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Search, null, tint = c.textDim)
                        Spacer(Modifier.width(8.dp))
                        Box(Modifier.weight(1f)) { AField(query, { query = it }, t("ابحث: كلية، إقامة، مكتبة...", "Rechercher...", "Search faculties, residences...")) }
                    }
                    Spacer(Modifier.height(8.dp))
                    ChipRow(
                        listOf(t("الكل", "Tous", "All"), t("الكليات", "Facultés", "Faculties"), t("الإقامات", "Résidences", "Residences"), t("مرافق حيوية", "Services", "Services")),
                        cat, { cat = it }
                    )
                }
                val q = query.trim().lowercase()
                val list = UdlDataset.facilities.filter { f ->
                    (cats[cat] == null || f.category == cats[cat]) &&
                        (q.isEmpty() || f.nameAr.contains(q) || f.nameFr.lowercase().contains(q) || f.place.contains(q) || f.tram.contains(q))
                }
                Dim(list.size.toString() + t(" نتيجة", " résultats", " results"))
                list.forEach { f ->
                    GlassCard(padding = 14.dp) {
                        Txt(if (lang == AppLang.AR) f.nameAr else f.nameFr, size = 14.sp, weight = FontWeight.Bold)
                        Dim("📍 " + f.place, Modifier.padding(top = 2.dp))
                        Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Pill("🚋 " + f.tram, c.indigo)
                            Pill(
                                when (f.category) { FacilityCategory.FACULTY -> t("كلية", "Faculté", "Faculty"); FacilityCategory.RESIDENCE -> t("إقامة", "Résidence", "Residence"); FacilityCategory.VITAL -> t("مرفق", "Service", "Service") },
                                c.coral
                            )
                        }
                        Dim("GPS: " + f.lat + ", " + f.lng, Modifier.padding(top = 4.dp), 10.sp)
                        AuroraButton(t("افتح في Google Maps", "Ouvrir dans Google Maps", "Open in Google Maps"), { openMaps(ctx, f, failMsg) },
                            Modifier.fillMaxWidth().padding(top = 8.dp), Icons.Rounded.Map)
                    }
                }
            }
            1 -> ListingsTab(state, "apt")
            2 -> ListingsTab(state, "car")
            else -> ListingsTab(state, "ride")
        }
    }
}

@Composable
private fun ListingsTab(state: AppState, kind: String) {
    val d = state.data
    val ctx = LocalContext.current
    val c = LocalAurora.current
    val lang = LocalLang.current
    val mine = d.listings.filter { it.kind == kind }
    var title by remember(kind) { mutableStateOf("") }
    var place by remember(kind) { mutableStateOf("") }
    var price by remember(kind) { mutableStateOf("") }
    var seats by remember(kind) { mutableStateOf("1") }
    var contact by remember(kind) { mutableStateOf("") }

    val titleHint = when (kind) {
        "apt" -> t("عنوان الإعلان (مثال: غرفة بجوار الترامواي)", "Titre (ex: chambre près du tram)", "Title (e.g. room near the tram)")
        "car" -> t("نوع السيارة", "Modèle de voiture", "Car model")
        else -> t("الوجهة (مثال: سفيزف ⇄ الجامعة)", "Trajet (ex: Sfisef ⇄ Université)", "Route (e.g. Sfisef ⇄ University)")
    }
    val priceHint = when (kind) {
        "apt" -> t("الإيجار الشهري (دج)", "Loyer mensuel (DA)", "Monthly rent (DZD)")
        "car" -> t("السعر لليوم (دج)", "Prix / jour (DA)", "Price / day (DZD)")
        else -> t("سعر المقعد (دج)", "Prix / place (DA)", "Price / seat (DZD)")
    }
    val seatsHint = when (kind) {
        "apt" -> t("عدد الأماكن الشاغرة", "Places disponibles", "Available places")
        "car" -> t("عدد السيارات", "Nombre de voitures", "Cars available")
        else -> t("المقاعد المتاحة", "Places libres", "Free seats")
    }
    val msgMissing = t("أكمل العنوان والمكان ووسيلة الاتصال", "Complétez les champs", "Fill title, place and contact")
    val msgOk = t("تم نشر الإعلان ✅", "Annonce publiée ✅", "Listing published ✅")
    val msgBooked = t("تم الحجز ✅ — تواصل مع صاحب الإعلان", "Réservé ✅", "Booked ✅ — contact the owner")
    val msgFull = t("لا توجد أماكن متاحة", "Complet", "No availability")

    GlassCard {
        Txt(
            when (kind) {
                "apt" -> t("🏠 نشر إعلان كراء / Colocation", "🏠 Publier une annonce", "🏠 Post a rental / colocation")
                "car" -> t("🚗 نشر سيارة للكراء", "🚗 Proposer une voiture", "🚗 List a car for rent")
                else -> t("🚘 نشر رحلة تشاركية (Carpooling SBA)", "🚘 Proposer un trajet", "🚘 Offer a carpool ride")
            }, size = 16.sp, weight = FontWeight.Bold
        )
        Spacer(Modifier.height(8.dp))
        AField(title, { title = it }, titleHint)
        Spacer(Modifier.height(6.dp))
        AField(place, { place = it }, t("المكان / البلدية", "Lieu / commune", "Place / municipality"))
        if (kind == "ride") {
            Spacer(Modifier.height(6.dp))
            ChipRow(UdlDataset.communes.map { if (lang == AppLang.AR) it.nameAr else it.nameFr }, -1, { i -> place = UdlDataset.communes[i].nameAr })
        }
        Spacer(Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.weight(1f)) { AField(price, { price = it }, priceHint, numeric = true) }
            Box(Modifier.weight(1f)) { AField(seats, { seats = it }, seatsHint, numeric = true) }
        }
        Spacer(Modifier.height(6.dp))
        AField(contact, { contact = it }, t("الهاتف / وسيلة الاتصال", "Téléphone / contact", "Phone / contact"))
        AuroraButton(t("نشر الإعلان", "Publier", "Publish"), {
            if (title.isBlank() || place.isBlank() || contact.isBlank()) toast(ctx, msgMissing) else {
                val l = Listing(Util.uid("ls"), kind, title.trim(), place.trim(), toD2(price).toInt(), toD2(seats).toInt().coerceAtLeast(1), contact.trim())
                state.update { copy(listings = listings + l) }
                title = ""; place = ""; price = ""; seats = "1"; contact = ""
                toast(ctx, msgOk)
            }
        }, Modifier.fillMaxWidth().padding(top = 10.dp), Icons.Rounded.Add)
    }

    if (mine.isEmpty()) Dim(t("لا توجد إعلانات بعد — كن أول من ينشر.", "Aucune annonce.", "No listings yet — be the first to post."))
    mine.forEach { l ->
        val booked = l.id in d.bookedIds
        GlassCard(padding = 14.dp) {
            Txt(l.title, size = 15.sp, weight = FontWeight.Bold)
            Dim("📍 " + l.place, Modifier.padding(top = 2.dp))
            Row(Modifier.padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Pill(l.price.toString() + " " + t("دج", "DA", "DZD"), c.gold)
                Pill(l.seats.toString() + " " + t("متاح", "dispo", "left"), if (l.seats > 0) c.good else c.bad)
            }
            Dim("☎ " + l.contact, Modifier.padding(top = 4.dp))
            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AuroraButton(
                    if (booked) t("تم الحجز", "Réservé", "Booked") else t("احجز", "Réserver", "Book"),
                    {
                        if (booked) return@AuroraButton
                        if (l.seats <= 0) toast(ctx, msgFull) else {
                            state.update {
                                copy(
                                    listings = listings.map { if (it.id == l.id) it.copy(seats = it.seats - 1) else it },
                                    bookedIds = bookedIds + l.id
                                )
                            }
                            toast(ctx, msgBooked)
                        }
                    },
                    Modifier.weight(1f), enabled = !booked
                )
                AuroraButton(t("نسخ الاتصال", "Copier", "Copy contact"), { copyToClipboard(ctx, l.contact); toast(ctx, "✓") }, Modifier.weight(1f), filled = false)
                AuroraButton("", {
                    state.update { copy(listings = listings.filter { it.id != l.id }, bookedIds = bookedIds - l.id) }
                }, Modifier.width(52.dp), Icons.Rounded.Delete, filled = false)
            }
        }
    }
}

// ═════════════════════════════════════════════════════════════
//  8) PITCH 1275 + AI ADVISOR
// ═════════════════════════════════════════════════════════════

@Composable
fun Pitch1275Screen(state: AppState) {
    val d = state.data
    val ctx = LocalContext.current
    val c = LocalAurora.current
    val role = LocalRole.current
    val canEdit = role == AppRole.COMMITTEE || role == AppRole.STUDENT
    val years = listOf(t("السنة 1", "Année 1", "Year 1"), t("السنة 2", "Année 2", "Year 2"), t("السنة 3", "Année 3", "Year 3"), t("السنة 4", "Année 4", "Year 4"))

    fun bmcText(k: String, def: String) = d.bmc[k] ?: def

    ScreenColumn {
        ScreenHeader(
            t("ملف القرار الوزاري 1275", "Dossier décision 1275", "Decision 1275 file"),
            t("نموذج العمل التجاري + تحليلات حية أمام لجنة الحاضنة", "Business Model Canvas + analyses pour le comité", "Business Model Canvas + live analytics for the committee"),
            "⚖️"
        )
        GlassCard {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Pill(t("شهادة مؤسسة ناشئة", "Label start-up", "Start-up label"), c.gold)
                Pill("Incubator 1275", c.indigo)
            }
            Txt(t("رفيق الطالب SBA", "Rafiq Étudiant SBA", "Rafiq Student SBA"), Modifier.padding(top = 8.dp), 22.sp, FontWeight.ExtraBold)
            Dim(t("منصة أندرويد تعمل دون إنترنت تجمع الدراسة والتربص والمنحة والسكن والنقل لطلبة جامعة جيلالي ليابس.", "Application hors-ligne regroupant études, stages, bourse, logement et transport.", "Offline Android platform combining studies, internships, scholarship, housing and transport for UDL students."), Modifier.padding(top = 4.dp))
        }
        if (!canEdit) RoleNote(t("وضع القراءة: التعديل متاح للطالب ولجنة القرار 1275.", "Lecture seule.", "Read-only: editing is for students and the 1275 committee."))

        SectionTitle("Business Model Canvas")
        UdlDataset.bmcBlocks.forEach { (key, def) ->
            GlassCard(padding = 12.dp) {
                Txt(key, size = 14.sp, weight = FontWeight.Bold, color = c.coral)
                if (canEdit) {
                    Spacer(Modifier.height(4.dp))
                    AField(bmcText(key, def), { v -> state.update { copy(bmc = bmc + (key to v)) } }, key, singleLine = false, minLines = 2)
                } else Txt(bmcText(key, def), Modifier.padding(top = 4.dp), 13.sp)
            }
        }

        SectionTitle(t("📈 التحليلات الحية", "📈 Analyses en direct", "📈 Live analytics"))
        GlassCard {
            Txt(t("نمو المستخدمين المتوقع", "Croissance prévue des utilisateurs", "Projected user growth"), size = 14.sp, weight = FontWeight.Bold)
            BarChart(years, d.growth, Modifier.fillMaxWidth().height(200.dp).padding(top = 8.dp))
            if (canEdit) {
                Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    d.growth.forEachIndexed { i, v ->
                        var txt by remember(i) { mutableStateOf(Util.fmt(v)) }
                        Box(Modifier.weight(1f)) {
                            AField(txt, { s ->
                                txt = s
                                state.update { copy(growth = growth.mapIndexed { j, g -> if (j == i) toD2(s) else g }) }
                            }, "Y" + (i + 1), numeric = true)
                        }
                    }
                }
            }
        }
        GlassCard {
            Txt(t("توزيع الإيرادات 80/20", "Répartition des revenus 80/20", "Revenue split 80/20"), size = 14.sp, weight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            PieChart(listOf(t("المؤلفون 80%", "Auteurs 80%", "Authors 80%"), t("المنصة 20%", "Plateforme 20%", "Platform 20%")), listOf(80.0, 20.0))
        }
        GlassCard {
            Txt(t("مؤشرات المنصة", "Indicateurs de la plateforme", "Platform indicators"), size = 14.sp, weight = FontWeight.Bold)
            val offersCount = UdlDataset.offers.size + d.userOffers.size
            BarChart(
                listOf(t("مرافق", "Serv.", "Facil."), t("عروض", "Offres", "Offers"), t("مقاييس", "Modules", "Modules"), t("ملخصات", "Résumés", "Items"), t("إعلانات", "Annonces", "Ads")),
                listOf(28.0, offersCount.toDouble(), d.modules.size.toDouble(), (UdlDataset.seedMarket.size + d.userMarket.size).toDouble(), d.listings.size.toDouble()),
                Modifier.fillMaxWidth().height(190.dp).padding(top = 8.dp)
            )
            Dim(t("معدل LMD الحالي: ", "Moyenne LMD: ", "Current LMD average: ") + Util.fmt2(LmdEngine.annualAverage(d.modules)) + "/20", Modifier.padding(top = 6.dp))
        }

        AuroraButton(t("طباعة / حفظ الملف PDF", "Imprimer / PDF", "Print / save PDF"), {
            val rows = UdlDataset.bmcBlocks.joinToString("") { (k, def) ->
                "<tr><td style=\"width:30%;font-weight:bold;background:#eee\">" + Util.esc(k) + "</td><td>" + Util.esc(bmcText(k, def)) + "</td></tr>"
            }
            val html = "<!DOCTYPE html><html lang=\"ar\" dir=\"rtl\"><head><meta charset=\"UTF-8\"><style>" +
                "@page{size:A4 portrait;margin:15mm}body{font-family:'Noto Naskh Arabic','Noto Sans Arabic',sans-serif;font-size:13pt;line-height:1.8}" +
                "table{width:100%;border-collapse:collapse}td{border:1px solid #444;padding:8px}h1{text-align:center}</style></head><body>" +
                "<h1>ملف القرار الوزاري 1275 — رفيق الطالب SBA</h1><p style=\"text-align:center\">جامعة جيلالي ليابس - سيدي بلعباس • " + Util.today() + "</p>" +
                "<table>" + rows + "</table><p>نمو المستخدمين المتوقع: " + d.growth.joinToString(" ← ") { Util.fmt(it) } + "</p></body></html>"
            printHtml(ctx, html, "Dossier_1275")
        }, Modifier.fillMaxWidth(), Icons.Rounded.Print)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiAdvisorSheet(state: AppState, onDismiss: () -> Unit) {
    val c = LocalAurora.current
    val lang = LocalLang.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val messages = remember { mutableStateListOf<Pair<Boolean, String>>() }
    var input by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val greeting = t(
        "مرحباً! أنا مرشدك الجامعي الذكي 🤖 أقرأ بياناتك المحفوظة وأجيبك دون إنترنت عن: المعدل، المنحة، الإيواء، الترامواي، التربصات، والقرار 1275.",
        "Bonjour ! Je suis votre conseiller universitaire 🤖 Je lis vos données locales et réponds hors-ligne.",
        "Hello! I'm your smart university advisor 🤖 I read your saved data and answer offline."
    )
    val suggestions = listOf(
        t("ما معدلي؟", "Ma moyenne ?", "My average?"),
        t("ما شروط المنحة؟", "Conditions de la bourse ?", "Scholarship terms?"),
        t("هل أستحق الإيواء؟", "Hébergement ?", "Housing eligibility?"),
        t("مسار الترامواي", "Ligne du tramway", "Tram line"),
        t("ما هو القرار 1275؟", "C'est quoi l'arrêté 1275 ?", "What is decision 1275?"),
        t("أين المكتبة المركزية؟", "Où est la bibliothèque ?", "Where is the library?")
    )

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    fun send(text: String) {
        if (text.isBlank()) return
        messages.add(Pair(true, text.trim()))
        messages.add(Pair(false, Advisor.reply(text, state.data)))
        input = ""
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = if (c.dark) androidx.compose.ui.graphics.Color(0xFF0F172A) else c.card
    ) {
        Column(Modifier.fillMaxWidth().height(560.dp).navigationBarsPadding().imePadding().padding(horizontal = 16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Txt("🤖", size = 26.sp)
                Spacer(Modifier.width(8.dp))
                Column {
                    Txt(t("المرشد الجامعي الذكي", "Conseiller intelligent", "Smart university advisor"), size = 17.sp, weight = FontWeight.ExtraBold)
                    Dim(t("يعمل دون إنترنت • يقرأ بياناتك", "Hors-ligne • lit vos données", "Offline • reads your data"), size = 11.sp)
                }
            }
            Spacer(Modifier.height(8.dp))
            LazyColumn(Modifier.weight(1f).fillMaxWidth(), state = listState, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    Bubble(false, greeting)
                }
                itemsIndexed(messages) { _, m -> Bubble(m.first, m.second) }
            }
            Spacer(Modifier.height(6.dp))
            ChipRow(suggestions, -1, { i -> send(suggestions[i]) })
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f)) { AField(input, { input = it }, t("اكتب سؤالك...", "Votre question...", "Type your question...")) }
                IconBtn(Icons.Rounded.Send, { send(input) }, c.coral, 46)
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun Bubble(fromUser: Boolean, text: String) {
    val c = LocalAurora.current
    Row(Modifier.fillMaxWidth(), horizontalArrangement = if (fromUser) Arrangement.End else Arrangement.Start) {
        Box(
            Modifier.fillMaxWidth(0.86f).clip(RoundedCornerShape(18.dp))
                .background(if (fromUser) c.coral.copy(alpha = 0.9f) else c.border.copy(alpha = 0.45f))
                .padding(12.dp)
        ) {
            Txt(text, size = 13.sp, color = if (fromUser) androidx.compose.ui.graphics.Color.White else c.text)
        }
    }
}
