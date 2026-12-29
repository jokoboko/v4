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
import androidx.compose.material.icons.rounded.AutoAwesome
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
import androidx.compose.runtime.rememberCoroutineScope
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
import android.widget.Toast
import com.udl.rafiqstudent.data.AppData
import com.udl.rafiqstudent.data.AppState
import com.udl.rafiqstudent.data.BusReport
import com.udl.rafiqstudent.data.EscrowOrder
import com.udl.rafiqstudent.data.GearListing
import com.udl.rafiqstudent.data.MicroGig
import com.udl.rafiqstudent.data.Facility
import com.udl.rafiqstudent.data.FacilityCategory
import com.udl.rafiqstudent.data.Listing
import com.udl.rafiqstudent.data.MarketItem
import com.udl.rafiqstudent.data.UdlDataset
import com.udl.rafiqstudent.ui.screens.Dest
import com.udl.rafiqstudent.domain.Advisor
import com.udl.rafiqstudent.domain.EligibilityEngine
import com.udl.rafiqstudent.domain.LmdEngine
import com.udl.rafiqstudent.domain.MONTHLY_SCHOLARSHIP_DA
import com.udl.rafiqstudent.domain.Util
import com.udl.rafiqstudent.domain.GeminiClient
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
import com.udl.rafiqstudent.ui.theme.specularTopEdge
import com.udl.rafiqstudent.ui.theme.AiErrorBanner
import com.udl.rafiqstudent.ui.theme.AiLoadingRow
import com.udl.rafiqstudent.ui.theme.SectionTitle
import com.udl.rafiqstudent.ui.theme.Txt
import com.udl.rafiqstudent.ui.theme.copyToClipboard
import com.udl.rafiqstudent.ui.theme.t
import com.udl.rafiqstudent.ui.theme.toast
import kotlinx.coroutines.launch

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
    val msgGigMissing = t("أكمل العنوان والسعر", "Complétez les champs", "Fill title and price")
    val msgGigPublished = t("تم النشر ✅", "Publié ✅", "Published ✅")
    val msgInsufficient = t("الرصيد غير كافٍ", "Solde insuffisant", "Insufficient balance")
    val msgBookedEscrow = t("🔒 تم الحجز عبر الأمين", "🔒 Réservé en escrow", "🔒 Booked via escrow")
    val msgReleased = t("✅ تم إطلاق الدفع", "✅ Versement libéré", "✅ Payment released")
    val msgEnterItem = t("أدخل العنصر", "Décrivez", "Enter the item")
    val marketScope = rememberCoroutineScope()
    var marketAiBusy by remember { mutableStateOf(false) }
    var marketAiError by remember { mutableStateOf<String?>(null) }
    val msgMissingKey = t(
        "مفتاح Gemini مفقود — أضفه من أيقونة السحابة أعلى الشاشة",
        "Clé Gemini manquante — ajoutez-la via l'icône nuage en haut",
        "Missing Gemini key — add it via the cloud icon at the top"
    )
    val msgNeedsOnline = t("الصياغة الذكية تتطلب وضع أونلاين", "La rédaction IA nécessite le mode en ligne", "Smart writing requires Online mode")
    val msgMarketWorking = t("جارٍ الصياغة الذكية عبر Gemini…", "Rédaction IA via Gemini…", "Smart writing via Gemini…")
    val msgMarketFormat = t("تعذّر قراءة رد Gemini — حاول مجدداً", "Réponse Gemini illisible — réessayez", "Could not read Gemini's reply — try again")

    fun buy(item: MarketItem) {
        if (item.mine && role == AppRole.STUDENT) { toast(ctx, msgOwn); return }
        if (d.wallet < item.price) { toast(ctx, msgFunds); return }
        val authorShare = if (item.mine) item.price * 80 / 100 else 0
        val platformShare = item.price * 20 / 100
        state.update { copy(wallet = wallet - item.price, purchased = purchased + item.id, earnings = earnings + authorShare, platformRevenueDZD = platformRevenueDZD + platformShare) }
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
                    Spacer(Modifier.height(4.dp))
                    Dim(t("أرباح المنصة (20%)", "Gains plateforme (20%)", "Platform revenue (20%)"))
                    Txt("${d.platformRevenueDZD} " + t("دج", "DA", "DZD"), size = 14.sp, weight = FontWeight.Bold, color = c.indigo)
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

        if (marketAiBusy) AiLoadingRow(msgMarketWorking, Modifier.padding(vertical = 4.dp))
        marketAiError?.let { AiErrorBanner(it, Modifier.padding(vertical = 4.dp)) }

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
                AuroraButton(t("صياغة ذكية بالـ AI", "Rédaction IA", "Smart AI wording"), {
                    if (!state.isOnlineMode) {
                        marketAiError = msgNeedsOnline
                    } else if (state.userGeminiApiKey.isBlank()) {
                        marketAiError = msgMissingKey
                    } else {
                        marketAiBusy = true; marketAiError = null
                        marketScope.launch {
                            val reply = GeminiClient.suggestListingOutcome(state.userGeminiApiKey, "a study summary sold as a document", title, body, price)
                            marketAiBusy = false
                            val sugg = reply.value
                            if (sugg == null) {
                                marketAiError = reply.error ?: msgMarketFormat
                            } else {
                                if (sugg.title.isNotBlank()) title = sugg.title
                                if (sugg.description.isNotBlank()) body = sugg.description
                                if (sugg.priceDzd > 0) price = sugg.priceDzd.toString()
                            }
                        }
                    }
                }, Modifier.fillMaxWidth(), Icons.Rounded.AutoAwesome, filled = false, enabled = !marketAiBusy)
                Spacer(Modifier.height(8.dp))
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


        // ── Micro-gigs + escrow (Branch 7) ──
        SectionTitle(t("سوق الخدمات المصغرة — escrow", "Micro-gigs — escrow", "Micro-gigs — escrow"))
        val currentAuthor = if (role == AppRole.SUPERVISOR) d.supervisorName.ifBlank { role.ar } else d.studentName.ifBlank { role.ar }
        var gigTitle by remember { mutableStateOf("") }
        var gigCatIdx by remember { mutableIntStateOf(0) }
        var gigPrice by remember { mutableStateOf("500") }
        val gigCats = listOf(
            t("تصميم العروض", "Design", "Slide design"),
            t("تحويل المحاضرات", "Transcription", "Lecture transcription"),
            t("تحليل SPSS", "SPSS", "SPSS analysis"),
            t("برمجة", "Coding", "Programming")
        )
        if (role == AppRole.STUDENT || role == AppRole.SUPERVISOR) {
            GlassCard(padding = 12.dp) {
                Txt(t("نشر خدمة مصغرة", "Publier une micro-service", "Publish a micro-gig"), size = 15.sp, weight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                AField(gigTitle, { gigTitle = it }, t("عنوان الخدمة", "Titre de la service", "Gig title"))
                Spacer(Modifier.height(6.dp))
                ChipRow(gigCats, gigCatIdx, { gigCatIdx = it })
                Spacer(Modifier.height(6.dp))
                AuroraButton(t("صياغة ذكية بالـ AI", "Rédaction IA", "Smart AI wording"), {
                    if (!state.isOnlineMode) {
                        marketAiError = msgNeedsOnline
                    } else if (state.userGeminiApiKey.isBlank()) {
                        marketAiError = msgMissingKey
                    } else {
                        marketAiBusy = true; marketAiError = null
                        marketScope.launch {
                            val reply = GeminiClient.suggestListingOutcome(state.userGeminiApiKey, "a student micro-gig service (category: " + gigCats[gigCatIdx] + ")", gigTitle, "", gigPrice)
                            marketAiBusy = false
                            val sugg = reply.value
                            if (sugg == null) {
                                marketAiError = reply.error ?: msgMarketFormat
                            } else {
                                if (sugg.title.isNotBlank()) gigTitle = sugg.title
                                if (sugg.priceDzd > 0) gigPrice = sugg.priceDzd.toString()
                            }
                        }
                    }
                }, Modifier.fillMaxWidth(), Icons.Rounded.AutoAwesome, filled = false, enabled = !marketAiBusy)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Box(Modifier.weight(1f)) { AField(gigPrice, { gigPrice = it }, t("السعر دج", "Prix", "Price"), numeric = true) }
                    AuroraButton(t("نشر", "Publier", "Publish"), {
                        val p = toD2(gigPrice).toInt()
                        if (gigTitle.isBlank() || p <= 0) Toast.makeText(ctx, msgGigMissing, Toast.LENGTH_SHORT).show() else {
                            state.update { copy(microGigs = microGigs + MicroGig(Util.uid("gig"), gigTitle.trim(), gigCats[gigCatIdx], p, currentAuthor)) }
                            gigTitle = ""
                            Toast.makeText(ctx, msgGigPublished, Toast.LENGTH_SHORT).show()
                        }
                    }, Modifier.weight(1f), filled = true)
                }
            }
        }
        if (d.microGigs.isEmpty()) {
            Dim(t("لا توجد خدمات بعد — انشر خدمتك أو استعرض خدمات الزملاء من المكتبة.", "Aucun service.", "No services yet — publish your gig."), size = 12.sp)
        }
        d.microGigs.forEach { gig ->
            val mine = gig.author == currentAuthor
            GlassCard(padding = 12.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Txt(gig.title, size = 14.sp, weight = FontWeight.Bold)
                        Dim("${gig.author} • ${gig.category}", size = 11.sp)
                    }
                    Pill("${gig.price} " + t("دج", "DA", "DZD"), c.gold)
                }
                Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (!mine) {
                        AuroraButton(t("حجز + دفع (escrow)", "Réserver (escrow)", "Book + pay (escrow)"), {
                            if (d.wallet < gig.price) {
                                Toast.makeText(ctx, msgInsufficient, Toast.LENGTH_SHORT).show()
                            } else {
                                state.update { copy(
                                    wallet = wallet - gig.price,
                                    escrowOrders = escrowOrders + EscrowOrder(Util.uid("ord"), gig.title, gig.category, gig.price, currentAuthor, gig.author, "held", Util.today())
                                ) }
                                Toast.makeText(ctx, msgBookedEscrow, Toast.LENGTH_SHORT).show()
                            }
                        }, Modifier.weight(1f))
                    }
                    if (mine) {
                        AuroraButton(t("حذف", "Supprimer", "Delete"), {
                            state.update { copy(microGigs = microGigs.filter { it.id != gig.id }) }
                        }, Modifier.weight(1f), Icons.Rounded.Delete, filled = false)
                    }
                }
            }
        }

        // Escrow orders
        if (d.escrowOrders.isNotEmpty()) {
            SectionTitle(t("طلبات الأمين (escrow)", "Commandes en escrow", "Escrow orders"))
            d.escrowOrders.forEach { o ->
                val authorIsMe = o.author == currentAuthor
                GlassCard(padding = 12.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Txt(o.title, size = 14.sp, weight = FontWeight.Bold)
                            Dim("${o.buyer} ← ${o.author} • ${o.price} ${t("دج", "DA", "DZD")}", size = 11.sp)
                        }
                        Pill(if (o.status == "held") t("🔒 محتجز", "🔒 Escrow", "🔒 held") else t("✅ مُطلَق", "✅ Libéré", "✅ released"), if (o.status == "held") c.gold else c.good)
                    }
                    Spacer(Modifier.height(8.dp))
                    if (o.status == "held" && authorIsMe) {
                        AuroraButton(t("تأكيد الاستلام → إطلاق", "Confirmer → libérer", "Confirm receipt → release"), {
                            state.update { copy(
                                escrowOrders = escrowOrders.map { if (it.id == o.id) it.copy(status = "released") else it },
                                earnings = earnings + o.price * 80 / 100,
                                platformRevenueDZD = platformRevenueDZD + o.price * 20 / 100
                            ) }
                            Toast.makeText(ctx, msgReleased, Toast.LENGTH_SHORT).show()
                        }, Modifier.fillMaxWidth())
                    } else if (o.status == "released") {
                        Dim(t("المؤلف +${o.price * 80 / 100} • المنصة +${o.price * 20 / 100}", "Auteur +${o.price * 80 / 100} • Plateforme +${o.price * 20 / 100}", "Author +${o.price * 80 / 100} • Platform +${o.price * 20 / 100}"), size = 12.sp)
                    } else {
                        Dim(t("ينتظر المؤلف تأكيد استلام الخدمة.", "En attente de confirmation.", "Awaiting the author's confirmation."), size = 12.sp)
                    }
                }
            }
        }

        // ── Gear exchange (free / symbolic ads) ──
        SectionTitle(t("بورصة الأدوات والمراجع", "Bourse des outils", "Gear & references exchange"))
        val gearKinds = listOf(
            t("مئزر مختبر", "Tablier", "Lab apron"),
            t("آلة حاسبة", "Calculatrice", "Scientific calculator"),
            t("أدوات رسم", "Outils de dessin", "Drafting tools"),
            t("كتب", "Livres", "Printed books")
        )
        if (role == AppRole.STUDENT || role == AppRole.SUPERVISOR) {
            var gearKind by remember { mutableIntStateOf(0) }
            var gearItem by remember { mutableStateOf("") }
            var gearNote by remember { mutableStateOf("") }
            GlassCard(padding = 12.dp) {
                Txt(t("إعلان رمزي مجاني", "Annonce symbolique", "Free symbolic ad"), size = 14.sp, weight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                AField(gearItem, { gearItem = it }, t("العنصر", "Article", "Item"))
                Spacer(Modifier.height(6.dp))
                ChipRow(gearKinds, gearKind, { gearKind = it })
                Spacer(Modifier.height(6.dp))
                AField(gearNote, { gearNote = it }, t("ملاحظة (حالة/مكان)", "Note", "Note (condition/place)"))
                Spacer(Modifier.height(8.dp))
                AuroraButton(t("صياغة ذكية بالـ AI", "Rédaction IA", "Smart AI wording"), {
                    if (!state.isOnlineMode) {
                        marketAiError = msgNeedsOnline
                    } else if (state.userGeminiApiKey.isBlank()) {
                        marketAiError = msgMissingKey
                    } else {
                        marketAiBusy = true; marketAiError = null
                        marketScope.launch {
                            val reply = GeminiClient.suggestListingOutcome(state.userGeminiApiKey, "a free/symbolic university gear exchange ad (kind: " + gearKinds[gearKind] + ")", gearItem, gearNote, "")
                            marketAiBusy = false
                            val sugg = reply.value
                            if (sugg == null) {
                                marketAiError = reply.error ?: msgMarketFormat
                            } else {
                                if (sugg.title.isNotBlank()) gearItem = sugg.title
                                if (sugg.description.isNotBlank()) gearNote = sugg.description
                            }
                        }
                    }
                }, Modifier.fillMaxWidth(), Icons.Rounded.AutoAwesome, filled = false, enabled = !marketAiBusy)
                Spacer(Modifier.height(8.dp))
                AuroraButton(t("نشر الإعلان", "Publier", "Publish ad"), {
                    if (gearItem.isBlank()) Toast.makeText(ctx, msgEnterItem, Toast.LENGTH_SHORT).show() else {
                        state.update { copy(gearListings = gearListings + GearListing(Util.uid("gear"), gearItem.trim(), gearKinds[gearKind], d.faculty.ifBlank { "سكن الجامعة" }, gearNote.trim(), false)) }
                        gearItem = ""; gearNote = ""
                    }
                }, Modifier.fillMaxWidth(), Icons.Rounded.Upload)
            }
        }
        listOf(
            GearListing("g_1", "مئزر مختبر كيميائي", "مختبر", "قاعة الجامعة", "متاح للسحب", false),
            GearListing("g_2", "آلة حاسبة علمية", "أدوات", "الساحة الوسطى", "محتاجة للحسابات", false),
            GearListing("g_3", "دليل الرسم الهندسي", "أدوات", "المركز الهندسي", "كامل", false),
            GearListing("g_4", "كتب نظرية المالية", "مذكرات", "مكتبة الجامعة", "مجاناً للزملاء", false)
        ).forEach { g ->
            GlassCard(padding = 12.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Txt(g.item, size = 14.sp, weight = FontWeight.Bold)
                        Dim("${g.kind} • ${g.place}${if (g.note.isBlank()) "" else " • " + g.note}", size = 11.sp)
                    }
                    Pill(t("عيّنة", "Exemple", "Sample"), c.indigo)
                }
                Dim(t("يُعرض كدليل — انشر منشورك الخاص للإعلان الفعلي", "Affichage indicatif", "Illustrative sample — publish your own ad"), Modifier.padding(top = 6.dp), 11.sp)
            }
        }
        d.gearListings.forEach { g ->
            GlassCard(padding = 12.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Txt(g.item, size = 14.sp, weight = FontWeight.Bold)
                        Dim("${g.kind} • ${g.place}${if (g.note.isBlank()) "" else " • " + g.note}", size = 11.sp)
                    }
                    Pill(if (g.taken) t("مأخوذة", "Prendre", "Taken") else t("متاح", "Disponible", "Available"), if (g.taken) c.good else c.gold)
                }
                Spacer(Modifier.height(8.dp))
                if (!g.taken) {
                    AuroraButton(t("أخذ", "Prendre", "Take"), {
                        state.update { copy(gearListings = gearListings.map { if (it.id == g.id) it.copy(taken = true) else it }) }
                    }, Modifier.fillMaxWidth())
                }
            }
        }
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
        t("التنقل التشاركي", "Covoiturage SBA", "Carpooling"),
        t("🚌 تتبع الباصات", "Bus tracking", "🚌 Bus tracking"),
        t("✉️ المراسلات", "Lettres admin", "✉️ Admin letters")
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
            3 -> ListingsTab(state, "ride")
            4 -> BusTrackerTab(state)
            else -> AdminLettersTab(state)
        }
    }
}

// ── Community bus tracker (spec Branch 8) ──
private val BUS_STOPS = listOf(
    "سيدي لحسن" to "Sidi Lasen",
    "طلابة" to "Tlabhat",
    "تسالة" to "Tsalt",
    "الجامعة المركزية" to "Centre Universitaire"
)

@Composable
private fun BusTrackerTab(state: AppState) {
    val d = state.data
    val ctx = LocalContext.current
    val c = LocalAurora.current
    Txt(t("تتبع رحلات الجامعة — 4 مسارات", "Suivi des navettes", "Campus bus tracker"), size = 18.sp, weight = FontWeight.Bold)
    Dim(t("المسار • متاح / ازدحام شديد / تأخر — بث حي (تحديث تلقائي)", "Itinéraire • dispo / foule / retard", "Route • available / packed / delayed"), Modifier.padding(top = 4.dp, bottom = 8.dp), 12.sp)

    @Composable
    fun bus(id: String): Pair<String, String> {
        val r = d.busReports[id]
        return if (r != null) r.status to r.at else "متوفرة" to t("الآن", "Maintenant", "Now")
    }

    BUS_STOPS.forEachIndexed { i, (ar, fr) ->
        val id = (i + 1).toString()
        val (status, at) = bus(id)
        val statusColor = when (status) {
            "متوفرة" -> c.good
            "ازدحام شديد" -> c.bad
            "تأخر" -> c.gold
            else -> c.good
        }
        GlassCard(padding = 12.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Txt(ar + " — " + fr, size = 16.sp, weight = FontWeight.SemiBold)
                    Dim("🚌 Ligne « $ar »", size = 11.sp)
                }
                Pill(status, statusColor)
            }
            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                AuroraButton(t("متوفرة", "Dispo", "Available"), {
                    state.update { copy(busReports = busReports + (id to BusReport("متوفرة", Util.nowStamp()))) }
                }, Modifier.weight(1f), filled = false)
                AuroraButton(t("ازدحام شديد", "Foule", "Packed"), {
                    state.update { copy(busReports = busReports + (id to BusReport("ازدحام شديد", Util.nowStamp()))) }
                }, Modifier.weight(1f), filled = false)
                AuroraButton(t("تأخر", "Retard", "Delayed"), {
                    state.update { copy(busReports = busReports + (id to BusReport("تأخر", Util.nowStamp()))) }
                }, Modifier.weight(1f), filled = false)
            }
            Dim("🕐 $at", Modifier.padding(top = 6.dp), 11.sp)
        }
    }
    Dim(t("الإبلاغ جماعي ثقة-فقط — الرسائل محلية فقط", "Rapport collectif local", "Collective reports — local only"), size = 11.sp)
}

// ── Admin letters (spec Branch 8: طلب اعتماد / عطلة / تحويل) ──
@Composable
private fun AdminLettersTab(state: AppState) {
    val d = state.data
    val ctx = LocalContext.current
    val c = LocalAurora.current
    val lang = LocalLang.current
    Txt(t("مراسلات إدارية — AR / FR", "Lettres administratives", "Admin letters"), size = 18.sp, weight = FontWeight.Bold)
    Dim(t("نماذج رسمية لطباعة A4: دعوى طعن • عطلة • تحويل • بريد للأستاذ", "Modèles A4 : recours, congés, mutation", "Official A4 letters: appeal, leave, transfer"), Modifier.padding(top = 4.dp, bottom = 8.dp), 12.sp)

    var letterKind by remember { mutableIntStateOf(0) }
    var letterBody by remember { mutableStateOf("") }
    var letterTo by remember { mutableStateOf("") }
    var aiLetter by remember { mutableStateOf("") }
    var letterAiBusy by remember { mutableStateOf(false) }
    var letterAiError by remember { mutableStateOf<String?>(null) }
    val letterScope = rememberCoroutineScope()
    val msgMissingKey = t(
        "مفتاح Gemini مفقود — أضفه من أيقونة السحابة أعلى الشاشة",
        "Clé Gemini manquante — ajoutez-la via l'icône nuage en haut",
        "Missing Gemini key — add it via the cloud icon at the top"
    )
    val msgNeedsOnline = t("الصياغة الذكية تتطلب وضع أونلاين", "La rédaction IA nécessite le mode en ligne", "Smart writing requires Online mode")
    val msgLetterNeedsOnline = t("الصياغة الذكية تتطلب وضع أونلاين", "La rédaction IA nécessite le mode en ligne", "Smart drafting requires Online mode")
    val msgLetterCaseFirst = t("اكتب تفاصيل الحالة أولاً (الدرجات، التواريخ، السبب)", "Décrivez d'abord le cas (notes, dates, motif)", "Describe the case first (grades, dates, reason)")
    val msgLetterWorking = t("جارٍ صياغة الرسالة الرسمية عبر Gemini…", "Rédaction officielle via Gemini…", "Drafting the formal letter via Gemini…")
    val msgLetterFormat = t("تعذّر قراءة رد Gemini — حاول مجدداً", "Réponse Gemini illisible — réessayez", "Could not read Gemini's reply — try again")
    val kinds = listOf(
        t("طلب طعن", "Demande de recours", "Grade appeal"),
        t("طلب عطلة أكاديمية", "Demande de congé", "Academic leave"),
        t("طلب تحويل", "Demande de changement", "University transfer"),
        t("بريد للأستاذ المشرف", "Lettre au directeur pédagogique", "Email to the supervisor")
    )
    val msgWriteLetter = t("اكتب نص الرسالة", "Écrivez le texte", "Write the letter")
    GlassCard(padding = 12.dp) {
        ChipRow(kinds, letterKind, { letterKind = it })
        Spacer(Modifier.height(8.dp))
        AField(letterTo, { letterTo = it }, t("إلى: (الأستاذ/الإدارة)", "À : (superviseur / direction)", "To (supervisor / administration)"))
        Spacer(Modifier.height(6.dp))
        AField(letterBody, { letterBody = it }, t("تفاصيل الحالة: الدرجات، التواريخ، السبب…", "Détails du cas : notes, dates, motif…", "Case details: grades, dates, reason…"), singleLine = false, minLines = 6)
        Spacer(Modifier.height(8.dp))
        AuroraButton(t("صياغة رسمية ذكية عبر Gemini", "Rédaction officielle IA", "Smart formal draft via Gemini"), {
            if (!state.isOnlineMode) {
                letterAiError = msgLetterNeedsOnline
            } else if (letterBody.isBlank()) {
                letterAiError = msgLetterCaseFirst
            } else if (state.userGeminiApiKey.isBlank()) {
                letterAiError = msgMissingKey
            } else {
                letterAiBusy = true; letterAiError = null
                letterScope.launch {
                    val outLang = if (lang == AppLang.FR) "French" else "Arabic"
                    val prompt = "You are an Algerian university administrator drafting an official letter. " +
                        "Letter type: " + kinds[letterKind] + ". Addressed to: " + letterTo.ifBlank { "(the competent administration)" } + ". " +
                        "Student: " + d.studentName.ifBlank { "(student)" } + ", matricule " + d.matricule + ", faculty " + d.faculty +
                        ", specialty " + d.specialty + ", level " + d.level + ", supervisor " + d.supervisorName.ifBlank { "-" } + ". " +
                        "Case details from the student: " + letterBody.trim() + ". " +
                        "Write the COMPLETE formal letter in " + outLang + " (university header line, addressee, subject, respectful body in proper administrative style using the exact grades/dates/reason given, polite closing, signature placeholder). " +
                        "Do not invent grades or dates that are not above."
                    val outcome = GeminiClient.askOutcome(state.userGeminiApiKey, prompt, maxOutputTokens = 2048)
                    letterAiBusy = false
                    val text = outcome.text
                    if (text.isNullOrBlank()) letterAiError = outcome.error ?: msgLetterFormat else aiLetter = text.trim()
                }
            }
        }, Modifier.fillMaxWidth(), Icons.Rounded.AutoAwesome, filled = false, enabled = !letterAiBusy)
        if (letterAiBusy) AiLoadingRow(msgLetterWorking, Modifier.padding(top = 10.dp))
        letterAiError?.let { AiErrorBanner(it, Modifier.padding(top = 10.dp)) }
        if (aiLetter.isNotBlank()) {
            Spacer(Modifier.height(10.dp))
            Txt(aiLetter, size = 13.sp)
            Spacer(Modifier.height(10.dp))
        }
        val letterBodyAR = when (letterKind) {
            0 -> "المكتب الجامعي الرئيسي\n\nإلى حضرة لجنة الطعون\n\nالمُقدم الغزير السيد ${d.studentName.ifBlank { "—" }}\nالموضوع: رفع دعوى طعن على نتائجه\n${letterBody}"
            1 -> "المكتب الجامعي الرئيسي\n\nإلى حضرة مدير الجامعة\n\nالمُقدم اللبيب السيد ${d.studentName.ifBlank { "—" }}\nالموضوع: تقديم طلب عطلة أكاديمية\n${letterBody}"
            2 -> "المكتب الجامعي الرئيسي\n\nإلى حضرة رئيس الجامعة\n\nالمُقدم الموفق السيد ${d.studentName.ifBlank { "—" }}\nالموضوع: طلب تحويل ${letterTo.ifBlank { "التحويل" }}\n${letterBody}"
            else -> "إلى الأستاذ المشرف ${letterTo.ifBlank { "—" }}\n${letterBody}"
        }
        val letterBodyFR = when (letterKind) {
            0 -> "Bureau universitaire\n\nÀ la commission des recours\n\nLe soussigné ${d.studentName.ifBlank { "—" }}\nObjet : Recours sur résultats\n${letterBody}"
            1 -> "Bureau universitaire\n\nÀ Monsieur le Recteur\n\nLe soussigné ${d.studentName.ifBlank { "—" }}\nObjet : Demande de congé académique\n${letterBody}"
            2 -> "Bureau universitaire\n\nÀ Monsieur le Recteur\n\nLe soussigné ${d.studentName.ifBlank { "—" }}\nObjet : Demande de transfert ${letterTo.ifBlank { "" }}\n${letterBody}"
            else -> "À l'encadrement pédagogie ${letterTo.ifBlank { "—" }}\n${letterBody}"
        }
        AuroraButton(t("🖨️ طباعة A4 (AR/FR)", "🖨️ Imprimer A4", "🖨️ Print A4 (AR/FR)"), {
            if (letterBody.isBlank()) toast(ctx, msgWriteLetter) else {
                val body = aiLetter.ifBlank { if (lang == AppLang.FR) letterBodyFR else letterBodyAR }
                printHtml(ctx, buildAdminLetterHtml(body, kinds[letterKind], d.studentName, lang), "AdminLetter")
            }
        }, Modifier.fillMaxWidth(), Icons.Rounded.Print)
    }
}

private fun buildAdminLetterHtml(body: String, kind: String, studentName: String, lang: AppLang): String {
    val isFr = lang == AppLang.FR
    val accent = "#818CF8"
    val bodyHtml = body.replace("\n", "<br/>")
    val dir = if (isFr) "ltr" else "rtl"
    val langCode = if (isFr) "fr" else "ar"
    return """
        <!DOCTYPE html><html dir="$dir" lang="$langCode"><head><meta charset="utf-8"/><style>
        @page { size: A4; margin: 22mm; }
        body { font-family: 'Noto Serif Arabic', serif; color: #111; line-height: 1.9; }
        .letter { max-width: 760px; margin: 0 auto; padding: 20px; }
        .head { display: flex; justify-content: space-between; border-bottom: 3px solid $accent; padding-bottom: 16px; margin-bottom: 24px; }
        .head .org { font-size: 22px; font-weight: 700; color: $accent; }
        .head .org small { display:block; font-size: 11px; font-weight: 400; color: #666; }
        .stamp { text-align: left; }
        .stamp small { color: #888; }
        .meta { color: #444; font-size: 11px; margin-bottom: 6px; }
        .title { font-size: 20px; font-weight: 700; color: #1F2937; margin: 14px 0 6px; border-bottom: 1px solid #E5E7EB; padding-bottom: 8px; }
        .body { font-size: 15px; white-space: pre-wrap; }
        .sig { margin-top: 60px; text-align: center; font-size: 14px; }
        .sig .line { width: 180px; border-bottom: 1px solid #555; margin: 24px auto 6px; }
        .biz { text-align:center; color:#999; font-size:11px; margin-top:40px; border-top:1px solid #eee; padding-top:10px; }
        </style></head><body><div class="letter">
        <div class="head">
          <div class="org">رفيق الطالب<small>GPA • واعٍ </small></div>
          <div class="stamp"><small>${if (isFr) "Faculté des Sciences" else "كلية العلوم والتقنيات"}</small><br/>${Util.today()}</div>
        </div>
        <div class="meta">${if (isFr) "Date :" else "التاريخ :"} ${Util.today()}</div>
        <div class="meta">${if (isFr) "Objet :" else "الموضوع :"} $kind</div>
        <div class="title">${if (isFr) "Lettre officielle" else "مراسلة رسمية"}</div>
        <div class="body">$bodyHtml</div>
        <div class="sig"><div class="line"></div><div>$studentName</div></div>
        <div class="biz">${if (isFr) "Document généré par l'application compagnon du V4" else "وثيقة مولّدة بواسطة رفيق الطالب V4"}</div>
        </div></body></html>
    """.trimIndent()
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

// ── Context-aware AI advisor (spec Branch: Floating AI robot) ──
private fun branchContext(dest: Dest, d: AppData, lang: AppLang): Triple<String, List<String>, String> {
    fun l(ar: String, fr: String, en: String) = when (lang) { AppLang.AR -> ar; AppLang.FR -> fr; AppLang.EN -> en }
    return when (dest) {
        Dest.HOME -> Triple(
            l("مرحباً! أنا مرشدك الجامعي الذكي 🤖", "Bonjour ! Conseiller 🤖", "Hello! Advisor 🤖"),
            listOf(l("ما معدلي؟", "Ma moyenne ?", "My average?"), l("شروط المنحة", "Conditions bourse", "Scholarship terms"), l("الإيواء؟", "Hébergement ?", "Housing ?"), l("الترامواي", "Tramway", "Tram")),
            l("أقرأ بياناتك المحفوظة لإعداد القرار 1275 والمنحة والسكن دون إنترنت.", "Je lis vos données pour les décisions hors-ligne.", "I read your saved data for offline decisions.")
        )
        Dest.INVENTOR -> Triple(
            l("أنا كاشف الاختراعات 🤖", "Conseiller inventeur 🤖", "Inventor coach 🤖"),
            listOf(l("اقترح مني مشكل؟", "Propose-moi un problème ?", "Suggest a problem?"), l("مسلسل first-principles", "Première principes", "First-principles"), l("هل هذا الاختراع جديد؟", "Est-ce nouveau ?", "Is it new?")),
            l("أقرأ مشاريعك مخترع/تمنّيها وأعطيك توجيه المبادئ الأولى.", "Je lis vos projets inventeurs et vous guide (première principes).", "I read your invention projects and guide you with first-principles.")
        )
        Dest.ACADEMIA -> Triple(
            l("أنا سمسار GPA 🤖", "Conseiller GPA 🤖", "GPA coach 🤖"),
            listOf(l("خطة تعافي GPA", "Plan de secours GPA", "GPA recovery plan"), l("من أقل مقياس؟", "Quel module ?", "Weakest module?"), l("ساعات المراجعة اليومية", "Heures de révision", "Daily review hours")),
            l("أقرأ مقاييسك وأرصدتك لأعد خطة التعافي.", "Je lis vos modules pour calculer le plan de secours.", "I read your modules to build your recovery plan.")
        )
        Dest.INTERNSHIP -> Triple(
            l("أنا معالج التربصات 🤖", "Conseiller stage 🤖", "Internship coach 🤖"),
            listOf(l("رسالة تحفيز", "Lettre de motivation", "Motivation letter"), l("كيف أحضّر لاختبار الكفاءة؟", "Préparer le test", "Prep competence test"), l("شهادتي", "Mon certificat", "My certificate")),
            l("أقرأ ملفك التربْصي وأرشدك لكتابة رسالة تحفيز وتهيئة الكفاءة.", "Je lis votre dossier de stage.", "I read your internship file.")
        )
        Dest.PITCH -> Triple(
            l("أنا مساعد التخرج 🤖", "Conseiller mémoire 🤖", "Thesis coach 🤖"),
            listOf(l("هل بحثي جاهز؟", "Mon mémoire est-il prêt ?", "Is my thesis ready?"), l("درجة التكامل بين الفريق", "Complémentarité", "Team complementarity"), l("خطوات رفع دعوى", "Références", "Citation steps")),
            l("أقرأ خطابات المذكرة ومراجعها للتحقق.", "Je lis votre mémoire.", "I read your thesis.")
        )
        Dest.EXPOSE -> Triple(
            l("أنا مساعد العروض 🤖", "Conseiller exposé 🤖", "Presentation coach 🤖"),
            listOf(l("اقتراح عنوان قوي", "Suggestion de titre", "Headline suggestion"), l("لخص آخر شرائح", "Résumé des slides", "Condense last slides"), l("كيف أزيد توفيق العرض؟", "Comment réussir ?", "How to excel?")),
            l("اقتراح عناوين تنمي الذكاء العاطفي وتلخيص شحنة النقاط.", "Suggestions de titres.", "Headline suggestions and slide condensation.")
        )
        Dest.MARKET -> Triple(
            l("أنا نجم الرصيد 🤖", "Conseiller wallet 🤖", "Wallet coach 🤖"),
            listOf(l("كيف أقسم الربح 80/20؟", "Répartition 80/20", "80/20 split"), l("إصدار عقد escrow", "Escrow", "Escrow contract"), l("بورصة الأدوات", "Bourse des outils", "Gear exchange")),
            l("أعيّن أرباحك ونصيبك في سوق الملخصات.", "Je gère vos revenus.", "I handle your earnings.")
        )
        Dest.LOGISTICS -> Triple(
            l("أنا مساعد اللوجستيات 🤖", "Conseiller logistique 🤖", "Logistics coach 🤖"),
            listOf(l("نشر رسالة إدارية", "Lettre admin", "Admin letter"), l("تتبع الباصات", "Bus tracking", "Bus tracker"), l("أين المكتبة؟", "Où est la bibliothèque ?", "Where is the library?")),
            l("أُنَظّم رسائل إدارية وتتبع باصات وقرب المرافق.", "Je gère les lettres.", "I handle admin letters and bus tracking.")
        )
    }
}

private fun branchReply(dest: Dest, question: String, d: AppData, lang: AppLang): String? {
    fun l(ar: String, fr: String, en: String) = when (lang) { AppLang.AR -> ar; AppLang.FR -> fr; AppLang.EN -> en }
    val q = question.lowercase()
    return when (dest) {
        Dest.ACADEMIA -> {
            if (q.contains("تعافي") || q.contains("recovery") || q.contains("خطة") || q.contains("plan") || q.contains("مداورة")) {
                val targets = LmdEngine.scheduler(d.modules)
                if (targets.isEmpty()) l("معدلك 100% ✅ — لا حاجة لخطة تعافي", "Moyenne 100% ✅ — pas de plan", "Your modules are all ≥ 10 ✅ — no recovery plan needed")
                else {
                    val total = targets.sumOf { it.priority }
                    val weakest = targets.first()
                    l(
                        "خطة التعافي: ابدأ بالمقياس «${weakest.module.name}» (المعامل ${weakest.module.coef} • Exam_Target ${Util.fmt2(weakest.target)})، ثم «${targets.drop(1).firstOrNull()?.module?.name ?: "—"}». الوقت المخصص: نسبة ${Util.fmt(weakest.priority / total * 100)}% يوميًا.",
                        "Plan : «${weakest.module.name}» (cible ${Util.fmt2(weakest.target)}), puis «${targets.drop(1).firstOrNull()?.module?.name ?: "—"}».",
                        "Plan: start with «${weakest.module.name}» (coeff ${weakest.module.coef}, target ${Util.fmt2(weakest.target)}), then «${targets.drop(1).firstOrNull()?.module?.name ?: "—"}». Daily share: ${Util.fmt(weakest.priority / total * 100)}%."
                    )
                }
            } else if (q.contains("مقياس") || q.contains("weakest") || q.contains("أضعف")) {
                val targets = LmdEngine.scheduler(d.modules)
                if (targets.isEmpty()) l("لا مقاييس دون 10/20 حالياً", "Aucun module sous 10/20", "No modules below 10/20")
                else l("أضعف مقياس: «${targets.first().module.name}» (${Util.fmt2(LmdEngine.moduleAverage(targets.first().module))}/20) — دفعة TD/TP=${Util.fmt2(targets.first().module.td)}، Target المتطلب ${Util.fmt2(targets.first().target)}/20", "Module le plus faible : «${targets.first().module.name}» (${Util.fmt2(LmdEngine.moduleAverage(targets.first().module))}/20)", "Weakest module: «${targets.first().module.name}» (${Util.fmt2(LmdEngine.moduleAverage(targets.first().module))}/20)")
            } else null
        }
        Dest.INVENTOR -> {
            if (q.contains("first") || q.contains("مبادئ") || q.contains("first principles") || q.contains("مبدأ")) {
                val last = d.inventorProjects.lastOrNull()
                l(
                    "المبادئ الأولى: ما الظاهرة؟ ما الفحص المستخدم؟ ما الملاحظة الجديدة؟${last?.let { proj -> " — أحدث مشاريعك: «${proj.title}» (نطاق: ${proj.domain}). اسأل نفسك: ما الفجوة؟ من يطلبها؟ ما التطبيق؟" }}",
                    "Principes premiers: Quelle est la manifestation? Quelle est la vérification? Quel est l'observation?${last?.let { proj -> " Dernier projet: «${proj.title}» (${proj.domain})." }}",
                    "First principles: What is the phenomenon? What is the check? What is the observation?${last?.let { proj -> " Latest project: «${proj.title}» (${proj.domain})." }}"
                )
            } else if (q.contains("جديد") || q.contains("prior art") || q.contains("nouveau") || q.contains("nouveau")) {
                l("أي اختراع يجب أن يقابل كل من: الفئات القانونية، أولوية مكتوبة، صياغة المواصفة، وتحليل القضاء. راجع تبويب INAPI لإصدار الوثيقة.", "Un appareil doit avoir: classement légal, priorité, spécification, prior art.", "A patentable invention needs: legal class, priority, spec, prior art. See INAPI tab.")
            } else null
        }
        Dest.INTERNSHIP -> {
            if (q.contains("رسالة") || q.contains("تحفيز") || q.contains("تحفيز") || q.contains("تحفيز") || q.contains("motivation") || q.contains("letter")) {
                l(
                    "هيكل رسالة التحفيز: (1) ما الذي تريد تعلمه؟ (2) كيف تجمع الرغبة بالمصلحة؟ (3) ماذا ستجلبه للمؤسسة؟${d.cert?.let { cert -> " — شهادتك الحالية: ${cert.code} • ${cert.score.toInt()}%" } ?: ""}",
                    "Structure: (1) ce que vous voulez apprendre (2) pourquoi l'entreprise (3) ce que vous apporterez.${d.cert?.let { cert -> " — Certificat actuel: ${cert.code} (${cert.score.toInt()}%)." } ?: ""}",
                    "Structure: (1) what you want to learn (2) why the company (3) what you bring.${d.cert?.let { cert -> " — Current certificate: ${cert.code} (${cert.score.toInt()}%)." } ?: ""}"
                )
            } else if (q.contains("كفاءة") || q.contains("test") || q.contains("competence") || q.contains("ضامج")) {
                l(
                    "لكل مستوى: بتأكد من أسئلة (مبتدئ 12 سؤال) — 2 إجابة صحيحة متتالية ترفعك لمتوسط، خطأ مهما كان يرفع مستوى التدريب. لا تصل إلى متقدم إلا بعد تثبيت الصحيح.",
                    "Par niveau: 12 questions, 2 réponses correctes de suite pour passer.",
                    "Per level: 12 questions, 2 consecutive correct to advance."
                )
            } else null
        }
        Dest.EXPOSE -> {
            if (q.contains("عنوان") || q.contains("title") || q.contains("عنوان") || q.contains("headline") || q.contains("headline")) {
                l(
                    "افتح مُعرِض → استخدم زر «عنوان رئيسي قوي» لتوليد أفكار قريبة من المعاني داخل شريحة عنوانك. ثم استخدم «لخص الشرائح» لتقليل النقاط.",
                    "Ouvrez l'exposé pour générer un titre.",
                    "Open مُعرِض → use «headline» to generate ideas."
                )
            } else if (q.contains("لخص") || q.contains("condense") || q.contains("condensed") || q.contains("reduce")) {
                l(
                    "استخدم زر «لخص» في مُعرِض لتقليل كل شريحة إلى 3 نقاط + ملاحظات المتحدث، مع الحفاظ على بنية النقاط بين الظل.",
                    "Utilisez le bouton «condensé».",
                    "Use the condense button in مُعرِض."
                )
            } else null
        }
        else -> null
    }
}

@Composable
fun Pitch1275Screen(state: AppState) {
    val d = state.data
    val ctx = LocalContext.current
    val c = LocalAurora.current
    val role = LocalRole.current
    val canEdit = role == AppRole.COMMITTEE || role == AppRole.STUDENT
    val pitchScope = rememberCoroutineScope()
    var thesisBusy by remember { mutableStateOf(false) }
    var thesisError by remember { mutableStateOf<String?>(null) }
    var methodText by remember { mutableStateOf("") }
    var methodBusy by remember { mutableStateOf(false) }
    var methodError by remember { mutableStateOf<String?>(null) }
    val msgMissingKey = t(
        "مفتاح Gemini مفقود — أضفه من أيقونة السحابة أعلى الشاشة",
        "Clé Gemini manquante — ajoutez-la via l'icône nuage en haut",
        "Missing Gemini key — add it via the cloud icon at the top"
    )
    val msgAiFormat = t("تعذّر قراءة رد Gemini — حاول مجدداً", "Réponse Gemini illisible — réessayez", "Could not read Gemini's reply — try again")
    val msgThesisNeedsOnline = t("مساعدة الذكاء الاصطناعي تتطلب وضع أونلاين", "L'assistance IA nécessite le mode en ligne", "AI assistance requires Online mode")
    val msgJuryNeedsOnline = t("توليد أسئلة اللجنة يتطلب وضع أونلاين", "La génération des questions nécessite le mode en ligne", "Generating jury questions requires Online mode")
    val msgJuryAnswerFirst = t("اكتب إجابتك أولاً", "Écrivez d'abord votre réponse", "Type your answer first")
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


        // ── Branch 5: Thesis 1275 (Team Matcher + Defense Jury + Citation validator) ──
        SectionTitle(t("🧬 ملخص المذكرة", "🧬 Résumé du mémoire", "🧬 Thesis summary"))
        GlassCard {
            Txt(t("العنوان", "Titre", "Title"), size = 13.sp, weight = FontWeight.Bold, color = c.indigo)
            AField(d.thesisTitle, { v -> state.update { copy(thesisTitle = v) } }, t("عنوان المذكرة", "Titre", "Thesis title"))
            Spacer(Modifier.height(6.dp))
            Txt(t("المشكلة", "Problème", "Problem"), size = 13.sp, weight = FontWeight.Bold, color = c.indigo)
            AField(d.thesisProblem, { v -> state.update { copy(thesisProblem = v) } }, t("وصف المشكلة", "Description", "Problem description"), singleLine = false, minLines = 2)
            Spacer(Modifier.height(6.dp))
            Txt(t("الفرضيات (سطر لكل فرضية)", "Hypothèses (un par ligne)", "Hypotheses (one per line)"), size = 13.sp, weight = FontWeight.Bold, color = c.indigo)
            var hypothesisText by remember(d.thesisHypotheses) { mutableStateOf(d.thesisHypotheses.joinToString("\n")) }
            AField(hypothesisText, { v -> hypothesisText = v; state.update { copy(thesisHypotheses = v.split("\n").map { it.trim() }.filter { it.isNotBlank() }) } }, t("فرضية 1 …", "Hypothèse 1 …", "Hypothesis 1 …"), singleLine = false, minLines = 3)
            Spacer(Modifier.height(6.dp))
            Txt(t("المراجع (سطر لكل مرجع)", "Références (un par ligne)", "References (one per line)"), size = 13.sp, weight = FontWeight.Bold, color = c.indigo)
            var refsText by remember(d.thesisRefs) { mutableStateOf(d.thesisRefs.joinToString("\n")) }
            AField(refsText, { v -> refsText = v; state.update { copy(thesisRefs = v.split("\n").map { it.trim() }.filter { it.isNotBlank() }) } }, t("مرجع 1 …", "Référence 1 …", "Reference 1 …"), singleLine = false, minLines = 2)
            if (canEdit) {
                Spacer(Modifier.height(10.dp))
                AuroraButton(t("مساعدة الذكاء الاصطناعي (مشكلة + فرضيات + BMC)", "Assistance IA (problème + hypothèses + BMC)", "AI assistance (problem + hypotheses + BMC)"), {
                    if (!state.isOnlineMode) {
                        thesisError = msgThesisNeedsOnline
                    } else if (state.userGeminiApiKey.isBlank()) {
                        thesisError = msgMissingKey
                    } else {
                        thesisBusy = true; thesisError = null
                        pitchScope.launch {
                            val reply = GeminiClient.thesisAssistOutcome(state.userGeminiApiKey, d.thesisTitle, d.thesisProblem, d.thesisHypotheses, d.bmc)
                            thesisBusy = false
                            val assist = reply.value
                            if (assist == null) {
                                thesisError = reply.error ?: msgAiFormat
                            } else {
                                state.update {
                                    copy(
                                        thesisProblem = assist.problem.ifBlank { thesisProblem },
                                        thesisHypotheses = assist.hypotheses.ifEmpty { thesisHypotheses },
                                        bmc = bmc + assist.bmc
                                    )
                                }
                            }
                        }
                    }
                }, Modifier.fillMaxWidth(), Icons.Rounded.AutoAwesome, enabled = !thesisBusy)
                if (thesisBusy) AiLoadingRow(t("جارٍ صياغة المشكلة والفرضيات وBMC عبر Gemini…", "Formulation via Gemini…", "Formulating problem, hypotheses & BMC via Gemini…"), Modifier.padding(top = 10.dp))
                thesisError?.let { AiErrorBanner(it, Modifier.padding(top = 10.dp)) }
            }
        }

        // Team Matcher
        SectionTitle(t("🧩 مطابقة الفريق — التخصصات التكاملية", "🧩 Association de l'équip", "🧩 Team Matcher — complementary majors"))
        val thesisMajors = listOf(t("رياضيات", "Mathématiques", "Mathematics"), t("فيزياء", "Physique", "Physics"), t("هندسة", "Ingénierie", "Engineering"), t("حاسوب", "Informatique", "Computer Science"), t("إدارة أعمال", "Gestion", "Business"), t("قانون", "Droit", "Law"), t("محاسبة", "Comptabilité", "Accounting"), t("علوم إنسانية", "Sciences humaines", "Humanities"))
        val majorIdx = remember(d.studentName) { mutableIntStateOf(0) }
        val partnerIdx = remember { mutableIntStateOf(2) }
        GlassCard {
            Txt(t("تخصصي:", "Mon champ:", "My major:"), size = 12.sp, weight = FontWeight.Bold)
            ChipRow(thesisMajors, majorIdx.value, { majorIdx.value = it })
            Spacer(Modifier.height(6.dp))
            Txt(t("شريك محتمل:", "Partenaire:", "Partner:"), size = 12.sp, weight = FontWeight.Bold)
            ChipRow(thesisMajors, partnerIdx.value, { partnerIdx.value = it })
            Spacer(Modifier.height(8.dp))
            val (score, verdictChip) = teamScore(majorIdx.value, partnerIdx.value)
            Txt(t("درجة التكامل: $score٪", "Score de complémentarité: $score٪", "Complementarity score: $score٪"), size = 18.sp, weight = FontWeight.ExtraBold, color = if (score >= 75) c.good else if (score >= 50) c.gold else c.coral)
            Spacer(Modifier.height(4.dp))
            if (score >= 75) {
                Pill(t("✅ تكامل قوي — فريق متكافئ", "✅ Forte complémentarité", "✅ Strong complementarity — balanced team"), c.good)
            } else if (score >= 50) {
                Pill(t("⚠️ تكامل متوسط — نقاط عمياء محتملة", "⚠️ Complémentarité moyenne", "⚠️ Moderate complementarity — possible gaps"), c.gold)
            } else {
                Pill(t("❌ تكامل ضعيف — قد تحتاج إلى رافد", "❌ Faible complémentarité", "❌ Weak complementarity — may need a third member"), c.coral)
            }
            Dim(t(verdictChip, "", ""), Modifier.padding(top = 4.dp), 12.sp)
        }

        // Defense Jury Simulator
        SectionTitle(t("🧑‍⚖️ محاكي دفاع المذكرة", "🧑‍⚖️ Simulateur de soutenance", "🧑‍⚖️ Thesis Defense Simulator"))
        val defaultJury = listOf(
            t("ما الهدف من مشكل البحث؟", "Quel est l'objectif du problème ?", "What is the goal of the research problem?"),
            t("كيف تتحقق من صحة الفرضيات؟", "Comment vérifiez-vous les hypothèses ?", "How do you verify the hypotheses?"),
            t("ما النتائج المتوقعة؟", "Quelles sont les retombées attendues ?", "What are the expected results?")
        )
        var juryQuestions by remember(d.thesisTitle) { mutableStateOf(defaultJury) }
        var juryAnswers by remember(d.thesisProblem, d.thesisHypotheses) { mutableStateOf(listOf("", "", "")) }
        var juryScores by remember(d.thesisProblem, d.thesisHypotheses) { mutableStateOf(listOf(0.0, 0.0, 0.0)) }
        var juryCritiques by remember { mutableStateOf<List<String>>(emptyList()) }
        var juryBusyIdx by remember { mutableIntStateOf(-1) }
        var juryGenBusy by remember { mutableStateOf(false) }
        var juryError by remember { mutableStateOf<String?>(null) }
        GlassCard(padding = 12.dp) {
            Txt(t("🤖 أسئلة لجنة حقيقية مولّدة من مذكرتك", "🤖 Questions du jury générées depuis votre mémoire", "🤖 Jury questions generated from your thesis"), size = 14.sp, weight = FontWeight.Bold)
            Spacer(Modifier.height(8.dp))
            AuroraButton(t("ولّد أسئلة اللجنة عبر Gemini", "Générer les questions du jury via Gemini", "Generate jury questions via Gemini"), {
                if (!state.isOnlineMode) {
                    juryError = msgJuryNeedsOnline
                } else if (state.userGeminiApiKey.isBlank()) {
                    juryError = msgMissingKey
                } else {
                    juryGenBusy = true; juryError = null
                    pitchScope.launch {
                        val prompt = "You are a realistic Algerian thesis defense jury (Decree 1275 context). " +
                            "Thesis title: \"" + d.thesisTitle + "\". Problem: " + d.thesisProblem +
                            ". Hypotheses: " + d.thesisHypotheses.joinToString(" | ") + ". " +
                            "Generate exactly 3 hard, specific jury questions tailored to THIS thesis and hypotheses (methodology, novelty, feasibility, results). " +
                            "Write in the same language as the title/problem. Reply with only the 3 questions, one per line, no numbering."
                        val outcome = GeminiClient.askOutcome(state.userGeminiApiKey, prompt, maxOutputTokens = 1024)
                        juryGenBusy = false
                        val raw = outcome.text
                        if (raw == null) {
                            juryError = outcome.error ?: msgAiFormat
                        } else {
                            val qs = raw.lineSequence().map { it.trim().trimStart('-', '•').trim().replace(Regex("^\\d+[.)]\\s*"), "") }
                                .filter { it.length > 8 }.take(3).toList()
                            if (qs.size < 3) {
                                juryError = msgAiFormat
                            } else {
                                juryQuestions = qs
                                juryAnswers = List(3) { "" }
                                juryScores = List(3) { 0.0 }
                                juryCritiques = List(3) { "" }
                            }
                        }
                    }
                }
            }, Modifier.fillMaxWidth(), Icons.Rounded.AutoAwesome, filled = false, enabled = !juryGenBusy)
            if (juryGenBusy) AiLoadingRow(t("جارٍ توليد أسئلة اللجنة…", "Génération des questions…", "Generating jury questions…"), Modifier.padding(top = 10.dp))
            juryError?.let { AiErrorBanner(it, Modifier.padding(top = 10.dp)) }
        }
        val readiness = (juryScores.sum() / 60.0 * 100)
        juryQuestions.forEachIndexed { i, q ->
            GlassCard(padding = 12.dp) {
                Txt(q, size = 14.sp, weight = FontWeight.Bold, color = c.indigo)
                Spacer(Modifier.height(6.dp))
                AField(juryAnswers[i], { v -> juryAnswers = juryAnswers.mapIndexed { j, a -> if (j == i) v else a }.toList() }, t("اجب لجنة الدفاع...", "Réponse du jury...", "Answer the jury..."), singleLine = false, minLines = 2)
                Spacer(Modifier.height(6.dp))
                AuroraButton(t("احكم", "Évaluer", "Judge"), {
                    if (state.isOnlineMode) {
                        if (state.userGeminiApiKey.isBlank()) {
                            juryError = msgMissingKey
                        } else if (juryAnswers.getOrElse(i) { "" }.isBlank()) {
                            juryError = msgJuryAnswerFirst
                        } else {
                            juryBusyIdx = i; juryError = null
                            val questionText = q
                            val answerText = juryAnswers[i]
                            pitchScope.launch {
                                val prompt = "You are a severe but fair thesis defense jury in Algeria. Thesis title: \"" + d.thesisTitle +
                                    "\". Problem: " + d.thesisProblem + ". Hypotheses: " + d.thesisHypotheses.joinToString(" | ") +
                                    ". Jury question: " + questionText + ". Candidate answer: " + answerText + ". " +
                                    "Score the answer from 0 to 20 for accuracy, depth, and use of the thesis's own concepts. " +
                                    "Reply in the same language as the answer, first line exactly SCORE: <number>, then a short critique: strengths, a gap to fix, and one follow-up question the jury would ask."
                                val outcome = GeminiClient.askOutcome(state.userGeminiApiKey, prompt, maxOutputTokens = 1024)
                                juryBusyIdx = -1
                                val raw = outcome.text
                                if (raw == null) {
                                    juryError = outcome.error ?: msgAiFormat
                                } else {
                                    val scoreMatch = Regex("SCORE:\\s*([0-9]+(?:[.,][0-9]+)?)", RegexOption.IGNORE_CASE).find(raw)
                                    val score = scoreMatch?.groupValues?.getOrNull(1)?.replace(',', '.')?.toDoubleOrNull()?.coerceIn(0.0, 20.0)
                                    if (score == null) {
                                        juryError = msgAiFormat
                                    } else {
                                        juryScores = juryScores.mapIndexed { j, s -> if (j == i) score else s }.toList()
                                        val critique = raw.substringAfter("\n").trim().ifBlank { raw }
                                        juryCritiques = (0 until 3).map { j -> if (j == i) critique else juryCritiques.getOrElse(j) { "" } }
                                    }
                                }
                            }
                        }
                    } else {
                        val m = readinessOf(juryAnswers.getOrElse(i) { "" }, d.thesisProblem + " " + d.thesisHypotheses.joinToString(" "))
                        juryScores = juryScores.mapIndexed { j, s -> if (j == i) m else s }.toList()
                    }
                }, Modifier.fillMaxWidth(), filled = false, enabled = juryBusyIdx != i)
                if (juryBusyIdx == i) AiLoadingRow(t("جارٍ الحكم على الإجابة عبر Gemini…", "Évaluation via Gemini…", "Judging your answer via Gemini…"), Modifier.padding(top = 8.dp))
                if (juryScores.getOrElse(i) { 0.0 } > 0) {
                    Pill("${Util.fmt(juryScores[i])}/20", if (juryScores[i] >= 14) c.good else if (juryScores[i] >= 10) c.gold else c.coral)
                }
                val critiqueText = juryCritiques.getOrElse(i) { "" }
                if (critiqueText.isNotBlank()) {
                    Txt(critiqueText, Modifier.padding(top = 8.dp), 13.sp)
                }
            }
        }
        GlassCard(padding = 12.dp) {
            Txt(t("جاهزية الدفاع ٪", "Prêt pour la soutenance", "Defense readiness"), size = 14.sp, weight = FontWeight.Bold)
            Spacer(Modifier.height(4.dp))
            ProgressBar((readiness / 100.0).toFloat(), color = if (readiness >= 70) c.good else if (readiness >= 40) c.gold else c.coral)
            Txt(Util.fmt(readiness) + "٪", Modifier.padding(top = 4.dp), 22.sp, FontWeight.ExtraBold, color = if (readiness >= 70) c.good else if (readiness >= 40) c.gold else c.coral)
            Dim(t("يتطلب الدفاع ٪70 فأكثر قبل حضور اللجنة", "≥ 70٪ avant la soutenance", "≥ 70% required before jury review"), size = 11.sp)
        }

        // Methodology + citation validator
        SectionTitle(t("✅ مدقق المنهج والمراجع", "✅ Validation du méthodologie", "✅ Methodology & citations validator"))
        val validators = mutableListOf<Pair<String, Boolean>>()
        validators.add(t("عنوان المذكرة", "Titre", "Thesis title") to d.thesisTitle.isNotBlank())
        validators.add(t("وصف المشكلة ≥ 30 حرفاً", "Problème ≥ 30 car.", "Problem ≥ 30 chars") to (d.thesisProblem.trim().length >= 30))
        validators.add(t("فرضية واحدة على الأقل", "Au moins une hypothèse", "At least one hypothesis") to d.thesisHypotheses.isNotEmpty())
        validators.add(t("كل فرضية مرتبطة بالمشكلة", "Hypothèses liées au problème", "Hypotheses linked to the problem") to d.thesisHypotheses.all { h -> thesisLinked(h, d.thesisProblem) })
        validators.add(t("مرجعان على الأقل", "Au moins 2 références", "At least 2 references") to (d.thesisRefs.size >= 2))
        GlassCard(padding = 12.dp) {
            validators.forEach { (label, ok) ->
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    Icon(if (ok) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked, null, tint = if (ok) c.good else c.coral, modifier = Modifier.size(20.dp))
                    Spacer(Modifier.width(8.dp))
                    Txt(label, Modifier.weight(1f), 13.sp)
                    Pill(if (ok) "✓" else "✗", if (ok) c.good else c.coral)
                }
            }
            val passed = validators.count { it.second }
            Dim("$passed / ${validators.size}", Modifier.padding(top = 6.dp))
        }
        if (state.isOnlineMode) {
            GlassCard(padding = 12.dp) {
                Txt(t("🤖 تدقيق اتساق ذكي (Gemini)", "🤖 Vérification de cohérence IA", "🤖 Smart consistency check (Gemini)"), size = 14.sp, weight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                Dim(t("يفحص اتساق المشكلة والفرضيات والمتغيرات، ويصيغ مراجعك بصيغة APA وIEEE الصارمة.", "Vérifie la cohérence problème/hypothèses/variables et formate vos références APA/IEEE.", "Checks problem/hypotheses/variables alignment and formats your references in strict APA/IEEE style."), size = 12.sp)
                Spacer(Modifier.height(8.dp))
                AuroraButton(t("تدقيق الاتساق والمراجع عبر Gemini", "Vérifier via Gemini", "Check via Gemini"), {
                    if (state.userGeminiApiKey.isBlank()) {
                        methodError = msgMissingKey
                    } else {
                        methodBusy = true; methodError = null
                        pitchScope.launch {
                            val prompt = "You are a thesis methodology validator. Thesis title: \"" + d.thesisTitle + "\". " +
                                "Problem statement: " + d.thesisProblem + ". Hypotheses: " + d.thesisHypotheses.joinToString(" | ") +
                                ". References: " + d.thesisRefs.joinToString(" | ") + ". " +
                                "1) Check the logical alignment: does each hypothesis answer the problem? Are the variables/concepts consistent? List any misalignment precisely. " +
                                "2) Rewrite every reference in strict APA 7th style, then separate with a line containing only ===IEEE=== and rewrite them again in IEEE style (numbered [1], [2]...). " +
                                "Write in the same language as the problem statement. If a reference lacks fields (year/author), keep the information and flag what is missing."
                            val outcome = GeminiClient.askOutcome(state.userGeminiApiKey, prompt, maxOutputTokens = 3072)
                            methodBusy = false
                            val text = outcome.text
                            if (text.isNullOrBlank()) methodError = outcome.error ?: msgAiFormat else methodText = text.trim()
                        }
                    }
                }, Modifier.fillMaxWidth(), Icons.Rounded.AutoAwesome, filled = false, enabled = !methodBusy)
                if (methodBusy) AiLoadingRow(t("جارٍ تدقيق المنهجية والمراجع عبر Gemini…", "Validation via Gemini…", "Validating methodology & references via Gemini…"), Modifier.padding(top = 10.dp))
                methodError?.let { AiErrorBanner(it, Modifier.padding(top = 10.dp)) }
                if (methodText.isNotBlank()) {
                    Spacer(Modifier.height(10.dp))
                    Txt(methodText, size = 13.sp)
                }
            }
        }
        if (d.thesisRefs.isNotEmpty()) {
            GlassCard(padding = 12.dp) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    Txt(t("أمثلة الاستشهاد", "Exemples de citations", "Citation examples"), Modifier.weight(1f), 14.sp, FontWeight.Bold)
                    Icon(Icons.Rounded.Print, null, tint = c.indigo, modifier = Modifier.size(20.dp).clickable {
                        val htmlS = "<!DOCTYPE html><html lang=\"ar\" dir=\"rtl\"><head><meta charset=\"utf-8\"/><style>@page{size:A4;margin:20mm}body{font-family:'Noto Serif Arabic',serif;line-height:1.8}h1{text-align:center}</style></head><body><h1>${Util.esc(d.thesisTitle.ifBlank { "المذكرة" })}</h1><h2>APA</h2>${d.thesisRefs.joinToString("<br/>") { "<p>• ${Util.esc(it)}</p>" }}<h2>IEEE</h2>${d.thesisRefs.mapIndexed { i, r -> "<p>[${i + 1}] ${Util.esc(r)}</p>" }.joinToString("")}</body></html>"
                        printHtml(ctx, htmlS, "Thesis_References")
                    })
                }
                Spacer(Modifier.height(8.dp))
                Txt(t("APA", "APA", "APA"), size = 11.sp, color = c.indigo, weight = FontWeight.Bold)
                d.thesisRefs.forEach { r -> Txt("• $r", Modifier.padding(start = 10.dp, bottom = 2.dp), 12.sp) }
                Spacer(Modifier.height(8.dp))
                Txt(t("IEEE", "IEEE", "IEEE"), size = 11.sp, color = c.indigo, weight = FontWeight.Bold)
                d.thesisRefs.forEachIndexed { i, r -> Txt("[${i + 1}] $r", Modifier.padding(start = 10.dp, bottom = 2.dp), 12.sp) }
            }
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

/** Snapshot of the student's current screen inputs, injected as robot context. */
private fun advisorDataContext(d: AppData): String = buildString {
    fun line(label: String, value: String) { if (value.isNotBlank()) append(label).append(": ").append(value).append("\n") }
    line("Student", d.studentName)
    line("Matricule", d.matricule)
    line("Faculty", d.faculty)
    line("Specialty", d.specialty)
    line("Level", d.level)
    line("Supervisor", d.supervisorName)
    line("Company", d.companyName)
    line("Presentation title", d.presentationTitle)
    line("Thesis title", d.thesisTitle)
    line("Thesis problem", d.thesisProblem)
    if (d.thesisHypotheses.isNotEmpty()) line("Thesis hypotheses", d.thesisHypotheses.joinToString(" | "))
    if (d.modules.isNotEmpty()) line("Modules", d.modules.joinToString(" | ") { it.name + " (TD " + it.td + ", Exam " + it.exam + ")" })
    if (d.inventorProjects.isNotEmpty()) line("Inventor projects", d.inventorProjects.joinToString(" | ") { it.title })
    line("Certificate", d.cert?.let { it.code + " — " + it.score } ?: "")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AiAdvisorSheet(state: AppState, dest: Dest, onDismiss: () -> Unit) {
    val c = LocalAurora.current
    val lang = LocalLang.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val messages = remember { mutableStateListOf<Pair<Boolean, String>>() }
    var input by remember { mutableStateOf("") }
    val advisorScope = rememberCoroutineScope()
    var aiBusy by remember { mutableStateOf(false) }
    val msgAiThinking = t("جارٍ التفكير عبر Gemini…", "Réflexion via Gemini…", "Thinking via Gemini…")
    val msgMissingKeyBubble = t(
        "⚠️ وضع أونلاين مفعّل لكن مفتاح Gemini مفقود — أضفه من أيقونة السحابة أعلى الشاشة ثم حاول مجدداً.",
        "⚠️ Mode en ligne actif mais clé Gemini manquante — ajoutez-la via l'icône nuage en haut puis réessayez.",
        "⚠️ Online mode is on but the Gemini key is missing — add it via the cloud icon at the top, then try again."
    )
    val msgAiErrorPrefix = t("⚠️ خطأ Gemini: ", "⚠️ Erreur Gemini : ", "⚠️ Gemini error: ")
    val msgAiFormat = t("تعذّر قراءة رد Gemini — حاول مجدداً", "Réponse Gemini illisible — réessayez", "Could not read Gemini's reply — try again")
    val listState = rememberLazyListState()

    val (greeting, suggestions, branchPrompt) = branchContext(dest, state.data, lang)

    val greetingText = t(
        "$greeting\n$branchPrompt",
        "$greeting\n$branchPrompt",
        "$greeting\n$branchPrompt"
    )

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) listState.animateScrollToItem(messages.size - 1)
    }

    fun send(text: String) {
        if (text.isBlank() || aiBusy) return
        val question = text.trim()
        messages.add(Pair(true, question))
        input = ""
        if (state.isOnlineMode) {
            // Online mode: real multi-turn Gemini chat. Never substitute the
            // offline advisor silently — surface the actual error instead.
            if (state.userGeminiApiKey.isBlank()) {
                messages.add(Pair(false, msgMissingKeyBubble))
                return
            }
            val history = messages.dropLast(1).toList()
            val context = "Active screen: " + dest.name + " (" + branchPrompt + ")\n" +
                "Student's current screen data:\n" + advisorDataContext(state.data)
            aiBusy = true
            advisorScope.launch {
                val outcome = GeminiClient.chatOutcome(state.userGeminiApiKey, context, history, question)
                aiBusy = false
                messages.add(Pair(false, outcome.text ?: (msgAiErrorPrefix + (outcome.error ?: msgAiFormat))))
            }
        } else {
            val offline = branchReply(dest, question, state.data, lang) ?: Advisor.reply(question, state.data)
            messages.add(Pair(false, offline))
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = if (c.dark) androidx.compose.ui.graphics.Color(0xFF0F172A).copy(alpha = 0.86f) else androidx.compose.ui.graphics.Color.White.copy(alpha = 0.88f),
        contentColor = c.text,
        scrimColor = androidx.compose.ui.graphics.Color.Black.copy(alpha = if (c.dark) 0.42f else 0.30f),
        dragHandle = {
            Box(
                Modifier.padding(top = 10.dp).size(width = 36.dp, height = 5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(androidx.compose.ui.graphics.Color.White.copy(alpha = if (c.dark) 0.35f else 0.55f))
                    .border(1.dp, androidx.compose.ui.graphics.Color.White.copy(alpha = 0.25f), RoundedCornerShape(50))
            )
        }
    ) {
        Column(
            Modifier.fillMaxWidth().height(560.dp)
                .specularTopEdge(androidx.compose.ui.graphics.Color.White.copy(alpha = if (c.dark) 0.30f else 0.65f), androidx.compose.ui.graphics.Color.White.copy(alpha = if (c.dark) 0.08f else 0.25f))
                .navigationBarsPadding().imePadding().padding(horizontal = 16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Txt("🤖", size = 26.sp)
                Spacer(Modifier.width(8.dp))
                Column {
                    Txt(t("المرشد الجامعي الذكي", "Conseiller intelligent", "Smart university advisor"), size = 17.sp, weight = FontWeight.ExtraBold)
                    if (state.isOnlineMode && state.userGeminiApiKey.isBlank()) {
                        Txt(msgMissingKeyBubble, size = 11.sp, weight = FontWeight.Bold, color = c.bad)
                    } else {
                        Dim(
                            if (state.isOnlineMode) t("متصل بـ Gemini الذكي • وضع أونلاين", "Connecté à Gemini IA • mode en ligne", "Connected to Gemini AI • online mode")
                            else t("يعمل دون إنترنت • يقرأ بياناتك", "Hors-ligne • lit vos données", "Offline • reads your data"),
                            size = 11.sp
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            LazyColumn(Modifier.weight(1f).fillMaxWidth(), state = listState, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    Bubble(false, greetingText)
                }
                itemsIndexed(messages) { _, m -> Bubble(m.first, m.second) }
            }
            if (aiBusy) AiLoadingRow(msgAiThinking, Modifier.padding(bottom = 6.dp))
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

// ── Thesis helpers (Branch 5 — Thesis 1275) ──
private val COMPLEMENT_IDX: Set<Pair<Int, Int>> = setOf(
    0 to 1, 1 to 0,
    2 to 3, 3 to 2,
    4 to 6, 6 to 4,
    5 to 4, 4 to 5
)

private fun teamScore(ownIdx: Int, partnerIdx: Int): Pair<Int, String> {
    val same = ownIdx == partnerIdx
    val complementary = COMPLEMENT_IDX.contains(ownIdx to partnerIdx)
    val adjacent = kotlin.math.abs(ownIdx - partnerIdx) <= 2
    val score = when {
        same -> 35
        complementary -> 92
        adjacent -> 64
        else -> 42
    }
    val verdict = when {
        same -> "نفس التخصص — قد يتقاطع العمل؛ فكر في رافد"
        complementary -> "تخصصات تكاملية قوية"
        adjacent -> "تكامل متوسط — نقاط تماس جيدة"
        else -> "تخصصات متباعدة — فكر في مؤازر ثالث"
    }
    return score to verdict
}

private fun readinessOf(answer: String, context: String): Double {
    if (answer.isBlank()) return 0.0
    val words = answer.lowercase().split(Regex("\\s+")).filter { it.length > 2 }
    val ctxWords = context.lowercase().split(Regex("\\s+")).filter { it.length > 2 }
    val hits = words.count { w -> ctxWords.any { c -> c == w || c.contains(w) || w.contains(c) } }
    val ratio = if (words.isEmpty()) 0.0 else hits.toDouble() / words.size
    val base = answer.trim().length / 40.0
    return (base * 40 + ratio * 60).coerceIn(0.0, 20.0).let { if (it == 0.0) 1.0 else it }
}

private fun thesisLinked(hypothesis: String, problem: String): Boolean {
    if (problem.isBlank()) return false
    val hy = hypothesis.lowercase().split(Regex("\\s+")).filter { it.length > 2 }
    if (hy.isEmpty()) return false
    val prob = problem.lowercase()
    val hits = hy.count { w -> prob.contains(w) }
    return hits >= 1 || problem.length >= 30
}
