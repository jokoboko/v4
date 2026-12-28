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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apartment
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Send
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Slideshow
import androidx.compose.material.icons.rounded.Work
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.udl.rafiqstudent.data.AppLang
import com.udl.rafiqstudent.data.AppRole
import com.udl.rafiqstudent.data.AppState
import com.udl.rafiqstudent.data.ConnectivityObserver
import com.udl.rafiqstudent.data.NetworkStatus
import com.udl.rafiqstudent.data.rememberNetworkStatus
import com.udl.rafiqstudent.ui.screens.AcademiaScreen
import com.udl.rafiqstudent.ui.screens.AiAdvisorSheet
import com.udl.rafiqstudent.ui.screens.AiAssistantScreen
import com.udl.rafiqstudent.ui.screens.Dest
import com.udl.rafiqstudent.ui.screens.ExposeScreen
import com.udl.rafiqstudent.ui.screens.HomeScreen
import com.udl.rafiqstudent.ui.screens.IconBtn
import com.udl.rafiqstudent.ui.screens.InternshipScreen
import com.udl.rafiqstudent.ui.screens.LogisticsScreen
import com.udl.rafiqstudent.ui.screens.MarketScreen
import com.udl.rafiqstudent.ui.screens.Pitch1275Screen
import com.udl.rafiqstudent.ui.screens.RoadmapScreen
import com.udl.rafiqstudent.ui.theme.AuroraBackground
import com.udl.rafiqstudent.ui.theme.AuroraTheme
import com.udl.rafiqstudent.ui.theme.ConnectivityBanner
import com.udl.rafiqstudent.ui.theme.DockItem
import com.udl.rafiqstudent.ui.theme.FloatingBottomDock
import com.udl.rafiqstudent.ui.theme.LocalAurora
import com.udl.rafiqstudent.ui.theme.Txt
import com.udl.rafiqstudent.ui.theme.WebResourcesSheet
import com.udl.rafiqstudent.ui.theme.t

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val state = AppState(applicationContext)
        setContent { RafiqApp(state) }
    }
}

private val DOCK_DESTS = listOf(
    Dest.HOME, Dest.INTERNSHIP, Dest.EXPOSE, Dest.ACADEMIA, Dest.MARKET, Dest.ROADMAP, Dest.LOGISTICS, Dest.AI_ASSISTANT
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RafiqApp(state: AppState) {
    val d = state.data
    val lang = AppLang.from(d.lang)
    val role = AppRole.from(d.role)

    AuroraTheme(dark = d.dark, lang = lang, role = role) {
        val c = LocalAurora.current
        var dest by remember { mutableStateOf(Dest.HOME) }
        var showAi by remember { mutableStateOf(false) }
        var showWeb by remember { mutableStateOf(false) }

        // Offline-first: single source of truth for connectivity.
        val context = LocalContext.current
        val observer = remember { ConnectivityObserver(context) }
        val status by rememberNetworkStatus(observer)

        // Auto-sync: whenever we come back online with queued changes, flush
        // the offline queue to the backend.
        LaunchedEffect(status) {
            if (status == NetworkStatus.ONLINE && state.hasPendingSync) {
                state.syncNow()
            }
        }

        val view = LocalView.current
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !d.dark
                controller.isAppearanceLightNavigationBars = !d.dark
            }
        }

        BackHandler(enabled = dest != Dest.HOME) { dest = Dest.HOME }

        val dockItems = listOf(
            DockItem(t("الرئيسية", "Accueil", "Home"), Icons.Rounded.Home),
            DockItem(t("التربصات", "Stages", "Interns"), Icons.Rounded.Work),
            DockItem(t("مُعرِض", "Mu'ridh", "Mu'ridh"), Icons.Rounded.Slideshow),
            DockItem(t("الأكاديميا", "Académie", "Academia"), Icons.Rounded.School),
            DockItem(t("السوق", "Marché", "Market"), Icons.Rounded.ShoppingBag),
            DockItem(t("المنحة", "Bourse", "Grant"), Icons.Rounded.Payments),
            DockItem(t("المرافق", "Services", "Places"), Icons.Rounded.Apartment),
            DockItem(t("المساعد", "Assistant", "Assistant"), Icons.Rounded.Send)
        )

        AuroraBackground {
            Column(Modifier.fillMaxSize()) {
                TopBar(state, lang, role, onOpenWeb = { showWeb = true })
                ConnectivityBanner(
                    status = status,
                    hasPendingSync = state.hasPendingSync,
                    lastSyncedAt = state.lastSyncedAt
                )
                Box(Modifier.weight(1f).fillMaxWidth().imePadding()) {
                    AnimatedContent(
                        targetState = dest,
                        transitionSpec = { fadeIn(tween(240)) togetherWith fadeOut(tween(160)) },
                        label = "screens"
                    ) { target ->
                        when (target) {
                            Dest.HOME -> HomeScreen(state) { dest = it }
                            Dest.INTERNSHIP -> InternshipScreen(state)
                            Dest.EXPOSE -> ExposeScreen(state)
                            Dest.ACADEMIA -> AcademiaScreen(state)
                            Dest.MARKET -> MarketScreen(state)
                            Dest.ROADMAP -> RoadmapScreen(state)
                            Dest.LOGISTICS -> LogisticsScreen(state)
                            Dest.AI_ASSISTANT -> AiAssistantScreen(state, status)
                            Dest.PITCH -> Pitch1275Screen(state)
                        }
                    }
                }
            }

            FloatingBottomDock(
                items = dockItems,
                selected = DOCK_DESTS.indexOf(dest),
                onSelect = { dest = DOCK_DESTS[it] },
                modifier = Modifier.align(Alignment.BottomCenter)
            )

            FloatingActionButton(
                onClick = { showAi = true },
                containerColor = c.coral,
                shape = CircleShape,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .navigationBarsPadding()
                    .padding(end = 18.dp, bottom = 94.dp)
            ) {
                Text("🤖", fontSize = 26.sp)
            }

            if (showAi) AiAdvisorSheet(state) { showAi = false }
            if (showWeb) WebResourcesSheet(status = status) { showWeb = false }
        }
    }
}

@Composable
private fun TopBar(state: AppState, lang: AppLang, role: AppRole, onOpenWeb: () -> Unit) {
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

        // Web resources (offline-capable WebView)
        IconBtn(Icons.Rounded.Language, onOpenWeb, c.indigo, 36)

        Spacer(Modifier.width(8.dp))

        // Light / dark toggle (persisted)
        IconBtn(
            if (d.dark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
            { state.update { copy(dark = !dark) } },
            c.gold, 36
        )
    }
}
