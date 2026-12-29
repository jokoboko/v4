package com.udl.rafiqstudent

import android.app.Activity
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material.icons.rounded.Scale
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import kotlinx.coroutines.launch
import com.udl.rafiqstudent.data.AppLang
import com.udl.rafiqstudent.data.AppRole
import com.udl.rafiqstudent.data.AppState
import com.udl.rafiqstudent.ui.screens.AcademiaScreen
import com.udl.rafiqstudent.ui.screens.AiAdvisorSheet
import com.udl.rafiqstudent.ui.screens.Dest
import com.udl.rafiqstudent.ui.screens.ExposeScreen
import com.udl.rafiqstudent.ui.screens.HomeScreen
import com.udl.rafiqstudent.ui.screens.IconBtn
import com.udl.rafiqstudent.ui.screens.InternshipScreen
import com.udl.rafiqstudent.ui.screens.InventorLabScreen
import com.udl.rafiqstudent.ui.screens.LogisticsScreen
import com.udl.rafiqstudent.ui.screens.MarketScreen
import com.udl.rafiqstudent.ui.screens.Pitch1275Screen
import com.udl.rafiqstudent.ui.theme.AuroraBackground
import com.udl.rafiqstudent.ui.theme.AuroraTheme
import com.udl.rafiqstudent.ui.theme.LocalAurora
import com.udl.rafiqstudent.ui.theme.SquircleIcon
import com.udl.rafiqstudent.ui.theme.Txt
import com.udl.rafiqstudent.ui.theme.Dim
import com.udl.rafiqstudent.ui.theme.GlassCard
import com.udl.rafiqstudent.ui.theme.AuroraButton
import com.udl.rafiqstudent.ui.theme.t

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val state = AppState(applicationContext)
        setContent { RafiqApp(state) }
    }
}

// ── Two-page swipeable dock (4 branches per page) ────────────

private val DOCK_PAGE_1 = listOf(Dest.HOME, Dest.INVENTOR, Dest.ACADEMIA, Dest.INTERNSHIP)
private val DOCK_PAGE_2 = listOf(Dest.PITCH, Dest.EXPOSE, Dest.MARKET, Dest.LOGISTICS)
private val DOCK_PAGES = listOf(DOCK_PAGE_1, DOCK_PAGE_2)

private fun destPage(dest: Dest): Int = if (dest in DOCK_PAGE_1) 0 else 1

private val GOLD = Color(0xFFF59E0B)
private val VIOLET = Color(0xFF818CF8)

internal data class BranchInfo(
    val dest: Dest,
    val dockLabel: String,
    val title: String,
    val tagline: String,
    val bullets: List<String>,
    val icon: ImageVector,
    val glow: Color
)

@Composable
private fun branchInfo(dest: Dest): BranchInfo {
    return when (dest) {
        Dest.HOME -> BranchInfo(
            dest, "الرئيسية",
            t("الرئيسية ومسار الطالب", "Accueil & parcours", "Home & roadmap"),
            t("مسارات الطالب الجديد + المنحة", "Parcours nouvel étudiant", "New student path & scholarship"),
            listOf(
                t("مسار 5 خطوات + الوثائق المطلوبة لكل خطوة", "5 étapes + documents requis", "5-step path + required documents"),
                t("حاسبة الأهلية: الإيواء والنقل والمنحة", "Éligibilité: logement, transport, bourse", "Eligibility: housing, transport, scholarship"),
                t("الملف الشخصي + النسخ الاحتياطي والاستعادة", "Profil + sauvegarde", "Profile + backup & restore")
            ),
            Icons.Rounded.Home, GOLD
        )
        Dest.INVENTOR -> BranchInfo(
            dest, "المخترع",
            t("مختبر المخترع الذكي", "Laboratoire de l'inventeur", "AI Inventor Lab"),
            t("Pensée première + 7 outils", "Pensée première + 7 outils", "First principles + 7 tools"),
            listOf(
                t("صائد المشكلات + أسئلة الجذور", "Chasseur de problèmes", "Problem Hunter + root-cause"),
                t("محرك TRIZ/SCAMPER + ماذا-لو", "TRIZ/SCAMPER + What-If", "TRIZ/SCAMPER fusion + What-If"),
                t("نمذجة سريعة + غرفة 3 خبراء + INAPI", "Prototype + 3 agents + INAPI", "Rapid prototyping + 3-agent room + INAPI")
            ),
            Icons.Rounded.Lightbulb, VIOLET
        )
        Dest.ACADEMIA -> BranchInfo(
            dest, "الأكاديميا",
            t("الحقيبة الأكاديمية", "Portefeuille académique", "Academic toolkit"),
            t("LMD الذكي + مُجدِّل الامتحانات", "LMD intelligent + planning", "Smart LMD + exam scheduler"),
            listOf(
                t("حاسبة LMD بأوزان (40/60 و 50/50 وامتحان)", "Calcul LMD pondéré", "Weighted LMD calculator"),
                t("مُجدِّل الامتحانات بالفهرس الموزون", "Planning pondéré", "Priority exam scheduler"),
                t("محوّل المحاضرات → ملخص + خرائط + QCM", "Résumé & flashcards", "Lecture → summary + flashcards + QCM")
            ),
            Icons.Rounded.School, GOLD
        )
        Dest.INTERNSHIP -> BranchInfo(
            dest, "التربصات",
            t("التربصات والكفاءات", "Stages & compétences", "Internships & skills"),
            t("عروض + اختبار تكيفي + طلب A4", "Offres + test adaptatif", "Offers + adaptive test + A4 request"),
            listOf(
                t("عروض ENIE وسونلغاز والبنوك", "ENIE, Sonelgaz, banques", "ENIE, Sonelgaz, banks"),
                t("اختبار كفاءة تكيفي بشهادة موثّقة", "Test adaptatif + certificat", "Adaptive test + verified certificate"),
                t("طلب تربص A4 رسمياً (صفحتان)", "Demande A4 officielle", "2-page formal A4 request")
            ),
            Icons.Rounded.Work, VIOLET
        )
        Dest.PITCH -> BranchInfo(
            dest, "التخرج 1275",
            t("مذكرات التخرج والقرار 1275", "Thèse & décision 1275", "Thesis & Decree 1275"),
            t("فرق + لجنة مناقشة + منهجية", "Équipes + jury + méthodologie", "Teams + jury + methodology"),
            listOf(
                t("مُطابِق الفرق بالتنوع المهاري", "Matching d'équipes", "Skill-complementarity team matcher"),
                t("محاكي لجنة المناقشة (مشرف/لجنة)", "Simulation du jury", "Defense jury simulator"),
                t("مرشدي المنهجية + صيغ APA/IEEE", "Méthodologie + APA/IEEE", "Methodology checker + APA/IEEE citations")
            ),
            Icons.Rounded.Scale, GOLD
        )
        Dest.EXPOSE -> BranchInfo(
            dest, "مُعرِض",
            t("مُعرِض — صانع العروض", "Mu'ridh", "Mu'ridh — Presentation maker"),
            t("تصدير HTML / PPTX / PDF", "Export HTML / PPTX / PDF", "HTML / PPTX / PDF export"),
            listOf(
                t("WCAG AAA عالي التباين", "Contraste WCAG AAA", "WCAG AAA high contrast"),
                t("عرض كامل الذكاء (إخفاء تلقائي)", "Mode plein écran intelligent", "Intelligent fullscreen (auto-hide)"),
                t("تصدير HTML مُسبَق + PPTX + PDF", "Export HTML/PPTX/PDF", "Offline HTML + PPTX + landscape PDF")
            ),
            Icons.Rounded.Slideshow, VIOLET
        )
        Dest.MARKET -> BranchInfo(
            dest, "السوق",
            t("السوق والمحفظة الرقمية", "Marché & portefeuille", "Marketplace & digital wallet"),
            t("80/20 + وسيط الخدمات", "80/20 + escrow", "80/20 + escrow micro-gigs"),
            listOf(
                t("محفظة رقمية بتقسيم 80/20", "Portefeuille 80/20", "80/20 revenue split + ONDA"),
                t("سوق الخدمات المصغرة (escrow)", "Services micro-gigs (escrow)", "Escrow micro-gigs"),
                t("بورصة الأدوات والمراجع", "Bourse des outils", "Tools & reference exchange")
            ),
            Icons.Rounded.ShoppingBag, GOLD
        )
        Dest.LOGISTICS -> BranchInfo(
            dest, "المرافق",
            t("المرافق والخدمات الإدارية", "Services & administratif", "Logistics & admin"),
            t("GPS + راصد النقل + A4", "GPS + transport + A4", "GPS + transport tracker + A4"),
            listOf(
                t("28+ مرفقاً بدقة GPS", "28+ services GPS", "28+ facilities with GPS"),
                t("راصد النقل الجامعي المُتشارك", "Suivi du transport", "Community transport tracker"),
                t("مولّد مراسلات A4 رسمية", "Formulaires A4", "Admin A4 letter generator")
            ),
            Icons.Rounded.Apartment, VIOLET
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun RafiqApp(state: AppState) {
    val d = state.data
    val lang = AppLang.from(d.lang)
    val role = AppRole.from(d.role)

    AuroraTheme(dark = d.dark, lang = lang, role = role) {
        val c = LocalAurora.current
        var dest by remember { mutableStateOf(Dest.HOME) }
        var inWorkspace by remember { mutableStateOf(false) }
        var showAi by remember { mutableStateOf(false) }
        val pager = rememberPagerState(pageCount = { DOCK_PAGES.size }, initialPage = 0)
        val coroutineScope = rememberCoroutineScope()

        val view = LocalView.current
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !d.dark
                controller.isAppearanceLightNavigationBars = !d.dark
            }
        }

        androidx.compose.runtime.LaunchedEffect(dest) {
            pager.animateScrollToPage(destPage(dest))
        }

        fun enterWorkspace(branch: Dest) { dest = branch; inWorkspace = true }

        BackHandler {
            when {
                inWorkspace -> inWorkspace = false
                dest != Dest.HOME -> { dest = Dest.HOME }
            }
        }

        val info = branchInfo(dest)

        AuroraBackground {
            Column(Modifier.fillMaxSize()) {
                TopBar(state, lang, role)

                // Floating glass back button (رجوع) at the top of the workspace
                Box(Modifier.fillMaxWidth().height(if (inWorkspace) 46.dp else 0.dp).padding(horizontal = 16.dp, vertical = 4.dp)) {
                    if (inWorkspace) {
                        Row(Modifier.clip(RoundedCornerShape(50))
                            .background(c.card.copy(alpha = 0.72f))
                            .border(1.dp, c.border, RoundedCornerShape(50))
                            .clickable { inWorkspace = false }
                            .padding(horizontal = 16.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically) {
                            androidx.compose.material3.Icon(Icons.Rounded.ArrowForward, null, tint = c.coral, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Txt(t("رجوع", "Retour", "Back"), size = 12.sp, weight = FontWeight.Bold)
                        }
                    }
                }

                Box(Modifier.weight(1f).fillMaxWidth().imePadding()) {
                    AnimatedContent(
                        targetState = "$dest/$inWorkspace",
                        transitionSpec = { fadeIn(tween(230)) togetherWith fadeOut(tween(160)) },
                        label = "screens"
                    ) { target ->
                        when {
                            !inWorkspace -> {
                                Box(Modifier.fillMaxSize().padding(horizontal = 20.dp), contentAlignment = Alignment.Center) {
                                    OverviewCard(info = info, onStart = { inWorkspace = true })
                                }
                            }
                            dest == Dest.HOME -> HomeScreen(state) { enterWorkspace(it) }
                            dest == Dest.INVENTOR -> InventorLabScreen(state, onExportToPresenter = { enterWorkspace(Dest.EXPOSE) })
                            dest == Dest.ACADEMIA -> AcademiaScreen(state)
                            dest == Dest.INTERNSHIP -> InternshipScreen(state)
                            dest == Dest.PITCH -> Pitch1275Screen(state)
                            dest == Dest.EXPOSE -> ExposeScreen(state)
                            dest == Dest.MARKET -> MarketScreen(state)
                            dest == Dest.LOGISTICS -> LogisticsScreen(state)
                        }
                    }
                }
            }

            // ── Two-page swipeable frosted dock + live pagination dots ──
            Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().navigationBarsPadding()) {
                Box(
                    Modifier.fillMaxWidth().height(66.dp).padding(horizontal = 12.dp)
                        .shadow(14.dp, RoundedCornerShape(22.dp), ambientColor = Color(0x55000000), spotColor = Color(0x55000000))
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    if (c.dark) Color(0xFF16233C) else Color.White,
                                    if (c.dark) Color(0xFF0F172A) else Color(0xFFF1F5F9)
                                )
                            )
                        )
                        .border(1.dp, c.border, RoundedCornerShape(22.dp))
                ) {
                    HorizontalPager(pager, Modifier.fillMaxSize()) { page ->
                        Row(Modifier.fillMaxSize()) {
                            DOCK_PAGES[page].forEach { d ->
                                val bi = branchInfo(d)
                                val sel = d == dest
                                Column(
                                    Modifier.weight(1f).fillMaxHeight()
                                        .clickable {
                                            if (d == dest && inWorkspace) inWorkspace = false
                                            else dest = d.also { inWorkspace = false }
                                            coroutineScope.launch { pager.animateScrollToPage(destPage(dest)) }
                                        },
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = androidx.compose.foundation.layout.Arrangement.Center
                                ) {
                                    SquircleIcon(bi.icon, size = 30.dp, active = sel, glow = bi.glow)
                                    Text(
                                        bi.dockLabel,
                                        fontSize = 9.sp,
                                        maxLines = 1,
                                        fontFamily = FontFamily.SansSerif,
                                        fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                                        color = if (sel) Color.White else c.textDim,
                                        modifier = Modifier.padding(top = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                }
                // Live pagination dots (2)
                Row(
                    Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 10.dp),
                    horizontalArrangement = androidx.compose.foundation.layout.Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(DOCK_PAGES.size) { i ->
                        Box(
                            Modifier
                                .padding(horizontal = 4.dp)
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (pager.currentPage == i) c.coral else c.border)
                                .clickable { coroutineScope.launch { pager.animateScrollToPage(i) } }
                        )
                    }
                }
            }

            // Floating AI robot (context-aware)
            FloatingActionButton(
                onClick = { showAi = true },
                containerColor = c.coral,
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 18.dp, bottom = 108.dp)
            ) {
                Text("🤖", fontSize = 26.sp)
            }

            if (showAi) AiAdvisorSheet(state, dest) { showAi = false }
        }
    }
}

@Composable
private fun OverviewCard(info: BranchInfo, onStart: () -> Unit) {
    val c = LocalAurora.current
    GlassCard(padding = 22.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SquircleIcon(info.icon, size = 62.dp, active = true, glow = info.glow)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Txt(info.title, size = 22.sp, weight = FontWeight.ExtraBold)
                Dim(info.tagline, Modifier.padding(top = 2.dp), 12.sp)
            }
        }
        Spacer(Modifier.height(14.dp))
        info.bullets.forEach { bullet ->
            Row(verticalAlignment = Alignment.Top, horizontalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(10.dp)) {
                Txt("✦", size = 14.sp, weight = FontWeight.Bold, color = info.glow)
                Txt(bullet, size = 14.sp, weight = FontWeight.Medium)
            }
            Spacer(Modifier.height(8.dp))
        }
        Spacer(Modifier.height(8.dp))
        AuroraButton(t("ابدأ • Start", "Commencer • Start", "Start • Démarrer"), onStart, Modifier.fillMaxWidth(), Icons.Rounded.ArrowForward)
    }
}

@Composable
private fun TopBar(state: AppState, lang: AppLang, role: AppRole) {
    val d = state.data
    val c = LocalAurora.current
    var roleMenu by remember { mutableStateOf(false) }

    Row(
        Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Txt(t("رفيق الطالب SBA", "Rafiq Étudiant SBA", "Rafiq Student SBA"), size = 17.sp, weight = FontWeight.ExtraBold, maxLines = 1)
            Txt("UDL • Djillali Liabès", size = 10.sp, color = c.textDim, maxLines = 1)
        }

        // Role switcher (RBAC)
        Box {
            Row(
                Modifier.clip(RoundedCornerShape(50)).background(c.indigo.copy(alpha = 0.18f))
                    .border(1.dp, c.indigo.copy(alpha = 0.5f), RoundedCornerShape(50))
                    .clickable { roleMenu = true }.padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(role.emoji, fontSize = 14.sp)
                Spacer(Modifier.width(4.dp))
                Txt(role.label(lang), size = 11.sp, weight = FontWeight.Bold, maxLines = 1)
            }
            DropdownMenu(expanded = roleMenu, onDismissRequest = { roleMenu = false }) {
                AppRole.values().forEach { r ->
                    DropdownMenuItem(
                        text = { Text(r.emoji + "  " + r.label(lang), fontFamily = FontFamily.SansSerif) },
                        onClick = {
                            state.update { copy(role = r.name) }
                            roleMenu = false
                        }
                    )
                }
            }
        }

        Spacer(Modifier.width(8.dp))

        // Language switcher AR → FR → EN
        Box(
            Modifier.clip(CircleShape).background(c.coral.copy(alpha = 0.2f))
                .border(1.dp, c.coral.copy(alpha = 0.6f), CircleShape)
                .clickable {
                    val next = AppLang.values()[(lang.ordinal + 1) % AppLang.values().size]
                    state.update { copy(lang = next.code) }
                }
                .padding(horizontal = 11.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Txt(lang.code.uppercase(), size = 12.sp, weight = FontWeight.ExtraBold, color = c.coral)
        }

        Spacer(Modifier.width(8.dp))

        // Light / dark toggle (persisted)
        IconBtn(
            if (d.dark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
            { state.update { copy(dark = !dark) } },
            c.gold, 36
        )
    }
}
