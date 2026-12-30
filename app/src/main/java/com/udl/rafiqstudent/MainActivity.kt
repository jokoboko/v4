package com.udl.rafiqstudent

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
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
import com.udl.rafiqstudent.ui.theme.toast
import com.udl.rafiqstudent.ui.theme.LocalHazeState
import com.udl.rafiqstudent.ui.theme.liquidGlass
import com.udl.rafiqstudent.ui.theme.specularTopEdge
import com.udl.rafiqstudent.ui.theme.AiLoadingRow
import com.udl.rafiqstudent.domain.GeminiClient
import dev.chrisbanes.haze.HazeState
import dev.chrisbanes.haze.hazeSource
import kotlin.math.abs
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val state = AppState(applicationContext)
        GeminiClient.initCache(applicationContext)
        setContent { RafiqApp(state) }
    }
}

// ── Two-page swipeable dock (4 branches per page) ────────────

private val DOCK_PAGE_1 = listOf(Dest.HOME, Dest.INVENTOR, Dest.ACADEMIA, Dest.INTERNSHIP)
private val DOCK_PAGE_2 = listOf(Dest.PITCH, Dest.EXPOSE, Dest.MARKET, Dest.LOGISTICS)
private val DOCK_PAGES = listOf(DOCK_PAGE_1, DOCK_PAGE_2)

internal fun destPage(dest: Dest): Int = if (dest in DOCK_PAGE_1) 0 else 1

/**
 * Glass-lens target offset for [selIndex] within its dock page: a plain
 * multiple of the tab width. Alignment.TopStart + Modifier.offset are
 * layout-direction aware, so this one formula is correct in LTR & RTL.
 * A negative index (dest lives on the other page) parks the lens at 0.
 */
internal fun dockLensTargetDp(selIndex: Int, itemWidth: Dp): Dp =
    if (selIndex < 0) 0.dp else itemWidth * selIndex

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
        var showModeSheet by remember { mutableStateOf(false) }
        val pager = rememberPagerState(pageCount = { DOCK_PAGES.size }, initialPage = 0)
        val coroutineScope = rememberCoroutineScope()
        val hazeState = remember { HazeState() }
        // Live backdrop blur is used on Android 13+ (API 33). Below that the
        // liquid-glass surfaces fall back to clean translucent fills.
        val blurState = if (Build.VERSION.SDK_INT >= 33) hazeState else null

        val view = LocalView.current
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !d.dark
                controller.isAppearanceLightNavigationBars = !d.dark
            }
        }

        // `dest` is the single source of truth for the active branch: any
        // change (dock tap, Home quick-access card, back behaviour) syncs the
        // dock pager to dest's page here, and the active tab + glass lens are
        // always derived from `dest` below.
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

        CompositionLocalProvider(LocalHazeState provides blurState) {
        AuroraBackground {
            if (!state.hasConfiguredMode) {
                ModeGateScreen(state)
            } else {
            Column(Modifier.fillMaxSize()) {
                TopBar(state, lang, role) { showModeSheet = true }

                // Floating glass back button (رجوع) at the top of the workspace
                Box(Modifier.fillMaxWidth().height(if (inWorkspace) 46.dp else 0.dp).padding(horizontal = 16.dp, vertical = 4.dp)) {
                    if (inWorkspace) {
                        Row(Modifier.clip(RoundedCornerShape(50))
                            .liquidGlass(blurState, RoundedCornerShape(50), tint = c.card.copy(alpha = 0.45f), fallback = c.card.copy(alpha = 0.78f), blurRadius = 12.dp)
                            .background(c.card.copy(alpha = 0.55f))
                            .specularTopEdge(Color.White.copy(alpha = if (c.dark) 0.35f else 0.7f), Color.White.copy(alpha = 0.12f))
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

                Box(Modifier.weight(1f).fillMaxWidth().then(if (blurState != null) Modifier.hazeSource(blurState) else Modifier).imePadding()) {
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
                            dest == Dest.INTERNSHIP -> InternshipScreen(state) { showModeSheet = true }
                            dest == Dest.PITCH -> Pitch1275Screen(state)
                            dest == Dest.EXPOSE -> ExposeScreen(state)
                            dest == Dest.MARKET -> MarketScreen(state)
                            dest == Dest.LOGISTICS -> LogisticsScreen(state)
                        }
                    }
                }
            }

            // ── Two-page swipeable liquid-glass dock + traveling lens ──
            // The dock shell is a frosted glass surface blurring the screen
            // layer behind it (Haze on API 33+, translucent below). The
            // active tab is a clear glass lens that springs between items,
            // stretching thinner the farther it still has to travel.
            Column(Modifier.align(Alignment.BottomCenter).fillMaxWidth().navigationBarsPadding()) {
                Box(
                    Modifier.fillMaxWidth().height(66.dp).padding(horizontal = 12.dp)
                        .shadow(14.dp, RoundedCornerShape(22.dp), ambientColor = Color(0x55000000), spotColor = Color(0x55000000))
                        .liquidGlass(
                            blurState, RoundedCornerShape(22.dp),
                            tint = if (c.dark) Color(0xFF111827).copy(alpha = 0.32f) else Color.White.copy(alpha = 0.38f),
                            fallback = if (c.dark) Color(0xFF16233C).copy(alpha = 0.88f) else Color.White.copy(alpha = 0.84f),
                            blurRadius = 18.dp
                        )
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    if (c.dark) Color(0xFF16233C).copy(alpha = 0.58f) else Color.White.copy(alpha = 0.64f),
                                    if (c.dark) Color(0xFF0F172A).copy(alpha = 0.50f) else Color(0xFFF1F5F9).copy(alpha = 0.56f)
                                )
                            )
                        )
                        .specularTopEdge(
                            bright = Color.White.copy(alpha = if (c.dark) 0.38f else 0.75f),
                            sheen = Color.White.copy(alpha = if (c.dark) 0.10f else 0.30f)
                        )
                        .border(1.dp, if (c.dark) Color.White.copy(alpha = 0.16f) else c.border, RoundedCornerShape(22.dp))
                ) {
                    HorizontalPager(pager, Modifier.fillMaxSize()) { page ->
                        val items = DOCK_PAGES[page]
                        BoxWithConstraints(Modifier.fillMaxSize()) {
                            val itemWidth = maxWidth / items.size
                            val selIndex = items.indexOf(dest)
                            // RTL-safe by construction: Alignment.TopStart and
                            // Modifier.offset already move from the layout-start
                            // edge (right in RTL, left in LTR), so the lens target
                            // is a plain multiple of the tab width. Manually
                            // inverting for RTL double-counts the direction and
                            // lands the lens one tab off in Arabic.
                            val lensTarget = dockLensTargetDp(selIndex, itemWidth)
                            // Spring travel: slight overshoot past the target
                            // end, then it settles back — the gel lens feel.
                            val lensOffset by animateDpAsState(
                                targetValue = lensTarget,
                                animationSpec = spring(dampingRatio = 0.45f, stiffness = Spring.StiffnessMediumLow),
                                label = "dockLensOffset"
                            )
                            // Longer + thinner while far from its target.
                            val remaining = abs((lensTarget - lensOffset) / itemWidth)
                            val stretch = (1f + remaining * 0.35f).coerceAtMost(1.3f)
                            val lensWidth = itemWidth * stretch
                            val lensHeight = (54.dp / (1f + (stretch - 1f) * 0.7f)).coerceAtLeast(42.dp)
                            if (selIndex >= 0) {
                                val glow = branchInfo(items[selIndex]).glow
                                val lensShape = RoundedCornerShape(18.dp)
                                Box(
                                    Modifier
                                        .align(Alignment.TopStart)
                                        .offset { IntOffset(lensOffset.roundToPx(), ((66.dp - lensHeight) / 2f).roundToPx()) }
                                        .width(lensWidth)
                                        .height(lensHeight)
                                        .shadow(10.dp, lensShape, ambientColor = glow.copy(alpha = 0.45f), spotColor = glow.copy(alpha = 0.35f))
                                        .liquidGlass(
                                            blurState, lensShape,
                                            tint = Color.White.copy(alpha = if (c.dark) 0.10f else 0.32f),
                                            fallback = Color.White.copy(alpha = if (c.dark) 0.14f else 0.50f),
                                            blurRadius = 10.dp
                                        )
                                        .background(
                                            Brush.verticalGradient(
                                                listOf(
                                                    Color.White.copy(alpha = if (c.dark) 0.26f else 0.55f),
                                                    glow.copy(alpha = if (c.dark) 0.20f else 0.16f)
                                                )
                                            )
                                        )
                                        .specularTopEdge(
                                            bright = Color.White.copy(alpha = if (c.dark) 0.55f else 0.9f),
                                            sheen = Color.White.copy(alpha = if (c.dark) 0.20f else 0.45f)
                                        )
                                        .border(1.dp, Color.White.copy(alpha = if (c.dark) 0.40f else 0.75f), lensShape)
                                )
                            }
                            Row(Modifier.fillMaxSize()) {
                                items.forEach { d ->
                                    val bi = branchInfo(d)
                                    val sel = d == dest
                                    Column(
                                        Modifier.weight(1f).fillMaxHeight()
                                            .semantics { selected = sel }
                                            .clickable {
                                                if (d == dest && inWorkspace) inWorkspace = false
                                                else dest = d.also { inWorkspace = false }
                                                coroutineScope.launch { pager.animateScrollToPage(destPage(d)) }
                                            },
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        SquircleIcon(bi.icon, size = 30.dp, active = sel, glow = bi.glow)
                                        Text(
                                            bi.dockLabel,
                                            fontSize = 9.sp,
                                            maxLines = 1,
                                            fontFamily = FontFamily.SansSerif,
                                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                                            color = if (sel) (if (c.dark) Color.White else c.text) else c.textDim,
                                            modifier = Modifier.padding(top = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
                // Live pagination dots (2)
                Row(
                    Modifier.fillMaxWidth().padding(top = 6.dp, bottom = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    repeat(DOCK_PAGES.size) { idx ->
                        Box(
                            Modifier
                                .testTag("dockPage$idx")
                                .padding(horizontal = 4.dp)
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(if (pager.currentPage == idx) c.coral else c.border)
                                .clickable { coroutineScope.launch { pager.animateScrollToPage(idx) } }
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
            if (showModeSheet) ModeSettingsSheet(state) { showModeSheet = false }
        }
        }
    }
}

// ── First-launch mode gate + persistent Mode & API-key sheet ─────

@Composable
private fun ModeGateScreen(state: AppState) {
    AuroraBackground {
        Column(
            Modifier.fillMaxSize().verticalScroll(rememberScrollState()).imePadding().navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Txt(
                text = t("اختر وضع تشغيل التطبيق", "Choisissez le mode de l'application", "Choose the app operating mode"),
                size = 24.sp, weight = FontWeight.ExtraBold, align = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(8.dp))
            Dim(
                t("يمكنك تغيير الوضع لاحقاً في أي وقت من أيقونة السحابة في الشريط العلوي.", "Modifiable à tout moment via l'icône nuage en haut.", "You can change this anytime from the cloud icon in the top bar."),
                Modifier.fillMaxWidth(), 13.sp, TextAlign.Center
            )
            Spacer(Modifier.height(18.dp))
            ModeCards(state, showClear = false, onDone = {})
            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ModeSettingsSheet(state: AppState, onDismiss: () -> Unit) {
    val c = LocalAurora.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = if (c.dark) Color(0xFF0F172A).copy(alpha = 0.86f) else Color.White.copy(alpha = 0.88f),
        contentColor = c.text,
        scrimColor = Color.Black.copy(alpha = if (c.dark) 0.42f else 0.30f),
        dragHandle = {
            Box(
                Modifier.padding(top = 10.dp).size(width = 36.dp, height = 5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = if (c.dark) 0.35f else 0.55f))
                    .border(1.dp, Color.White.copy(alpha = 0.25f), RoundedCornerShape(50))
            )
        }
    ) {
        Column(
            Modifier.fillMaxWidth()
                .specularTopEdge(Color.White.copy(alpha = if (c.dark) 0.30f else 0.65f), Color.White.copy(alpha = if (c.dark) 0.08f else 0.25f))
                .verticalScroll(rememberScrollState()).imePadding().navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
        ) {
            Txt(
                t("وضع التشغيل ومفتاح API الشخصي", "Mode et clé API personnelle", "Operating mode & personal API key"),
                size = 17.sp, weight = FontWeight.ExtraBold
            )
            Spacer(Modifier.height(10.dp))
            ModeCards(state, showClear = true, onDone = onDismiss)
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun ModeCards(state: AppState, showClear: Boolean, onDone: () -> Unit) {
    val ctx = LocalContext.current
    val c = LocalAurora.current
    var keyInput by remember { mutableStateOf(state.userGeminiApiKey) }
    val modeScope = rememberCoroutineScope()
    var testBusy by remember { mutableStateOf(false) }
    var testOk by remember { mutableStateOf<Boolean?>(null) }
    var testMsg by remember { mutableStateOf("") }
    val msgTestKeyMissing = t("الصق مفتاح API الخاص بك أولاً", "Collez d'abord votre clé API", "Paste your API key first")
    val msgTestingKey = t("جارٍ اختبار المفتاح عبر الخادم…", "Test de la clé via le serveur…", "Testing the key via the server…")
    val msgConnected = t("متصل بنجاح ✓", "Connecté avec succès ✓", "Connected successfully ✓")
    val msgTestFailed = t("فشل الاتصال — تحقق من المفتاح والإنترنت", "Échec de connexion — vérifiez la clé et Internet", "Connection failed — check the key and your connection")
    val msgEnterKey = t("الصق مفتاح API الخاص بك أولاً", "Collez votre clé API d'abord", "Paste your API key first")
    val msgKeySaved = t("تم حفظ المفتاح ✅", "Clé enregistrée ✅", "Key saved ✅")
    val msgCleared = t("تم مسح المفتاح — وضع أوفلاين", "Clé effacée — mode hors-ligne", "Key cleared — offline mode")
    val msgOffline = t("وضع أوفلاين مفعّل", "Mode hors-ligne activé", "Offline mode on")
    val msgOpenFailed = t("تعذّر فتح المتصفح", "Impossible d'ouvrir le navigateur", "Could not open the browser")
    val msgActiveServer = t("الخادم النشط: ", "Serveur actif : ", "Active server: ")
    val msgSelectServer = t("مزود الذكاء الاصطناعي (8 خوادم مجانية)", "Fournisseur IA (8 serveurs gratuits)", "AI provider (8 free servers)")
    // Effective server for the current field contents: known key prefixes
    // auto-detect; prefix-less keys (SambaNova, Z.ai) use the selector.
    val resolvedProvider = GeminiClient.resolveProvider(keyInput, state.selectedApiProvider)

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Card 1 — Offline
        GlassCard(padding = 16.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.CloudOff, null, tint = c.textDim, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Txt(t("وضع أوفلاين (بدون إنترنت)", "Mode hors-ligne", "Offline mode"), size = 16.sp, weight = FontWeight.Bold)
            }
            Spacer(Modifier.height(6.dp))
            Dim(t("كل الحاسبات والجداول والرسوم البيانية ومختبر المخترع وتصدير PDF/PPTX تعمل محلياً 100% دون إنترنت.", "Tous les calculs, tableaux, graphiques, le laboratoire et les exports PDF/PPTX fonctionnent 100% localement, sans internet.", "All calculators, tables, charts, the Inventor Lab and PDF/PPTX exports work 100% locally, no internet."), size = 12.sp)
            Spacer(Modifier.height(10.dp))
            AuroraButton(
                t("ابدأ أوفلاين", "Commencer hors-ligne", "Start offline"),
                { state.setOfflineMode(); toast(ctx, msgOffline); onDone() },
                Modifier.fillMaxWidth(), Icons.Rounded.CloudOff, filled = false
            )
        }

        // Card 2 — Smart Online (personal Gemini key)
        GlassCard(padding = 16.dp) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Cloud, null, tint = c.good, modifier = Modifier.size(22.dp))
                Spacer(Modifier.width(8.dp))
                Txt(t("وضع أونلاين الذكي (8 خوادم AI مجانية)", "Mode en ligne intelligent (8 serveurs IA gratuits)", "Smart Online mode (8 free AI servers)"), size = 16.sp, weight = FontWeight.Bold)
            }
            Spacer(Modifier.height(6.dp))
            Dim(t("الصق مفتاح API الشخصي — يُحفظ على جهازك فقط ولا يُشارك أبداً. يُكتشف المزوّد تلقائياً من بادئة المفتاح أو اختره يدوياً من القائمة أدناه.", "Collez votre clé API personnelle — stockée uniquement sur votre appareil. Le fournisseur est détecté automatiquement par le préfixe de la clé, ou choisissez-le ci-dessous.", "Paste your personal API key — stored only on your device, never shared. The provider is auto-detected from the key prefix, or pick it manually below."), size = 12.sp)
            Spacer(Modifier.height(10.dp))
            Txt(msgSelectServer, size = 12.sp, weight = FontWeight.Bold)
            GeminiClient.PROVIDERS.chunked(4).forEach { rowProviders ->
                Row(Modifier.fillMaxWidth().padding(top = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    rowProviders.forEach { prov ->
                        val isSel = prov.id == resolvedProvider.id
                        Box(
                            Modifier.weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (isSel) c.coral else if (c.dark) Color.White.copy(alpha = 0.08f) else Color.Black.copy(alpha = 0.05f))
                                .border(1.dp, if (isSel) c.coral else c.border, RoundedCornerShape(10.dp))
                                .clickable { state.setApiProvider(prov.id); testOk = null; testMsg = "" }
                                .padding(vertical = 7.dp, horizontal = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                prov.shortName, fontSize = 9.sp, maxLines = 1,
                                fontFamily = FontFamily.SansSerif,
                                fontWeight = if (isSel) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSel) Color.White else c.text
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            OutlinedTextField(
                value = keyInput,
                onValueChange = { v ->
                    keyInput = v; testOk = null; testMsg = ""
                    GeminiClient.detectProviderByPrefix(v)?.let { detected ->
                        if (detected.id != state.selectedApiProvider) state.setApiProvider(detected.id)
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                label = { Text(t("مفتاح API الشخصي (Gemini AIza... أو Groq gsk_...)", "Clé API personnelle (Gemini AIza... ou Groq gsk_...)", "Personal API key (Gemini AIza... or Groq gsk_...)"), fontSize = 12.sp, fontFamily = FontFamily.SansSerif) },
                singleLine = true,
                visualTransformation = PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password)
            )
            Spacer(Modifier.height(8.dp))
            Box(
                Modifier.fillMaxWidth().clip(RoundedCornerShape(10.dp))
                    .background(if (c.dark) Color.White.copy(alpha = 0.07f) else Color.Black.copy(alpha = 0.05f))
                    .border(1.dp, c.border, RoundedCornerShape(10.dp))
                    .padding(horizontal = 10.dp, vertical = 7.dp)
            ) {
                Text(
                    msgActiveServer + resolvedProvider.endpoint,
                    fontSize = 10.sp, maxLines = 2, fontFamily = FontFamily.SansSerif, color = c.textDim
                )
            }
            Spacer(Modifier.height(8.dp))
            AuroraButton(
                t("احصل على مفتاح API مجاني", "Obtenir une clé API gratuite", "Get a free API key"),
                {
                    try {
                        val url = GeminiClient.resolveProvider(keyInput, state.selectedApiProvider).getKeyUrl
                        ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                    } catch (e: Exception) {
                        toast(ctx, msgOpenFailed)
                    }
                },
                Modifier.fillMaxWidth(), Icons.Rounded.ArrowForward, filled = false
            )
            Spacer(Modifier.height(8.dp))
            // Test Key: sends "Say OK" with the typed (not yet saved) key.
            AuroraButton(
                t("اختبار المفتاح (Test Key)", "Tester la clé (Test Key)", "Test Key"),
                {
                    val key = GeminiClient.sanitizeKey(keyInput)
                    if (key.isEmpty()) {
                        testOk = false; testMsg = msgTestKeyMissing
                    } else {
                        testBusy = true; testOk = null; testMsg = ""
                        modeScope.launch {
                            val r = GeminiClient.testKey(key)
                            testBusy = false
                            if (r.ok && r.text?.contains("OK", ignoreCase = true) == true) {
                                val serverName = GeminiClient.resolveProvider(key, state.selectedApiProvider).name
                                testOk = true; testMsg = "$msgConnected ($serverName)"
                            } else {
                                testOk = false; testMsg = r.error ?: r.text ?: msgTestFailed
                            }
                        }
                    }
                },
                Modifier.fillMaxWidth(), Icons.Rounded.Cloud, filled = false, enabled = !testBusy
            )
            if (testBusy) AiLoadingRow(msgTestingKey, Modifier.padding(top = 8.dp))
            testOk?.let { ok ->
                Spacer(Modifier.height(8.dp))
                Txt(testMsg, size = 13.sp, weight = FontWeight.Bold, color = if (ok) c.good else c.bad)
            }
            Spacer(Modifier.height(8.dp))
            AuroraButton(
                t("حفظ المفتاح والبدء", "Enregistrer la clé et commencer", "Save key & start"),
                {
                    if (keyInput.isBlank()) toast(ctx, msgEnterKey)
                    else {
                        GeminiClient.detectProviderByPrefix(keyInput)?.let { state.setApiProvider(it.id) }
                        if (state.setOnlineMode(keyInput)) { toast(ctx, msgKeySaved); onDone() }
                    }
                },
                Modifier.fillMaxWidth(), Icons.Rounded.Cloud
            )
            if (showClear && state.userGeminiApiKey.isNotBlank()) {
                Spacer(Modifier.height(8.dp))
                AuroraButton(
                    t("مسح المفتاح والعودة أوفلاين", "Effacer la clé et revenir hors-ligne", "Clear key & go offline"),
                    { state.clearGeminiApiKey(); keyInput = ""; toast(ctx, msgCleared) },
                    Modifier.fillMaxWidth(), filled = false
                )
            }
        }
    }
}

@Composable
private fun OverviewCard(info: BranchInfo, onStart: () -> Unit) {
    val c = LocalAurora.current
    GlassCard(padding = 22.dp, clear = true) {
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
private fun TopBar(state: AppState, lang: AppLang, role: AppRole, onModeClick: () -> Unit = {}) {
    val d = state.data
    val c = LocalAurora.current
    val blurState = LocalHazeState.current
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
                Modifier.clip(RoundedCornerShape(50))
                    .liquidGlass(blurState, RoundedCornerShape(50), tint = c.indigo.copy(alpha = 0.18f), fallback = c.indigo.copy(alpha = 0.30f), blurRadius = 10.dp)
                    .background(c.indigo.copy(alpha = 0.18f))
                    .border(1.dp, c.indigo.copy(alpha = 0.5f), RoundedCornerShape(50))
                    .specularTopEdge(Color.White.copy(alpha = 0.30f), Color.White.copy(alpha = 0.10f))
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
            Modifier.clip(CircleShape)
                .liquidGlass(blurState, CircleShape, tint = c.coral.copy(alpha = 0.20f), fallback = c.coral.copy(alpha = 0.32f), blurRadius = 10.dp)
                .background(c.coral.copy(alpha = 0.2f))
                .border(1.dp, c.coral.copy(alpha = 0.6f), CircleShape)
                .specularTopEdge(Color.White.copy(alpha = 0.35f), Color.White.copy(alpha = 0.12f))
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

        // Mode & personal API key (Online cloud / Offline cloud-off)
        Box(
            Modifier.clip(RoundedCornerShape(50))
                .liquidGlass(
                    blurState, RoundedCornerShape(50),
                    tint = if (state.isOnlineMode) c.good.copy(alpha = 0.18f) else c.border.copy(alpha = 0.35f),
                    fallback = if (state.isOnlineMode) c.good.copy(alpha = 0.30f) else c.card.copy(alpha = 0.70f),
                    blurRadius = 10.dp
                )
                .background(if (state.isOnlineMode) c.good.copy(alpha = 0.18f) else c.border.copy(alpha = 0.35f))
                .border(1.dp, if (state.isOnlineMode) c.good.copy(alpha = 0.55f) else c.border, RoundedCornerShape(50))
                .specularTopEdge(Color.White.copy(alpha = 0.30f), Color.White.copy(alpha = 0.10f))
                .clickable { onModeClick() }.padding(horizontal = 9.dp, vertical = 7.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (state.isOnlineMode) Icons.Rounded.Cloud else Icons.Rounded.CloudOff,
                    t("إعدادات الوضع والمفتاح", "Paramètres du mode et de la clé", "Mode & key settings"),
                    tint = if (state.isOnlineMode) c.good else c.textDim, modifier = Modifier.size(16.dp)
                )
                Spacer(Modifier.width(5.dp))
                Box(
                    Modifier.size(8.dp).clip(CircleShape)
                        .background(if (state.isOnlineMode) Color(0xFF22D3EE) else c.textDim.copy(alpha = 0.5f))
                )
            }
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
