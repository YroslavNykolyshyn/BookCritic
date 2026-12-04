package com.bc.bookcritic.utils

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.util.Log
import androidx.core.content.getSystemService
import com.bc.bookcritic.hilt.di.IoDispatcher
import com.bc.sharedapp.network.INetworkMonitor
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.shareIn
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NetworkMonitor @Inject constructor(
    @ApplicationContext private val appContext: Context,
    @IoDispatcher ioDispatcher: CoroutineDispatcher,
) : INetworkMonitor {

    private val connectivityManager: ConnectivityManager by lazy {
        requireNotNull(appContext.getSystemService<ConnectivityManager>())
    }

    private val scope = CoroutineScope(SupervisorJob() + ioDispatcher)

    override val isOnlineFlow: Flow<Boolean> = callbackFlow {
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                trySend(caps.isUsable())
            }

            override fun onLost(network: Network) {
                trySend(false)
            }
        }

        trySend(connectivityManager.isCurrentlyConnected())
        connectivityManager.registerDefaultNetworkCallback(callback)

        awaitClose { connectivityManager.unregisterNetworkCallback(callback) }
    }
        .distinctUntilChanged()
        .catch { e ->
            Log.e(TAG, "Network monitoring failed", e)
            emit(connectivityManager.isCurrentlyConnected())
        }
        .shareIn(
            scope = scope,
            started = SharingStarted.WhileSubscribed(5_000),
            replay = 1,
        )

    override suspend fun isOnline(): Boolean = connectivityManager.isCurrentlyConnected()

    private fun ConnectivityManager.isCurrentlyConnected(): Boolean =
        activeNetwork?.let(::getNetworkCapabilities)?.isUsable() ?: false

    private fun NetworkCapabilities.isUsable(): Boolean =
        hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) &&
                hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)

    private companion object { const val TAG = "NetworkMonitor" }
}