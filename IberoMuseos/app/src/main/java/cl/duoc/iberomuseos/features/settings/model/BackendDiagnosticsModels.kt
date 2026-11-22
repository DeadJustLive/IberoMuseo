// @pca:start
// @id(settings.backenddiagnosticsmodels)
// @kind(model)
// @limit(lines: 60)
// @contract(models: ServiceProbeResult, BackendDiagnosticsState)
// @desc(Modelos inmutables para el diagnóstico de conectividad con los microservicios Spring Boot)
// @pca:end
package cl.duoc.iberomuseos.features.settings.model

import androidx.compose.runtime.Immutable
import cl.duoc.iberomuseos.BuildConfig

@Immutable
data class ServiceProbeResult(
    val name: String,
    val endpoint: String,
    val connected: Boolean,
    val latencyMs: Long = 0L,
    val detail: String = "",
)

@Immutable
data class BackendDiagnosticsState(
    val gatewayUrl: String = BuildConfig.GATEWAY_BASE_URL,
    val isChecking: Boolean = false,
    val lastCheckedLabel: String = "Sin verificar",
    val services: List<ServiceProbeResult> = emptyList(),
) {
    val connectedCount: Int get() = services.count { it.connected }
}
