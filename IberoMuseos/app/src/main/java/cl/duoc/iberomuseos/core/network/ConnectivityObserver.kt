// @pca:start
// @id(core.network.connectivity)
// @kind(service)
// @limit(lines: 165)
// @contract(service: ConnectivityObserver(init, isOfflineFlow, isReconnectingFlow, reconnectAttemptFlow, connectionRestoredFlow, triggerManualReconnect, setSimulatedOffline)
// @relates(data.local.db)
// @relates(data.local.sync)
// @desc(Observador reactivo de conectividad ConnectivityManager con auto-reconexión periódica y sincronización Room)
// @pca:end
package cl.duoc.iberomuseos.core.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import cl.duoc.iberomuseos.data.local.MuseoDatabase
import cl.duoc.iberomuseos.data.local.OfflineFirstSyncManager
import java.net.InetSocketAddress
import java.net.Socket
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Monitor reactivo de conectividad con latido activo cada 2.5s y auto-reconexión periódica.
 */
object ConnectivityObserver {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val networkAvailableFlow = MutableStateFlow(true)
    private val simulatedOfflineFlow = MutableStateFlow(false)
    private val _isReconnectingFlow = MutableStateFlow(false)
    val isReconnectingFlow: StateFlow<Boolean> = _isReconnectingFlow.asStateFlow()
    private val _reconnectAttemptFlow = MutableStateFlow(0)
    val reconnectAttemptFlow: StateFlow<Int> = _reconnectAttemptFlow.asStateFlow()
    private val _connectionRestoredFlow = MutableSharedFlow<Unit>(replay = 0, extraBufferCapacity = 1)
    val connectionRestoredFlow: SharedFlow<Unit> = _connectionRestoredFlow.asSharedFlow()

    private var connectivityManager: ConnectivityManager? = null
    private var appContext: Context? = null
    private var autoReconnectJob: Job? = null
    private var initialized = false

    val isOfflineFlow: StateFlow<Boolean> = combine(
        networkAvailableFlow, simulatedOfflineFlow,
    ) { hasNet, isSimOffline -> !hasNet || isSimOffline }.stateIn(scope, SharingStarted.Eagerly, false)

    fun init(context: Context) {
        if (initialized) return
        initialized = true
        appContext = context.applicationContext
        val cm = appContext?.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return
        connectivityManager = cm
        networkAvailableFlow.value = checkRealInternet(cm)
        runCatching {
            cm.registerDefaultNetworkCallback(object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) { networkAvailableFlow.value = checkRealInternet(cm) }
                override fun onLost(network: Network) { networkAvailableFlow.value = checkRealInternet(cm) }
                override fun onCapabilitiesChanged(network: Network, caps: NetworkCapabilities) {
                    val hasNet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    val validated = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
                    networkAvailableFlow.value = hasNet && (validated || checkRealInternet(cm))
                }
            })
        }
        startHeartbeat(cm)
        scope.launch { isOfflineFlow.collect { if (it) startAutoReconnect() else stopAutoReconnect() } }
    }

    private fun startHeartbeat(cm: ConnectivityManager) {
        scope.launch {
            while (isActive) {
                delay(2500L)
                if (simulatedOfflineFlow.value) continue
                val hasInternet = checkRealInternet(cm)
                if (networkAvailableFlow.value != hasInternet) {
                    networkAvailableFlow.value = hasInternet
                    if (hasInternet) onRestored()
                }
            }
        }
    }

    fun setSimulatedOffline(enabled: Boolean) { simulatedOfflineFlow.value = enabled }

    fun triggerManualReconnect() {
        simulatedOfflineFlow.value = false
        val cm = connectivityManager ?: return
        scope.launch {
            if (checkRealInternet(cm)) {
                networkAvailableFlow.value = true
                onRestored()
            }
        }
    }

    private fun startAutoReconnect() {
        if (autoReconnectJob?.isActive == true) return
        _reconnectAttemptFlow.value = 0
        autoReconnectJob = scope.launch {
            while (isActive && isOfflineFlow.value) {
                delay(2500L)
                _reconnectAttemptFlow.value += 1
                _isReconnectingFlow.value = true
                val cm = connectivityManager
                val restored = cm != null && !simulatedOfflineFlow.value && checkRealInternet(cm)
                _isReconnectingFlow.value = false
                if (restored) {
                    networkAvailableFlow.value = true
                    onRestored()
                    break
                }
            }
        }
    }

    private fun stopAutoReconnect() {
        autoReconnectJob?.cancel()
        autoReconnectJob = null
        _isReconnectingFlow.value = false
        _reconnectAttemptFlow.value = 0
    }

    private fun onRestored() {
        stopAutoReconnect()
        _connectionRestoredFlow.tryEmit(Unit)
        appContext?.let { ctx ->
            scope.launch {
                runCatching {
                    OfflineFirstSyncManager.syncCatalogIfNeeded(MuseoDatabase.getInstance(ctx).catalogDao(), isOffline = false)
                }
            }
        }
    }

    private fun checkRealInternet(cm: ConnectivityManager): Boolean {
        if (simulatedOfflineFlow.value) return false
        val active = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(active) ?: return false
        val hasNet = caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
        if (!hasNet) return false
        if (caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) return true
        return runCatching {
            Socket().use { it.connect(InetSocketAddress("8.8.8.8", 53), 1000) }
            true
        }.getOrDefault(false)
    }
}
