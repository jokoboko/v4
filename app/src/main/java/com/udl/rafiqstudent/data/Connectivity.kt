package com.udl.rafiqstudent.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import androidx.compose.runtime.Composable
import androidx.compose.runtime.State
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

/** Live connectivity state reported to the rest of the app. */
enum class NetworkStatus { ONLINE, OFFLINE }

/**
 * Monitors network connectivity through [ConnectivityManager] and exposes a
 * reactive [Flow] of [NetworkStatus]. This is the single source of truth for
 * the offline-first behaviour: it drives the status banner and triggers the
 * automatic background sync when connectivity is restored.
 *
 * Uses the modern [ConnectivityManager.registerNetworkCallback] API, which is
 * available from API 24 (the app's minSdk is 26).
 */
class ConnectivityObserver(context: Context) {

    private val cm =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    val status: Flow<NetworkStatus> = callbackFlow {
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) = trySend(NetworkStatus.ONLINE)
            override fun onLost(network: Network) = trySend(NetworkStatus.OFFLINE)
            override fun onUnavailable() = trySend(NetworkStatus.OFFLINE)
            override fun onCapabilitiesChanged(
                network: Network,
                caps: NetworkCapabilities
            ) {
                val internet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                trySend(if (internet) NetworkStatus.ONLINE else NetworkStatus.OFFLINE)
            }
        }

        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()

        cm.registerNetworkCallback(request, callback)

        // Emit the current state immediately so the UI is correct on first frame.
        trySend(currentStatus())

        awaitClose { runCatching { cm.unregisterNetworkCallback(callback) } }
    }.distinctUntilChanged()

    private fun currentStatus(): NetworkStatus {
        val net = cm.activeNetwork ?: return NetworkStatus.OFFLINE
        val caps = cm.getNetworkCapabilities(net) ?: return NetworkStatus.OFFLINE
        return if (caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)) {
            NetworkStatus.ONLINE
        } else {
            NetworkStatus.OFFLINE
        }
    }
}

/**
 * Collects the [ConnectivityObserver] status into Compose state. Defaults to
 * [NetworkStatus.ONLINE] so the app boots optimistically and corrects itself
 * as soon as the first connectivity callback fires.
 */
@Composable
fun rememberNetworkStatus(observer: ConnectivityObserver): State<NetworkStatus> =
    observer.status.collectAsState(initial = NetworkStatus.ONLINE)
