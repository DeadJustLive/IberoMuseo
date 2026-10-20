// @pca:start
// @id(core.network.connectivity)
// @kind(service)
// @limit(lines: 110)
// @contract(service: ConnectivityObserver(init, isOfflineFlow, setSimulatedOffline)
// @desc(Observador reactivo de conectividad real ConnectivityManager combinado con simulador QA Offline)
// @pca:end
package cl.duoc.iberomuseos.core.network

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/**
 * Monitor reactivo de conectividad (Req #5 / EC-01).
 * Combina el estado real de red (`ConnectivityManager.NetworkCallback`) con el flag de simulación QA.
 */
object ConnectivityObserver {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val networkAvailableFlow = MutableStateFlow(true)
    private val simulatedOfflineFlow = MutableStateFlow(false)
    private var initialized = false

    val isOfflineFlow: StateFlow<Boolean> = combine(
        networkAvailableFlow,
        simulatedOfflineFlow,
    ) { hasNetwork, isSimulatedOffline ->
        !hasNetwork || isSimulatedOffline
    }.stateIn(scope, SharingStarted.Eagerly, false)

    fun init(context: Context) {
        if (initialized) return
        initialized = true
        val cm = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return
        networkAvailableFlow.value = hasInternetCapability(cm)
        runCatching {
            cm.registerDefaultNetworkCallback(
                object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: Network) {
                        networkAvailableFlow.value = true
                    }

                    override fun onLost(network: Network) {
                        networkAvailableFlow.value = hasInternetCapability(cm)
                    }

                    override fun onCapabilitiesChanged(network: Network, capabilities: NetworkCapabilities) {
                        networkAvailableFlow.value =
                            capabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    }
                },
            )
        }
    }

    fun setSimulatedOffline(enabled: Boolean) {
        simulatedOfflineFlow.value = enabled
    }

    private fun hasInternetCapability(cm: ConnectivityManager): Boolean {
        val active = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(active) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }
}
