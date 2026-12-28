package com.udl.rafiqstudent.ui.theme

import android.annotation.SuppressLint
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.udl.rafiqstudent.data.NetworkStatus

/** Default landing page for the offline-capable web viewer (UDL Sidi Bel Abbès). */
const val DEFAULT_WEB_URL = "https://www.univ-sba.dz/"

/**
 * A [WebView] that honours the offline-first cache policy:
 *
 *  - ONLINE  → [WebSettings.LOAD_DEFAULT] — normal network load, cache used as needed.
 *  - OFFLINE → [WebSettings.LOAD_CACHE_ELSE_NETWORK] — serve from the HTTP cache
 *              when present, fall back to the network otherwise.
 *
 * DOM storage and the app cache are enabled so pages that were visited once
 * keep working offline. The cache mode is re-applied whenever [status] changes,
 * so toggling connectivity takes effect without recreating the WebView.
 */
@SuppressLint("SetJavaScriptEnabled")
@Composable
fun OfflineWebView(
    url: String,
    status: NetworkStatus,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycle = LocalLifecycleOwner.current.lifecycle

    val webView = remember {
        WebView(context).apply {
            settings.javaScriptEnabled = true
            settings.domStorageEnabled = true
            settings.databaseEnabled = true
            settings.loadWithOverviewMode = true
            settings.useWideViewPort = true
            @Suppress("DEPRECATION")
            settings.setAppCacheEnabled(true)
            webViewClient = WebViewClient()
        }
    }

    // Apply the cache policy for the current connectivity state.
    DisposableEffect(status) {
        webView.settings.cacheMode = when (status) {
            NetworkStatus.ONLINE -> WebSettings.LOAD_DEFAULT
            NetworkStatus.OFFLINE -> WebSettings.LOAD_CACHE_ELSE_NETWORK
        }
        onDispose { }
    }

    // Pause/resume with the Compose lifecycle so a backgrounded WebView does
    // not keep timers or media running.
    DisposableEffect(lifecycle) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE -> webView.onPause()
                Lifecycle.Event.ON_RESUME -> webView.onResume()
                else -> Unit
            }
        }
        lifecycle.addObserver(observer)
        onDispose { lifecycle.removeObserver(observer) }
    }

    AndroidView(
        factory = { webView },
        modifier = modifier.fillMaxSize(),
        update = { wv ->
            // (Re)load only when the target URL changes; cache-mode switches are
            // handled by the DisposableEffect above and need no reload.
            if (wv.url != url) wv.loadUrl(url)
        }
    )
}

/**
 * Bottom sheet hosting the [OfflineWebView]. Opened from the TopBar globe
 * button. Shows a small hint about the current cache mode so the offline
 * behaviour is discoverable.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WebResourcesSheet(
    status: NetworkStatus,
    onDismiss: () -> Unit
) {
    val c = LocalAurora.current
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = c.bg
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)) {
            RowHeader(
                title = t("الموارد على الإنترنت", "Ressources web", "Web resources"),
                icon = Icons.Rounded.Language,
                onClose = onDismiss
            )
            Spacer(Modifier.height(4.dp))
            Dim(
                if (status == NetworkStatus.ONLINE)
                    t("وضع متصل — التحميل العادي", "En ligne — chargement normal", "Online — normal loading")
                else
                    t("وضع غير متصل — يتم العرض من الذاكرة المؤقتة", "Hors ligne — affichage depuis le cache", "Offline — served from cache"),
                size = 11.sp
            )
        }
        OfflineWebView(
            url = DEFAULT_WEB_URL,
            status = status,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun RowHeader(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClose: () -> Unit
) {
    val c = LocalAurora.current
    androidx.compose.foundation.layout.Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        androidx.compose.material3.Icon(
            icon, contentDescription = null, tint = c.coral,
            modifier = Modifier.size(20.dp)
        )
        Spacer(Modifier.width(8.dp))
        Txt(title, size = 15.sp, weight = FontWeight.Bold, modifier = Modifier.weight(1f))
        androidx.compose.material3.IconButton(onClick = onClose) {
            androidx.compose.material3.Icon(
                Icons.Rounded.Close, contentDescription = null, tint = c.textDim
            )
        }
    }
}
