package com.azad.xchill.core.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import com.azad.xchill.core.common.NetworkStatus
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import javax.inject.Inject
import javax.inject.Singleton

interface NetworkMonitor {
    val networkStatus: Flow<NetworkStatus>
    val isOnline: Flow<Boolean>
}

@Singleton
class LiveNetworkMonitor @Inject constructor(
    @ApplicationContext private val context: Context
) : NetworkMonitor {

    private val connectivityManager =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager

    override val networkStatus: Flow<NetworkStatus> = callbackFlow {
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                val capabilities = connectivityManager.getNetworkCapabilities(network)
                val isMetered = connectivityManager.isActiveNetworkMetered
                val status = if (isMetered) {
                    NetworkStatus.METERED
                } else {
                    NetworkStatus.AVAILABLE
                }
                trySend(status)
            }

            override fun onLost(network: Network) {
                trySend(NetworkStatus.LOST)
            }

            override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                val isMetered = connectivityManager.isActiveNetworkMetered
                // Check if connection is weak (unstable)
                val isWeak = capabilities.linkDownstreamBandwidthKbps < 1500 // less than 1.5 Mbps
                val status = when {
                    isWeak -> NetworkStatus.UNSTABLE
                    isMetered -> NetworkStatus.METERED
                    else -> NetworkStatus.AVAILABLE
                }
                trySend(status)
            }
        }

        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        connectivityManager.registerNetworkCallback(request, callback)

        // Set initial status
        val activeNetwork = connectivityManager.activeNetwork
        if (activeNetwork == null) {
            trySend(NetworkStatus.LOST)
        } else {
            val capabilities = connectivityManager.getNetworkCapabilities(activeNetwork)
            if (capabilities == null) {
                trySend(NetworkStatus.LOST)
            } else {
                val isMetered = connectivityManager.isActiveNetworkMetered
                trySend(if (isMetered) NetworkStatus.METERED else NetworkStatus.AVAILABLE)
            }
        }

        awaitClose {
            connectivityManager.unregisterNetworkCallback(callback)
        }
    }.distinctUntilChanged()

    override val isOnline: Flow<Boolean> = callbackFlow {
        val callback = object : ConnectivityManager.NetworkCallback() {
            override fun onAvailable(network: Network) {
                trySend(true)
            }

            override fun onLost(network: Network) {
                trySend(false)
            }
        }

        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        connectivityManager.registerNetworkCallback(request, callback)

        val activeNetwork = connectivityManager.activeNetwork
        trySend(activeNetwork != null)

        awaitClose {
            connectivityManager.unregisterNetworkCallback(callback)
        }
    }.distinctUntilChanged()
}
