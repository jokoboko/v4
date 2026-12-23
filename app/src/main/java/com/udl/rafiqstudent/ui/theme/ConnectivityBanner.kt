package com.udl.rafiqstudent.ui.theme

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.udl.rafiqstudent.data.NetworkStatus
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Clean, slim status strip injected directly under the TopBar. It reflects the
 * live [NetworkStatus] plus the offline sync queue:
 *
 *  - OFFLINE            → red, "Offline — changes saved locally"
 *  - ONLINE + pending   → gold, "Syncing your changes…"
 *  - ONLINE + synced    → green, "Online • All changes synced"
 *
 * The banner is always visible (it is the app's connectivity indicator) but
 * stays visually quiet: a single row, small type, translucent background.
 */
@Composable
fun ConnectivityBanner(
    status: NetworkStatus,
    hasPendingSync: Boolean,
    lastSyncedAt: Long,
    modifier: Modifier = Modifier
) {
    val c = LocalAurora.current

    val (bg, fg, icon, label) = when {
        status == NetworkStatus.OFFLINE -> Quad(
            c.bad.copy(alpha = if (c.dark) 0.22f else 0.14f),
            c.bad,
            Icons.Rounded.WifiOff,
            t("غير متصل — التغييرات محفوظة محلياً", "Hors ligne — modifications enregistrées", "Offline — changes saved locally")
        )
        hasPendingSync -> Quad(
            c.gold.copy(alpha = if (c.dark) 0.20f else 0.16f),
            c.gold,
            Icons.Rounded.Sync,
            t("جارٍ مزامنة تغييراتك…", "Synchronisation de vos modifications…", "Syncing your changes…")
        )
        else -> Quad(
            c.good.copy(alpha = if (c.dark) 0.20f else 0.14f),
            c.good,
            Icons.Rounded.CheckCircle,
            t("متصل • كل التغييرات متزامنة", "En ligne • Tout est synchronisé", "Online • All changes synced")
        )
    }

    AnimatedVisibility(
        visible = true,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(bg)
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(15.dp))
            Spacer(Modifier.width(7.dp))
            Txt(label, size = 11.5.sp, weight = FontWeight.SemiBold, color = fg, maxLines = 1)
            Spacer(Modifier.weight(1f))
            if (status == NetworkStatus.ONLINE && lastSyncedAt > 0L) {
                Txt(
                    formatTime(lastSyncedAt),
                    size = 10.sp,
                    color = fg.copy(alpha = 0.75f),
                    maxLines = 1
                )
            }
        }
    }
}

private data class Quad(
    val bg: Color,
    val fg: Color,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
    val label: String
)

private fun formatTime(epochMillis: Long): String =
    SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(epochMillis))
