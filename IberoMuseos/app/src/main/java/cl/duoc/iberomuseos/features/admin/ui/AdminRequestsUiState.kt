// @pca:start
// @id(feature.admin.state)
// @kind(model)
// @limit(lines: 65)
// @contract(states: VerifyingSession, OfflineLocked, SessionExpired, Ready, Error)
// @relates(feature.admin.model)
// @desc(Estados explícitos de UI para la bandeja administrativa con bloqueo offline y expiración de token)
// @pca:end
package cl.duoc.iberomuseos.features.admin.ui

import androidx.compose.runtime.Immutable
import cl.duoc.iberomuseos.features.admin.model.AdminDashboardSummary
import cl.duoc.iberomuseos.features.admin.model.AdminSessionSecurityState
import cl.duoc.iberomuseos.features.admin.model.RoleRequestItem
import cl.duoc.iberomuseos.features.admin.model.RoleRequestStatus

/** Estados explícitos de la vista administrativa (Cero acceso offline y token validado). */
@Immutable
sealed interface AdminRequestsUiState {
    /** Validando token activo y conectividad antes de exponer datos administrativos. */
    data object VerifyingSession : AdminRequestsUiState

    /** Bloqueo estricto cuando el dispositivo está sin conexión (no se permite gestión en caché). */
    data class OfflineLocked(
        val security: AdminSessionSecurityState,
        val message: String = "Módulo administrativo bloqueado sin conexión. Conéctate para validar tu sesión.",
    ) : AdminRequestsUiState

    /** Token expirado o inválido que requiere renovación o nueva autenticación. */
    data class SessionExpired(
        val security: AdminSessionSecurityState,
        val message: String = "Tu token de supervisión expiró. Revalida tu sesión para continuar.",
    ) : AdminRequestsUiState

    /** Estado operativo con solicitudes en línea y control de idempotencia por ítem. */
    data class Ready(
        val security: AdminSessionSecurityState,
        val requests: List<RoleRequestItem>,
        val processingRequestId: String? = null,
        val lastActionFeedback: String? = null,
    ) : AdminRequestsUiState

    /** Fallo recuperable de red o servidor. */
    data class Error(
        val security: AdminSessionSecurityState,
        val message: String,
    ) : AdminRequestsUiState
}

fun AdminRequestsUiState.toSecurityState(): AdminSessionSecurityState = when (this) {
    AdminRequestsUiState.VerifyingSession -> AdminSessionSecurityState(isOnline = true, isTokenValid = false)
    is AdminRequestsUiState.OfflineLocked -> security
    is AdminRequestsUiState.SessionExpired -> security
    is AdminRequestsUiState.Ready -> security
    is AdminRequestsUiState.Error -> security
}

fun AdminRequestsUiState.toDashboardSummary(): AdminDashboardSummary {
    val items = (this as? AdminRequestsUiState.Ready)?.requests.orEmpty()
    return AdminDashboardSummary(
        pendingCount = items.count { it.status == RoleRequestStatus.PENDING },
        approvedTodayCount = items.count { it.status == RoleRequestStatus.APPROVED },
        rejectedTodayCount = items.count { it.status == RoleRequestStatus.REJECTED },
    )
}

fun AdminRequestsUiState.toDiagnosticMessage(): String? = when (this) {
    is AdminRequestsUiState.Error -> message
    is AdminRequestsUiState.SessionExpired -> message
    is AdminRequestsUiState.OfflineLocked -> message
    else -> null
}
